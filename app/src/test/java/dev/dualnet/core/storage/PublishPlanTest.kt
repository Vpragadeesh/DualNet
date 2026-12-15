package dev.dualnet.core.storage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class PublishPlanTest {

    @Test
    fun `resolve reuses an exact-name match`() {
        val plan = PublishPlanResolver.resolve(listOf("report.pdf", "other.txt"), "report.pdf")
        assertEquals("report.pdf", plan.targetName)
        assertTrue(plan.reuseExisting)
    }

    @Test
    fun `resolve creates when the name is absent`() {
        val plan = PublishPlanResolver.resolve(listOf("other.txt"), "report.pdf")
        assertEquals("report.pdf", plan.targetName)
        assertFalse(plan.reuseExisting)
    }

    @Test
    fun `resolve ignores a numbered duplicate when the plain name is absent`() {
        // MediaProvider's "name (1).ext" must never be mistaken for the target:
        // the publish creates report.pdf itself instead of reusing the (1) copy.
        val plan = PublishPlanResolver.resolve(listOf("report (1).pdf"), "report.pdf")
        assertEquals("report.pdf", plan.targetName)
        assertFalse(plan.reuseExisting)
    }

    @Test
    fun `sanitize replaces separator and wildcard characters`() {
        assertEquals("a_b_c_.zip", sanitizeName("a:b*c?.zip"))
        assertEquals("a_b_c_d_e_f_g_h_i_j.bin", sanitizeName("a/b\\c:d*e?f\"g<h>i|j.bin"))
    }

    @Test
    fun `sanitize rejects dot names and empty names`() {
        assertEquals("download", sanitizeName(".."))
        assertEquals("download", sanitizeName("."))
        assertEquals("download", sanitizeName(""))
        assertEquals("download", sanitizeName("   "))
    }

    @Test
    fun `sanitize trims surrounding whitespace`() {
        assertEquals("report.pdf", sanitizeName("  report.pdf  "))
    }

    @Test
    fun `relativePaths walks a directory tree files-first`() {
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a.mkv").writeText("x")
            val subs = File(root, "Subs").apply { mkdirs() }
            File(subs, "en.srt").writeText("y")
            assertEquals(
                listOf("a.mkv" to false, "Subs" to true, "Subs/en.srt" to false),
                relativePaths(root),
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `relativePaths sanitises unsafe name segments`() {
        // Torrent metadata is attacker-controlled: a ':' or '?' in a file or
        // folder name must not abort the folder/document creation.
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a:b.mkv").writeText("x")
            val bad = File(root, "S?ubs").apply { mkdirs() }
            File(bad, "e*n.srt").writeText("y")
            assertEquals(
                listOf("a_b.mkv" to false, "S_ubs" to true, "S_ubs/e_n.srt" to false),
                relativePaths(root),
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `relativePaths yields a single entry for a file payload`() {
        val dir = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            val file = File(dir, "movie.mkv").apply { writeText("x") }
            assertEquals(listOf("movie.mkv" to false), relativePaths(file))
        } finally {
            dir.deleteRecursively()
        }
    }
}
