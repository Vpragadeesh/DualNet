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
    private var lastTotalPerMs = 0.0
    private var lastStreams = 0
    private var saturated = false
    private var stallWindows = 0

    /**
     * Highest stream count that has not yet proved saturated. Growth stops here,
     * so a path settles at its real ceiling instead of re-growing into a level
     * that was already shown to hurt.
     */
    private var ceiling = maxStreams

    /** Consecutive healthy windows at [ceiling]; a long streak re-probes one level. */
    private var healthyAtCeiling = 0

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
            // Nothing moved: give the path fewer streams and clear the old
            // throughput baseline so recovery re-baselines cleanly.
            stallWindows++
            lastPerStreamPerMs = 0.0
            lastTotalPerMs = 0.0
            lastStreams = streams
            return maxOf(minStreams, streams - 1)
        }
        stallWindows = 0
        val totalPerMs = bytes.toDouble() / windowMs.toDouble()
        val perStream = totalPerMs / streams.toDouble()
        val grew = lastStreams > 0 && streams > lastStreams
        val efficiency = if (lastPerStreamPerMs > 0.0) perStream / lastPerStreamPerMs else 1.0
        val totalGain = if (lastTotalPerMs > 0.0) totalPerMs / lastTotalPerMs else 1.0
        val result = when {
            // Require at least +10% total throughput gain when adding streams:
            // going 1 -> 2 streams with +65% total bandwidth is a clear win
            // even though per-stream bandwidth drops to 82.5%.
            grew && totalGain < 1.10 && efficiency < 0.85 -> {
                saturated = true
                ceiling = maxOf(minStreams, streams - 1)
                maxOf(minStreams, streams - 1)
            }
            efficiency >= 0.95 || (grew && totalGain >= 1.10) -> {
                saturated = false
                if (streams < ceiling) {
                    streams + 1
                } else {
                    healthyAtCeiling++
                    if (healthyAtCeiling >= REPROBE_WINDOWS && ceiling < maxStreams) {
                        healthyAtCeiling = 0
                        ceiling += 1
                        streams + 1
                    } else {
                        streams
                    }
                }
            }
            else -> streams
        }
        lastPerStreamPerMs = perStream
        lastTotalPerMs = totalPerMs
        lastStreams = streams
        return result
    }

    /**
     * Called after the caller refreshed this path's stalled calls, so the quiet
     * count restarts instead of re-triggering a refresh on every tick.
     */
    fun onRefreshed(currentStreams: Int) {
        stallWindows = 0
        lastPerStreamPerMs = 0.0
        lastTotalPerMs = 0.0
        lastStreams = currentStreams
    }

    /** Back off stream ceiling and reset throughput baseline after server 429/503 throttling. */
    fun onRateLimited(currentStreams: Int): Int {
        val reduced = maxOf(minStreams, currentStreams / 2).let {
            if (it == currentStreams && currentStreams > minStreams) currentStreams - 1 else it
        }
        saturated = true
        ceiling = reduced
        healthyAtCeiling = 0
        onRefreshed(reduced)
        return reduced
    }

    fun isSaturated(): Boolean = saturated
    fun quietWindows(): Int = stallWindows

    companion object {
        /** Healthy windows at the ceiling before one level is re-probed (~20 s). */
        private const val REPROBE_WINDOWS = 10
    }
}
