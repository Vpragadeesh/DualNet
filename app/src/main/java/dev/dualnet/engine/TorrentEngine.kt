package dev.dualnet.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.os.SystemClock
import android.util.Log
import com.frostwire.jlibtorrent.AddTorrentParams
import com.frostwire.jlibtorrent.AlertListener
import com.frostwire.jlibtorrent.SessionManager
import com.frostwire.jlibtorrent.SessionParams
import com.frostwire.jlibtorrent.SettingsPack
import com.frostwire.jlibtorrent.Sha1Hash
import com.frostwire.jlibtorrent.TorrentHandle
import com.frostwire.jlibtorrent.TorrentInfo
import com.frostwire.jlibtorrent.TorrentStatus
import com.frostwire.jlibtorrent.alerts.Alert
import com.frostwire.jlibtorrent.alerts.AlertType
import com.frostwire.jlibtorrent.alerts.SaveResumeDataAlert
import com.frostwire.jlibtorrent.swig.peer_info_vector
import com.frostwire.jlibtorrent.swig.settings_pack
import com.frostwire.jlibtorrent.swig.torrent_flags_t
import dev.dualnet.core.http.PerNetworkClientFactory
import dev.dualnet.core.network.HeldNetwork
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import okhttp3.Request
import java.io.File
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

private enum class TorrentStopMode { NONE, PAUSE, CANCEL }

internal fun torrentRadioAddresses(addresses: List<InetAddress>): List<InetAddress> {
    val usable = addresses.filter {
        !it.isLinkLocalAddress && !it.isLoopbackAddress && !it.isMulticastAddress && !it.isAnyLocalAddress
    }
    val address = usable.firstOrNull { it is Inet4Address }
        ?: usable.firstOrNull {
            it is Inet6Address && !it.isSiteLocalAddress && (it.address[0].toInt() and 0xfe) != 0xfc
        }
    return listOfNotNull(address)
}

/**
 * BitTorrent backend (magnet links) on libtorrent 2.x via jlibtorrent.
 *
 * Bonding mirrors desktop Plexo: peer connections are spread across the
 * selected networks instead of only the default route. Android apps cannot
 * pin native sockets per-network the way desktop SO_BINDTODEVICE does, so
 * libtorrent outgoing sockets are bound to each held network's local IPs
 * (`outgoing_interfaces`) and both radios are held open for the download.
 * The Wi-Fi/cellular split shown in the UI sums per-peer bytes by the
 * local endpoint each connection arrived on; totals stay exact.
 */
class TorrentEngine(context: Context) : DownloadBackend {

    private val appContext = context.applicationContext

    private val stopMode = AtomicReference(TorrentStopMode.NONE)
    private val session = SessionManager()

    @Volatile private var handle: TorrentHandle? = null
    @Volatile private var acquireJob: Job? = null

    /** Cumulative per-radio attribution (libtorrent counters reset on churn). */
    @Volatile private var splitAccumulator: CumulativeSplit? = null

    /** Folder libtorrent actually writes into; may differ from the dn-derived name. */
    @Volatile private var contentPath: File? = null
    @Volatile private var resolvedHash: String? = null

    // Cached torrent facts for the Flud-style panel (see DownloadProgress).
    // Cheap counters refresh every loop tick; trackers/pieces/files are
    // resampled at most every 5 s in the status loop.
    @Volatile private var snapUploadedBytes: Long? = null
    @Volatile private var snapUploadSpeedBps: Long? = null
    @Volatile private var snapNumPeers: Int? = null
    @Volatile private var snapListPeers: Int? = null
    @Volatile private var snapNumSeeds: Int? = null
    @Volatile private var snapListSeeds: Int? = null
    @Volatile private var snapActiveDurationSec: Long? = null
    @Volatile private var snapSeedingDurationSec: Long? = null
    @Volatile private var snapAvailability: Float? = null
    @Volatile private var snapCompletedPieces: Int? = null
    @Volatile private var snapTotalPieces: Int? = null
    @Volatile private var snapPieceLengthBytes: Long? = null
    @Volatile private var snapPieceBitfield: BooleanArray? = null
    @Volatile private var snapPeers: List<TorrentPeerFact> = emptyList()
    @Volatile private var snapTrackers: List<TrackerFact> = emptyList()
    @Volatile private var snapFiles: List<TorrentFileFact> = emptyList()
    private var lastExpensiveTorrentSampleAt = 0L

    fun producedContent(): File? = contentPath
    fun resolvedInfoHash(): String? = resolvedHash

    override fun pause() {
        stopMode.set(TorrentStopMode.PAUSE)
        acquireJob?.cancel()
    }

    override fun cancel() {
        stopMode.set(TorrentStopMode.CANCEL)
        acquireJob?.cancel()
    }

