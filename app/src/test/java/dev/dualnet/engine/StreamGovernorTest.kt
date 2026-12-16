package dev.dualnet.engine

import org.junit.Test
import org.junit.Assert.*

class StreamGovernorTest {

    private fun governor(min: Int = 1, maxStreams: Int = 4) = StreamGovernor(minStreams = min, maxStreams = maxStreams)

    @Test
    fun `grows while per-stream throughput holds`() {
        val g = governor(maxStreams = 4)
        // 100 ms at 1 stream = 1000 bytes/ms/stream.
        var s = g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        assertEquals(2, s)
        // 2 streams still delivering 1000 bytes/ms/stream.
        s = g.next(currentStreams = 2, bytes = 200_000L, windowMs = 100L)
        assertEquals(3, s)
        // 3 streams still delivering 1000 bytes/ms/stream.
        s = g.next(currentStreams = 3, bytes = 300_000L, windowMs = 100L)
        assertEquals(4, s)
        // Already at max; stays.
        s = g.next(currentStreams = 4, bytes = 400_000L, windowMs = 100L)
        assertEquals(4, s)
    }

    @Test
    fun `reverts when per-stream throughput drops after growth`() {
        val g = governor(maxStreams = 4)
        // 1 stream → 2 streams.
        g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        // 2 streams but only 100k total (50k/stream) — half of previous per-stream.
        val s = g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        assertEquals(1, s)
        assertTrue(g.isSaturated())
    }

    @Test
    fun `shrinks on zero bytes (stall refresh)`() {
        val g = governor(min = 1, maxStreams = 4)
        g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        val s = g.next(currentStreams = 2, bytes = 0L, windowMs = 100L)
        assertEquals(1, s)
        assertEquals(1, g.quietWindows())
    }

    @Test
    fun `quiet windows accumulate until the path is refreshed`() {
        val g = governor(min = 1, maxStreams = 4)
        g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        repeat(3) { g.next(currentStreams = 1, bytes = 0L, windowMs = 100L) }
        assertEquals(3, g.quietWindows())

        // The caller refreshed this path's calls: the count restarts, so the
        // next quiet window is the first one again (no refresh/log every tick).
        g.onRefreshed(currentStreams = 1)
        assertEquals(0, g.quietWindows())
        g.next(currentStreams = 1, bytes = 0L, windowMs = 100L)
        assertEquals(1, g.quietWindows())
    }

    @Test
    fun `does not grow while saturated`() {
        val g = governor(maxStreams = 4)
        // Grow to 2.
        g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        // Revert (efficiency drop): 2 streams is this path's ceiling.
        g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        // Efficiency holds at 1 stream: the saturated flag clears, but the path
        // stays at 1 instead of immediately re-growing into the level that just
        // failed (that immediate re-grow was the 2 -> 1 oscillation).
        val s = g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        assertEquals(1, s)
        assertFalse(g.isSaturated())
    }

    @Test
    fun `settles at the ceiling instead of re-growing into a saturated level`() {
        val g = governor(maxStreams = 4)
        // 1 → 2 (healthy).
        assertEquals(2, g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L))
        // 2 streams at half the per-stream rate: 2 is the real ceiling.
        assertEquals(1, g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L))
        // Healthy at 1 for a short while: no re-grow, so no 2 → 1 oscillation.
        repeat(3) {
            assertEquals(1, g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L))
        }
        // Sustained health re-probes one level after REPROBE_WINDOWS windows.
        val reProbes = (1..10).map { g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L) }
        assertTrue("expected one re-probe to 2, got $reProbes", reProbes.contains(2))
        // The re-probe fails again: the ceiling drops straight back, and the
        // path does not try 3 while 2 is known bad.
        assertEquals(1, g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L))
        assertTrue(g.isSaturated())
    }

    @Test
    fun `clamps to min and max`() {
        val g = governor(min = 1, maxStreams = 3)
        var s = g.next(currentStreams = 1, bytes = 0L, windowMs = 100L)
        assertEquals(1, s)
        // Force max.
        g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        g.next(currentStreams = 2, bytes = 200_000L, windowMs = 100L)
        s = g.next(currentStreams = 3, bytes = 300_000L, windowMs = 100L)
        assertEquals(3, s)
    }
}

class BlockQueueTest {

    private val blocks = listOf(
        Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024),
        Block(index = 1, start = 8L * 1024 * 1024, endExclusive = 16L * 1024 * 1024),
        Block(index = 2, start = 16L * 1024 * 1024, endExclusive = 24L * 1024 * 1024),
    )

    @Test
    fun `poll returns blocks in order`() {
        val q = BlockQueue(blocks)
        assertEquals(0, q.poll()!!.index)
        assertEquals(1, q.poll()!!.index)
        assertEquals(2, q.poll()!!.index)
        assertNull(q.poll())
    }

    @Test
    fun `requeue puts block back for another worker`() {
        val q = BlockQueue(blocks)
        val b = q.poll()!!
        q.requeue(b)
        // Requeue offers at the tail, so drain everything and check the block
        // is handed out again (to any worker, possibly on another network).
        val drained = generateSequence { q.poll() }.map { it.index }.toList()
        assertTrue(drained.contains(b.index))
        assertEquals(3, drained.size)
    }

    @Test
    fun `requeue skips already-completed blocks`() {
        val q = BlockQueue(blocks)
        val b = q.poll()!!
        q.markCompleted(b)
        q.requeue(b)
        // The completed block must not be offered again; the rest still drain.
        val drained = generateSequence { q.poll() }.map { it.index }.toList()
        assertFalse(drained.contains(b.index))
        assertEquals(2, drained.size)
    }

    @Test
    fun `attempt accounting accumulates across workers`() {
        val q = BlockQueue(blocks)
        val b = blocks[0]
        assertEquals(0, q.attemptCount(b))
        assertEquals(1, q.recordAttempt(b))
        assertEquals(2, q.recordAttempt(b))
    }

    @Test
    fun `markCompleted is idempotent`() {
        val q = BlockQueue(blocks)
        val b = blocks[0]
        assertTrue(q.markCompleted(b))
        assertFalse(q.markCompleted(b))
        assertTrue(q.isCompleted(b))
    }

    @Test
    fun `hedge gives one duplicate per block`() {
        val q = BlockQueue(blocks)
        // Drain the queue so only in-flight work remains (hedging is tail-only).
        q.poll(); q.poll(); q.poll()
        q.claim(blocks[0])
        val hedge1 = q.claimHedge()
        assertNotNull(hedge1)
        assertEquals(0, hedge1!!.index)
        // Second call must not return the same block again.
        val hedge2 = q.claimHedge()
        assertNull(hedge2)
    }

    @Test
    fun `hedge refuses when queue has real work`() {
        val q = BlockQueue(blocks)
        q.claim(blocks[0])
        assertNull(q.claimHedge()) // queue not empty
    }

    @Test
    fun `inFlightCount tracks claim and release`() {
        val q = BlockQueue(blocks)
        assertEquals(0, q.inFlightCount())
        q.claim(blocks[0])
        assertEquals(1, q.inFlightCount())
        q.release(blocks[0])
        assertEquals(0, q.inFlightCount())
    }
}
