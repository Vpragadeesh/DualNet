package dev.dualnet.engine

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import dev.dualnet.core.http.PerNetworkClientFactory
import dev.dualnet.core.http.handleId
import dev.dualnet.core.network.HeldNetwork
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

private enum class StopMode { NONE, PAUSE, CANCEL }

private class HttpStatusException(val code: Int, val retryAfterMs: Long) : IOException("HTTP $code")

private class FatalDownloadException(message: String) : IOException(message)

/**
 * Single-file bonded download engine (003): per-network Range check and
 * agreement, shared chunk queue over per-network worker threads,
 * positional writes, manifest-per-block resume, pause/cancel, publish.
 * Blocking API (call from a background thread / service).
 */
class DownloadEngine(
    private val context: Context,
    private val registry: NetworkRegistry,
) : DownloadBackend {

    companion object {
        const val ACQUIRE_TIMEOUT_MS = 30_000L
        const val CELLULAR_ACQUIRE_TIMEOUT_MS = 30_000L

        /** Grace wait for the second transport once the first is already held. */
        private const val SECONDARY_GRACE_MS = 2_000L
        /** Grace wait for a slower sibling probe once another path proved range-capable. */
        private const val PROBE_SECONDARY_GRACE_MS = 3_000L
        const val MAX_BLOCK_RETRIES = 8
        private const val MAX_TOTAL_BLOCK_FAILURES = 24
        private const val MIN_PROGRESS_RESET_BYTES = 64L * 1024L
        private const val RATE_LIMIT_HOLD_MS = 2_000L

        /**
         * One process-lifetime daemon thread drives progress ticks for every
         * download, instead of a sleeping thread per download.
         */
        private val tickerExecutor: ScheduledExecutorService =
            Executors.newSingleThreadScheduledExecutor { r ->
                Thread(r, "dualnet-engine-ticker").apply { isDaemon = true }
            }

        private const val WORKER_STACK_BYTES = 512L * 1024L
        private const val TAG = "DualNetEngine"
        private const val INITIAL_STREAMS = 2
        private const val GOVERNOR_INTERVAL_MS = 2_000L
        private const val STALL_WINDOWS = 4
        private const val GLOBAL_QUIET_WINDOWS = 20
        private const val HEDGE_MIN_AGE_MS = 2_000L
        private const val HEDGE_MIN_REMAINING_BYTES = 256L * 1024L
        private const val SINGLE_STREAM_CALL_STALL_MS = 10_000L
        private const val SLOW_WARMUP_MS = 5_000L
        private const val SLOW_FOR_MS = 4_000L
        private const val SLOW_RATIO = 0.10
        private const val MAX_REFRESHES_PER_BLOCK = 2
        private const val SERVER_BUSY_PATIENT_MS = 60_000L
        private const val MIN_SPLIT_BYTES = 256L * 1024L

        fun discardFiles(destFile: File) {
            File(destFile.parentFile, destFile.name + ".download").delete()
            File(destFile.parentFile, destFile.name + ".manifest").delete()
            File(destFile.parentFile, destFile.name + ".manifest.tmp").delete()
        }
    }

    private class TrackedCall(
        val transport: Transport,
        val blockIndex: Int,
        val startedAtMs: Long,
        @Volatile var lastProgressMs: Long,
    ) {
        val totalBytes = AtomicLong(0L)
        @Volatile var lastWindowBytes: Long = 0L
        @Volatile var inDiskWrite: Boolean = false
        @Volatile var slowSinceMs: Long = 0L
    }

    @Volatile private var stopMode = StopMode.NONE
    private val activeCalls = CopyOnWriteArraySet<Call>()
    private val callsByTransport = ConcurrentHashMap<Transport, MutableSet<Call>>()
    private val callsByBlock = ConcurrentHashMap<Int, MutableSet<Call>>()
    private val callProgressAt = ConcurrentHashMap<Call, TrackedCall>()
    private val refreshedCalls = ConcurrentHashMap.newKeySet<Call>()
    private val stalledTransports = ConcurrentHashMap.newKeySet<Transport>()
    private val holdUntilByTransport = ConcurrentHashMap<Transport, AtomicLong>()
    private val rateLimitedTransports = ConcurrentHashMap.newKeySet<Transport>()
    private val recentSpeedsByTransport = ConcurrentHashMap<Transport, MutableList<Double>>()
    private val refreshesByBlock = ConcurrentHashMap<Int, AtomicInteger>()
    private val busySinceByBlock = ConcurrentHashMap<Int, Long>()
    private val rebindingTransports = ConcurrentHashMap.newKeySet<Transport>()
    private val retireLock = Any()

    override fun pause() {
        stopMode = StopMode.PAUSE
        activeCalls.forEach { runCatching { it.cancel() } }
    }

    override fun cancel() {
        stopMode = StopMode.CANCEL
        activeCalls.forEach { runCatching { it.cancel() } }
    }

    override fun discard(destFile: File) = discardFiles(destFile)

    fun download(request: DownloadRequest): DownloadResult {
        val sampler = ProgressSampler()
        return runBlocking {
            try {
                downloadInternal(request, sampler)
            } catch (_: CancellationException) {
                val state = if (stopMode == StopMode.CANCEL) DownloadState.CANCELLED else DownloadState.PAUSED
                val msg = if (state == DownloadState.CANCELLED) "cancelled" else null
                emitSnapshot(request, sampler, state, 0L, 0, 0, msg)
                resultFor(request, state, msg)
            } catch (e: Exception) {
                val msg = e.message ?: e.javaClass.simpleName
                emitSnapshot(request, sampler, DownloadState.FAILED, 0L, 0, 0, msg)
                DownloadResult(DownloadState.FAILED, stagingFile(request.destFile), 0L, stagedBytes(request.destFile), msg)
            }
        }
    }

    // ---------- orchestration ----------

    private suspend fun downloadInternal(
        request: DownloadRequest,
        sampler: ProgressSampler,
    ): DownloadResult {
        stopMode = StopMode.NONE
        val staging = stagingFile(request.destFile)
        val parsedUrl = request.url.toHttpUrlOrNull()
        if (parsedUrl == null || (parsedUrl.scheme != "http" && parsedUrl.scheme != "https")) {
            val reason = "invalid HTTP(S) URL"
            emitSnapshot(request, sampler, DownloadState.FAILED, 0L, 0, 0, reason)
            return DownloadResult(DownloadState.FAILED, staging, 0L, stagedBytes(request.destFile), reason)
        }
        request.destFile.parentFile?.mkdirs()

        var resolvedFileName: String? = null
        fun emit(state: DownloadState, total: Long, blocksDone: Int, blocksTotal: Int, error: String? = null) {
            emitSnapshot(request, sampler, state, total, blocksDone, blocksTotal, error, resolvedFileName)
        }

        emit(DownloadState.PROBING, 0L, 0, 0)
        val helds = acquireInitialTransports(request.allowCellular)
        try {
            if (stopMode != StopMode.NONE) {
                val s = if (stopMode == StopMode.CANCEL) DownloadState.CANCELLED else DownloadState.PAUSED
                val err = if (s == DownloadState.CANCELLED) "cancelled" else null
                emit(s, 0L, 0, 0, err)
                return resultFor(request, s, err)
            }
            if (helds.isEmpty()) {
                val reason = if (request.allowCellular) {
                    "no usable network: Wi-Fi and cellular both unavailable"
                } else {
                    "no usable network: Wi-Fi unavailable and cellular not allowed"
                }
                emit(DownloadState.FAILED, 0L, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, 0L, 0L, reason)
            }

            // Per-network range check concurrently so a slow/dead radio cannot stall startup.
            val rangeChecks = probeTransports(helds, request.url)
            resolvedFileName = rangeChecks.values.firstNotNullOfOrNull { it.suggestedFileName }
            val zeroByteEntry = rangeChecks.entries.firstOrNull { it.value.zeroByteFile }
            if (zeroByteEntry != null) {
                staging.delete()
                staging.createNewFile()
                val publishName = resolvedFileName ?: request.destFile.name
                return when (val outcome = publish(request, staging, publishName)) {
                    is PublishOutcome.Failed -> {
                        val reason = "couldn't save to the chosen folder: ${outcome.reason}"
                        emit(DownloadState.FAILED, 0L, 0, 0, reason)
                        DownloadResult(DownloadState.FAILED, staging, 0L, 0L, reason)
                    }
                    is PublishOutcome.Published -> {
                        manifestFile(request.destFile).delete()
                        emit(DownloadState.COMPLETE, 0L, 0, 0, null)
                        DownloadResult(DownloadState.COMPLETE, outcome.file, 0L, 0L, null, outcome.uri)
                    }
                }
            }
            val rangeCapable = helds.filter { rangeChecks[it.transport]?.rangeCapable == true }
            if (rangeCapable.isEmpty()) {
                return singleStreamFallback(request, helds, rangeChecks, sampler, resolvedFileName)
            }
            val canonicalHeld = rangeCapable.firstOrNull { it.transport == Transport.WIFI } ?: rangeCapable.first()
            var canonical = rangeChecks.getValue(canonicalHeld.transport)
            val total = canonical.totalBytes ?: run {
                val reason = "range check gave no total size"
                emit(DownloadState.FAILED, 0L, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, 0L, stagedBytes(request.destFile), reason)
            }
            // Plexo #156: detect hosts returning distinct ETags per byte range before chunking.
            if (canonical.etag != null && total > 2048L && hasPerRangeEtag(canonicalHeld, request.url, canonical.etag!!)) {
                Log.i(TAG, "per-range ETag detected on canonical ${canonicalHeld.transport}; ignoring ETag validator")
                canonical = canonical.copy(etag = null)
            }
            val acceptedEtags = ConcurrentHashMap.newKeySet<String>()
            HttpMeta.normalizeEtag(canonical.etag)?.let { acceptedEtags += it }

            val admitted = rangeCapable.filter { held ->
                val p = rangeChecks.getValue(held.transport)
                if (p.totalBytes != total) return@filter false
                if (canonical.etag == null) return@filter true
                if (HttpMeta.validatorsCompatible(canonical.etag, canonical.lastModified, p.etag, p.lastModified)) {
                    HttpMeta.normalizeEtag(p.etag)?.let { acceptedEtags += it }
                    true
                } else {
                    // Load-balanced nodes can present differing ETags for identical bytes.
                    val len = minOf(16_384L, total)
                    val a = fetchSampleBytes(canonicalHeld, request.url, 0L, len)
                    val b = fetchSampleBytes(held, request.url, 0L, len)
                    val same = a != null && b != null && a.contentEquals(b)
                    if (same) HttpMeta.normalizeEtag(p.etag)?.let { acceptedEtags += it }
                    same
                }
            }
            if (admitted.isEmpty()) {
                val reason = "no network agreed on size/ETag with the canonical range check"
                emit(DownloadState.FAILED, total, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, total, stagedBytes(request.destFile), reason)
            }
            Log.i(
                TAG,
                "admitted=${admitted.map { it.transport }} canonical=${canonicalHeld.transport} total=$total",
            )
            if (admitted.size < helds.size) {
                emit(DownloadState.PROBING, total, 0, 0, "excluding disagreeing network(s)")
            }

            // Close any initially-acquired transport that wasn't admitted.
            helds.filter { it !in admitted }.forEach { it.close() }

            val desired = buildList {
                add(Transport.WIFI)
                if (request.allowCellular) add(Transport.CELLULAR)
            }
            val lateTransports = desired.filter { t -> admitted.none { it.transport == t } }
            return chunkedDownload(
                request, admitted, canonical, total, sampler, ::emit,
                lateTransports, acceptedEtags, resolvedFileName,
            )
        } finally {
            helds.forEach { it.close() }
        }
    }

    /**
     * Acquire Wi-Fi and (if allowed) cellular concurrently so a single active
     * transport starts in <= 2 s instead of blocking 30 s waiting on an
     * unused radio; any transport still missing joins later via [lateTransports].
     */
    private suspend fun acquireInitialTransports(allowCellular: Boolean): MutableList<HeldTransport> {
        val pairs = registry.acquireAvailable(
            allowCellular = allowCellular,
            wifiTimeoutMs = ACQUIRE_TIMEOUT_MS,
            cellTimeoutMs = CELLULAR_ACQUIRE_TIMEOUT_MS,
            secondaryGraceMs = SECONDARY_GRACE_MS,
        )
        return pairs.mapTo(mutableListOf()) { (transport, held) ->
            Log.i(TAG, "acquired $transport iface=${registry.entryFor(held.network)?.interfaceName}")
            heldTransport(held, transport)
        }
    }

    private suspend fun probeTransports(
        helds: List<HeldTransport>,
        url: String,
    ): Map<Transport, RangeCheckInfo> = coroutineScope {
        if (helds.size <= 1) {
            return@coroutineScope helds.associate { held ->
                held.transport to loggedRangeCheck(held, url, AtomicBoolean(false), null)
            }
        }
        val cancelFlags = ConcurrentHashMap<Transport, AtomicBoolean>()
        val probeCalls = ConcurrentHashMap<Transport, Call>()
        val jobs = helds.associate { held ->
            val aborted = AtomicBoolean(false)
            cancelFlags[held.transport] = aborted
            held to async(Dispatchers.IO) { loggedRangeCheck(held, url, aborted, probeCalls) }
        }
        val results = ConcurrentHashMap<Transport, RangeCheckInfo>()
        val pending = jobs.entries.toMutableList()
        var fastCapable = false
        while (pending.isNotEmpty()) {
            val winner = select<Map.Entry<HeldTransport, kotlinx.coroutines.Deferred<RangeCheckInfo>>> {
                pending.forEach { entry ->
                    entry.value.onAwait { entry }
                }
            }
            pending.remove(winner)
            val info = winner.value.await()
            results[winner.key.transport] = info
            if (info.rangeCapable) fastCapable = true
            if (fastCapable && pending.isNotEmpty()) {
                for (rem in pending) {
                    val delayed = withTimeoutOrNull(PROBE_SECONDARY_GRACE_MS) { rem.value.await() }
                    if (delayed != null) {
                        results[rem.key.transport] = delayed
                    } else {
                        cancelFlags[rem.key.transport]?.set(true)
                        probeCalls.remove(rem.key.transport)?.let { runCatching { it.cancel() } }
                        rem.value.cancel()
                        Log.i(TAG, "rangeCheck ${rem.key.transport} deferred to late-attach (probe > ${PROBE_SECONDARY_GRACE_MS}ms)")
                        results[rem.key.transport] = RangeCheckInfo(false, null, null, "probe timed out; deferred")
                    }
                }
                break
            }
        }
        results
    }

    private fun loggedRangeCheck(
        held: HeldTransport,
        url: String,
        aborted: AtomicBoolean,
        probeCalls: ConcurrentHashMap<Transport, Call>?,
    ): RangeCheckInfo {
        val info = rangeCheck(held, url, aborted, probeCalls)
        Log.i(
            TAG,
            "rangeCheck ${held.transport} iface=${registry.entryFor(held.network)?.interfaceName} " +
                "capable=${info.rangeCapable} total=${info.totalBytes} etag=${info.etag?.take(24)} " +
                "responded=${info.responded} error=${info.error}",
        )
        return info
    }

    private data class RangeCheckInfo(
        val rangeCapable: Boolean,
        val totalBytes: Long?,
        val etag: String?,
        val error: String?,
        val responded: Boolean = false,
        val suggestedFileName: String? = null,
        val lastModified: String? = null,
        val zeroByteFile: Boolean = false,
        val wholeFileOnly: Boolean = false,
    )

    private data class NetworkBinding(
        val held: HeldNetwork,
        val client: OkHttpClient,
    )

    private inner class HeldTransport(
        val transport: Transport,
        initialHeld: HeldNetwork,
        initialClient: OkHttpClient,
    ) {
        private val bindingRef = AtomicReference(NetworkBinding(initialHeld, initialClient))
        private val closed = AtomicBoolean(false)

        val network: android.net.Network get() = bindingRef.get().held.network
        val client: OkHttpClient get() = bindingRef.get().client

        fun swap(newHeld: HeldNetwork): Boolean {
            if (closed.get()) {
                runCatching { newHeld.close() }
                return false
            }
            val newClient = PerNetworkClientFactory.clientFor(
                newHeld.network, null, registry.interfaceResolver(newHeld.network),
            )
            val prev = bindingRef.getAndSet(NetworkBinding(newHeld, newClient))
            runCatching { prev.held.close() }
            PerNetworkClientFactory.shutdown(prev.client)
            return true
        }

        fun close() {
            if (closed.compareAndSet(false, true)) {
                val cur = bindingRef.get()
                runCatching { cur.held.close() }
                PerNetworkClientFactory.shutdown(cur.client)
            }
        }
    }

    private fun heldTransport(held: HeldNetwork, transportHint: Transport): HeldTransport {
        val transport = registry.entryFor(held.network)?.transport ?: transportHint
        val client = PerNetworkClientFactory.clientFor(
            held.network, null, registry.interfaceResolver(held.network),
        )
        return HeldTransport(transport, held, client)
    }

    /** Retry once on I/O failure (transient DNS/connect failures are common on cellular paths). */
    private fun rangeCheck(
        held: HeldTransport,
        url: String,
        aborted: AtomicBoolean = AtomicBoolean(false),
        probeCalls: ConcurrentHashMap<Transport, Call>? = null,
    ): RangeCheckInfo {
        var result = rangeCheckOnce(held, url, probeCalls)
        if (!result.responded && stopMode == StopMode.NONE && !aborted.get()) {
            if (!sleepInterruptible(1_000L) || aborted.get()) return result
            result = rangeCheckOnce(held, url, probeCalls)
        }
        return result
    }

    private fun hasPerRangeEtag(held: HeldTransport, url: String, initialZeroEtag: String): Boolean {
        val second = probeRangeEtag(held, url, "bytes=1024-2047") ?: return false
        if (HttpMeta.etagsCompatible(initialZeroEtag, second)) return false
        val repeatZero = probeRangeEtag(held, url, "bytes=0-1023") ?: return false
        return HttpMeta.isPerRangeEtag(initialZeroEtag, repeatZero, second)
    }

    private fun probeRangeEtag(held: HeldTransport, url: String, rangeHeader: String): String? {
        val request = Request.Builder().url(url).header("Range", rangeHeader).get().build()
        val call = held.client.newCall(request)
        activeCalls += call
        return try {
            call.execute().use { response ->
                if (response.code == 206) response.header("ETag") else null
            }
        } catch (_: IOException) {
            null
        } finally {
            activeCalls -= call
        }
    }

    private fun rangeCheckOnce(
        held: HeldTransport,
        url: String,
        probeCalls: ConcurrentHashMap<Transport, Call>? = null,
    ): RangeCheckInfo {
        val request = Request.Builder().url(url).header("Range", "bytes=0-1023").get().build()
        val call = held.client.newCall(request)
        activeCalls += call
        probeCalls?.put(held.transport, call)
        return try {
            call.execute().use { response ->
                val etag = response.header("ETag")
                val lastMod = response.header("Last-Modified")
                val suggestedName = HttpMeta.parseContentDispositionFilename(response.header("Content-Disposition"))
                when {
                    response.code == 206 -> {
                        val cr = HttpMeta.parseContentRange(response.header("Content-Range"))
                        val bodyLen = response.body.contentLength()
                        val servesOnlyProbe = cr != null &&
                            cr.start == 0L &&
                            (cr.end <= 1023L || bodyLen == 1024L)
                        val total = cr?.total?.takeIf { it > 0L }
                        RangeCheckInfo(
                            rangeCapable = servesOnlyProbe && total != null,
                            totalBytes = total,
                            etag = etag,
                            error = if (servesOnlyProbe && total != null) null
                            else "bad Content-Range: ${response.header("Content-Range")}",
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                        )
                    }
                    response.code == 416 && HttpMeta.isZeroByteContentRange(response.header("Content-Range")) -> {
                        RangeCheckInfo(
                            rangeCapable = false,
                            totalBytes = 0L,
                            etag = etag,
                            error = null,
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                            zeroByteFile = true,
                        )
                    }
                    response.code == 403 -> {
                        // Plexo #131: some servers refuse Range with 403 while serving whole-file 200.
                        wholeFileProbeOnce(held, url, probeCalls) ?: RangeCheckInfo(
                            rangeCapable = false,
                            totalBytes = null,
                            etag = etag,
                            error = "HTTP 403 (not a range response)",
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                        )
                    }
                    else -> {
                        RangeCheckInfo(
                            rangeCapable = false,
                            totalBytes = response.body.contentLength().takeIf { it >= 0L },
                            etag = etag,
                            error = "HTTP ${response.code} (not a range response)",
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                        )
                    }
                }
            }
        } catch (e: IOException) {
            RangeCheckInfo(false, null, null, e.message)
        } finally {
            probeCalls?.remove(held.transport, call)
            activeCalls -= call
        }
    }

    private fun wholeFileProbeOnce(
        held: HeldTransport,
        url: String,
        probeCalls: ConcurrentHashMap<Transport, Call>?,
    ): RangeCheckInfo? {
        val request = Request.Builder().url(url).get().build()
        val call = held.client.newCall(request)
        activeCalls += call
        probeCalls?.put(held.transport, call)
        return try {
            call.execute().use { response ->
                if (!response.isSuccessful) return null
                RangeCheckInfo(
                    rangeCapable = false,
                    totalBytes = response.body.contentLength().takeIf { it >= 0L },
                    etag = response.header("ETag"),
                    error = null,
                    responded = true,
                    suggestedFileName = HttpMeta.parseContentDispositionFilename(response.header("Content-Disposition")),
                    lastModified = response.header("Last-Modified"),
                    wholeFileOnly = true,
                )
            }
        } catch (_: IOException) {
            null
        } finally {
            probeCalls?.remove(held.transport, call)
            activeCalls -= call
        }
    }

    // ---------- chunked path ----------

    private fun chunkedDownload(
        request: DownloadRequest,
        admitted: List<HeldTransport>,
        canonical: RangeCheckInfo,
        total: Long,
        sampler: ProgressSampler,
        emit: (DownloadState, Long, Int, Int, String?) -> Unit,
        lateTransports: List<Transport>,
        acceptedEtags: MutableSet<String>,
        resolvedFileName: String?,
    ): DownloadResult {
        val staging = stagingFile(request.destFile)
        val manifestPath = manifestFile(request.destFile)
        val streamsPerNetwork = ChunkPlanner.streamsPerNetwork(
            Runtime.getRuntime().availableProcessors(), admitted.size, request.streamsPerNetwork,
        )

        // Parse existing manifest BEFORE sizing blocks, so resuming after switching
        // between 2 networks and 1 network keeps the saved block boundaries instead
        // of discarding gigabytes of staged progress.
        val loadedManifest = loadResumeManifest(request, canonical, total, admitted.first(), staging)
        val blockSize = loadedManifest?.blockSize
            ?: ChunkPlanner.blockSize(total, admitted.size, streamsPerNetwork)
        val blocks = ChunkPlanner.plan(total, blockSize)

        val initialManifest: DownloadManifest = loadedManifest ?: DownloadManifest(
            url = request.url,
            totalBytes = total,
            etag = canonical.etag,
            blockSize = blockSize,
            completed = List(blocks.size) { false },
            lastModified = canonical.lastModified,
        )
        if (loadedManifest == null) {
            staging.delete()
            saveManifest(manifestPath, initialManifest)
        }
        val manifestRef = AtomicReference(initialManifest)

        val completedBytes = blocks.zip(initialManifest.completed).sumOf { (b, done) -> if (done) b.size else 0L }
        sampler.seedResumed(completedBytes)

        val raf = RandomAccessFile(staging, "rw")
        val channel = raf.channel
        val state = AtomicReference(DownloadState.DOWNLOADING)
        val fatal = AtomicReference<String?>(null)
        val queue = BlockQueue(blocks.filterIndexed { i, _ -> !initialManifest.completed[i] })
        emit(DownloadState.DOWNLOADING, total, initialManifest.completedCount, blocks.size, null)

        val admittedLive = CopyOnWriteArrayList(admitted)
        val limits = ConcurrentHashMap<Transport, AtomicInteger>().apply {
            admitted.forEach { put(it.transport, AtomicInteger(minOf(INITIAL_STREAMS, streamsPerNetwork))) }
        }
        val active = ConcurrentHashMap<Transport, AtomicInteger>().apply {
            admitted.forEach { put(it.transport, AtomicInteger(0)) }
        }
        val governors = ConcurrentHashMap<Transport, StreamGovernor>().apply {
            admitted.forEach { put(it.transport, StreamGovernor(maxStreams = streamsPerNetwork)) }
        }
        val workers = CopyOnWriteArrayList<Thread>()
        val lateHelds = CopyOnWriteArrayList<HeldTransport>()
        val finished = AtomicBoolean(false)
        val attachDone = AtomicBoolean(lateTransports.isEmpty())

        fun spawnWorkers(held: HeldTransport) {
            repeat(streamsPerNetwork) {
                workers += Thread(
                    null,
                    {
                        workerLoop(
                            request, held, queue, limits, active, admittedLive,
                            channel, total, acceptedEtags, manifestPath,
                            { updated -> manifestRef.set(updated) },
                            { manifestRef.get() }, sampler, fatal,
                        )
                    },
                    "dualnet-worker-${held.transport.name}",
                    WORKER_STACK_BYTES,
                ).apply { isDaemon = true; start() }
            }
        }

        val lastSample = AtomicReference(SystemClock.elapsedRealtime() to sampler.bytesSnapshot())
        val globalQuiet = AtomicInteger(0)

        val ticker = tickerExecutor.scheduleWithFixedDelay({
            if (state.get() == DownloadState.DOWNLOADING && fatal.get() == null && stopMode == StopMode.NONE) {
                emit(DownloadState.DOWNLOADING, total, manifestRef.get().completedCount, blocks.size, null)
            }
        }, 500, 500, TimeUnit.MILLISECONDS)

        val governorTask = tickerExecutor.scheduleWithFixedDelay({
            runCatching {
                adaptStreams(admittedLive, governors, limits, queue, sampler, lastSample, globalQuiet, fatal)
            }
        }, GOVERNOR_INTERVAL_MS, GOVERNOR_INTERVAL_MS, TimeUnit.MILLISECONDS)

        var lateThread: Thread? = null
        try {
            admitted.forEach { spawnWorkers(it) }
            if (lateTransports.isNotEmpty()) {
                lateThread = Thread({
                    try {
                        val missing = lateTransports.toMutableList()
                        while (missing.isNotEmpty() && stopMode == StopMode.NONE &&
                            fatal.get() == null && !finished.get()
                        ) {
                            val transport = missing.first()
                            val held = try {
                                runBlocking { registry.awaitConnected(transport, 4_000L) }
                            } catch (_: InterruptedException) {
                                break
                            } catch (_: CancellationException) {
                                break
                            }
                            if (held == null || finished.get() || stopMode != StopMode.NONE) {
                                held?.close()
                                if (finished.get() || stopMode != StopMode.NONE) break
                                missing.removeAt(0); missing.add(transport)
                                if (!sleepInterruptible(1_000L)) break
                                continue
                            }
                            val ht = heldTransport(held, transport)
                            val info = rangeCheck(ht, request.url)
                            val agrees = info.rangeCapable && info.totalBytes == total && (
                                HttpMeta.validatorsCompatible(
                                    canonical.etag, canonical.lastModified, info.etag, info.lastModified,
                                ) || run {
                                    val len = minOf(16_384L, total)
                                    val a = fetchSampleBytes(admittedLive.first(), request.url, 0L, len)
                                    val b = fetchSampleBytes(ht, request.url, 0L, len)
                                    a != null && b != null && a.contentEquals(b)
                                }
                                )
                            val workRemains = queue.hasWork()
                            if (agrees && workRemains && !finished.get() && stopMode == StopMode.NONE) {
                                HttpMeta.normalizeEtag(info.etag)?.let { acceptedEtags += it }
                                limits.putIfAbsent(transport, AtomicInteger(minOf(INITIAL_STREAMS, streamsPerNetwork)))
                                active.putIfAbsent(transport, AtomicInteger(0))
                                governors.putIfAbsent(transport, StreamGovernor(maxStreams = streamsPerNetwork))
                                admittedLive.add(ht)
                                lateHelds.add(ht)
                                spawnWorkers(ht)
                                queue.wakeup()
                                Log.i(TAG, "late-attached $transport while download running")
                                missing.remove(transport)
                            } else {
                                ht.close()
                                if (agrees || info.responded) {
                                    missing.remove(transport)
                                } else {
                                    missing.removeAt(0); missing.add(transport)
                                    if (!sleepInterruptible(1_000L)) break
                                }
                            }
                        }
                    } catch (_: InterruptedException) {
                        // Download ended; exit silently.
                    } catch (_: CancellationException) {
                        // Download ended; exit silently.
                    } finally {
                        attachDone.set(true)
                    }
                }, "dualnet-late-attach").apply { isDaemon = true; start() }
            }

            var joined = 0
            while (true) {
                val snapshot = workers.toList()
                while (joined < snapshot.size) {
                    snapshot[joined].join()
                    joined++
                }
                if (attachDone.get() && joined >= workers.size) break
                // If all queued/in-flight work finished, stop waiting for late-attach immediately.
                if (!queue.hasWork() || fatal.get() != null || stopMode != StopMode.NONE) {
                    finished.set(true)
                    lateThread?.interrupt()
                }
                if (!attachDone.get()) {
                    try { Thread.sleep(50L) } catch (_: InterruptedException) { break }
                }
            }
            finished.set(true)
            lateThread?.interrupt()
            lateThread?.join(1_000L)
        } finally {
            governorTask.cancel(false)
            ticker.cancel(false)
            lateHelds.forEach { it.close() }
            runCatching { channel.force(true) }
        }

        val finalManifest = manifestRef.get()
        val downloaded = sampler.totalBytes()
        return when {
            stopMode == StopMode.CANCEL -> {
                runCatching { raf.close() }
                emit(DownloadState.CANCELLED, total, finalManifest.completedCount, blocks.size, "cancelled")
                DownloadResult(DownloadState.CANCELLED, staging, total, downloaded, "cancelled")
            }
            stopMode == StopMode.PAUSE -> {
                runCatching { raf.close() }
                emit(DownloadState.PAUSED, total, finalManifest.completedCount, blocks.size, null)
                DownloadResult(DownloadState.PAUSED, staging, total, downloaded, null)
            }
            fatal.get() != null -> {
                runCatching { raf.close() }
                val reason = fatal.get()
                emit(DownloadState.FAILED, total, finalManifest.completedCount, blocks.size, reason)
                DownloadResult(DownloadState.FAILED, staging, total, downloaded, reason)
            }
            !finalManifest.isComplete -> {
                runCatching { raf.close() }
                emit(DownloadState.FAILED, total, finalManifest.completedCount, blocks.size, "incomplete download")
                DownloadResult(DownloadState.FAILED, staging, total, downloaded, "incomplete download")
            }
            else -> {
                val sizeOk = staging.length() == total
                runCatching { raf.close() }
                if (!sizeOk) {
                    val reason = "size mismatch after completion: staged=${staging.length()} expected=$total"
                    emit(DownloadState.FAILED, total, blocks.size, blocks.size, reason)
                    DownloadResult(DownloadState.FAILED, staging, total, downloaded, reason)
                } else {
                    val publishName = resolvedFileName ?: request.destFile.name
                    when (val outcome = publish(request, staging, publishName)) {
                        is PublishOutcome.Failed -> {
                            val reason = "couldn't save to the chosen folder: ${outcome.reason}"
                            emit(DownloadState.FAILED, total, blocks.size, blocks.size, reason)
                            DownloadResult(DownloadState.FAILED, staging, total, total, reason)
                        }
                        is PublishOutcome.Published -> {
                            manifestPath.delete()
                            emit(DownloadState.COMPLETE, total, blocks.size, blocks.size, null)
                            DownloadResult(DownloadState.COMPLETE, outcome.file, total, total, null, outcome.uri)
                        }
                    }
                }
            }
        }
    }

    private fun workerLoop(
        request: DownloadRequest,
        held: HeldTransport,
        queue: BlockQueue,
        limits: Map<Transport, AtomicInteger>,
        active: Map<Transport, AtomicInteger>,
        admittedLive: CopyOnWriteArrayList<HeldTransport>,
        channel: FileChannel,
        expectedTotal: Long,
        acceptedEtags: MutableSet<String>,
        manifestPath: File,
        setManifest: (DownloadManifest) -> Unit,
        getManifest: () -> DownloadManifest,
        sampler: ProgressSampler,
        fatal: AtomicReference<String?>,
    ) {
        val transport = held.transport
        val activeCount = active.getValue(transport)
        val streamLimit = limits.getValue(transport)
        while (stopMode == StopMode.NONE && fatal.get() == null && held in admittedLive) {
            // Respect server Retry-After holds across all streams on this transport.
            val holdMs = (holdUntilByTransport[transport]?.get() ?: 0L) - SystemClock.elapsedRealtime()
            if (holdMs > 0L) {
                if (!sleepInterruptible(minOf(holdMs, 5_000L))) return
                continue
            }

            if (!tryEnter(activeCount, streamLimit)) {
                if (!queue.hasWork()) return
                queue.awaitWork(200L)
                continue
            }

            var lease: WorkLease? = null
            try {
                val hasOtherHealthy = admittedLive.any {
                    it.transport != transport &&
                        it.transport !in stalledTransports &&
                        registry.entryFor(it.network) != null
                }
                val hasQuietOther = admittedLive.any { it.transport != transport && it.transport in stalledTransports }
                val now = SystemClock.elapsedRealtime()
                lease = queue.claimWork(
                    transport = transport,
                    preferAvoid = hasOtherHealthy,
                    nowMs = now,
                    minSplitBytes = MIN_SPLIT_BYTES,
                    maxHedgeInFlight = 2,
                    hedgeMinAgeMs = HEDGE_MIN_AGE_MS,
                    hedgeMinRemainingBytes = HEDGE_MIN_REMAINING_BYTES,
                    hasQuietOther = hasQuietOther,
                )
                if (lease == null) {
                    if (!queue.hasWork()) return
                    queue.awaitWork(200L)
                    continue
                }
                val block = lease.block
                if (lease.kind == LeaseKind.SPLIT || lease.kind == LeaseKind.HEDGE) {
                    Log.i(TAG, "${lease.kind.name.lowercase()} block ${block.index} [${lease.startOffset}..${lease.endLimit.get()}) onto $transport")
                }
                if (queue.isCompleted(block)) {
                    queue.releaseLease(lease, requeueIfUncovered = false)
                    continue
                }

                var backoffWaitMs = 0L
                var requeueIfUncovered = false
                try {
                    val outcome = downloadBlockOnce(
                        held, lease, queue, channel, expectedTotal, acceptedEtags, sampler, request,
                    )
                    if (outcome.elapsedMs > 0L && outcome.written > 0L) {
                        val bps = outcome.written * 1000.0 / outcome.elapsedMs
                        val list = recentSpeedsByTransport.computeIfAbsent(transport) { mutableListOf() }
                        synchronized(list) {
                            list.add(bps)
                            if (list.size > 8) list.removeAt(0)
                        }
                    }
                    busySinceByBlock.remove(block.index)
                    val blockDone = queue.finishSegment(lease, outcome.writtenEnd)
                    requeueIfUncovered = !blockDone
                    if (blockDone && queue.markCompleted(block)) {
                        cancelRivalBlockCalls(block.index)
                        synchronized(manifestPath) {
                            val updated = getManifest().withBlockCompleted(block.index)
                            setManifest(updated)
                            saveManifest(manifestPath, updated)
                        }
                    }
                    queue.clearFailedOn(block)
                } catch (e: StallRefreshException) {
                    if (e.written > 0L) {
                        queue.finishSegment(lease, lease.startOffset + e.written)
                    }
                    requeueIfUncovered = !queue.isCompleted(block)
                } catch (e: FatalDownloadException) {
                    Log.e(TAG, "block ${block.index} $transport fatal: ${e.message}")
                    if (!queue.isCompleted(block)) {
                        fatal.compareAndSet(null, e.message ?: "fatal download error")
                    }
                    return
                } catch (e: HttpStatusException) {
                    if (queue.isCompleted(block)) continue
                    if (held !in admittedLive) {
                        requeueIfUncovered = true
                        return
                    }
                    Log.w(TAG, "block ${block.index} $transport HTTP ${e.code} retryAfter=${e.retryAfterMs}ms")
                    if (HttpMeta.isPermanentClientError(e.code)) {
                        val retired = synchronized(retireLock) {
                            if (held !in admittedLive) {
                                true
                            } else {
                                val otherAlive = admittedLive.any {
                                    it.transport != transport && registry.entryFor(it.network) != null
                                }
                                if (otherAlive && (e.code == 401 || e.code == 403)) {
                                    admittedLive.remove(held)
                                    true
                                } else {
                                    false
                                }
                            }
                        }
                        if (retired) {
                            Log.w(TAG, "retiring $transport after HTTP ${e.code}; other transport still active")
                            cancelTransport(transport)
                            requeueIfUncovered = true
                            return
                        }
                        fatal.compareAndSet(null, "link refused HTTP ${e.code} on $transport")
                        return
                    }
                    val rateLimited = e.code == 429 || e.code == 503
                    val holdDurationMs = when {
                        e.retryAfterMs > 0L -> e.retryAfterMs
                        rateLimited -> RATE_LIMIT_HOLD_MS
                        else -> 0L
                    }
                    if (holdDurationMs > 0L) {
                        val until = SystemClock.elapsedRealtime() + holdDurationMs.coerceAtMost(120_000L)
                        holdUntilByTransport.computeIfAbsent(transport) { AtomicLong(0L) }
                            .accumulateAndGet(until, ::maxOf)
                    }
                    if (rateLimited) {
                        rateLimitedTransports.add(transport)
                        streamLimit.updateAndGet { maxOf(1, it / 2) }
                    }
                    val isBusy = HttpMeta.isTransientStatus(e.code)
                    val firstBusy = if (isBusy) {
                        busySinceByBlock.computeIfAbsent(block.index) { SystemClock.elapsedRealtime() }
                    } else {
                        Long.MAX_VALUE
                    }
                    val patientBusy = isBusy &&
                        SystemClock.elapsedRealtime() - firstBusy < SERVER_BUSY_PATIENT_MS
                    backoffWaitMs = handleFailedBlock(
                        queue, block, transport, fatal, holdDurationMs,
                        countAttempt = !patientBusy && lease.kind != LeaseKind.HEDGE,
                        markAvoid = true,
                        reason = "HTTP ${e.code}",
                    )
                    requeueIfUncovered = true
                } catch (e: BlockIoException) {
                    if (stopMode != StopMode.NONE || queue.isCompleted(block)) continue
                    if (e.written > 0L) {
                        queue.finishSegment(lease, lease.startOffset + e.written)
                        busySinceByBlock.remove(block.index)
                    }
                    val pathAlive = registry.entryFor(held.network) != null
                    val otherAlive = admittedLive.any {
                        it.transport != transport &&
                            it.transport !in stalledTransports &&
                            registry.entryFor(it.network) != null
                    }
                    val causeDesc = "${e.cause?.javaClass?.simpleName ?: "IOException"}: ${e.cause?.message}"
                    Log.w(
                        TAG,
                        "block ${block.index} $transport (${lease.kind}) io fail after ${e.written}B pathAlive=$pathAlive: $causeDesc",
                    )
                    if (e.written >= MIN_PROGRESS_RESET_BYTES) {
                        queue.resetConsecutiveAttempts(block)
                    }
                    // Dead network with healthy sibling OR optional hedge: hand work back without burning retries.
                    val deadWithBackup = !pathAlive && otherAlive
                    if (deadWithBackup) {
                        triggerRebindAsync(held)
                    }
                    backoffWaitMs = handleFailedBlock(
                        queue, block, transport, fatal, 0L,
                        countAttempt = !deadWithBackup && lease.kind != LeaseKind.HEDGE,
                        markAvoid = e.written < MIN_PROGRESS_RESET_BYTES || !pathAlive,
                        reason = causeDesc,
                    )
                    requeueIfUncovered = true
                } finally {
                    queue.releaseLease(lease, requeueIfUncovered = requeueIfUncovered)
                }
                if (backoffWaitMs > 0L) {
                    sleepInterruptible(backoffWaitMs)
                }
            } finally {
                activeCount.decrementAndGet()
            }
        }
    }

    /** Return backoff sleep duration in ms (0 if fatal or no wait). Caller already released [block]. */
    private fun handleFailedBlock(
        queue: BlockQueue,
        block: Block,
        transport: Transport,
        fatal: AtomicReference<String?>,
        retryAfterMs: Long,
        countAttempt: Boolean,
        markAvoid: Boolean,
        reason: String,
    ): Long {
        if (markAvoid) queue.markFailedOn(block, transport)
        if (countAttempt) {
            val attempts = queue.recordAttempt(block)
            val totalFails = queue.totalFailureCount(block)
            if (attempts >= MAX_BLOCK_RETRIES || totalFails >= MAX_TOTAL_BLOCK_FAILURES) {
                fatal.compareAndSet(
                    null,
                    "block ${block.index} failed after $totalFails attempts (last on $transport: $reason)",
                )
                return 0L
            }
            return if (retryAfterMs > 0L) retryAfterMs.coerceAtMost(5_000L) else backoffMs(attempts - 1)
        }
        return 1_000L
    }

    private fun triggerRebindAsync(held: HeldTransport) {
        if (!rebindingTransports.add(held.transport)) return
        Thread({
            try {
                tryRebindTransport(held)
            } finally {
                rebindingTransports.remove(held.transport)
            }
        }, "dualnet-rebind-${held.transport.name}").apply { isDaemon = true; start() }
    }

    private fun tryRebindTransport(held: HeldTransport): Boolean {
        val currentHandle = held.network.handleId()
        val replacement = registry.findConnected(held.transport) ?: return false
        if (replacement.handleId() == currentHandle) return false
        val newHeld = runCatching {
            runBlocking { registry.awaitConnected(held.transport, 2_000L) }
        }.getOrNull() ?: return false
        if (newHeld.network.handleId() == currentHandle) {
            runCatching { newHeld.close() }
            return false
        }
        if (held.swap(newHeld)) {
            stalledTransports.remove(held.transport)
            Log.i(TAG, "rebound ${held.transport} to new network handle ${newHeld.network.handleId()}")
            return true
        }
        return false
    }

    private fun tryEnter(activeCount: AtomicInteger, limit: AtomicInteger): Boolean {
        while (true) {
            val current = activeCount.get()
            if (current >= limit.get()) return false
            if (activeCount.compareAndSet(current, current + 1)) return true
        }
    }

    private fun backoffMs(attempt: Int): Long {
        val base = minOf(500L * (1L shl attempt.coerceAtMost(5)), 5_000L)
        // +/-20% jitter avoids synchronized retry storms across streams.
        val jitter = ((System.nanoTime() and 0xFF) / 255.0) * 0.4 + 0.8
        return (base * jitter).toLong()
    }

    private fun sleepInterruptible(ms: Long): Boolean {
        var remaining = ms
        while (remaining > 0) {
            if (stopMode != StopMode.NONE) return false
            val chunk = minOf(remaining, 100L)
            try { Thread.sleep(chunk) } catch (_: InterruptedException) { return false }
            remaining -= chunk
        }
        return stopMode == StopMode.NONE
    }

    private data class BlockOutcome(
        val writtenEnd: Long,
        val written: Long,
        val elapsedMs: Long,
    )

    private fun downloadBlockOnce(
        held: HeldTransport,
        lease: WorkLease,
        queue: BlockQueue,
        channel: FileChannel,
        expectedTotal: Long,
        acceptedEtags: MutableSet<String>,
        sampler: ProgressSampler,
        request: DownloadRequest,
    ): BlockOutcome {
        val block = lease.block
        val attemptStart = lease.startOffset
        val initialEnd = lease.endLimit.get()
        val initialExpected = initialEnd - attemptStart
        if (initialExpected <= 0L) return BlockOutcome(attemptStart, 0L, 0L)

        val range = "bytes=$attemptStart-${initialEnd - 1}"
        val httpRequest = Request.Builder().url(request.url).header("Range", range).get().build()
        val call = held.client.newCall(httpRequest)
        activeCalls += call
        callsByTransport.computeIfAbsent(held.transport) { CopyOnWriteArraySet() } += call
        callsByBlock.computeIfAbsent(block.index) { CopyOnWriteArraySet() } += call
        val startedAt = SystemClock.elapsedRealtime()
        val tracked = TrackedCall(held.transport, block.index, startedAt, startedAt)
        callProgressAt[call] = tracked
        var written = 0L
        var splitTruncated = false
        try {
            call.execute().use { response ->
                if (response.code != 206) {
                    throw HttpStatusException(
                        response.code,
                        HttpMeta.parseRetryAfterMs(response.header("Retry-After")),
                    )
                }
                val cr = HttpMeta.parseContentRange(response.header("Content-Range"))
                    ?: throw IOException("206 response missing Content-Range")
                if (cr.start != attemptStart) {
                    throw IOException("wrong Content-Range start ${cr.start}, expected $attemptStart")
                }
                if (cr.total != null && cr.total != expectedTotal) {
                    throw FatalDownloadException("file size changed on server (${cr.total} vs $expectedTotal)")
                }
                val declaredLen = response.body.contentLength()
                if (cr.end >= initialEnd && declaredLen != initialExpected) {
                    throw IOException("server overran range: end=${cr.end} expectedEnd=${initialEnd - 1}")
                }
                val rawEtag = response.header("ETag")
                val normEtag = HttpMeta.normalizeEtag(rawEtag)
                if (normEtag != null && acceptedEtags.isNotEmpty() && normEtag !in acceptedEtags) {
                    if (attemptStart > block.start) {
                        val cmpLen = minOf(16_384L, attemptStart - block.start)
                        val remote = fetchSampleBytes(held, request.url, block.start, cmpLen)
                        val local = readChannelBytes(channel, block.start, cmpLen.toInt())
                        if (remote != null && local != null && !remote.contentEquals(local)) {
                            throw FatalDownloadException("file changed on server mid-download (ETag $rawEtag)")
                        }
                    }
                    acceptedEtags += normEtag
                }

                val input = response.body.byteStream()
                val chunk = ByteArray(128 * 1024)
                while (true) {
                    val curEnd = lease.endLimit.get()
                    val wantRemaining = curEnd - (attemptStart + written)
                    if (wantRemaining <= 0L) {
                        splitTruncated = attemptStart + written < initialEnd
                        break
                    }
                    val maxRead = minOf(chunk.size.toLong(), wantRemaining).toInt()
                    val read = input.read(chunk, 0, maxRead)
                    if (read == -1) break
                    val byteBuffer = ByteBuffer.wrap(chunk, 0, read)
                    val writeStart = attemptStart + written
                    var offset = writeStart
                    tracked.inDiskWrite = true
                    try {
                        while (byteBuffer.hasRemaining()) {
                            val n = channel.write(byteBuffer, offset)
                            if (n <= 0) throw IOException("positional write returned $n")
                            offset += n
                            written += n
                            tracked.totalBytes.addAndGet(n.toLong())
                            sampler.addBytes(held.transport, n.toLong())
                        }
                    } finally {
                        tracked.inDiskWrite = false
                    }
                    queue.recordLeaseWrite(lease, writeStart, offset)
                    tracked.lastProgressMs = SystemClock.elapsedRealtime()
                    if (stopMode != StopMode.NONE) throw IOException("stopped")
                }
                val finalEnd = lease.endLimit.get()
                val finalExpected = (finalEnd - attemptStart).coerceAtLeast(0L)
                if (written < finalExpected) {
                    throw IOException("short block ${block.index}: wrote $written of $finalExpected")
                }
                if (splitTruncated) {
                    // Cancel so OkHttp closes the socket cleanly rather than draining the split back half.
                    refreshedCalls.add(call)
                    runCatching { call.cancel() }
                }
            }
            val elapsed = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(1L)
            return BlockOutcome(attemptStart + written, written, elapsed)
        } catch (e: IOException) {
            if (e is FatalDownloadException || e is HttpStatusException) throw e
            if (stopMode == StopMode.NONE && call.isCanceled() &&
                (splitTruncated || call in refreshedCalls || held.transport in stalledTransports || queue.isCompleted(block))
            ) {
                if (splitTruncated) {
                    val elapsed = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(1L)
                    return BlockOutcome(attemptStart + written, written, elapsed)
                }
                throw StallRefreshException(written, e)
            }
            throw BlockIoException(written, e)
        } finally {
            refreshedCalls.remove(call)
            callProgressAt.remove(call)
            callsByBlock[block.index]?.remove(call)
            callsByTransport[held.transport]?.remove(call)
            activeCalls -= call
        }
    }

    private fun cancelRivalBlockCalls(blockIndex: Int) {
        callsByBlock[blockIndex]?.forEach { call ->
            refreshedCalls.add(call)
            runCatching { call.cancel() }
        }
    }

    private fun cancelTransport(transport: Transport) {
        stalledTransports.add(transport)
        callsByTransport[transport]?.forEach { call ->
            refreshedCalls.add(call)
            runCatching { call.cancel() }
        }
    }

    private fun adaptStreams(
        admitted: List<HeldTransport>,
        governors: Map<Transport, StreamGovernor>,
        limits: Map<Transport, AtomicInteger>,
        queue: BlockQueue,
        sampler: ProgressSampler,
        previous: AtomicReference<Pair<Long, Map<Transport, Long>>>,
        globalQuiet: AtomicInteger,
        fatal: AtomicReference<String?>,
    ) {
        val now = SystemClock.elapsedRealtime()
        val snapshot = sampler.bytesSnapshot()
        val (lastAt, lastBytes) = previous.getAndSet(now to snapshot)
        val windowMs = now - lastAt
        if (windowMs < 200L) return
        val movedByTransport = admitted.associate { held ->
            held.transport to ((snapshot[held.transport] ?: 0L) - (lastBytes[held.transport] ?: 0L)).coerceAtLeast(0L)
        }
        val someoneMoved = movedByTransport.values.any { it > 0L }

        // Catch individual wedged or crawling sockets (Plexo `refreshStuckConnections`).
        val windowSpeedsByTransport = HashMap<Transport, MutableList<Double>>()
        val callWindowBps = HashMap<Call, Double>()
        for ((call, tracked) in callProgressAt) {
            val curTotal = tracked.totalBytes.get()
            val delta = (curTotal - tracked.lastWindowBytes).coerceAtLeast(0L)
            tracked.lastWindowBytes = curTotal
            val bps = delta * 1000.0 / windowMs
            callWindowBps[call] = bps
            if (!tracked.inDiskWrite && now - tracked.startedAtMs >= SLOW_WARMUP_MS) {
                windowSpeedsByTransport.getOrPut(tracked.transport) { mutableListOf() }.add(bps)
            }
        }
        for ((call, tracked) in callProgressAt) {
            val heldUntil = holdUntilByTransport[tracked.transport]?.get() ?: 0L
            if (heldUntil > now) continue
            if (now - tracked.lastProgressMs >= SINGLE_STREAM_CALL_STALL_MS) {
                refreshedCalls.add(call)
                runCatching { call.cancel() }
                continue
            }
            if (!tracked.inDiskWrite && now - tracked.startedAtMs >= SLOW_WARMUP_MS) {
                val refs = ArrayList<Double>()
                recentSpeedsByTransport[tracked.transport]?.let { list ->
                    synchronized(list) { refs.addAll(list) }
                }
                windowSpeedsByTransport[tracked.transport]?.let { refs.addAll(it) }
                val med = medianSpeed(refs)
                val myBps = callWindowBps[call] ?: 0.0
                if (med > 0.0 && myBps < med * SLOW_RATIO) {
                    if (tracked.slowSinceMs == 0L) tracked.slowSinceMs = now
                    val count = refreshesByBlock.computeIfAbsent(tracked.blockIndex) { AtomicInteger(0) }
                    if (now - tracked.slowSinceMs >= SLOW_FOR_MS && count.get() < MAX_REFRESHES_PER_BLOCK) {
                        count.incrementAndGet()
                        Log.i(TAG, "refresh crawling stream block ${tracked.blockIndex} on ${tracked.transport} (${(myBps / 1024).toInt()} vs med ${(med / 1024).toInt()} KiB/s)")
                        refreshedCalls.add(call)
                        runCatching { call.cancel() }
                    }
                } else {
                    tracked.slowSinceMs = 0L
                }
            }
        }

        var wokeAny = false
        for (held in admitted) {
            val transport = held.transport
            val moved = movedByTransport[transport] ?: 0L
            if (moved > 0L) stalledTransports.remove(transport)
            val heldUntil = holdUntilByTransport[transport]?.get() ?: 0L
            if (heldUntil > now) continue

            val current = limits[transport]?.get() ?: continue
            val gov = governors[transport] ?: continue
            val next = if (rateLimitedTransports.remove(transport)) {
                gov.onRateLimited(current)
            } else {
                gov.next(current, moved, windowMs)
            }
            if (next != current) {
                Log.i(TAG, "streams $transport $current -> $next (${moved / 1024} KiB in ${windowMs}ms)")
            }
            limits[transport]?.set(next)
            if (next > current) wokeAny = true
            val quiet = gov.quietWindows()
            val hasActiveCalls = callsByTransport[transport]?.isNotEmpty() == true
            if (quiet >= STALL_WINDOWS && (someoneMoved || hasActiveCalls)) {
                Log.i(TAG, "refresh stalled path $transport after $quiet quiet windows")
                (held.client.dns as? dev.dualnet.core.http.PerNetworkDns)?.clearCache()
                triggerRebindAsync(held)
                cancelTransport(transport)
                gov.onRefreshed(next)
            }
        }
        if (wokeAny) queue.wakeup()

        val workRemains = queue.hasWork()
        if (someoneMoved || !workRemains) {
            globalQuiet.set(0)
        } else if (globalQuiet.incrementAndGet() >= GLOBAL_QUIET_WINDOWS) {
            fatal.compareAndSet(null, "no network progress for ${GLOBAL_QUIET_WINDOWS * GOVERNOR_INTERVAL_MS / 1000}s")
            queue.wakeup()
        }
    }

    private fun medianSpeed(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2.0
    }

    private fun singleStreamFallback(
        request: DownloadRequest,
        helds: List<HeldTransport>,
        rangeChecks: Map<Transport, RangeCheckInfo>,
        sampler: ProgressSampler,
        resolvedFileName: String?,
    ): DownloadResult {
        val staging = stagingFile(request.destFile)
        val manifestPath = manifestFile(request.destFile)
        if (manifestPath.exists() && staging.exists() && staging.length() > 0L) {
            val reason = "server gave no usable Range response; kept " +
                "${staging.length()} B of partial data — retry to resume"
            emitSnapshot(request, sampler, DownloadState.FAILED, 0L, 0, 0, reason, resolvedFileName)
            return DownloadResult(DownloadState.FAILED, staging, 0L, staging.length(), reason)
        }
        val held = helds.firstOrNull {
            it.transport == Transport.WIFI && rangeChecks[it.transport]?.wholeFileOnly == true
        } ?: helds.firstOrNull { rangeChecks[it.transport]?.wholeFileOnly == true }
            ?: helds.firstOrNull {
                it.transport == Transport.WIFI &&
                    rangeChecks[it.transport]?.responded == true &&
                    rangeChecks[it.transport]?.error == null
            } ?: helds.firstOrNull {
                rangeChecks[it.transport]?.responded == true &&
                    rangeChecks[it.transport]?.error == null
            } ?: helds.firstOrNull {
                it.transport == Transport.WIFI && rangeChecks[it.transport]?.responded == true
            } ?: helds.firstOrNull { rangeChecks[it.transport]?.responded == true }
            ?: helds.firstOrNull { it.transport == Transport.WIFI }
            ?: helds.first()
        var total = rangeChecks[held.transport]?.totalBytes ?: -1L
        var finalName = resolvedFileName
        emitSnapshot(request, sampler, DownloadState.DOWNLOADING, total, 0, 0, null, finalName)

        val ticker = tickerExecutor.scheduleWithFixedDelay({
            if (stopMode == StopMode.NONE) {
                emitSnapshot(request, sampler, DownloadState.DOWNLOADING, total, 0, 0, null, finalName)
            }
        }, 500, 500, TimeUnit.MILLISECONDS)

        val httpRequest = Request.Builder().url(request.url).get().build()
        val call = held.client.newCall(httpRequest)
        activeCalls += call
        var written = 0L
        var status = DownloadState.DOWNLOADING
        var error: String? = null
        try {
            RandomAccessFile(staging, "rw").use { raf ->
                raf.setLength(0)
                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        status = DownloadState.FAILED
                        error = "HTTP ${response.code}"
                    } else {
                        HttpMeta.parseContentDispositionFilename(response.header("Content-Disposition"))
                            ?.let { finalName = it }
                        val len = response.body.contentLength()
                        if (len >= 0L) total = len
                        val input = response.body.byteStream()
                        val chunk = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(chunk)
                            if (read == -1) break
                            raf.write(chunk, 0, read)
                            written += read.toLong()
                            sampler.addBytes(held.transport, read.toLong())
                            if (stopMode != StopMode.NONE) break
                        }
                    }
                }
            }
        } catch (e: IOException) {
            if (stopMode == StopMode.NONE) {
                status = DownloadState.FAILED
                error = e.message
            }
        } finally {
            ticker.cancel(false)
            activeCalls -= call
        }
        val reportedTotal = if (total > 0L) total else written
        return when {
            stopMode == StopMode.CANCEL -> {
                emitSnapshot(request, sampler, DownloadState.CANCELLED, reportedTotal, 0, 0, "cancelled", finalName)
                DownloadResult(DownloadState.CANCELLED, staging, reportedTotal, written, "cancelled")
            }
            stopMode == StopMode.PAUSE -> {
                emitSnapshot(request, sampler, DownloadState.PAUSED, reportedTotal, 0, 0, null, finalName)
                DownloadResult(DownloadState.PAUSED, staging, reportedTotal, written, null)
            }
            status == DownloadState.FAILED -> {
                if (written == 0L && !manifestPath.exists()) {
                    staging.delete()
                }
                emitSnapshot(request, sampler, DownloadState.FAILED, reportedTotal, 0, 0, error, finalName)
                DownloadResult(DownloadState.FAILED, staging, reportedTotal, written, error)
            }
            else -> {
                val publishName = finalName ?: request.destFile.name
                when (val outcome = publish(request, staging, publishName)) {
                    is PublishOutcome.Failed -> {
                        val reason = "couldn't save to the chosen folder: ${outcome.reason}"
                        emitSnapshot(request, sampler, DownloadState.FAILED, reportedTotal, 0, 0, reason, finalName)
                        DownloadResult(DownloadState.FAILED, staging, reportedTotal, written, reason)
                    }
                    is PublishOutcome.Published -> {
                        emitSnapshot(request, sampler, DownloadState.COMPLETE, written, 0, 0, null, finalName)
                        DownloadResult(DownloadState.COMPLETE, outcome.file, written, written, null, outcome.uri)
                    }
                }
            }
        }
    }

    private fun emitSnapshot(
        request: DownloadRequest,
        sampler: ProgressSampler,
        state: DownloadState,
        total: Long,
        doneBlocks: Int,
        totalBlocks: Int,
        error: String? = null,
        fileName: String? = null,
    ) {
        runCatching {
            request.onProgress(sampler.snapshot(state, total, doneBlocks, totalBlocks, error, fileName))
        }
    }

    // ---------- publish ----------

    private sealed interface PublishOutcome {
        data class Published(val file: File, val uri: Uri?) : PublishOutcome
        data class Failed(val reason: String) : PublishOutcome
    }

    private fun publish(request: DownloadRequest, staging: File, targetName: String): PublishOutcome {
        val treeUri = request.destTreeUri
        if (treeUri != null) {
            return when (val outcome = DownloadFolder.publish(context, treeUri, staging, targetName)) {
                is DownloadFolder.Outcome.Published -> {
                    staging.delete()
                    PublishOutcome.Published(File(request.destFile.parentFile, targetName), outcome.uri)
                }
                is DownloadFolder.Outcome.Failed -> PublishOutcome.Failed(outcome.reason)
            }
        }
        return when (val outcome = DownloadFolder.publishToPublicDownloads(context, staging, targetName)) {
            is DownloadFolder.PublicOutcome.Published ->
                PublishOutcome.Published(File(request.destFile.parentFile, targetName), outcome.uri)
            DownloadFolder.PublicOutcome.Failed -> {
                val targetFile = File(request.destFile.parentFile, targetName)
                if (targetFile.exists()) targetFile.delete()
                if (!staging.renameTo(targetFile)) {
                    PublishOutcome.Failed("rename staging -> destination failed")
                } else {
                    PublishOutcome.Published(targetFile, null)
                }
            }
        }
    }

    // ---------- resume helpers ----------

    private fun loadResumeManifest(
        request: DownloadRequest,
        canonical: RangeCheckInfo,
        total: Long,
        rangeHeld: HeldTransport,
        staging: File,
    ): DownloadManifest? {
        val manifestPath = manifestFile(request.destFile)
        if (!manifestPath.exists() || !staging.exists() || staging.length() <= 0L) return null
        val parsed = runCatching { DownloadManifest.parse(manifestPath.readText()) }.getOrNull() ?: return null
        if (parsed.url != request.url || parsed.totalBytes != total) return null
        if (staging.length() < parsed.claimedEndOffset()) return null
        val validatorConflict = !HttpMeta.validatorsCompatible(
            parsed.etag, parsed.lastModified, canonical.etag, canonical.lastModified,
        )
        if (validatorConflict) return null
        val firstDoneIndex = parsed.completed.indexOfFirst { it }
        if (firstDoneIndex >= 0 && (parsed.etag == null || canonical.etag == null)) {
            val blockStart = firstDoneIndex * parsed.blockSize
            val blockEnd = minOf(blockStart + parsed.blockSize, total)
            if (!sampleMatches(rangeHeld, request.url, staging, blockStart, minOf(blockStart + 16_384L, blockEnd))) {
                return null
            }
        }
        return parsed
    }

    private fun fetchSampleBytes(held: HeldTransport, url: String, start: Long, length: Long): ByteArray? {
        if (length <= 0L) return ByteArray(0)
        val httpRequest = Request.Builder().url(url)
            .header("Range", "bytes=$start-${start + length - 1}").get().build()
        val call = held.client.newCall(httpRequest)
        activeCalls += call
        return try {
            call.execute().use { response ->
                if (response.code != 206) return null
                response.body.source().readByteArray()
            }
        } catch (_: Exception) {
            null
        } finally {
            activeCalls -= call
        }
    }

    private fun readChannelBytes(channel: FileChannel, offset: Long, length: Int): ByteArray? = runCatching {
        val buf = ByteBuffer.allocate(length)
        var pos = offset
        while (buf.hasRemaining()) {
            val n = channel.read(buf, pos)
            if (n <= 0) return null
            pos += n
        }
        buf.array()
    }.getOrNull()

    private fun sampleMatches(
        held: HeldTransport,
        url: String,
        staging: File,
        start: Long,
        endExclusive: Long,
    ): Boolean {
        return try {
            val length = (endExclusive - start).toInt()
            if (length <= 0) return true
            val onDisk = ByteArray(length)
            RandomAccessFile(staging, "r").use { raf ->
                raf.seek(start)
                raf.readFully(onDisk)
            }
            val fromNet = fetchSampleBytes(held, url, start, length.toLong()) ?: return false
            fromNet.contentEquals(onDisk)
        } catch (_: Exception) {
            false
        }
    }

    private fun saveManifest(path: File, manifest: DownloadManifest) {
        val tmp = File(path.parentFile, path.name + ".tmp")
        tmp.writeText(manifest.serialize())
        if (!tmp.renameTo(path)) {
            path.delete()
            tmp.renameTo(path)
        }
    }

    // ---------- misc ----------

    private fun stagingFile(dest: File): File = File(dest.parentFile, dest.name + ".download")
    private fun manifestFile(dest: File): File = File(dest.parentFile, dest.name + ".manifest")

    private fun stagedBytes(dest: File): Long {
        val f = stagingFile(dest)
        return if (f.exists()) f.length() else 0L
    }

    private fun resultFor(request: DownloadRequest, state: DownloadState, error: String?): DownloadResult =
        DownloadResult(state, stagingFile(request.destFile), 0L, stagedBytes(request.destFile), error)

    /** Thread-safe byte counters + 2 Hz speed sampling. */
    private inner class ProgressSampler {
        private val startedAtMs = SystemClock.elapsedRealtime()
        private val transferStartedAtMs = AtomicLong(0L)
        private val byTransport = ConcurrentHashMap<Transport, AtomicLong>()
        private val resumedBase = AtomicLong(0L)
        private val sampleLock = Any()
        private val speeds = SpeedSampler()

        fun seedResumed(bytes: Long) {
            resumedBase.set(bytes)
            speeds.seedResumed(bytes)
        }

        fun addBytes(transport: Transport, n: Long) {
            transferStartedAtMs.compareAndSet(0L, SystemClock.elapsedRealtime())
            byTransport.computeIfAbsent(transport) { AtomicLong(0L) }.addAndGet(n)
        }

        fun bytesSnapshot(): Map<Transport, Long> = byTransport.mapValues { it.value.get() }

        fun totalBytes(): Long = resumedBase.get() + byTransport.values.sumOf { it.get() }

        fun snapshot(
            state: DownloadState,
            total: Long,
            doneBlocks: Int,
            totalBlocks: Int,
            error: String?,
            fileName: String? = null,
        ): DownloadProgress {
            val now = SystemClock.elapsedRealtime()
            val current = byTransport.mapValues { it.value.get() }
            val totalNow = totalBytes()
            val sampled = synchronized(sampleLock) { speeds.sample(now, current, totalNow) }
            return DownloadProgress(
                state = state,
                totalBytes = total,
                downloadedBytes = totalNow,
                bytesByTransport = current,
                speedBpsByTransport = sampled.byTransport,
                combinedSpeedBps = sampled.combined,
                completedBlocks = doneBlocks,
                totalBlocks = totalBlocks,
                elapsedMs = (now - startedAtMs).coerceAtLeast(0L),
                transferElapsedMs = transferStartedAtMs.get()
                    .takeIf { it > 0L }?.let { (now - it).coerceAtLeast(0L) } ?: 0L,
                sessionBytes = (totalNow - resumedBase.get()).coerceAtLeast(0L),
                error = error,
                fileName = fileName,
            )
        }
    }
}

private class StallRefreshException(val written: Long, cause: IOException) : IOException(cause)
private class BlockIoException(val written: Long, cause: IOException) : IOException(cause)
