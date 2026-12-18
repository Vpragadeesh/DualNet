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
    fun `keeps extra stream when total throughput grows meaningfully despite per-stream dip`() {
        val g = governor(min = 1, maxStreams = 4)
        // 1 stream = 100k
        assertEquals(2, g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L))
        // 2 streams = 165k total (+65% total gain, 82.5k/stream): must NOT falsely revert to 1.
        assertEquals(3, g.next(currentStreams = 2, bytes = 165_000L, windowMs = 100L))
        assertFalse(g.isSaturated())
    }

    @Test
    fun `post-stall recovery re-baselines instead of comparing against pre-stall rate`() {
        val g = governor(min = 1, maxStreams = 4)
        g.next(currentStreams = 2, bytes = 400_000L, windowMs = 100L)
        // Path stalls for one window -> drops to 1 stream.
        assertEquals(1, g.next(currentStreams = 2, bytes = 0L, windowMs = 100L))
        // First recovered window at 1 stream establishes fresh baseline and grows immediately.
        assertEquals(2, g.next(currentStreams = 1, bytes = 120_000L, windowMs = 100L))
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

    @Test
    fun `onRateLimited halves streams and caps ceiling`() {
        val g = governor(min = 1, maxStreams = 4)
        assertEquals(2, g.onRateLimited(currentStreams = 4))
        assertTrue(g.isSaturated())
        // Re-establishing healthy baseline at 2 stays at 2 instead of jumping immediately back to 4.
        assertEquals(2, g.next(currentStreams = 2, bytes = 200_000L, windowMs = 100L))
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

    @Test
    fun `pollAndClaim avoids failed transport when other blocks exist and falls back otherwise`() {
        val q = BlockQueue(blocks)
        q.markFailedOn(blocks[0], dev.dualnet.core.network.Transport.WIFI)
        // WIFI skips block 0 and claims block 1 instead.
        val picked = q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = true, nowMs = 100L)
        assertEquals(1, picked!!.index)
        assertEquals(1, q.inFlightCount())
        // Drain block 2 as well; now only avoided block 0 remains, so WIFI still gets it.
        assertEquals(2, q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = true)!!.index)
        assertEquals(0, q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = true)!!.index)
    }

    @Test
    fun `frontier advances monotonically and survives requeue`() {
        val q = BlockQueue(blocks)
        val b = q.pollAndClaim(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false)!!
        assertEquals(0L, q.frontier(b))
        q.advanceFrontier(b, 0L, 4_000_000L)
        assertEquals(4_000_000L, q.frontier(b))
        // Non-contiguous write beyond frontier must not create a hole.
        q.advanceFrontier(b, 5_000_000L, 6_000_000L)
        assertEquals(4_000_000L, q.frontier(b))
        q.release(b)
        q.requeue(b)
        assertEquals(4_000_000L, q.frontier(b))
    }

    @Test
    fun `gated hedge respects minimum age and remaining bytes`() {
        val q = BlockQueue(blocks)
        q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)
        q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)
        q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)
        // Too many in flight (3 > 2).
        assertNull(q.claimHedge(nowMs = 5_000L, minAgeMs = 2_000L, minRemainingBytes = 1_000L))
        q.release(blocks[2])
        q.markCompleted(blocks[2])
        // Too young (only 500 ms elapsed).
        assertNull(q.claimHedge(nowMs = 1_500L, minAgeMs = 2_000L, minRemainingBytes = 1_000L))
        // Old enough and enough remaining -> hedge allowed.
        val h = q.claimHedge(nowMs = 3_500L, minAgeMs = 2_000L, minRemainingBytes = 1_000L)
        assertNotNull(h)
        assertEquals(0, h!!.index)
    }

    @Test
    fun `resetConsecutiveAttempts clears streak while preserving totalFailureCount`() {
        val q = BlockQueue(blocks)
        val b = blocks[0]
        assertEquals(1, q.recordAttempt(b))
        assertEquals(2, q.recordAttempt(b))
        q.resetConsecutiveAttempts(b)
        assertEquals(0, q.attemptCount(b))
        assertEquals(2, q.totalFailureCount(b))
        assertEquals(1, q.recordAttempt(b))
        assertEquals(3, q.totalFailureCount(b))
    }

    @Test
    fun `claimWork dynamically splits remaining tail and joins ahead segments on completion`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        assertEquals(LeaseKind.PRIMARY, primary.kind)
        assertEquals(0L, primary.startOffset)
        assertEquals(8L * 1024 * 1024, primary.endLimit.get())

        // Primary wrote first 2 MiB; 6 MiB left -> free Cellular stream splits back half cleanly.
        q.recordLeaseWrite(primary, 0L, 2L * 1024 * 1024)
        val split = q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 1_100L)!!
        assertEquals(LeaseKind.SPLIT, split.kind)
        assertEquals(5L * 1024 * 1024, split.startOffset)
        assertEquals(8L * 1024 * 1024, split.endLimit.get())
        // Primary's upper limit was pulled back to split.startOffset -> zero duplicate bytes.
        assertEquals(5L * 1024 * 1024, primary.endLimit.get())

        // Split finishes [5 MiB, 8 MiB) FIRST -> frontier is still at 2 MiB until primary catches up.
        assertFalse(q.finishSegment(split, 8L * 1024 * 1024))
        q.releaseLease(split, requeueIfUncovered = false)
        assertEquals(2L * 1024 * 1024, q.frontier(single[0]))

        // Primary finishes up to its shortened boundary 5 MiB -> joins [5 MiB, 8 MiB) automatically -> done!
        assertTrue(q.finishSegment(primary, 5L * 1024 * 1024))
        q.releaseLease(primary, requeueIfUncovered = false)
        assertTrue(q.markCompleted(single[0]))
        assertEquals(8L * 1024 * 1024, q.frontier(single[0]))
    }

    @Test
    fun `claimWork recovers uncovered gap when split fails partway`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        q.recordLeaseWrite(primary, 0L, 2L * 1024 * 1024)
        val split = q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 1_100L)!!
        assertEquals(5L * 1024 * 1024, split.startOffset)

        // Split dropped after writing 1 MiB -> partial segment [5 MiB, 6 MiB) saved, [6 MiB, 8 MiB) becomes GAP.
        assertFalse(q.finishSegment(split, 6L * 1024 * 1024))
        q.releaseLease(split, requeueIfUncovered = true)

        val gap = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_200L)!!
        assertEquals(LeaseKind.GAP, gap.kind)
        assertEquals(6L * 1024 * 1024, gap.startOffset)
        assertEquals(8L * 1024 * 1024, gap.endLimit.get())
    }

    @Test
    fun `claimWork does not re-issue split range or complete block early when primary finishes first`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        q.recordLeaseWrite(primary, 0L, 2L * 1024 * 1024)
        val split = q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 1_100L)!!
        assertEquals(LeaseKind.SPLIT, split.kind)
        assertEquals(5L * 1024 * 1024, split.startOffset)

        // Primary finishes its shortened [0, 5 MiB) range BEFORE split finishes [5 MiB, 8 MiB).
        assertFalse(q.finishSegment(primary, 5L * 1024 * 1024))
        q.releaseLease(primary, requeueIfUncovered = true)

        // Another free worker (with splitting disallowed for this probe) must NOT receive a
        // PRIMARY or GAP lease overlapping [5 MiB, 8 MiB) while split is active.
        assertNull(
            q.claimWork(
                dev.dualnet.core.network.Transport.WIFI,
                preferAvoid = false,
                nowMs = 1_200L,
                minSplitBytes = 4L * 1024 * 1024,
            ),
        )
        assertFalse(q.isCompleted(single[0]))

        // Split finishes [5 MiB, 8 MiB) -> joins cleanly -> markCompleted returns true for manifest persistence.
        assertTrue(q.finishSegment(split, 8L * 1024 * 1024))
        q.releaseLease(split, requeueIfUncovered = false)
        assertTrue(q.markCompleted(single[0]))
        assertEquals(8L * 1024 * 1024, q.frontier(single[0]))
    }

    @Test
    fun `hedge failure while primary active leaves markCompleted returning true for primary`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 512L * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        // Queue is empty -> cellular claims a hedge on the same block.
        val hedge = q.claimWork(
            transport = dev.dualnet.core.network.Transport.CELLULAR,
            preferAvoid = false,
            nowMs = 4_000L,
            minSplitBytes = 256L * 1024,
            maxHedgeInFlight = 2,
            hedgeMinAgeMs = 2_000L,
            hedgeMinRemainingBytes = 256L * 1024,
        )!!
        assertEquals(LeaseKind.HEDGE, hedge.kind)

        // Hedge fails; releasing with requeueIfUncovered = true must NOT interfere with primary finishing.
        q.releaseLease(hedge, requeueIfUncovered = true)

        // Another worker probing must not steal primary's already-covered frontier [0, 512 KiB).
        assertNull(q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 4_100L))

        assertTrue(q.finishSegment(primary, 512L * 1024))
        q.releaseLease(primary, requeueIfUncovered = false)
        assertTrue(q.markCompleted(single[0]))
    }
}
