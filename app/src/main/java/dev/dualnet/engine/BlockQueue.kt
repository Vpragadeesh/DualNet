package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicLong

enum class LeaseKind { PRIMARY, GAP, SPLIT, HEDGE }

/** Contiguous written interval [start, endExclusive) inside a block ahead of its frontier. */
data class Segment(val start: Long, val endExclusive: Long)

/**
 * Active byte-range lease [startOffset, endLimit) for one worker stream.
 * [endLimit] may be pulled forward atomically when a dynamic tail split steals the back half.
 */
class WorkLease(
    val block: Block,
    val kind: LeaseKind,
    val startOffset: Long,
    initialEndExclusive: Long,
    val transport: Transport,
    val startedAtMs: Long,
) {
    val endLimit = AtomicLong(initialEndExclusive)
    @Volatile var writePos: Long = startOffset
}

/**
 * Shared, thread-safe chunk queue for the bonded download (pure, JVM-testable).
 *
 * Coordinates across all per-network workers:
 *  - atomic poll-and-claim (zero poll/claim gap),
 *  - transport avoidance when a block just failed with 0 bytes on a path,
 *  - monotonic per-block in-memory frontier so retries/stall-refreshes resume
 *    from bytes already written instead of re-fetching the whole block,
 *  - idempotent completion,
 *  - gated tail hedging with block age/progress awareness.
 */
class BlockQueue(blocks: List<Block>) {

    private val lock = Object()
    private val allBlocks: List<Block> = blocks.sortedBy { it.start }
    private val queue = ArrayDeque<Block>(allBlocks)
    private val queuedIds = HashSet<Int>(allBlocks.size).apply {
        allBlocks.forEach { add(it.index) }
    }
    private val attempts = HashMap<Int, Int>()
    private val totalFailures = HashMap<Int, Int>()
    private val inFlight = HashMap<Int, Int>()
    private val inFlightStartMs = HashMap<Int, Long>()
    private val completed = HashSet<Int>()
    private val hedged = HashSet<Int>()
    private val frontiers = HashMap<Int, Long>().apply {
        allBlocks.forEach { put(it.index, it.start) }
    }
    private val avoidTransport = HashMap<Int, Transport>()
    private val activeLeases = HashMap<Int, MutableList<WorkLease>>()
    private val aheadSegments = HashMap<Int, MutableList<Segment>>()

    fun poll(): Block? = synchronized(lock) {
        val block = queue.pollFirst() ?: return null
        queuedIds.remove(block.index)
        block
    }

    /**
     * Atomically poll the next uncompleted block and claim an in-flight slot for it.
     * When [preferAvoid] is true, blocks that just failed with 0 bytes on [transport]
     * are skipped if another non-avoided block is waiting.
     */
    fun pollAndClaim(
        transport: Transport,
        preferAvoid: Boolean,
        nowMs: Long = 0L,
    ): Block? = synchronized(lock) {
        while (queue.isNotEmpty()) {
            val picked = if (preferAvoid) {
                queue.firstOrNull { avoidTransport[it.index] != transport }
                    ?: queue.firstOrNull()
            } else {
                queue.firstOrNull()
            } ?: return null

            queue.remove(picked)
            queuedIds.remove(picked.index)
            if (completed.contains(picked.index)) continue

            inFlight[picked.index] = (inFlight[picked.index] ?: 0) + 1
            inFlightStartMs.putIfAbsent(picked.index, nowMs)
            return picked
        }
        return null
    }

    fun requeue(block: Block) = synchronized(lock) {
        if (!completed.contains(block.index) && queuedIds.add(block.index)) {
            queue.addLast(block)
            lock.notifyAll()
        }
    }

    fun isEmpty(): Boolean = synchronized(lock) { queue.isEmpty() }

    fun queuedCount(): Int = synchronized(lock) { queue.size }

    fun claim(block: Block, nowMs: Long = 0L) = synchronized(lock) {
        inFlight[block.index] = (inFlight[block.index] ?: 0) + 1
        inFlightStartMs.putIfAbsent(block.index, nowMs)
    }

    fun release(block: Block) = synchronized(lock) {
        val next = (inFlight[block.index] ?: 0) - 1
        if (next <= 0) {
            inFlight.remove(block.index)
            inFlightStartMs.remove(block.index)
        } else {
            inFlight[block.index] = next
        }
        lock.notifyAll()
    }

    fun inFlightCount(): Int = synchronized(lock) { inFlight.values.sum() }

    fun hasWork(): Boolean = synchronized(lock) {
        queue.isNotEmpty() || inFlight.values.any { it > 0 }
    }

    fun isCompleted(block: Block): Boolean = synchronized(lock) { completed.contains(block.index) }