    override fun discard(destFile: File) {
        runCatching { destFile.deleteRecursively() }
        contentPath?.takeIf { it.absolutePath != destFile.absolutePath }
            ?.let { runCatching { it.deleteRecursively() } }
    }

    fun download(request: DownloadRequest): DownloadResult =
        download(request, deferCompleteEmit = request.destTreeUri != null)

    fun download(request: DownloadRequest, deferCompleteEmit: Boolean): DownloadResult {
        stopMode.set(TorrentStopMode.NONE)
        resolvedHash = null
        snapUploadedBytes = null; snapUploadSpeedBps = null
        snapNumPeers = null; snapListPeers = null; snapNumSeeds = null; snapListSeeds = null
        snapActiveDurationSec = null; snapSeedingDurationSec = null; snapAvailability = null
        snapCompletedPieces = null; snapTotalPieces = null; snapPieceLengthBytes = null
        snapPieceBitfield = null; snapPeers = emptyList(); snapTrackers = emptyList(); snapFiles = emptyList()
        lastExpensiveTorrentSampleAt = 0L
        val maxPeers = TorrentPeerLimit.read(appContext.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE))
        val saveRoot = request.destFile.parentFile
            ?: return fail(request, "no destination folder for the torrent")
        saveRoot.mkdirs()
        val isMagnet = request.url.startsWith("magnet:", ignoreCase = true)
        val initialHashHex = if (isMagnet) {
            magnetInfoHash(request.url) ?: return fail(request, "magnet link has no btih info hash")
        } else {
            null
        }

        val startedAt = SystemClock.elapsedRealtime()
        emit(request, DownloadState.PROBING, -1L, 0L, 0L, startedAt)

