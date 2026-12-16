package dev.dualnet.engine

import dev.dualnet.core.network.Transport

/**
 * Per-wire and combined speed from byte counters (pure, JVM-testable).
 *
 * Caller passes the clock, so the resumed-run baseline (BUG-26) can be proven
 * without a device: the first sample after [seedResumed] must read zero, not
 * "every resumed byte arrived in the last window".
 */
class SpeedSampler(/** EMA weight for the newest window; 0.35 keeps the display steady. */
    private val alpha: Double = 0.35,
) {
    private var lastAtMs = -1L
    private var lastByTransport: Map<Transport, Long> = emptyMap()
    private var lastTotal = 0L
    private var smoothedCombined = 0.0
    private var combinedPrimed = false
    private val smoothedByTransport = mutableMapOf<Transport, Double>()

    /** A resumed run already has [bytes] on disk: count them as the baseline. */
    fun seedResumed(bytes: Long) {
        lastTotal = bytes
    }

    /** @return per-transport speeds and the combined speed, in bytes/second. */
    fun sample(nowMs: Long, current: Map<Transport, Long>, totalNow: Long): Sample {
        if (lastAtMs < 0L) {
            // First call only establishes the baseline: no window has elapsed yet.
            lastAtMs = nowMs
            lastByTransport = current
            lastTotal = totalNow
            return Sample(current.keys.associateWith { 0L }, 0L)
        }
        val dt = (nowMs - lastAtMs).coerceAtLeast(1L)
        val instant = current.mapValues { (transport, value) ->
            val prev = lastByTransport[transport] ?: value
            (value - prev).coerceAtLeast(0L) * 1000.0 / dt
        }
        val speeds = current.keys.associateWith { transport ->
            val prev = smoothedByTransport[transport] ?: (instant[transport] ?: 0.0)
            val next = prev * (1 - alpha) + (instant[transport] ?: 0.0) * alpha
            smoothedByTransport[transport] = next
            next.toLong()
        }
        val instantCombined = (totalNow - lastTotal).coerceAtLeast(0L) * 1000.0 / dt
        // Prime on the first real window, exactly like the per-radio values, so
        // combined == sum(radios) from the first sample instead of being damped
        // to alpha while the radios are not.
        smoothedCombined = if (combinedPrimed) {
            smoothedCombined * (1 - alpha) + instantCombined * alpha
        } else {
            combinedPrimed = true
            instantCombined
        }
        lastAtMs = nowMs
        lastByTransport = current
        lastTotal = totalNow
        return Sample(speeds, smoothedCombined.toLong())
    }

    data class Sample(val byTransport: Map<Transport, Long>, val combined: Long)
}