    /** @return true when this call completed the block (false if a hedge won). */
    fun markCompleted(block: Block): Boolean = synchronized(lock) {
        val added = completed.add(block.index)
        if (added) {
            avoidTransport.remove(block.index)
            aheadSegments.remove(block.index)
            frontiers[block.index] = block.endExclusive
            if (queuedIds.remove(block.index)) {
                queue.removeIf { it.index == block.index }
            }
            lock.notifyAll()
        }
        added
    }

    fun frontier(block: Block): Long = synchronized(lock) {
        frontiers[block.index] ?: block.start
    }

    /** Advance monotonic byte frontier when contiguous bytes from [writeStart]..[writeEnd] are written. */
    fun advanceFrontier(block: Block, writeStart: Long, writeEnd: Long) = synchronized(lock) {
        val cur = frontiers[block.index] ?: block.start
        if (writeStart <= cur && writeEnd > cur) {
            frontiers[block.index] = minOf(writeEnd, block.endExclusive)
            joinAheadLocked(block)
        }
    }

    /**
     * Claim work following Plexo's scheduler priority:
     * 1. Waiting primary block from [queue] (`[frontier, nextBoundary)`).
     * 2. Uncovered intermediate gap inside an in-flight block.
     * 3. Dynamic tail split: halve the longest active non-hedged lease's remaining range.
     * 4. Gated tail hedge if remaining bytes are below the split threshold.
     */
    fun claimWork(
        transport: Transport,
        preferAvoid: Boolean,
        nowMs: Long,
        minSplitBytes: Long = 256L * 1024L,
        maxHedgeInFlight: Int = 2,
        hedgeMinAgeMs: Long = 2_000L,
        hedgeMinRemainingBytes: Long = 256L * 1024L,
        hasQuietOther: Boolean = false,
    ): WorkLease? = synchronized(lock) {
        // 1. Waiting blocks.
        while (queue.isNotEmpty()) {
            val picked = if (preferAvoid) {
                queue.firstOrNull { avoidTransport[it.index] != transport }
                    ?: queue.firstOrNull()
            } else {
                queue.firstOrNull()
            } ?: break
            queue.remove(picked)
            queuedIds.remove(picked.index)
            if (completed.contains(picked.index)) continue

            val f = frontiers[picked.index] ?: picked.start
            joinAheadLocked(picked)
            val start = frontiers[picked.index] ?: f
            val end = nextBoundaryLocked(picked, start)
            if (end <= start) {
                // Frontier is already covered by an active lease or awaiting markCompleted().
                continue
            }
            val lease = WorkLease(picked, LeaseKind.PRIMARY, start, end, transport, nowMs)
            registerLeaseLocked(lease, nowMs)
            return lease
        }

        // 2. Uncovered gaps ahead of the frontier in active/partial blocks.
        for (block in allBlocks) {
            if (completed.contains(block.index)) continue
            if (preferAvoid && avoidTransport[block.index] == transport) continue
            val gap = firstGapLocked(block) ?: continue
            val lease = WorkLease(block, LeaseKind.GAP, gap.start, gap.endExclusive, transport, nowMs)
            registerLeaseLocked(lease, nowMs)
            return lease
        }

        // 3. Dynamic tail splitting: halve the lease with the most remaining bytes.
        val minRemainingForSplit = 2L * minSplitBytes + 128L * 1024L
        var bestLease: WorkLease? = null
        var bestRemaining = minRemainingForSplit - 1
        var bestEnd = 0L
        var bestMid = 0L
        for (block in allBlocks) {
            if (completed.contains(block.index)) continue
            if (preferAvoid && avoidTransport[block.index] == transport) continue
            val leases = activeLeases[block.index] ?: continue
            if (leases.any { it.kind == LeaseKind.HEDGE }) continue
            for (candidate in leases) {
                val curEnd = candidate.endLimit.get()
                val reached = maxOf(candidate.writePos, candidate.startOffset)
                val remaining = curEnd - reached
                if (remaining > bestRemaining) {
                    val mid = reached + remaining / 2L
                    if (mid > reached + minSplitBytes && curEnd - mid >= minSplitBytes) {
                        bestLease = candidate
                        bestRemaining = remaining
                        bestEnd = curEnd
                        bestMid = mid
                    }
                }
            }
        }
        if (bestLease != null && bestLease.endLimit.compareAndSet(bestEnd, bestMid)) {
            val lease = WorkLease(bestLease.block, LeaseKind.SPLIT, bestMid, bestEnd, transport, nowMs)
            registerLeaseLocked(lease, nowMs)
            return lease
        }

        // 4. Gated tail hedge fallback when remaining bytes are too small to split or stalled.
        if (inFlight.values.sum() <= maxHedgeInFlight) {
            for (block in allBlocks) {
                if (completed.contains(block.index)) continue
                if ((inFlight[block.index] ?: 0) <= 0) continue
                if (preferAvoid && avoidTransport[block.index] == transport) continue
                val started = inFlightStartMs[block.index] ?: 0L
                val minAge = if (hasQuietOther) 0L else hedgeMinAgeMs
                val minRem = if (hasQuietOther) 0L else hedgeMinRemainingBytes
                if (minAge > 0L && nowMs - started < minAge) continue
                val start = frontiers[block.index] ?: block.start
                val end = nextBoundaryLocked(block, start, stopIfCovered = false)
                if (end - start < minRem) continue
                if (hedged.add(block.index)) {
                    val lease = WorkLease(block, LeaseKind.HEDGE, start, end, transport, nowMs)
                    registerLeaseLocked(lease, nowMs)
                    return lease
                }
            }
        }
        return null
    }

