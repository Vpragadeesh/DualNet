package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChunkPlanTest {

    @Test
    fun `block size targets 8 blocks for 10 MiB on one network`() {
        // ceil(10 MiB / (1 network * 4 streams * 2)) = 1.25 MiB (above 1 MiB floor)
        assertEquals(1_310_720L, ChunkPlanner.blockSize(10L * 1024 * 1024, 1, 4))
    }

    @Test
    fun `block size clamps to 8 MiB maximum for huge files`() {
        val bs = ChunkPlanner.blockSize(1_000L * 1024 * 1024, networkCount = 2, streamsPerNetwork = 4)
        assertEquals(ChunkPlanner.MAX_BLOCK_BYTES, bs)
        assertTrue(bs in ChunkPlanner.MIN_BLOCK_BYTES..ChunkPlanner.MAX_BLOCK_BYTES)
    }

    @Test
    fun `plan covers total exactly without gaps`() {
        val total = 10_000_001L
        val blocks = ChunkPlanner.plan(total, 1_048_576L)
        assertEquals(total, blocks.sumOf { it.size })
        assertEquals(0L, blocks.first().start)
        assertEquals(total, blocks.last().endExclusive)
        blocks.forEachIndexed { i, b -> assertEquals(i, b.index) }
        for (i in 1 until blocks.size) {
            assertEquals(blocks[i - 1].endExclusive, blocks[i].start)
        }
    }

    @Test
    fun `stream budget scales down on low-core devices`() {
        // 1-core device, 2 networks: 2 workers per network (4 threads total).
        assertEquals(2, ChunkPlanner.streamsPerNetwork(cores = 1, networkCount = 2, requested = 4))
        // 1-core device, 1 network: still 2 streams for TCP window overlap.
        assertEquals(2, ChunkPlanner.streamsPerNetwork(cores = 1, networkCount = 1, requested = 4))
        // 2-core device: 3 per network.
        assertEquals(3, ChunkPlanner.streamsPerNetwork(cores = 2, networkCount = 2, requested = 4))
        // >= 4 cores: requested count passes through unchanged.
        assertEquals(4, ChunkPlanner.streamsPerNetwork(cores = 8, networkCount = 2, requested = 4))
        // Never below one stream per network, even when requested is small.
        assertEquals(1, ChunkPlanner.streamsPerNetwork(cores = 1, networkCount = 2, requested = 1))
    }

    @Test
    fun `content range parsing`() {
        assertEquals(10_485_760L, ChunkPlanner.parseContentRangeTotal("bytes 0-1023/10485760"))
        assertEquals(0L, ChunkPlanner.parseContentRangeTotal("bytes */0"))
        assertEquals(null, ChunkPlanner.parseContentRangeTotal("bytes */*"))
        assertEquals(null, ChunkPlanner.parseContentRangeTotal(null))
        assertEquals(0L, ChunkPlanner.parseContentRangeStart("bytes 0-1023/100"))
        assertEquals(500L, ChunkPlanner.parseContentRangeStart("bytes 500-999/1000"))
    }
}
