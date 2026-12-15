package dev.dualnet.engine

import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import android.os.Process
import android.os.SystemClock
import android.util.Log
import com.frostwire.jlibtorrent.SessionManager
import com.frostwire.jlibtorrent.SettingsPack
import com.frostwire.jlibtorrent.Sha1Hash
import com.frostwire.jlibtorrent.TorrentHandle
import com.frostwire.jlibtorrent.TorrentStatus
import com.frostwire.jlibtorrent.swig.settings_pack
import com.frostwire.jlibtorrent.swig.torrent_flags_t
import dev.dualnet.core.network.HeldNetwork
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import kotlinx.coroutines.runBlocking
import java.io.File
import java.net.Inet4Address
import java.util.concurrent.atomic.AtomicReference

private enum class TorrentStopMode { NONE, PAUSE, CANCEL }

/**
 * BitTorrent backend (magnet links) on libtorrent 2.x via jlibtorrent.
 *
 * Bonding mirrors desktop Plexo: peer connections are spread across the
 * selected networks instead of only the default route. Android apps cannot
 * pin native sockets per-network the way desktop SO_BINDTODEVICE does, so
 * libtorrent outgoing sockets are bound to each held network's local IPs
 * (`outgoing_interfaces`) and both radios are held open for the download.
 * The Wi-Fi/cellular split shown in the UI is estimated from per-UID
 * netstats deltas (libtorrent reports no per-interface bytes); totals stay
 * exact. Files land in the app's Downloads folder exactly as the torrent
 * lays them out (a torrent may hold many files), so the single-file
 * MediaStore publish of the HTTP path is not used.
 *
 * Pause keeps data on disk; resuming re-adds the same magnet and libtorrent
 * re-checks the existing pieces, continuing only what is missing.
 */
class TorrentEngine(context: Context) : DownloadBackend {

    private val appContext = context.applicationContext

    private val stopMode = AtomicReference(TorrentStopMode.NONE)
    private val session = SessionManager()

    @Volatile private var handle: TorrentHandle? = null

    /** Folder libtorrent actually writes into; may differ from the dn-derived name. */
    @Volatile private var contentPath: File? = null

    /**
     * What libtorrent actually wrote: a single file, or a directory for a
     * multi-file torrent. Null when the swarm never reported a payload name.
     *
     * [DownloadResult.file] cannot be used for this: it starts as
     * `request.destFile` (a name derived from the magnet's `dn` text) and
     * libtorrent does not write there, so publishing or deleting based on it
     * would miss the real payload entirely.
     */
    fun producedContent(): File? = contentPath

    override fun pause() {
        stopMode.set(TorrentStopMode.PAUSE)
    }

    override fun cancel() {
        stopMode.set(TorrentStopMode.CANCEL)
    }

    override fun discard(destFile: File) {
        // libtorrent names the payload from the torrent metadata, which does not
        // always match the magnet's dn text; deleting only destFile would leave
        // the real files behind.
        runCatching { destFile.deleteRecursively() }
        contentPath?.takeIf { it.absolutePath != destFile.absolutePath }
            ?.let { runCatching { it.deleteRecursively() } }
    }