    /** Record written bytes for [lease], advancing frontier if contiguous from it. */
    fun recordLeaseWrite(lease: WorkLease, writeStart: Long, writeEnd: Long) = synchronized(lock) {
        if (writeEnd > lease.writePos) lease.writePos = writeEnd
        if (lease.kind == LeaseKind.PRIMARY || lease.kind == LeaseKind.HEDGE) {
            val cur = frontiers[lease.block.index] ?: lease.block.start
            if (writeStart <= cur && writeEnd > cur) {
                frontiers[lease.block.index] = minOf(writeEnd, lease.block.endExclusive)
                joinAheadLocked(lease.block)
            }
        }
    }

    /**
     * Commit finished or partial interval `[lease.startOffset, writtenEnd)` and join contiguous
     * segments into [frontiers]. Returns true iff the entire block has now reached `endExclusive`.
     */
    fun finishSegment(lease: WorkLease, writtenEnd: Long): Boolean = synchronized(lock) {
        val block = lease.block
        if (completed.contains(block.index)) return@synchronized true
        val clampedEnd = minOf(writtenEnd, block.endExclusive)
        if (clampedEnd > lease.startOffset) {
            val cur = frontiers[block.index] ?: block.start
            if (lease.startOffset <= cur) {
                if (clampedEnd > cur) {
                    frontiers[block.index] = clampedEnd
                }
            } else {
                addAheadSegmentLocked(block.index, Segment(lease.startOffset, clampedEnd))
            }
        }
        joinAheadLocked(block)
        (frontiers[block.index] ?: block.start) >= block.endExclusive
    }

    /** Release [lease] and requeue [lease.block] if frontier work remains uncovered. */
    fun releaseLease(lease: WorkLease, requeueIfUncovered: Boolean = true) = synchronized(lock) {
        val block = lease.block
        activeLeases[block.index]?.let { list ->
            list.remove(lease)
            if (list.isEmpty()) activeLeases.remove(block.index)
        }
        val next = (inFlight[block.index] ?: 0) - 1
        if (next <= 0) {
            inFlight.remove(block.index)
            inFlightStartMs.remove(block.index)
        } else {
            inFlight[block.index] = next
        }
        if (requeueIfUncovered && !completed.contains(block.index)) {
            val f = frontiers[block.index] ?: block.start
            val frontierCovered = activeLeases[block.index]?.any {
                it.startOffset <= f && it.endLimit.get() > f
            } == true
            if (f < block.endExclusive && !frontierCovered && queuedIds.add(block.index)) {
                queue.addLast(block)
            }
        }
        lock.notifyAll()
    }

    private fun registerLeaseLocked(lease: WorkLease, nowMs: Long) {
        val idx = lease.block.index
        inFlight[idx] = (inFlight[idx] ?: 0) + 1
        inFlightStartMs.putIfAbsent(idx, nowMs)
        activeLeases.getOrPut(idx) { mutableListOf() }.add(lease)
    }

    private fun addAheadSegmentLocked(blockIndex: Int, seg: Segment) {
        if (seg.endExclusive <= seg.start) return
        val list = aheadSegments.getOrPut(blockIndex) { mutableListOf() }
        list.add(seg)
        list.sortBy { it.start }
        val merged = mutableListOf<Segment>()
        for (item in list) {
            val prev = merged.lastOrNull()
            if (prev == null || item.start > prev.endExclusive) {
                merged.add(item)
            } else {
                merged[merged.lastIndex] = Segment(prev.start, maxOf(prev.endExclusive, item.endExclusive))
            }
        }
        list.clear()
        list.addAll(merged)
    }

