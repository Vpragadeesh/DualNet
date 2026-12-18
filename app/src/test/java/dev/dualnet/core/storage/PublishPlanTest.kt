package dev.dualnet.core.storage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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
    fun `walkEntries keeps the on-disk name and the sanitised target apart`() {
        // A copier must read "a:b.mkv" from disk but write "a_b.mkv" into the
        // folder; sanitising the source path would look for a file that does
        // not exist and silently publish nothing.
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a:b.mkv").writeText("payload")
            val entries = walkEntries(root)
            assertEquals(1, entries.size)
            assertEquals("a:b.mkv", entries[0].sourcePath)
            assertEquals("a_b.mkv", entries[0].targetPath)
            assertFalse(entries[0].isDirectory)
            assertEquals(listOf("a_b.mkv" to false), relativePaths(root))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `siblingName keeps the extension so providers infer the right type`() {
        assertEquals("report.dualnet-part.pdf", siblingName("report.pdf", "dualnet-part"))
        assertEquals("archive.tar.dualnet-part.gz", siblingName("archive.tar.gz", "dualnet-part"))
    }

    @Test
    fun `siblingName handles extensionless names`() {
        assertEquals("Makefile.dualnet-part", siblingName("Makefile", "dualnet-part"))
    }

    @Test
    fun `siblingName stays distinct from the target and from each other`() {
        // The temp and the backup must not collide with the real name or with
        // each other, or the swap would overwrite the very file it protects.
        val target = "report.pdf"
        val temp = siblingName(target, "dualnet-part")
        val backup = siblingName(target, "dualnet-old")
        assertNotEquals(target, temp)
        assertNotEquals(target, backup)
        assertNotEquals(temp, backup)
    }

    @Test
    fun `siblingName sanitises a hostile base name`() {
        assertEquals("a_b.dualnet-part.mkv", siblingName("a:b.mkv", "dualnet-part"))
    }

    @Test
    fun `targetCollisions reports names that sanitise to the same path`() {
        // "a:b.txt" and "a?b.txt" are two different files on disk but one
        // document name in the chosen folder. Publishing both silently
        // overwrites the first with the second, losing payload.
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a:b.txt").writeText("1")
            File(root, "a?b.txt").writeText("2")
            File(root, "ok.txt").writeText("3")
            assertEquals(listOf("a_b.txt"), targetCollisions(walkEntries(root)))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `targetCollisions is empty for a clean tree`() {
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a.txt").writeText("1")
            File(root, "Subs").mkdirs()
            File(root, "Subs/a.txt").writeText("2")
            assertEquals(emptyList<String>(), targetCollisions(walkEntries(root)))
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

    @Test
    fun `prioritizeMediaStoreIds ignores unowned legacy rows and selects owned rows`() {
        val candidates = listOf(
            33449L to null,
            33500L to "com.other.app",
            33582L to "dev.dualnet",
        )
        assertEquals(listOf(33582L), prioritizeMediaStoreIds(candidates, "dev.dualnet"))
    }
}