    fun download(request: DownloadRequest): DownloadResult {
        val saveRoot = request.destFile.parentFile
            ?: return fail(request, "no destination folder for the torrent")
        saveRoot.mkdirs()
        val infoHashHex = magnetInfoHash(request.url)
            ?: return fail(request, "magnet link has no btih info hash")

        val startedAt = SystemClock.elapsedRealtime()
        val startWallMs = System.currentTimeMillis()
        emit(request, DownloadState.PROBING, -1L, 0L, 0L, startedAt)

        val registry = NetworkRegistry(appContext)
        val held = mutableListOf<HeldNetwork>()
        return try {
            // Bond like desktop Plexo: hold each selected network and bind
            // libtorrent's outgoing sockets to its local IPs, so peers spread
            // across radios instead of only the OS default route.
            val outgoingIps = mutableListOf<String>()
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val transports = mutableListOf(Transport.WIFI)
            if (request.allowCellular) transports += Transport.CELLULAR
            for (transport in transports) {
                val h = runBlocking { registry.awaitConnected(transport, 5_000) } ?: continue
                held += h
                cm.getLinkProperties(h.network)?.linkAddresses?.forEach { addr ->
                    val a = addr.address
                    if (a is Inet4Address) a.hostAddress?.let(outgoingIps::add)
                }
            }
            Log.i(TAG, "bonding held=${held.size} outgoingIps=${outgoingIps.size} allowCellular=${request.allowCellular}")
            // Give libtorrent a listen socket; some Android builds come up without
            // one, and a session with no socket finds no peers at all.
            runCatching { session.listenInterfaces("0.0.0.0:6881,[::]:6881") }
            session.start()
            // DHT/LSD are opt-in per settings in this API. Without peer discovery
            // a magnet that ships only udp:// trackers never finds peers and its
            // metadata never arrives (download stays on PROBING forever).
            val discovery = runCatching {
                val pack = SettingsPack()
                    .setBoolean(settings_pack.bool_types.enable_dht.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.enable_lsd.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.enable_upnp.swigValue(), true)
                if (outgoingIps.isNotEmpty()) {
                    pack.setString(
                        settings_pack.string_types.outgoing_interfaces.swigValue(),
                        outgoingIps.joinToString(","),
                    )
                }
                session.applySettings(pack)
                if (!session.isDhtRunning()) session.startDht()
            }
            session.download(magnetWithHttpTrackers(request.url), saveRoot, torrent_flags_t())
            Log.i(
                TAG,
                "magnet added infohash=$infoHashHex saveRoot=$saveRoot " +
                    "dht=${session.isDhtRunning()} err=${discovery.exceptionOrNull()?.message}",
            )
            pollSwarm(request, saveRoot, Sha1Hash(infoHashHex), startedAt, startWallMs)
        } catch (e: Exception) {
            val reason = e.message ?: e.javaClass.simpleName
            Log.e(TAG, "torrent failed: $reason", e)
            emit(request, DownloadState.FAILED, -1L, 0L, 0L, startedAt, reason)
            DownloadResult(DownloadState.FAILED, request.destFile, 0L, 0L, reason)
        } finally {
            runCatching { session.stop() }
            held.forEach { runCatching { it.close() } }
            runCatching { registry.close() }
        }
    }

    /** Poll the swarm at 2 Hz until the torrent finishes, or pause/cancel is requested. */
    private fun pollSwarm(
        request: DownloadRequest,
        saveRoot: File,
        hash: Sha1Hash,
        startedAt: Long,
        startWallMs: Long,
    ): DownloadResult {
        var total = -1L
        var done = 0L
        var speed = 0L
        var lastBytes = 0L
        var lastAt = startedAt
        var lastLoggedAt = startedAt
        var content: File = request.destFile
        // Per-radio attribution estimate from per-UID netstats (see class doc).
        var wifiTotal = 0L
        var cellTotal = 0L
        var wifiSpeed = 0L
        var cellSpeed = 0L
        var lastWifiTotal = 0L
        var lastCellTotal = 0L
        var lastSampleAt = startedAt

        while (true) {
            when (stopMode.get()) {
                TorrentStopMode.PAUSE -> {
                    runCatching { handle?.pause() }
                    emit(request, DownloadState.PAUSED, total, done, speed, startedAt)
                    Log.i(TAG, "paused at $done/$total bytes")
                    return DownloadResult(DownloadState.PAUSED, content, total, done)
                }
                TorrentStopMode.CANCEL -> {
                    runCatching { handle?.let { session.remove(it) } }
                    emit(request, DownloadState.CANCELLED, total, done, speed, startedAt)
                    return DownloadResult(DownloadState.CANCELLED, content, total, done, "cancelled")
                }
                TorrentStopMode.NONE -> Unit
            }

            if (handle == null) handle = session.find(hash)
            // Never guess forever: if libtorrent does not surface the torrent at
            // all (blocked trackers/DHT), fail with a diagnosable reason instead
            // of sitting on PROBING indefinitely.
            if (handle == null && SystemClock.elapsedRealtime() - startedAt > HANDLE_TIMEOUT_MS) {
                val reason = "torrent never appeared in the session — trackers and DHT unreachable"
                Log.e(TAG, reason)
                emit(request, DownloadState.FAILED, total, done, speed, startedAt, reason)
                return DownloadResult(DownloadState.FAILED, content, total, done, reason)
            }
            val status: TorrentStatus? = runCatching { handle?.status() }.getOrNull()

            if (status != null) {
                total = status.totalWanted()
                done = status.totalWantedDone()
                val now = SystemClock.elapsedRealtime()
                val dt = (now - lastAt).coerceAtLeast(1L)
                val instant = (done - lastBytes).coerceAtLeast(0L) * 1000L / dt
                speed = (speed * 65L + instant * 35L) / 100L // same EMA as the HTTP engine
                lastBytes = done
                lastAt = now
                if (now - lastSampleAt >= 2_000L) {
                    val dt = (now - lastSampleAt).coerceAtLeast(1L)
                    val endWall = System.currentTimeMillis()
                    val newWifi = queryUidRx(ConnectivityManager.TYPE_WIFI, startWallMs, endWall)
                    val newCell = if (request.allowCellular) {
                        queryUidRx(ConnectivityManager.TYPE_MOBILE, startWallMs, endWall)
                    } else {
                        0L
                    }
                    wifiSpeed = (wifiSpeed * 65L + ((newWifi - lastWifiTotal).coerceAtLeast(0L) * 1000L / dt) * 35L) / 100L
                    cellSpeed = (cellSpeed * 65L + ((newCell - lastCellTotal).coerceAtLeast(0L) * 1000L / dt) * 35L) / 100L
                    wifiTotal = newWifi
                    cellTotal = newCell
                    lastWifiTotal = newWifi
                    lastCellTotal = newCell
                    lastSampleAt = now
                }
                status.name()?.takeIf { it.isNotBlank() }?.let { name ->
                    content = File(saveRoot, name)
                    contentPath = content
                }

                if (status.isFinished() || status.state() == TorrentStatus.State.SEEDING) {
                    runCatching { handle?.pause() } // stop seeding: DualNet only downloads
                    emit(request, DownloadState.COMPLETE, total, done, speed, startedAt, wifiBytes = wifiTotal, cellBytes = cellTotal, wifiSpeed = wifiSpeed, cellSpeed = cellSpeed)
                    Log.i(TAG, "finished $done/$total into $content")
                    return DownloadResult(DownloadState.COMPLETE, content, total, done)
                }
                val state = if (status.hasMetadata()) DownloadState.DOWNLOADING else DownloadState.PROBING
                emit(request, state, total, done, speed, startedAt, wifiBytes = wifiTotal, cellBytes = cellTotal, wifiSpeed = wifiSpeed, cellSpeed = cellSpeed)
                if (now - lastLoggedAt >= 10_000L) {
                    lastLoggedAt = now
                    Log.i(
                        TAG,
                        "state=${status.state()} metadata=${status.hasMetadata()} " +
                            "peers=${status.numPeers()} seeds=${status.numSeeds()} " +
                            "dht=${session.dhtNodes()} done=$done/$total",
                    )
                }
            } else {
                emit(request, DownloadState.PROBING, total, done, speed, startedAt) // fetching metadata
            }
            Thread.sleep(500)
        }
    }