    private fun joinAheadLocked(block: Block) {
        val segs = aheadSegments[block.index] ?: return
        var f = frontiers[block.index] ?: block.start
        segs.sortBy { it.start }
        val iter = segs.iterator()
        while (iter.hasNext()) {
            val s = iter.next()
            if (s.start > f) break
            if (s.endExclusive > f) f = minOf(s.endExclusive, block.endExclusive)
            iter.remove()
        }
        frontiers[block.index] = f
        if (segs.isEmpty()) aheadSegments.remove(block.index)
    }

    private fun nextBoundaryLocked(block: Block, from: Long, stopIfCovered: Boolean = true): Long {
        var end = block.endExclusive
        aheadSegments[block.index]?.forEach { seg ->
            if (seg.start > from && seg.start < end) end = seg.start
        }
        activeLeases[block.index]?.forEach { lease ->
            val leaseEnd = lease.endLimit.get()
            if (stopIfCovered && lease.startOffset <= from && leaseEnd > from) return from
            if (lease.startOffset > from && lease.startOffset < end) end = lease.startOffset
        }
        return end
    }

    private fun firstGapLocked(block: Block): Segment? {
        val f = frontiers[block.index] ?: block.start
        if (f >= block.endExclusive) return null
        val covered = mutableListOf<Segment>()
        covered += Segment(block.start, f)
        aheadSegments[block.index]?.let { covered.addAll(it) }
        activeLeases[block.index]?.forEach { lease ->
            val end = lease.endLimit.get()
            if (end > lease.startOffset) covered += Segment(lease.startOffset, end)
        }
        covered.sortBy { it.start }
        var reach = block.start
        for (seg in covered) {
            if (seg.start > reach) {
                return Segment(reach, minOf(seg.start, block.endExclusive))
            }
            if (seg.endExclusive > reach) reach = minOf(seg.endExclusive, block.endExclusive)
        }
        return if (reach < block.endExclusive) Segment(reach, block.endExclusive) else null
    }

    fun markFailedOn(block: Block, transport: Transport) = synchronized(lock) {
        avoidTransport[block.index] = transport
    }

    fun clearFailedOn(block: Block) = synchronized(lock) {
        avoidTransport.remove(block.index)
    }

    fun attemptCount(block: Block): Int = synchronized(lock) { attempts[block.index] ?: 0 }

    fun totalFailureCount(block: Block): Int = synchronized(lock) { totalFailures[block.index] ?: 0 }

    fun resetConsecutiveAttempts(block: Block) = synchronized(lock) {
        attempts.remove(block.index)
    }

    fun recordAttempt(block: Block): Int = synchronized(lock) {
        val next = (attempts[block.index] ?: 0) + 1
        attempts[block.index] = next
        totalFailures[block.index] = (totalFailures[block.index] ?: 0) + 1
        next
    }

    /**
     * Tail hedging: when the queue is drained and at most [maxInFlight] blocks are
     * still in flight, let an idle path fetch a duplicate of one of them.
     */
    fun claimHedge(excludeIndex: Int = -1, maxInFlight: Int = 2): Block? =
        claimHedge(excludeIndex, maxInFlight, nowMs = Long.MAX_VALUE, minAgeMs = 0L, minRemainingBytes = 0L)

    /**
     * Gated tail hedge: skips blocks too young or nearly finished so normal fast
     * tails don't waste duplicate bytes, while stalled tails get rescued promptly.
     */
    fun claimHedge(
        excludeIndex: Int = -1,
        maxInFlight: Int = 2,
        nowMs: Long,
        minAgeMs: Long,
        minRemainingBytes: Long,
        transport: Transport? = null,
        preferAvoid: Boolean = false,
    ): Block? = synchronized(lock) {
        if (queue.isNotEmpty()) return null
        if (inFlight.values.sum() > maxInFlight) return null
        for (block in allBlocks) {
            if (block.index == excludeIndex) continue
            if (completed.contains(block.index)) continue
            if ((inFlight[block.index] ?: 0) <= 0) continue
            if (preferAvoid && transport != null && avoidTransport[block.index] == transport) continue
            val started = inFlightStartMs[block.index] ?: 0L
            if (minAgeMs > 0L && nowMs - started < minAgeMs) continue
            val remaining = block.endExclusive - (frontiers[block.index] ?: block.start)
            if (remaining < minRemainingBytes) continue
            if (hedged.add(block.index)) {
                inFlight[block.index] = (inFlight[block.index] ?: 0) + 1
                return block
            }
        }
        return null
    }

    /** Wait up to [timeoutMs] for queue work, completion, or [wakeup] notification. */
    fun awaitWork(timeoutMs: Long) = synchronized(lock) {
        runCatching { lock.wait(timeoutMs.coerceAtLeast(1L)) }
    }

    fun wakeup() = synchronized(lock) {
        lock.notifyAll()
    }
}
