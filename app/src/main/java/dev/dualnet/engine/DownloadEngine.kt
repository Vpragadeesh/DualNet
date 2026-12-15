package dev.dualnet.engine

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.SystemClock
import android.util.Log
import android.provider.MediaStore
import dev.dualnet.core.http.ConnectionRecord
import dev.dualnet.core.http.PerNetworkClientFactory
import dev.dualnet.core.http.handleId
import dev.dualnet.core.network.HeldNetwork
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.URLConnection
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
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
        const val ACQUIRE_TIMEOUT_MS = 15_000L
        const val CELLULAR_ACQUIRE_TIMEOUT_MS = 30_000L
        const val MAX_BLOCK_RETRIES = 3

        /**
         * One process-lifetime daemon thread drives progress ticks for every
         * download, instead of a sleeping thread per download (low-core
         * devices: fewer threads, no per-download ticker startup).
         */
        private val tickerExecutor: ScheduledExecutorService =
            Executors.newSingleThreadScheduledExecutor { r ->
                Thread(r, "dualnet-engine-ticker").apply { isDaemon = true }
            }

        /** Workers do no deep recursion; 512 KiB stacks halve their memory vs the ~1 MiB default. */
        private const val WORKER_STACK_BYTES = 512L * 1024L

        private const val TAG = "DualNetEngine"

        /** Streams each network starts with; the governor grows the fast ones from here. */
        private const val INITIAL_STREAMS = 2

        /** How often per-network stream counts are re-evaluated. */
        private const val GOVERNOR_INTERVAL_MS = 2_000L

        /** Quiet governor windows before a path is treated as stalled and refreshed. */
        private const val STALL_WINDOWS = 4

        /** Consecutive governor windows with zero movement anywhere before giving up. */
        private const val GLOBAL_QUIET_WINDOWS = 20

        fun discardFiles(destFile: File) {
            File(destFile.parentFile, destFile.name + ".download").delete()
            File(destFile.parentFile, destFile.name + ".manifest").delete()
        }
    }

    @Volatile private var stopMode = StopMode.NONE
    private val activeCalls = CopyOnWriteArraySet<Call>()

    /** In-flight calls per path, so a stalled path can be refreshed alone. */
    private val callsByTransport = ConcurrentHashMap<Transport, MutableSet<Call>>()

    /** Paths currently being stall-refreshed; their cancellations are not retries. */
    private val stalledTransports = ConcurrentHashMap.newKeySet<Transport>()
    private val usageLock = Any()
    private var usageDate: String? = null
    private var usageBytes: Long = 0L

    override fun pause() {
        stopMode = StopMode.PAUSE
        activeCalls.forEach { runCatching { it.cancel() } }
    }

    override fun cancel() {
        stopMode = StopMode.CANCEL
        activeCalls.forEach { runCatching { it.cancel() } }
    }

    /** Delete staging + manifest for [destFile] (discard after cancel/pause). */
    override fun discard(destFile: File) = discardFiles(destFile)

    fun download(request: DownloadRequest): DownloadResult = runBlocking {
        try {
            downloadInternal(request)
        } catch (e: CancellationException) {
            resultFor(request, if (stopMode == StopMode.CANCEL) DownloadState.CANCELLED else DownloadState.PAUSED, "cancelled")
        } catch (e: Exception) {
            DownloadResult(DownloadState.FAILED, stagingFile(request.destFile), 0L, stagedBytes(request.destFile), e.message)
        }
    }

    // ---------- orchestration ----------

    private suspend fun downloadInternal(request: DownloadRequest): DownloadResult {
        stopMode = StopMode.NONE
        val staging = stagingFile(request.destFile)
        request.destFile.parentFile?.mkdirs()
        val sampler = ProgressSampler(request)
        fun emit(state: DownloadState, total: Long, blocksDone: Int, blocksTotal: Int, error: String? = null) {
            runCatching {
                request.onProgress(
                    sampler.snapshot(state, total, blocksDone, blocksTotal, error),
                )
            }
        }

        emit(DownloadState.PROBING, 0L, 0, 0)
        val helds = mutableListOf<HeldTransport>()
        try {
            // Connected (not faux-validated) acquisition: while Wi-Fi is default,
            // Android may never validate secondary cellular (BUG-17). The
            // per-network range check below is the functional reachability proof.
            registry.awaitConnected(Transport.WIFI, ACQUIRE_TIMEOUT_MS)?.let { held ->
                helds += heldTransport(held)
                Log.i("DualNetEngine", "acquired WIFI iface=${registry.entryFor(held.network)?.interfaceName}")
            } ?: Log.i("DualNetEngine", "acquire WIFI returned null (timeout/unavailable)")
            if (request.allowCellular) {
                registry.awaitConnected(Transport.CELLULAR, CELLULAR_ACQUIRE_TIMEOUT_MS)?.let { held ->
                    helds += heldTransport(held)
                    Log.i("DualNetEngine", "acquired CELLULAR iface=${registry.entryFor(held.network)?.interfaceName}")
                } ?: Log.i("DualNetEngine", "acquire CELLULAR returned null (timeout/unavailable)")
            }
            if (helds.isEmpty()) {
                val reason = if (request.allowCellular) {
                    "no usable network: Wi-Fi and cellular both unavailable/unvalidated"
                } else {
                    "no usable network: Wi-Fi unavailable and cellular not allowed"
                }
                emit(DownloadState.FAILED, 0L, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, 0L, 0L, reason)
            }

            // Per-network range check; canonical = Wi-Fi preference, else cellular.
            val rangeChecks = helds.associate { held ->
                val info = rangeCheck(held, request.url)
                Log.i(
                    "DualNetEngine",
                    "rangeCheck ${held.transport} iface=${registry.entryFor(held.held.network)?.interfaceName} " +
                        "capable=${info.rangeCapable} total=${info.totalBytes} etag=${info.etag?.take(24)} " +
                        "responded=${info.responded} error=${info.error}",
                )
                held.transport to info
            }
            val rangeCapable = helds.filter { rangeChecks[it.transport]?.rangeCapable == true }
            if (rangeCapable.isEmpty()) {
                return singleStreamFallback(request, helds, rangeChecks, sampler)
            }
            val canonicalHeld = rangeCapable.firstOrNull { it.transport == Transport.WIFI } ?: rangeCapable.first()
            val canonical = rangeChecks.getValue(canonicalHeld.transport)
            val total = canonical.totalBytes ?: run {
                val reason = "range check gave no total size"
                emit(DownloadState.FAILED, 0L, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, 0L, stagedBytes(request.destFile), reason)
            }
            val admitted = rangeCapable.filter { held ->
                val p = rangeChecks.getValue(held.transport)
                p.totalBytes == total &&
                    (p.etag == null || canonical.etag == null || p.etag == canonical.etag)
            }
            if (admitted.isEmpty()) {
                val reason = "no network agreed on size/ETag with the canonical range check"
                emit(DownloadState.FAILED, total, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, total, stagedBytes(request.destFile), reason)
            }
            Log.i(
                "DualNetEngine",
                "admitted=${admitted.map { it.transport }} canonical=${canonicalHeld.transport} total=$total",
            )
            if (admitted.size < helds.size) {
                emit(DownloadState.PROBING, total, 0, 0, "excluding disagreeing network(s)")
            }

            return chunkedDownload(request, admitted, canonical, total, sampler, ::emit)
        } finally {
            helds.forEach { runCatching { it.held.close() } }
        }
    }

    private data class RangeCheckInfo(
        val rangeCapable: Boolean,
        val totalBytes: Long?,
        val etag: String?,
        val error: String?,
        /** True when an HTTP response was received (connectivity+DNS proven). */
        val responded: Boolean = false,
    )

    private data class HeldTransport(
        val transport: Transport,
        val held: HeldNetwork,
        val client: OkHttpClient,
        val records: ConcurrentLinkedQueue<ConnectionRecord>,
    )

    private fun heldTransport(held: HeldNetwork): HeldTransport {
        val transport = registry.entryFor(held.network)?.transport ?: Transport.OTHER
        val records = ConcurrentLinkedQueue<ConnectionRecord>()
        val client = PerNetworkClientFactory.clientFor(
            held.network, records, registry.interfaceResolver(held.network),
        )
        return HeldTransport(transport, held, client, records)
    }

    /** Retry once on I/O failure (transient DNS/connect failures are common on cellular paths). */
    private fun rangeCheck(held: HeldTransport, url: String): RangeCheckInfo {
        var result = rangeCheckOnce(held, url)
        if (!result.responded && stopMode == StopMode.NONE) {
            try { Thread.sleep(1_000L) } catch (_: InterruptedException) { return result }
            result = rangeCheckOnce(held, url)
        }
        return result
    }

    private fun rangeCheckOnce(held: HeldTransport, url: String): RangeCheckInfo {
        val request = Request.Builder().url(url).header("Range", "bytes=0-1023").get().build()
        val call = held.client.newCall(request)
        activeCalls += call
        return try {
            call.execute().use { response ->
                val etag = response.header("ETag")
                if (response.code == 206) {
                    val total = ChunkPlanner.parseContentRangeTotal(response.header("Content-Range"))
                        ?: response.body.contentLength().takeIf { it > 0 }
                    val start = ChunkPlanner.parseContentRangeStart(response.header("Content-Range"))
                    RangeCheckInfo(
                        rangeCapable = start == 0L && total != null && total > 0,
                        totalBytes = total,
                        etag = etag,
                        error = if (start == 0L && total != null) null else "bad Content-Range: ${response.header("Content-Range")}",
                        responded = true,
                    )
                } else {
                    RangeCheckInfo(
                        rangeCapable = false,
                        totalBytes = response.body.contentLength().takeIf { it > 0 },
                        etag = etag,
                        error = "HTTP ${response.code} (not a range response)",
                        responded = true,
                    )
                }
            }
        } catch (e: IOException) {
            RangeCheckInfo(false, null, null, e.message)
        } finally {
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
    ): DownloadResult {
        val staging = stagingFile(request.destFile)
        val manifestPath = manifestFile(request.destFile)
        val streamsPerNetwork = ChunkPlanner.streamsPerNetwork(
            Runtime.getRuntime().availableProcessors(), admitted.size, request.streamsPerNetwork,
        )
        val blockSize = ChunkPlanner.blockSize(total, admitted.size, streamsPerNetwork)
        val blocks = ChunkPlanner.plan(total, blockSize)

        val loadedManifest = loadResumeManifest(request, canonical, total, blockSize, blocks.size, admitted.first(), staging)
        var manifest: DownloadManifest = loadedManifest ?: DownloadManifest(
            url = request.url,
            totalBytes = total,
            etag = canonical.etag,
            blockSize = blockSize,
            completed = List(blocks.size) { false },
        )
        if (loadedManifest == null) {
            staging.delete()
            saveManifest(manifestPath, manifest)
        }
        if (manifest.isComplete) {
            // All blocks already on disk from a previous run: verify + publish below.
        }

        val completedBytes = blocks.zip(manifest.completed).sumOf { (b, done) -> if (done) b.size else 0L }
        sampler.seedResumed(completedBytes)

        val raf = RandomAccessFile(staging, "rw")
        val channel = raf.channel
        val state = AtomicReference<DownloadState>(DownloadState.DOWNLOADING)
        val fatal = AtomicReference<String?>(null)
        val queue = BlockQueue(blocks.filterIndexed { i, done -> !manifest.completed[i] })
        emit(DownloadState.DOWNLOADING, total, manifest.completedCount, blocks.size, null)

        // Per-network adaptive state: how many streams are allowed, how many are
        // in use, and the governor that decides the next count from throughput.
        val limits = admitted.associate {
            it.transport to AtomicInteger(minOf(INITIAL_STREAMS, streamsPerNetwork))
        }
        val active = admitted.associate { it.transport to AtomicInteger(0) }
        val governors = admitted.associate { it.transport to StreamGovernor(maxStreams = streamsPerNetwork) }
        val lastSample = AtomicReference(
            SystemClock.elapsedRealtime() to sampler.bytesSnapshot(),
        )
        val globalQuiet = AtomicInteger(0)

        val ticker = tickerExecutor.scheduleWithFixedDelay({
            if (state.get() == DownloadState.DOWNLOADING && fatal.get() == null && stopMode == StopMode.NONE) {
                emit(DownloadState.DOWNLOADING, total, manifest.completedCount, blocks.size, null)
            }
        }, 500, 500, TimeUnit.MILLISECONDS)

        val governorTask = tickerExecutor.scheduleWithFixedDelay({
            runCatching {
                adaptStreams(admitted, governors, limits, queue, sampler, lastSample, globalQuiet, fatal)
            }
        }, GOVERNOR_INTERVAL_MS, GOVERNOR_INTERVAL_MS, TimeUnit.MILLISECONDS)

        val workers = mutableListOf<Thread>()
        try {
            for (held in admitted) {
                repeat(streamsPerNetwork) {
                    workers += Thread(
                        null,
                        {
                            workerLoop(
                                request, held, queue, limits, active, channel,
                                manifestPath, { updated -> manifest = updated },
                                { manifest }, sampler, fatal,
                            )
                        },
                        "dualnet-worker-${held.transport.name}",
                        WORKER_STACK_BYTES,
                    ).apply { isDaemon = true }
                }
            }
            workers.forEach { it.start() }
            workers.forEach { it.join() }
        } finally {
            governorTask.cancel(false)
            ticker.cancel(false)
            runCatching { channel.force(true) }
        }

        val finalManifest = manifest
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
                val reason = if (cellularCapReached(request)) "daily cellular cap reached" else "incomplete download"
                val s = if (reason.contains("cap")) DownloadState.PAUSED else DownloadState.FAILED
                emit(s, total, finalManifest.completedCount, blocks.size, reason)
                DownloadResult(s, staging, total, downloaded, reason.takeIf { s == DownloadState.FAILED })
            }
            else -> {
                val sizeOk = staging.length() == total
                runCatching { raf.close() }
                if (!sizeOk) {
                    val reason = "size mismatch after completion: staged=${staging.length()} expected=$total"
                    emit(DownloadState.FAILED, total, blocks.size, blocks.size, reason)
                    DownloadResult(DownloadState.FAILED, staging, total, downloaded, reason)
                } else {
                    val published = publish(request, staging)
                    if (published == null) {
                        // Chosen folder refused the copy: keep staging + manifest so
                        // the bytes survive and Resume can retry the publish.
                        val reason = "couldn't save to the chosen folder: $publishFailure"
                        emit(DownloadState.FAILED, total, blocks.size, blocks.size, reason)
                        DownloadResult(DownloadState.FAILED, staging, total, total, reason)
                    } else {
                        manifestPath.delete()
                        emit(DownloadState.COMPLETE, total, blocks.size, blocks.size, null)
                        DownloadResult(DownloadState.COMPLETE, request.destFile, total, total, null, published)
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
        channel: FileChannel,
        manifestPath: File,
        setManifest: (DownloadManifest) -> Unit,
        getManifest: () -> DownloadManifest,
        sampler: ProgressSampler,
        fatal: AtomicReference<String?>,
    ) {
        val transport = held.transport
        val activeCount = active.getValue(transport)
        val streamLimit = limits.getValue(transport)
        while (stopMode == StopMode.NONE && fatal.get() == null) {
            if (transport == Transport.CELLULAR && cellularCapReached(request)) {
                return // Wi-Fi workers continue; cellular admission stops at cap.
            }
            // Only run as many streams as the governor currently allows, so a
            // fast path gets more slots and a saturated one stops piling on.
            if (!tryEnter(activeCount, streamLimit)) {
                if (allWorkDone(queue)) return
                if (!sleepInterruptible(50L)) return
                continue
            }
            try {
                var block = queue.poll()
                if (block == null) {
                    // Tail hedging: the queue is drained, so duplicate one of the
                    // last in-flight blocks onto this idle path and keep the first
                    // finisher. Costs at most one block when it does not help.
                    block = queue.claimHedge()
                    if (block != null) {
                        Log.i(TAG, "hedge block ${block.index} onto $transport")
                    }
                    if (block == null) {
                        if (allWorkDone(queue)) return
                        if (!sleepInterruptible(40L)) return
                        continue
                    }
                }
                if (queue.isCompleted(block)) continue
                queue.claim(block)
                try {
                    downloadBlockOnce(held, block, channel, sampler, request)
                    if (queue.markCompleted(block)) {
                        synchronized(manifestPath) {
                            val updated = getManifest().withBlockCompleted(block.index)
                            setManifest(updated)
                            saveManifest(manifestPath, updated)
                            persistUsage()
                        }
                    }
                } catch (e: StallRefreshException) {
                    // This path went quiet; the block was handed back to the queue
                    // for a healthier path. No attempt, no backoff.
                    queue.requeue(block)
                } catch (e: HttpStatusException) {
                    if (e.code == 401 || e.code == 403 || e.code == 410) {
                        fatal.compareAndSet(null, "link refused HTTP ${e.code} (expired or forbidden) on $transport")
                        return
                    }
                    handleFailedBlock(queue, block, transport, fatal, e.retryAfterMs)
                } catch (e: IOException) {
                    if (stopMode != StopMode.NONE) return
                    handleFailedBlock(queue, block, transport, fatal, 0L)
                } finally {
                    queue.release(block)
                }
            } finally {
                activeCount.decrementAndGet()
            }
        }
    }

    /**
     * Give a failed block back to the queue so another path can fetch it, instead
     * of burning this path's retries on a link that is not working.
     */
    private fun handleFailedBlock(
        queue: BlockQueue,
        block: Block,
        transport: Transport,
        fatal: AtomicReference<String?>,
        retryAfterMs: Long,
    ) {
        val attempts = queue.recordAttempt(block)
        if (attempts >= MAX_BLOCK_RETRIES) {
            fatal.compareAndSet(null, "block ${block.index} failed after $attempts attempts (last on $transport)")
            return
        }
        queue.requeue(block)
        val wait = if (retryAfterMs > 0L) retryAfterMs.coerceAtMost(5_000L) else backoffMs(attempts - 1)
        sleepInterruptible(wait)
    }

    /**
     * Double-checked idle test: between a worker's poll() and claim() the queue
     * briefly looks empty with nothing in flight, so confirm after a short wait
     * before letting a worker exit for good.
     */
    private fun allWorkDone(queue: BlockQueue): Boolean {
        if (!(queue.isEmpty() && queue.inFlightCount() == 0)) return false
        sleepInterruptible(100L)
        return queue.isEmpty() && queue.inFlightCount() == 0
    }

    /** Claim one of [limit] stream slots, if the governor currently allows one. */
    private fun tryEnter(activeCount: AtomicInteger, limit: AtomicInteger): Boolean {
        while (true) {
            val current = activeCount.get()
            if (current >= limit.get()) return false
            if (activeCount.compareAndSet(current, current + 1)) return true
        }
    }

    private fun backoffMs(attempt: Int): Long = minOf(500L * (1L shl attempt), 5_000L)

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

    private fun downloadBlockOnce(
        held: HeldTransport,
        block: Block,
        channel: FileChannel,
        sampler: ProgressSampler,
        request: DownloadRequest,
    ) {
        val range = "bytes=${block.start}-${block.endExclusive - 1}"
        val httpRequest = Request.Builder().url(request.url).header("Range", range).get().build()
        val call = held.client.newCall(httpRequest)
        activeCalls += call
        callsByTransport.computeIfAbsent(held.transport) { CopyOnWriteArraySet() } += call
        try {
            call.execute().use { response ->
                if (response.code != 206) {
                    throw HttpStatusException(
                        response.code,
                        response.header("Retry-After")?.toLongOrNull()?.times(1000) ?: 0L,
                    )
                }
                // Reusable 64 KiB buffer: avoids a fresh array + copy per chunk in the hot loop.
                val input = response.body.byteStream()
                val chunk = ByteArray(64 * 1024)
                var written = 0L
                while (true) {
                    val read = input.read(chunk)
                    if (read == -1) break
                    val byteBuffer = ByteBuffer.wrap(chunk, 0, read)
                    var offset = block.start + written
                    while (byteBuffer.hasRemaining()) {
                        val n = channel.write(byteBuffer, offset)
                        if (n <= 0) throw IOException("positional write returned $n")
                        offset += n
                        written += n
                        sampler.addBytes(held.transport, n.toLong())
                        if (held.transport == Transport.CELLULAR) addCellularBytes(n.toLong())
                    }
                    if (stopMode != StopMode.NONE) throw IOException("stopped")
                }
                if (written != block.size) {
                    throw IOException("short block ${block.index}: wrote $written of ${block.size}")
                }
            }
        } catch (e: IOException) {
            // A stall-refresh cancellation is not a link failure: the block goes
            // back to the queue for another path without burning an attempt.
            if (stopMode == StopMode.NONE && call.isCanceled() && held.transport in stalledTransports) {
                throw StallRefreshException(cause = e)
            }
            throw e
        } finally {
            callsByTransport[held.transport]?.remove(call)
            activeCalls -= call
        }
    }

    /** Cancel only this path's in-flight calls (stall refresh). */
    private fun cancelTransport(transport: Transport) {
        stalledTransports.add(transport)
        callsByTransport[transport]?.forEach { runCatching { it.cancel() } }
    }

    /**
     * Adaptive control tick: grow streams on paths where per-stream throughput
     * still holds, shrink them where it does not, and refresh a path that has
     * gone quiet while another path is still moving.
     */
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
        for (held in admitted) {
            val transport = held.transport
            val moved = movedByTransport[transport] ?: 0L
            if (moved > 0L) stalledTransports.remove(transport)
            val current = limits[transport]?.get() ?: continue
            val next = governors[transport]?.next(current, moved, windowMs) ?: current
            if (next != current) {
                Log.i(TAG, "streams $transport $current -> $next (${moved / 1024} KiB in ${windowMs}ms)")
            }
            limits[transport]?.set(next)
            val quiet = governors[transport]?.quietWindows() ?: 0
            // A dead path must not sit on blocks while another path could fetch
            // them; cancelling its calls makes those blocks return to the queue.
            // Also covers the drained-queue tail, where the stuck work is in flight.
            if (quiet >= STALL_WINDOWS && someoneMoved) {
                Log.i(TAG, "refresh stalled path $transport after $quiet quiet windows")
                cancelTransport(transport)
            }
        }
        // Nothing moved anywhere for a long while while work remains: fail
        // resumably instead of requeueing blocks forever.
        val workRemains = queue.queuedCount() > 0 || queue.inFlightCount() > 0
        if (someoneMoved || !workRemains) {
            globalQuiet.set(0)
        } else if (globalQuiet.incrementAndGet() >= GLOBAL_QUIET_WINDOWS) {
            fatal.compareAndSet(null, "no network progress for ${GLOBAL_QUIET_WINDOWS * GOVERNOR_INTERVAL_MS / 1000}s")
        }
    }

    private fun singleStreamFallback(
        request: DownloadRequest,
        helds: List<HeldTransport>,
        rangeChecks: Map<Transport, RangeCheckInfo>,
        sampler: ProgressSampler,
    ): DownloadResult {
        val staging = stagingFile(request.destFile)
        // A non-Range response cannot continue a chunked staging file: writing
        // it from byte 0 either duplicates data or destroys resumable progress.
        // Keep the staged bytes + manifest so a retry can resume properly.
        val manifestPath = manifestFile(request.destFile)
        if (manifestPath.exists() && staging.exists() && staging.length() > 0L) {
            val reason = "server gave no usable Range response; kept " +
                "${staging.length()} B of partial data — retry to resume"
            emitProgress(request, DownloadState.FAILED, 0L, sampler, 0, 0, reason)
            return DownloadResult(DownloadState.FAILED, staging, 0L, staging.length(), reason)
        }
        // Prefer a network that proved it can reach the origin (responded=true);
        // a DNS-dead Wi-Fi path must not shadow a working cellular path (BUG-13).
        val held = helds.firstOrNull {
            it.transport == Transport.WIFI && rangeChecks[it.transport]?.responded == true
        } ?: helds.firstOrNull { rangeChecks[it.transport]?.responded == true }
            ?: helds.firstOrNull { it.transport == Transport.WIFI } ?: helds.first()
        val total = rangeChecks[held.transport]?.totalBytes ?: -1L
        emitProgress(request, DownloadState.DOWNLOADING, total, sampler, 0, 0)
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
                        // Reusable 64 KiB buffer: no per-chunk array allocation.
                        val input = response.body.byteStream()
                        val chunk = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(chunk)
                            if (read == -1) break
                            raf.write(chunk, 0, read)
                            written += read.toLong()
                            sampler.addBytes(held.transport, read.toLong())
                            if (held.transport == Transport.CELLULAR) {
                                addCellularBytes(read.toLong())
                                if (cellularCapReached(request)) break
                            }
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
            activeCalls -= call
        }
        emitProgress(request, status, total, sampler, 0, 0, error)
        return when {
            stopMode == StopMode.NONE && held.transport == Transport.CELLULAR && cellularCapReached(request) -> {
                emitProgress(request, DownloadState.PAUSED, total, sampler, 0, 0, "daily cellular cap reached")
                DownloadResult(DownloadState.PAUSED, staging, total, written, null)
            }
            stopMode == StopMode.CANCEL -> DownloadResult(DownloadState.CANCELLED, staging, total, written, "cancelled")
            stopMode == StopMode.PAUSE -> DownloadResult(DownloadState.PAUSED, staging, total, written, null)
            status == DownloadState.FAILED -> DownloadResult(DownloadState.FAILED, staging, total, written, error)
            else -> {
                val published = publish(request, staging)
                if (published == null) {
                    // Same rule as the chunked path: never destroy bytes the user
                    // already paid for because the chosen folder failed.
                    val reason = "couldn't save to the chosen folder: $publishFailure"
                    emitProgress(request, DownloadState.FAILED, total, sampler, 0, 0, reason)
                    DownloadResult(DownloadState.FAILED, staging, total, written, reason)
                } else {
                    emitProgress(request, DownloadState.COMPLETE, total, sampler, 0, 0)
                    DownloadResult(DownloadState.COMPLETE, request.destFile, total, written, null, published)
                }
            }
        }
    }

    private fun emitProgress(
        request: DownloadRequest,
        state: DownloadState,
        total: Long,
        sampler: ProgressSampler,
        doneBlocks: Int,
        totalBlocks: Int,
        error: String? = null,
    ) {
        runCatching { request.onProgress(sampler.snapshot(state, total, doneBlocks, totalBlocks, error)) }
    }

    // ---------- publish ----------

    /** Why the last [publish] returned null; only read immediately after a null. */
    private var publishFailure: String = "unknown error"

    /**
     * Publish the finished staging file and, on success, delete staging.
     *
     * Null means the download cannot be reported as complete. With no folder
     * chosen the pre-existing MediaStore path runs and its rename fallback
     * still applies; with a folder chosen a failure keeps staging intact so the
     * user can retry instead of losing the transfer.
     */
    private fun publish(request: DownloadRequest, staging: File): android.net.Uri? {
        val treeUri = request.destTreeUri
        if (treeUri != null) {
            // Pass the tree this run started with, not whatever Settings holds now.
            when (val outcome = DownloadFolder.publish(context, treeUri, staging, request.destFile.name)) {
                is DownloadFolder.Outcome.Published -> {
                    staging.delete()
                    return outcome.uri
                }
                is DownloadFolder.Outcome.Failed -> {
                    publishFailure = outcome.reason
                    return null
                }
            }
        }
        val publishedUri = publishToDownloads(request, staging)
        if (publishedUri == null) {
            if (request.destFile.exists()) request.destFile.delete()
            check(staging.renameTo(request.destFile)) { "rename staging -> destination failed" }
        }
        return publishedUri
    }

    /** Copy staging into public Downloads/DualNet via MediaStore. Null on any failure (caller falls back to rename). */
    private fun publishToDownloads(request: DownloadRequest, staging: File): android.net.Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val resolver = context.contentResolver
            val relativePath = Environment.DIRECTORY_DOWNLOADS + "/DualNet/"
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, request.destFile.name)
                put(
                    MediaStore.Downloads.MIME_TYPE,
                    URLConnection.guessContentTypeFromName(request.destFile.name) ?: "application/octet-stream",
                )
                put(MediaStore.Downloads.RELATIVE_PATH, relativePath)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            // Replacing the earlier copy of the same file must not leave
            // "name (1).ext" duplicates behind, which is what MediaProvider does
            // when a second row is inserted for the same name + folder.
            val existing = findExistingDownload(resolver, request.destFile.name, relativePath)
            val uri = if (existing != null) {
                resolver.update(existing, values, null, null)
                existing
            } else {
                resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            } ?: return null
            // "wt" truncates: without it a shorter replacement of a same-named
            // larger file would keep the old trailing bytes.
            val copied = resolver.openOutputStream(uri, "wt")?.use { out ->
                staging.inputStream().use { input -> input.copyTo(out) }
            }
            if (copied == null) {
                // Delete only a row this attempt inserted. A row handed back by
                // findExistingDownload belongs to an earlier download, and
                // removing it would destroy a file the user already has.
                if (existing == null) runCatching { resolver.delete(uri, null, null) }
                return null
            }
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            staging.delete()
            uri
        } catch (_: Exception) {
            null
        }
    }

    private fun findExistingDownload(
        resolver: android.content.ContentResolver,
        name: String,
        relativePath: String,
    ): android.net.Uri? {
        // MediaStore.Downloads exists from Q; callers already gate on it, but the
        // guard has to be local for lint/API checks to see it.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return runCatching {
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val selection = "${MediaStore.Downloads.DISPLAY_NAME}=? AND ${MediaStore.Downloads.RELATIVE_PATH}=?"
        resolver.query(collection, arrayOf(MediaStore.Downloads._ID), selection, arrayOf(name, relativePath), null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    android.content.ContentUris.withAppendedId(collection, cursor.getLong(0))
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    // ---------- resume helpers ----------

    private fun loadResumeManifest(
        request: DownloadRequest,
        canonical: RangeCheckInfo,
        total: Long,
        blockSize: Long,
        blockCount: Int,
        rangeHeld: HeldTransport,
        staging: File,
    ): DownloadManifest? {
        val manifestPath = manifestFile(request.destFile)
        if (!manifestPath.exists() || !staging.exists() || staging.length() <= 0L) return null
        val parsed = runCatching { DownloadManifest.parse(manifestPath.readText()) }.getOrNull() ?: return null
        if (parsed.url != request.url || parsed.totalBytes != total || parsed.blockSize != blockSize) return null
        if (parsed.completed.size != blockCount) return null
        // The staged file must actually cover every block the manifest claims:
        // a truncated staging file (e.g. after a failed single-stream fallback)
        // would otherwise resume with zero-filled holes and publish corruption.
        if (staging.length() < parsed.claimedEndOffset()) return null
        val etagConflict = parsed.etag != null && canonical.etag != null && parsed.etag != canonical.etag
        if (etagConflict) return null // changed content: restart cleanly (design policy)
        // Sample-compare first completed block when validators are absent on either side.
        val firstDoneIndex = parsed.completed.indexOfFirst { it }
        if (firstDoneIndex >= 0 && (parsed.etag == null || canonical.etag == null)) {
            val blockStart = firstDoneIndex * blockSize
            val blockEnd = minOf(blockStart + blockSize, total)
            if (!sampleMatches(rangeHeld, request.url, staging, blockStart, minOf(blockStart + 16_384L, blockEnd))) {
                return null
            }
        }
        return parsed
    }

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
            val httpRequest = Request.Builder().url(url)
                .header("Range", "bytes=$start-${endExclusive - 1}").get().build()
            val call = held.client.newCall(httpRequest)
            activeCalls += call
            try {
                call.execute().use { response ->
                    if (response.code != 206) return false
                    val fromNet = response.body.source().readByteArray()
                    fromNet.contentEquals(onDisk)
                }
            } finally {
                activeCalls -= call
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun saveManifest(path: File, manifest: DownloadManifest) {
        val tmp = File(path.parentFile, path.name + ".tmp")
        tmp.writeText(manifest.serialize())
        tmp.renameTo(path)
    }

    // ---------- cellular daily cap ----------

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun usageFile(): File =
        File(context.getExternalFilesDir(null), "engine/cellular-usage.properties")

    private fun loadUsageIfNeeded() {
        synchronized(usageLock) {
            val today = todayKey()
            if (usageDate == today) return
            var loaded = 0L
            val f = usageFile()
            if (f.exists()) {
                var fileDate: String? = null
                for (line in f.readLines()) {
                    val parts = line.split("=", limit = 2)
                    if (parts.size != 2) continue
                    if (parts[0] == "date") fileDate = parts[1]
                    if (parts[0] == "bytes") loaded = parts[1].toLongOrNull() ?: 0L
                }
                if (fileDate != today) loaded = 0L
            }
            usageDate = today
            usageBytes = loaded
        }
    }

    private fun addCellularBytes(n: Long) {
        synchronized(usageLock) {
            loadUsageIfNeeded()
            usageBytes += n
        }
    }

    private fun persistUsage() {
        synchronized(usageLock) {
            loadUsageIfNeeded()
            runCatching {
                val f = usageFile()
                f.parentFile?.mkdirs()
                f.writeText("date=$usageDate\nbytes=$usageBytes\n")
            }
        }
    }

    private fun cellularCapReached(request: DownloadRequest): Boolean {
        loadUsageIfNeeded()
        return synchronized(usageLock) { usageBytes >= request.dailyCellularCapBytes }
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

    /**remains available for callers/tests that need handle ids of held transports. */
    @Suppress("unused")
    private fun transportHandle(held: HeldTransport): Long = held.held.network.handleId()

    /** Thread-safe byte counters + 2 Hz speed sampling. */
    private inner class ProgressSampler(private val request: DownloadRequest) {
        private val startedAtMs = SystemClock.elapsedRealtime()
        private val transferStartedAtMs = AtomicLong(0L)
        private val byTransport = ConcurrentHashMap<Transport, AtomicLong>()
        private val resumedBase = AtomicLong(0L)
        private val sampleLock = Any()
        private var lastAtMs = SystemClock.elapsedRealtime()
        private var lastByTransport: Map<Transport, Long> = emptyMap()
        private var lastTotal = 0L

        fun seedResumed(bytes: Long) {
            resumedBase.set(bytes)
        }

        fun addBytes(transport: Transport, n: Long) {
            transferStartedAtMs.compareAndSet(0L, SystemClock.elapsedRealtime())
            byTransport.computeIfAbsent(transport) { AtomicLong(0L) }.addAndGet(n)
        }

        /** Per-path byte totals, for the stream governor's window deltas. */
        fun bytesSnapshot(): Map<Transport, Long> = byTransport.mapValues { it.value.get() }

        fun totalBytes(): Long = resumedBase.get() + byTransport.values.sumOf { it.get() }

        private var smoothedCombined: Long = 0L
        private val smoothedByTransport = mutableMapOf<Transport, Long>()

        fun snapshot(
            state: DownloadState,
            total: Long,
            doneBlocks: Int,
            totalBlocks: Int,
            error: String?,
        ): DownloadProgress {
            val now = SystemClock.elapsedRealtime()
            val current = byTransport.mapValues { it.value.get() }
            val totalNow = totalBytes()
            var speeds: Map<Transport, Long> = emptyMap()
            var combined = 0L
            synchronized(sampleLock) {
                val dt = (now - lastAtMs).coerceAtLeast(1L)
                // EMA smoothing (alpha 0.35): raw 500 ms deltas swing wildly with
                // radio rate adaptation and chunk bursts; display must be stable.
                val instant = current.mapValues { (transport, value) ->
                    val prev = lastByTransport[transport] ?: value
                    ((value - prev).coerceAtLeast(0L) * 1000L / dt)
                }
                speeds = instant.mapValues { (transport, value) ->
                    val prevSmoothed = smoothedByTransport[transport] ?: value
                    val smoothed = (prevSmoothed * 0.65 + value * 0.35).toLong()
                    smoothedByTransport[transport] = smoothed
                    smoothed
                }
                val instantCombined = ((totalNow - lastTotal).coerceAtLeast(0L) * 1000L / dt)
                combined = (smoothedCombined * 0.65 + instantCombined * 0.35).toLong()
                smoothedCombined = combined
                lastAtMs = now
                lastByTransport = current
                lastTotal = totalNow
            }
            return DownloadProgress(
                state = state,
                totalBytes = total,
                downloadedBytes = totalNow,
                bytesByTransport = current,
                speedBpsByTransport = speeds,
                combinedSpeedBps = combined,
                completedBlocks = doneBlocks,
                totalBlocks = totalBlocks,
                elapsedMs = (now - startedAtMs).coerceAtLeast(0L),
                transferElapsedMs = transferStartedAtMs.get()
                    .takeIf { it > 0L }?.let { (now - it).coerceAtLeast(0L) } ?: 0L,
                sessionBytes = (totalNow - resumedBase.get()).coerceAtLeast(0L),
                error = error,
            )
        }
    }
}

/**
 * Internal signal that a call was cancelled by stall refresh (a path went quiet
 * while others progressed), not by a genuine link failure. The block goes back
 * to the queue without burning a retry attempt.
 */
private class StallRefreshException(cause: IOException) : IOException(cause)
