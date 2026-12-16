package dev.dualnet.engine

/**
 * Adaptive per-network stream controller (pure, JVM-testable).
 *
 * Adding streams only helps while per-stream throughput holds: once one more
 * stream cuts per-stream throughput, the path is saturated and the extra
 * stream just adds contention, memory and context switches. So the governor
 * grows additively while efficiency holds, reverts and marks the path
 * saturated when it drops, and shrinks when a path stalls (stall refresh).
 */
class StreamGovernor(
    private val minStreams: Int = 1,
    private val maxStreams: Int = 4,
) {
    private var lastPerStreamPerMs = 0.0
    private var lastStreams = 0
    private var saturated = false
    private var stallWindows = 0

    /**
     * Next stream count for one network, given what it moved in the last window.
     *
     * @param currentStreams streams allowed during that window
     * @param bytes bytes that network transferred in the window
     * @param windowMs window length in milliseconds
     */
    fun next(currentStreams: Int, bytes: Long, windowMs: Long): Int {
        require(windowMs > 0L) { "windowMs must be > 0" }
        val streams = currentStreams.coerceIn(minStreams, maxStreams)
        if (bytes <= 0L) {
            // Nothing moved: give the path fewer streams (and let the caller
            // treat repeated quiet windows as a stall to refresh).
            stallWindows++
            lastStreams = streams
            return maxOf(minStreams, streams - 1)
        }
        stallWindows = 0
        val perStream = bytes.toDouble() / windowMs.toDouble() / streams.toDouble()
        val grew = lastStreams > 0 && streams > lastStreams
        val efficiency = if (lastPerStreamPerMs > 0.0) perStream / lastPerStreamPerMs else 1.0
        val result = when {
            grew && efficiency < 0.85 -> {
                // The last extra stream cost more than it gained: back it out.
                saturated = true
                maxOf(minStreams, streams - 1)
            }
            efficiency >= 0.95 -> {
                // Path is healthy again; clear the saturated flag so growth can resume.
                saturated = false
                if (streams < maxStreams) streams + 1 else streams
            }
            else -> streams
        }
        lastPerStreamPerMs = perStream
        lastStreams = streams
        return result
    }

    /**
     * Called after the caller refreshed this path's stalled calls, so the quiet
     * count restarts instead of re-triggering a refresh on every tick.
     */
    fun onRefreshed(currentStreams: Int) {
        stallWindows = 0
        lastStreams = currentStreams
    }

    fun isSaturated(): Boolean = saturated
    fun quietWindows(): Int = stallWindows
}