        val registry = NetworkRegistry(appContext)
        val held = mutableListOf<HeldNetwork>()
        val cellularRequest = if (request.allowCellular) registry.keepCellularAvailable() else null
        return try {
            val ipTransport = mutableMapOf<String, Transport>()
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val transports = if (request.allowCellular) listOf(Transport.WIFI, Transport.CELLULAR)
                else listOf(Transport.WIFI)

            fun bindings(networks: Map<Transport, Network>): Map<Transport, RadioBinding> =
                networks.mapNotNull { (transport, network) ->
                    val addresses = torrentRadioAddresses(
                        cm.getLinkProperties(network)?.linkAddresses.orEmpty().map { it.address },
                    )
                    addresses.takeIf { it.isNotEmpty() }?.let { transport to RadioBinding(network, it) }
                }.toMap()

            fun bindingSettings(radios: Map<Transport, RadioBinding>, pack: SettingsPack): SettingsPack {
                ipTransport.clear()
                val endpoints = mutableListOf<String>()
                for ((transport, binding) in radios) {
                    for (address in binding.addresses) {
                        val ip = address.hostAddress?.substringBefore('%') ?: continue
                        ipTransport[ip] = transport
                        endpoints += if (address is Inet6Address) "[$ip]:0" else "$ip:0"
                    }
                }
                return pack.listenInterfaces(endpoints.joinToString(","))
                    .setString(settings_pack.string_types.outgoing_interfaces.swigValue(), ipTransport.keys.joinToString(","))
            }

            runCatching {
                registry.snapshot().forEach { entry ->
                    Log.i(
                        TAG,
                        "bonding: transport=${entry.transport} iface=${entry.interfaceName} " +
                            "INTERNET=${entry.internetCapable} VALIDATED=${entry.validated}",
                    )
                }
            }

            val acquired = runBlocking {
                val job = coroutineContext[Job]
                acquireJob = job
                try {
                    acquireRadios(registry, request.allowCellular)
                } catch (_: CancellationException) {
                    emptyList()
                } finally {
                    acquireJob = null
                }
            }
            held += acquired.map { it.second }

            when (stopMode.get()) {
                TorrentStopMode.PAUSE -> {
                    emit(request, DownloadState.PAUSED, -1L, 0L, 0L, startedAt)
                    return DownloadResult(DownloadState.PAUSED, request.destFile, -1L, 0L)
                }
                TorrentStopMode.CANCEL -> {
                    emit(request, DownloadState.CANCELLED, -1L, 0L, 0L, startedAt, "cancelled")
                    return DownloadResult(DownloadState.CANCELLED, request.destFile, -1L, 0L, "cancelled")
                }
                TorrentStopMode.NONE -> Unit
            }
            var radios = bindings(acquired.associate { (transport, network) -> transport to network.network })
            if (radios.isEmpty()) return fail(request, "no usable Wi-Fi or cellular address for the torrent")

            // Support direct HTTP/HTTPS .torrent links as well as magnet URIs.
            var resolvedTorrentInfo: TorrentInfo? = null
            val infoHashHex: String = initialHashHex ?: run {
                val net = held.firstOrNull()?.network ?: return fail(request, "no usable network to fetch .torrent")
                val bytes = fetchTorrentBytes(net, request.url, registry)
                    ?: return fail(request, "could not download valid .torrent metadata from URL")
                val ti = runCatching { TorrentInfo(bytes) }.getOrNull()
                    ?: return fail(request, "downloaded file is not a valid .torrent")
                resolvedTorrentInfo = ti
                ti.infoHashV1().toHex().lowercase()
            }
            resolvedHash = infoHashHex

            val savedTorrent = torrentMetaFile(saveRoot, infoHashHex)
            val savedResume = resumeDataFile(saveRoot, infoHashHex)
            resolvedTorrentInfo?.let { writeBytesAtomic(savedTorrent, it.bencode()) }
            val loadedInfo = resolvedTorrentInfo ?: savedTorrent.takeIf { it.exists() && it.length() > 0L }?.let { file ->
                runCatching { TorrentInfo(file) }.getOrNull()
            }

            val dhtPktCount = AtomicInteger(0)
            val pendingResumeLatch = AtomicReference<CountDownLatch?>(null)
            session.addListener(object : AlertListener {
                override fun types(): IntArray = intArrayOf(
                    AlertType.DHT_BOOTSTRAP.swig(),
                    AlertType.DHT_PKT.swig(),
                    AlertType.DHT_ERROR.swig(),
                    AlertType.TRACKER_ERROR.swig(),
                    AlertType.LISTEN_SUCCEEDED.swig(),
                    AlertType.LISTEN_FAILED.swig(),
                    AlertType.METADATA_RECEIVED.swig(),
                    AlertType.SAVE_RESUME_DATA.swig(),
                    AlertType.SAVE_RESUME_DATA_FAILED.swig(),
                )

                override fun alert(alert: Alert<*>) {
                    when (alert.type()) {
                        AlertType.METADATA_RECEIVED -> {
                            val h = handle ?: runCatching { session.find(Sha1Hash(infoHashHex)) }.getOrNull()
                            persistTorrentMeta(saveRoot, infoHashHex, h)
                        }
                        AlertType.SAVE_RESUME_DATA -> {
                            runCatching {
                                val params = (alert as? SaveResumeDataAlert)?.params() ?: return@runCatching
                                val bytes = AddTorrentParams.writeResumeData(params).bencode()
                                writeBytesAtomic(savedResume, bytes)
                            }
                            pendingResumeLatch.get()?.countDown()
                        }
                        AlertType.SAVE_RESUME_DATA_FAILED -> {
                            pendingResumeLatch.get()?.countDown()
                        }
                        else -> {
                            if (alert.type() == AlertType.DHT_PKT) {
                                val n = dhtPktCount.incrementAndGet()
                                if (n > 5 && n % 100 != 0) return
                            }
                            Log.i(TAG, "alert ${alert.type()} ${alert.message()}")
                        }
                    }
                }
            })

            val discovery = runCatching {
                val pack = SettingsPack()
                    .setBoolean(settings_pack.bool_types.enable_dht.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.enable_lsd.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.enable_upnp.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.announce_to_all_trackers.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.announce_to_all_tiers.swigValue(), true)
                    .setInteger(settings_pack.int_types.connections_limit.swigValue(), maxPeers)
                    .setInteger(settings_pack.int_types.mixed_mode_algorithm.swigValue(),
                        settings_pack.bandwidth_mixed_algo_t.prefer_tcp.swigValue())
                    .setInteger(settings_pack.int_types.max_out_request_queue.swigValue(), 1500)
                    .setInteger(settings_pack.int_types.torrent_connect_boost.swigValue(), 60)
                    .setString(
                        settings_pack.string_types.dht_bootstrap_nodes.swigValue(),
                        "router.bittorrent.com:6881,router.utorrent.com:6881,dht.transmissionbt.com:6881",
                    )
                session.start(SessionParams(bindingSettings(radios, pack)))
                session.startDht()
                Log.i(TAG, "bonding radios=${radios.keys} outgoingIps=${ipTransport.size} allowCellular=${request.allowCellular}")
                val cur = runCatching { session.settings() }.getOrNull()
                Log.i(
                    TAG,
                    "settingsApplied listen=${cur?.getString(settings_pack.string_types.listen_interfaces.swigValue())} " +
                        "outgoing=${cur?.getString(settings_pack.string_types.outgoing_interfaces.swigValue())} " +
                        "bootstrap=${cur?.getString(settings_pack.string_types.dht_bootstrap_nodes.swigValue())?.take(40)} " +
                        "enableDht=${cur?.getBoolean(settings_pack.bool_types.enable_dht.swigValue())} " +
                        "dhtRunning=${session.isDhtRunning()} " +
                        "connectionsLimit=${cur?.connectionsLimit()} downloadRateLimit=${cur?.downloadRateLimit()}",
                )
            }
            if (loadedInfo != null) {
                TorrentTrackers.DEFAULT_PUBLIC_TRACKERS.forEach { tracker ->
                    runCatching { loadedInfo.addTracker(tracker) }
                }
                val resumeArg = savedResume.takeIf { it.exists() && it.length() > 0L }
                session.download(loadedInfo, saveRoot, resumeArg, null, null, torrent_flags_t())
                Log.i(
                    TAG,
                    "torrent added from saved/direct info hash=$infoHashHex hasResume=${resumeArg != null} saveRoot=$saveRoot",
                )
            } else {
                session.download(magnetWithHttpTrackers(request.url), saveRoot, torrent_flags_t())
                Log.i(
                    TAG,
                    "magnet added infohash=$infoHashHex saveRoot=$saveRoot " +
                        "dht=${session.isDhtRunning()} err=${discovery.exceptionOrNull()?.message}",
                )
            }
            splitAccumulator = CumulativeSplit(ipTransport)
            pollSwarm(
                request, saveRoot, infoHashHex, Sha1Hash(infoHashHex),
                startedAt, ipTransport, deferCompleteEmit, pendingResumeLatch,
            ) {
                val networks = transports.mapNotNull { transport ->
                    registry.findConnected(transport)?.let { transport to it }
                }.toMap()
                val next = bindings(networks)
                if (next != radios) {
                    val previous = radios
                    val oldAddresses = ipTransport.toMap()
                    val applied = runCatching {
                        if (next.isEmpty()) {
                            session.pause()
                            ipTransport.clear()
                        } else {
                            session.applySettings(bindingSettings(next, SettingsPack()))
                            if (oldAddresses == ipTransport) session.reopenNetworkSockets()
                            if (previous.isEmpty()) session.resume()
                        }
                    }.onFailure { error ->
                        ipTransport.clear()
                        ipTransport.putAll(oldAddresses)
                        Log.w(TAG, "bonding update failed; keeping previous settings", error)
                    }.isSuccess
                    if (applied) {
                        radios = next
                        Log.i(TAG, "bonding changed ${previous.keys} -> ${next.keys}; outgoingIps=${ipTransport.size}")
                        if ((next.keys - previous.keys).isNotEmpty()) {
                            runCatching { handle?.forceReannounce() }
                                .onFailure { Log.w(TAG, "tracker reannounce failed", it) }
                            runCatching { handle?.forceDHTAnnounce() }
                                .onFailure { Log.w(TAG, "DHT reannounce failed", it) }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            val reason = e.message ?: e.javaClass.simpleName
            Log.e(TAG, "torrent failed: $reason", e)
            emit(request, DownloadState.FAILED, -1L, 0L, 0L, startedAt, reason)
            DownloadResult(DownloadState.FAILED, request.destFile, 0L, 0L, reason)
        } finally {
            runCatching { session.stop() }
            held.forEach { runCatching { it.close() } }
            cellularRequest?.close()
            runCatching { registry.close() }
        }
    }

    private data class RadioBinding(val network: Network, val addresses: List<InetAddress>)

    private suspend fun acquireRadios(
        registry: NetworkRegistry,
        allowCellular: Boolean,
    ): List<Pair<Transport, HeldNetwork>> = registry.acquireAvailable(
        allowCellular = allowCellular,
        wifiTimeoutMs = 15_000L,
        cellTimeoutMs = 30_000L,
        secondaryGraceMs = 2_000L,
    )

    /** Poll the swarm at 2 Hz until the torrent finishes, or pause/cancel is requested. */
    private fun pollSwarm(
        request: DownloadRequest,
        saveRoot: File,
        hashHex: String,
        hash: Sha1Hash,
        startedAt: Long,
        ipTransport: Map<String, Transport>,
        deferCompleteEmit: Boolean,
        pendingResumeLatch: AtomicReference<CountDownLatch?>,
        refreshInterfaces: () -> Unit,
    ): DownloadResult {
        var total = -1L
        var done = 0L
        var speed = 0L
        var lastLoggedAt = startedAt
        var lastResumeSavedAt = startedAt
        var content: File = request.destFile
        var torrentName: String? = null
        var wifiTotal = 0L
        var cellTotal = 0L
        var wifiSpeed = 0L
        var cellSpeed = 0L
        var lastSampleAt = startedAt
        var sessionBase = -1L
        var sessionStartAt = 0L
        var sendingPeers = 0
        var wifiPeers = 0
        var cellPeers = 0
        var wifiSendingPeers = 0
        var cellSendingPeers = 0
        var firstPayloadLogged = false
        var metadataPersistAttempted = false
        var lastInterfaceCheckAt = startedAt

        while (true) {
            when (stopMode.get()) {
                TorrentStopMode.PAUSE -> {
                    val h = handle
                    if (h != null) {
                        runCatching { h.pause() }
                        persistTorrentMeta(saveRoot, hashHex, h)
                        val latch = CountDownLatch(1)
                        pendingResumeLatch.set(latch)
                        runCatching {
                            h.saveResumeData(TorrentHandle.FLUSH_DISK_CACHE)
                            latch.await(1_500L, TimeUnit.MILLISECONDS)
                        }
                        pendingResumeLatch.set(null)
                    }
                    emit(
                        request, DownloadState.PAUSED, total, done, speed, startedAt,
                        wifiBytes = wifiTotal, cellBytes = cellTotal,
                        wifiSpeed = wifiSpeed, cellSpeed = cellSpeed,
                        sessionBase = sessionBase.coerceAtLeast(0L), sessionStartAt = sessionStartAt,
                        fileName = torrentName,
                    )
                    Log.i(TAG, "paused at $done/$total bytes (resumeSaved=${resumeDataFile(saveRoot, hashHex).exists()})")
                    return DownloadResult(DownloadState.PAUSED, content, total, done)
                }
                TorrentStopMode.CANCEL -> {
                    runCatching { handle?.let { session.remove(it) } }
                    clearResumeFiles(saveRoot, hashHex)
                    emit(
                        request, DownloadState.CANCELLED, total, done, speed, startedAt,
                        error = "cancelled", fileName = torrentName,
                    )
                    return DownloadResult(DownloadState.CANCELLED, content, total, done, "cancelled")
                }
                TorrentStopMode.NONE -> Unit
            }

            val now = SystemClock.elapsedRealtime()
            if (now - lastInterfaceCheckAt >= 1_000L) {
                lastInterfaceCheckAt = now
                refreshInterfaces()
            }
            if (handle == null) handle = session.find(hash)
            if (handle == null && SystemClock.elapsedRealtime() - startedAt > HANDLE_TIMEOUT_MS) {
                val reason = "torrent never appeared in the session — trackers and DHT unreachable"
                Log.e(TAG, reason)
                emit(request, DownloadState.FAILED, total, done, speed, startedAt, reason, fileName = torrentName)
                return DownloadResult(DownloadState.FAILED, content, total, done, reason)
            }
            val status: TorrentStatus? = runCatching { handle?.status() }.getOrNull()

            if (status != null) {
                total = status.totalWanted()
                done = status.totalWantedDone()
                val now = SystemClock.elapsedRealtime()
                if (!status.hasMetadata() && now - startedAt > METADATA_TIMEOUT_MS) {
                    val reason = "metadata never arrived — trackers and DHT unreachable on both networks"
                    Log.e(TAG, reason)
                    emit(request, DownloadState.FAILED, total, done, speed, startedAt, reason, fileName = torrentName)
                    return DownloadResult(DownloadState.FAILED, content, total, done, reason)
                }
                if (!firstPayloadLogged && status.totalPayloadDownload() > 0L) {
                    firstPayloadLogged = true
                    Log.i(TAG, "first payload elapsedMs=${now - startedAt}")
                }
                if (!metadataPersistAttempted && status.hasMetadata()) {
                    metadataPersistAttempted = true
                    persistTorrentMeta(saveRoot, hashHex, handle)
                }
                val torrentState = status.state()
                val isChecking = torrentState == TorrentStatus.State.CHECKING_FILES ||
                    torrentState == TorrentStatus.State.CHECKING_RESUME_DATA
                if (sessionBase < 0L && status.hasMetadata() && !isChecking) {
                    sessionBase = done
                    sessionStartAt = now
                }
                if (now - lastSampleAt >= 1_000L) {
                    val split = sampleByLocalIp(handle, ipTransport)
                    sendingPeers = split.sendingPeers
                    wifiPeers = split.wifiPeers
                    cellPeers = split.cellPeers
                    wifiSendingPeers = split.wifiSendingPeers
                    cellSendingPeers = split.cellSendingPeers
                    wifiSpeed = split.wifiSpeed
                    cellSpeed = split.cellSpeed
                    wifiTotal = split.wifiBytes
                    cellTotal = split.cellBytes
                    lastSampleAt = now
                }
                speed = status.downloadPayloadRate().coerceAtLeast(0).toLong()
                runCatching {
                    snapNumPeers = status.numPeers()
                    snapListPeers = status.listPeers()
                    snapNumSeeds = status.numSeeds()
                    snapListSeeds = status.listSeeds()
                    snapUploadedBytes = status.totalPayloadUpload()
                    snapUploadSpeedBps = status.uploadPayloadRate().toLong()
                    snapActiveDurationSec = status.activeDuration()
                    snapSeedingDurationSec = status.seedingDuration()
                }
                if (status.hasMetadata() && now - lastExpensiveTorrentSampleAt >= 5_000L) {
                    lastExpensiveTorrentSampleAt = now
                    runCatching {
                        snapTrackers = handle?.trackers()?.map { entry ->
                            TrackerFact(
                                url = entry.url(),
                                working = entry.isWorking(),
                                scrapeComplete = entry.scrapeComplete().takeIf { it >= 0 },
                                scrapeIncomplete = entry.scrapeIncomplete().takeIf { it >= 0 },
                            )
                        } ?: emptyList()
                    }
                    runCatching {
                        snapAvailability = handle?.pieceAvailability()
                            ?.takeIf { it.isNotEmpty() }
                            ?.let { it.sum().toFloat() / it.size }
                    }
                    runCatching {
                        val pieceStatus = handle?.status(TorrentHandle.QUERY_PIECES)
                        val bitfield = pieceStatus?.pieces()
                        val total = pieceStatus?.numPieces() ?: 0
                        if (bitfield != null && total > 0) {
                            snapTotalPieces = total
                            snapCompletedPieces = bitfield.count()
                            snapPieceBitfield = BooleanArray(total) { bitfield.getBit(it) }
                        }
                    }
                    runCatching {
                        val ti = runCatching { handle?.torrentFile() }.getOrNull()
                        if (ti != null) {
                            snapPieceLengthBytes = ti.pieceLength().toLong()
                            if (snapTotalPieces == null) snapTotalPieces = ti.numPieces()
                            val storage = ti.files()
                            val fileProgress = runCatching { handle?.fileProgress() }.getOrNull()
                            snapFiles = (0 until storage.numFiles()).map { i ->
                                val size = storage.fileSize(i)
                                TorrentFileFact(
                                    name = storage.filePath(i),
                                    sizeBytes = size,
                                    completedBytes = fileProgress?.getOrNull(i)?.coerceIn(0L, size) ?: 0L,
                                )
                            }
                        }
                    }
                }
                status.name()?.takeIf { it.isNotBlank() }?.let { name ->
                    torrentName = name
                    content = File(saveRoot, name)
                    contentPath = content
                }

                if (status.isFinished() || torrentState == TorrentStatus.State.SEEDING) {
                    runCatching { handle?.pause() }
                    clearResumeFiles(saveRoot, hashHex)
                    // Defer COMPLETE when the caller still needs to publish/move files to SAF or Downloads
                    // so UI doesn't report COMPLETE before the copy completes (or if copy fails).
                    val finalState = if (deferCompleteEmit) DownloadState.DOWNLOADING else DownloadState.COMPLETE
                    emit(
                        request, finalState, total, done, speed, startedAt,
                        wifiBytes = wifiTotal, cellBytes = cellTotal,
                        wifiSpeed = wifiSpeed, cellSpeed = cellSpeed,
                        sessionBase = sessionBase.coerceAtLeast(0L), sessionStartAt = sessionStartAt,
                        fileName = torrentName,
                    )
                    Log.i(TAG, "finished $done/$total into $content")
                    return DownloadResult(DownloadState.COMPLETE, content, total, done)
                }
                if (status.hasMetadata() && !isChecking && now - lastResumeSavedAt >= 20_000L) {
                    lastResumeSavedAt = now
                    runCatching { handle?.saveResumeData(TorrentHandle.ONLY_IF_MODIFIED) }
                }
                val state = if (status.hasMetadata()) DownloadState.DOWNLOADING else DownloadState.PROBING
                emit(
                    request, state, total, done, speed, startedAt,
                    wifiBytes = wifiTotal, cellBytes = cellTotal,
                    wifiSpeed = wifiSpeed, cellSpeed = cellSpeed,
                    sessionBase = sessionBase.coerceAtLeast(0L), sessionStartAt = sessionStartAt,
                    fileName = torrentName,
                )
                if (now - lastLoggedAt >= 10_000L) {
                    lastLoggedAt = now
                    Log.i(
                        TAG,
                        "state=${status.state()} metadata=${status.hasMetadata()} " +
                            "peers=${status.numPeers()} seeds=${status.numSeeds()} " +
                            "sendingPeers=$sendingPeers payloadBps=${status.downloadPayloadRate()} " +
                            "peerAttribution=localEndpoint " +
                            "peersByRadio=wifi:$wifiPeers/$wifiSendingPeers,cell:$cellPeers/$cellSendingPeers " +
                            "radioBps=wifi:$wifiSpeed,cell:$cellSpeed " +
                            "dht=${session.dhtNodes()} dhtRunning=${session.isDhtRunning()} done=$done/$total " +
                            "splitWifi=$wifiTotal splitCell=$cellTotal peersIps=${ipTransport.size}",
                    )
                }
            } else {
                emit(request, DownloadState.PROBING, total, done, speed, startedAt, fileName = torrentName)
            }
            Thread.sleep(500)
        }
    }

    /**
     * Read peer facts from libtorrent and attribute them to radios — the same
     * accounting Plexo does per wire (pure split lives in [PeerAttribution]).
     */
    private fun sampleByLocalIp(handle: TorrentHandle?, ipTransport: Map<String, Transport>): PeerAttribution.Split {
        val peers = peer_info_vector()
        try {
            if (handle == null || runCatching { handle.swig().get_peer_info(peers) }.isFailure) {
                return splitAccumulator?.totals() ?: PeerAttribution.Split()
            }
            val facts = ArrayList<PeerAttribution.Peer>(peers.size)
            val peerFacts = ArrayList<TorrentPeerFact>(peers.size)
            for (i in 0 until peers.size) {
                val peer = peers[i]
                val localEndpoint = runCatching { peer.local_endpoint() }.getOrNull()
                val remote = runCatching {
                    val ep = peer.remote_endpoint()
                    "${ep.address().to_string()}:${ep.port()}"
                }.getOrNull() ?: ""
                facts += PeerAttribution.Peer(
                    localIp = runCatching { localEndpoint?.address()?.to_string()?.substringBefore('%') }.getOrNull(),
                    totalDownload = peer.total_download,
                    downSpeed = peer.payload_down_speed.toLong(),
                    remote = remote,
                    localPort = runCatching { localEndpoint?.port() }.getOrNull() ?: 0,
                )
                val client = runCatching {
                    val vec = peer.get_client()
                    try {
                        vec.map { it.toByte() }.toByteArray().toString(Charsets.UTF_8)
                    } finally {
                        runCatching { vec.delete() }
                    }
                }.getOrNull() ?: ""
                peerFacts += TorrentPeerFact(
                    remote = remote,
                    client = client,
                    downSpeedBps = peer.payload_down_speed.toLong(),
                    upSpeedBps = peer.payload_up_speed.toLong(),
                    downloadedBytes = peer.total_download,
                    uploadedBytes = peer.total_upload,
                    progress = peer.progress,
                )
            }
            snapPeers = peerFacts
            return splitAccumulator?.sample(facts) ?: PeerAttribution.split(facts, ipTransport)
        } finally {
            runCatching { peers.delete() }
        }
    }

    private fun emit(
        request: DownloadRequest,
        state: DownloadState,
        total: Long,
        done: Long,
        speed: Long,
        startedAt: Long,
        error: String? = null,
        wifiBytes: Long = 0L,
        cellBytes: Long = 0L,
        wifiSpeed: Long = 0L,
        cellSpeed: Long = 0L,
        sessionBase: Long = 0L,
        sessionStartAt: Long = 0L,
        fileName: String? = null,
    ) {
        val elapsed = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L)
        val sessionBytes = (done - sessionBase).coerceAtLeast(0L)
        val transferElapsedMs = if (sessionStartAt > 0L) {
            (SystemClock.elapsedRealtime() - sessionStartAt).coerceAtLeast(0L)
        } else {
            elapsed
        }
        val hasSplit = wifiBytes > 0L || cellBytes > 0L
        runCatching {
            request.onProgress(
                DownloadProgress(
                    state = state,
                    totalBytes = total,
                    downloadedBytes = done,
                    bytesByTransport = if (hasSplit) {
                        mapOf(Transport.WIFI to wifiBytes, Transport.CELLULAR to cellBytes)
                    } else {
                        emptyMap()
                    },
                    speedBpsByTransport = if (hasSplit) {
                        mapOf(Transport.WIFI to wifiSpeed, Transport.CELLULAR to cellSpeed)
                    } else {
                        emptyMap()
                    },
                    combinedSpeedBps = speed,
                    completedBlocks = 0,
                    totalBlocks = 0,
                    elapsedMs = elapsed,
                    transferElapsedMs = transferElapsedMs,
                    sessionBytes = sessionBytes,
                    error = error,
                    fileName = fileName,
                    uploadedBytes = snapUploadedBytes,
                    uploadSpeedBps = snapUploadSpeedBps,
                    numPeers = snapNumPeers,
                    listPeers = snapListPeers,
                    numSeeds = snapNumSeeds,
                    listSeeds = snapListSeeds,
                    activeDurationSec = snapActiveDurationSec,
                    seedingDurationSec = snapSeedingDurationSec,
                    availability = snapAvailability,
                    completedPieces = snapCompletedPieces,
                    totalPieces = snapTotalPieces,
                    pieceLengthBytes = snapPieceLengthBytes,
                    pieceBitfield = snapPieceBitfield,
                    peers = snapPeers,
                    trackers = snapTrackers,
                    files = snapFiles,
                ).clearedForTerminal(),
            )
        }
    }

    private fun fail(request: DownloadRequest, reason: String): DownloadResult {
        emit(request, DownloadState.FAILED, -1L, 0L, 0L, SystemClock.elapsedRealtime(), reason)
        return DownloadResult(DownloadState.FAILED, request.destFile, 0L, 0L, reason)
    }

    private fun fetchTorrentBytes(
        network: android.net.Network,
        url: String,
        registry: NetworkRegistry,
    ): ByteArray? {
        val client = PerNetworkClientFactory.clientFor(network, null, registry.interfaceResolver(network))
        return try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return null
                val len = response.body.contentLength()
                if (len > MAX_TORRENT_BYTES) return null
                val bytes = response.body.bytes()
                if (bytes.size > MAX_TORRENT_BYTES) null else bytes
            }
        } catch (_: Exception) {
            null
        } finally {
            PerNetworkClientFactory.shutdown(client)
        }
    }

