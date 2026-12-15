package dev.dualnet.engine

import kotlin.math.ceil

/** One byte range of the file, [start, endExclusive). */
data class Block(val index: Int, val start: Long, val endExclusive: Long) {
    val size: Long get() = endExclusive - start
}

/** Pure chunk planning (Plexo formula, mobile-clamped). JVM-testable. */
object ChunkPlanner {

    const val MIN_BLOCK_BYTES = 1L * 1024 * 1024
    const val MAX_BLOCK_BYTES = 8L * 1024 * 1024

    /**
     * blockSize = clamp(ceil(total / (networks * streams * 2)), min(1MiB,max), max 8MiB).
     * For tiny files this yields 1 MiB blocks; caller handles total <= 0 by
     * single-stream fallback (no plan).
     */
    fun blockSize(totalBytes: Long, networkCount: Int, streamsPerNetwork: Int): Long {
        require(totalBytes > 0) { "totalBytes must be > 0" }
        val divisor = (maxOf(1, networkCount) * maxOf(1, streamsPerNetwork) * 2).toDouble()
        val raw = ceil(totalBytes / divisor).toLong()
        return raw.coerceIn(minOf(MIN_BLOCK_BYTES, MAX_BLOCK_BYTES), MAX_BLOCK_BYTES)
    }

    /**
     * Adaptive worker budget for low-core devices: each worker is a thread
     * doing TLS parsing + disk writes, so oversubscribing a small CPU only
     * adds context switches. The network is the real bottleneck, so bonding
     * still works with a few streams: at least [requested] is kept when the
     * device has cores to spare; 1-core devices get <= 2 per network and a
     * total budget of networkCount * 2.
     */
    fun streamsPerNetwork(cores: Int, networkCount: Int, requested: Int): Int {
        require(cores >= 1) { "cores must be >= 1" }
        require(networkCount >= 1) { "networkCount must be >= 1" }
        require(requested >= 1) { "requested must be >= 1" }
        val totalBudget = when {
            cores >= 4 -> requested * networkCount
            cores >= 2 -> networkCount * 3
            else -> networkCount * 2
        }
        return maxOf(1, minOf(requested, totalBudget / networkCount))
    }

    fun plan(totalBytes: Long, blockSize: Long): List<Block> {
        require(totalBytes > 0) { "totalBytes must be > 0" }
        require(blockSize > 0) { "blockSize must be > 0" }
        val blocks = mutableListOf<Block>()
        var start = 0L
        var index = 0
        while (start < totalBytes) {
            val end = minOf(start + blockSize, totalBytes)
            blocks += Block(index, start, end)
            start = end
            index++
        }
        return blocks
    }

    /** Parse Content-Range total from e.g. "bytes 0-1023/10485760" or the star-slash-zero form. Returns null when absent or non-numeric. */
    fun parseContentRangeTotal(header: String?): Long? {
        if (header.isNullOrBlank()) return null
        val slash = header.lastIndexOf('/')
        if (slash < 0 || slash == header.lastIndex) return null
        return header.substring(slash + 1).trim().toLongOrNull()
    }

    /** Parse first range start from Content-Range, e.g. "bytes 0-1023/100" -> 0. */
    fun parseContentRangeStart(header: String?): Long? {
        if (header.isNullOrBlank()) return null
        val unitEnd = header.indexOf(' ')
        if (unitEnd < 0) return null
        val range = header.substring(unitEnd + 1).substringBefore('/')
        return range.substringBefore('-').trim().toLongOrNull()
    }
}