    /** Own-UID received bytes for one transport since [startWallMs]; 0 when netstats refuses. */
    private fun queryUidRx(networkType: Int, startWallMs: Long, endWallMs: Long): Long = runCatching {
        val nsm = appContext.getSystemService(NetworkStatsManager::class.java) ?: return 0L
        val stats = nsm.queryDetailsForUid(networkType, null, startWallMs, endWallMs, Process.myUid())
            ?: return 0L
        stats.use {
            val bucket = NetworkStats.Bucket()
            var total = 0L
            while (it.getNextBucket(bucket)) total += bucket.rxBytes
            total
        }
    }.getOrDefault(0L)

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
    ) {
        val elapsed = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L)
        val hasSplit = wifiBytes > 0L || cellBytes > 0L
        runCatching {
            request.onProgress(
                DownloadProgress(
                    state = state,
                    totalBytes = total,
                    downloadedBytes = done,
                    // Per-radio split estimated from per-UID netstats (see class doc).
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
                    transferElapsedMs = elapsed,
                    sessionBytes = done,
                    error = error,
                ),
            )
        }
    }

    private fun fail(request: DownloadRequest, reason: String): DownloadResult {
        emit(request, DownloadState.FAILED, -1L, 0L, 0L, SystemClock.elapsedRealtime(), reason)
        return DownloadResult(DownloadState.FAILED, request.destFile, 0L, 0L, reason)
    }

    companion object {
        private const val TAG = "DualNetTorrent"

        /** Give libtorrent a minute to surface a freshly added magnet. */
        private const val HANDLE_TIMEOUT_MS = 60_000L

        /**
         * Many magnets ship only udp:// trackers, which are unreachable on
         * networks that block UDP (corporate/CGNAT hotspots). Adding a couple of
         * well-known HTTP trackers restores peer discovery there; duplicates are
         * skipped and a magnet with no tracker section is left untouched.
         */
        internal fun magnetWithHttpTrackers(uri: String): String {
            if (!uri.startsWith("magnet:", ignoreCase = true)) return uri
            val extra = listOf(
                "http://tracker.openbittorrent.com:80/announce",
                "http://tracker.opentrackr.org:1337/announce",
            )
            val builder = StringBuilder(uri)
            for (tracker in extra) {
                val encoded = java.net.URLEncoder.encode(tracker, "UTF-8")
                if (builder.contains(encoded, ignoreCase = true)) continue
                builder.append(if (builder.contains('?')) '&' else '?').append("tr=").append(encoded)
            }
            return builder.toString()
        }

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

        /** RFC 4648 base32 (the 32-char magnet form) to lowercase hex. */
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
