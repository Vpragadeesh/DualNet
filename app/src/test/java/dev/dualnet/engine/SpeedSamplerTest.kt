package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import org.junit.Test
import org.junit.Assert.*

class SpeedSamplerTest {

    private val wifi = Transport.WIFI
    private val cell = Transport.CELLULAR

    @Test
    fun `resumed run does not report the resumed bytes as fresh speed`() {
        val s = SpeedSampler()
        s.seedResumed(100L * 1024 * 1024) // 100 MiB already on disk
        // First sample establishes the baseline.
        assertEquals(0L, s.sample(0L, mapOf(wifi to 0L), 100L * 1024 * 1024).combined)
        // Half a second later 2 MiB actually arrived: ~4 MiB/s, not 200 MiB/s.
        val next = s.sample(500L, mapOf(wifi to 2L * 1024 * 1024), 102L * 1024 * 1024)
        assertEquals(4L * 1024 * 1024, next.combined)
    }

    @Test
    fun `per radio speeds split the combined total`() {
        val s = SpeedSampler()
        s.seedResumed(0L)
        s.sample(0L, mapOf(wifi to 0L, cell to 0L), 0L)
        val next = s.sample(
            1000L,
            mapOf(wifi to 1_000_000L, cell to 3_000_000L),
            4_000_000L,
        )
        assertEquals(1_000_000L, next.byTransport[wifi])
        assertEquals(3_000_000L, next.byTransport[cell])
        // Per-radio figures sum to the combined figure when both move.
        assertEquals(next.combined, next.byTransport.values.sum())
    }

    @Test
    fun `a counter reset does not produce a negative speed`() {
        val s = SpeedSampler()
        s.sample(0L, mapOf(wifi to 5_000_000L), 5_000_000L)
        // Worker restarted and its counter went back to zero.
        val next = s.sample(500L, mapOf(wifi to 0L), 0L)
        assertEquals(0L, next.combined)
        assertEquals(0L, next.byTransport[wifi])
    }

    @Test
    fun `smoothed speed converges on a steady rate`() {
        val s = SpeedSampler()
        s.sample(0L, mapOf(wifi to 0L), 0L)
        var last = 0L
        for (i in 1..20) {
            val bytes = i * 1_000_000L // +1 MB per 500 ms window = 2 MB/s
            last = s.sample(i * 500L, mapOf(wifi to bytes), bytes).combined
        }
        assertTrue("expected ~2 MB/s, got $last", last in 1_950_000L..2_050_000L)
    }
}