    private fun persistTorrentMeta(saveRoot: File, hashHex: String, h: TorrentHandle?) {
        val target = torrentMetaFile(saveRoot, hashHex)
        if (target.exists()) return
        val bytes = runCatching { h?.torrentFileWithHashes()?.bencode() }.getOrNull()
            ?: runCatching { h?.torrentFile()?.bencode() }
                .onFailure { Log.w(TAG, "torrent meta save failed hash=$hashHex", it) }
                .getOrNull()
        if (bytes == null) {
            Log.w(TAG, "torrentFile() null/empty for $hashHex; metadata re-fetched next start")
            return
        }
        writeBytesAtomic(target, bytes)
        Log.i(TAG, "saved .torrent metadata (${bytes.size} bytes) for fast-resume ($hashHex)")
    }

    private fun writeBytesAtomic(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeBytes(bytes)
        if (!tmp.renameTo(target)) {
            target.delete()
            tmp.renameTo(target)
        }
    }

    companion object {
        private const val TAG = "DualNetTorrent"
        private const val HANDLE_TIMEOUT_MS = 60_000L
        private const val METADATA_TIMEOUT_MS = 180_000L
        private const val MAX_TORRENT_BYTES = 10 * 1024 * 1024

        fun isTorrentUrl(url: String): Boolean {
            if (url.startsWith("magnet:", ignoreCase = true)) return true
            val path = url.substringBefore('?').substringBefore('#')
            return path.endsWith(".torrent", ignoreCase = true)
        }

        private fun resumeDir(saveRoot: File): File = File(saveRoot, ".dualnet-resume")
        private fun torrentMetaFile(saveRoot: File, hashHex: String): File = File(resumeDir(saveRoot), "$hashHex.torrent")
        private fun resumeDataFile(saveRoot: File, hashHex: String): File = File(resumeDir(saveRoot), "$hashHex.resume")

        fun clearResumeFiles(saveRoot: File, hashHex: String) {
            runCatching { torrentMetaFile(saveRoot, hashHex).delete() }
            runCatching { resumeDataFile(saveRoot, hashHex).delete() }
        }

        internal fun magnetWithHttpTrackers(uri: String): String =
            TorrentTrackers.enrichMagnetUri(uri)

        /** Extract the 40-char hex v1 info hash from a magnet URI (base32 is converted). */
        fun magnetInfoHash(uri: String): String? {
            if (!uri.startsWith("magnet:", ignoreCase = true)) return null
            val query = uri.substringAfter('?', "")
            for (param in query.split('&')) {
                if (!param.substringBefore('=').equals("xt", ignoreCase = true)) continue
                val value = param.substringAfter('=', "")
                if (!value.startsWith("urn:btih:", ignoreCase = true)) continue
                val raw = value.substring("urn:btih:".length)
                return when {
                    raw.length == 40 && raw.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' } ->
                        raw.lowercase()
                    raw.length == 32 -> base32ToHex(raw)
                    else -> null
                }
            }
            return null
        }

        private fun base32ToHex(input: String): String? {
            val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
            var buffer = 0L
            var bits = 0
            val out = StringBuilder()
            for (c in input.uppercase()) {
                val index = alphabet.indexOf(c)
                if (index < 0) return null
                buffer = (buffer shl 5) or index.toLong()
                bits += 5
                if (bits >= 8) {
                    bits -= 8
                    out.append(((buffer shr bits) and 0xFF).toInt().toString(16).padStart(2, '0'))
                }
            }
            return out.toString().takeIf { it.length == 40 }
        }
    }
}
