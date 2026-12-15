package dev.dualnet.engine

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger

/**
 * Shared, thread-safe chunk queue for the bonded download (pure, JVM-testable).
 *
 * A plain index counter cannot express the adaptive behaviours, so this queue
 * supports:
 *  - requeueing a block that failed on one network so another path can take it
 *    (instead of burning that block's retries on a dead path),
 *  - per-block attempt accounting across all networks,
 *  - idempotent completion, so a hedged duplicate may finish after the original
 *    without rewriting the manifest,
 *  - tail hedging: handing one still-missing block to a second network when the
 *    queue is drained and only a couple of blocks are in flight.
 */
class BlockQueue(blocks: List<Block>) {

    private val allBlocks: List<Block> = blocks.sortedBy { it.start }
    private val queue = ConcurrentLinkedQueue(allBlocks)
    private val attempts = ConcurrentHashMap<Int, AtomicInteger>()
    private val inFlight = ConcurrentHashMap<Int, AtomicInteger>()
    private val completed = ConcurrentHashMap.newKeySet<Int>()
    private val hedged = ConcurrentHashMap.newKeySet<Int>()

    fun poll(): Block? = queue.poll()

    fun requeue(block: Block) {
        if (!completed.contains(block.index)) queue.offer(block)
    }

    fun isEmpty(): Boolean = queue.isEmpty()

    fun queuedCount(): Int = queue.size

    fun claim(block: Block) {
        inFlight.computeIfAbsent(block.index) { AtomicInteger() }.incrementAndGet()
    }

    fun release(block: Block) {
        inFlight[block.index]?.decrementAndGet()
    }

    fun inFlightCount(): Int = inFlight.values.sumOf { maxOf(0, it.get()) }

    fun isCompleted(block: Block): Boolean = completed.contains(block.index)

    /** @return true when this call completed the block (false if a hedge won). */
    fun markCompleted(block: Block): Boolean = completed.add(block.index)

    fun attemptCount(block: Block): Int = attempts.computeIfAbsent(block.index) { AtomicInteger() }.get()

    fun recordAttempt(block: Block): Int =
        attempts.computeIfAbsent(block.index) { AtomicInteger() }.incrementAndGet()

    /**
     * Tail hedging: when the queue is drained and one or two blocks are still in
     * flight, let an idle network fetch a duplicate of one of them. Both writers
     * write identical bytes at identical offsets, so the first to finish wins and
     * the duplicate costs at most one block of data.
     *
     * @param excludeIndex block this worker already holds (never hedge itself)
     * @param maxInFlight only hedge while the tail is this small
     */
    fun claimHedge(excludeIndex: Int = -1, maxInFlight: Int = 2): Block? {
        if (!queue.isEmpty()) return null
        if (inFlightCount() > maxInFlight) return null
        for (block in allBlocks) {
            if (block.index == excludeIndex) continue
            if (completed.contains(block.index)) continue
            if ((inFlight[block.index]?.get() ?: 0) <= 0) continue
            if (hedged.add(block.index)) return block // at most one duplicate per block
        }
        return null
    }
}
