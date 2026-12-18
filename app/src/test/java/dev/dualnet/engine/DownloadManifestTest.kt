package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadManifestTest {

    private fun sample() = DownloadManifest(
        url = "https://proof.ovh.net/files/10Mb.dat",
        totalBytes = 10_485_760L,
        etag = "\"abc123\"",
        blockSize = 1_048_576L,
        completed = List(10) { it < 3 },
    )

    @Test
    fun `round trips through serialize and parse including lastModified and legacy format`() {
        val m = sample().copy(lastModified = "Wed, 21 Oct 2026 07:28:00 GMT")
        assertEquals(m, DownloadManifest.parse(m.serialize()))

        // Legacy manifests without lastModified still parse cleanly.
        val legacy = """
            dualnet-manifest-v1
            url=https://proof.ovh.net/files/10Mb.dat
            total=10485760
            etag="abc123"
            blockSize=1048576
            completed=1110000000
        """.trimIndent()
        assertEquals(sample(), DownloadManifest.parse(legacy))
    }

    @Test
    fun `withBlockCompleted marks only that block`() {
        val m = sample().withBlockCompleted(5)
        assertTrue(m.completed[5])
        assertEquals(4, m.completedCount)
    }

    @Test
    fun `claimed end offset is the last completed block edge`() {
        // Three completed 1 MiB blocks -> staged file must be at least 3 MiB.
        assertEquals(3L * 1_048_576L, sample().claimedEndOffset())
        // Nothing complete -> no coverage claimed (fresh start is fine).
        val fresh = sample().copy(completed = List(10) { false })
        assertEquals(0L, fresh.claimedEndOffset())
        // Non-contiguous completion: the highest claimed block sets the bound.
        val sparse = sample().copy(completed = List(10) { it == 7 })
        assertEquals(8L * 1_048_576L, sparse.claimedEndOffset())
        // Final short block clamps to the file size.
        val tail = DownloadManifest("u", 10L, null, 4L, List(3) { true })
        assertEquals(10L, tail.claimedEndOffset())
    }

    @Test
    fun `malformed manifests parse to null`() {
        assertNull(DownloadManifest.parse(""))
        assertNull(DownloadManifest.parse("garbage\nlines\nhere"))
        assertNull(DownloadManifest.parse(sample().serialize().replace("total=10485760", "total=oops")))
        // Wrong completed length.
        val bad = sample().serialize().replace("completed=1110000000", "completed=111")
        assertNull(DownloadManifest.parse(bad))
    }
}
