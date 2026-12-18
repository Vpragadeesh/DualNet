package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HttpResponseValidationTest {

    @Test
    fun `parseContentRange handles bounded, star-total, and malformed headers`() {
        assertEquals(ContentRange(0L, 1023L, 10_485_760L), HttpMeta.parseContentRange("bytes 0-1023/10485760"))
        assertEquals(ContentRange(1024L, 2047L, null), HttpMeta.parseContentRange("  bytes 1024-2047/*  "))
        assertNull(HttpMeta.parseContentRange("bytes */100"))
        assertNull(HttpMeta.parseContentRange("bytes 500-100/1000"))
        assertNull(HttpMeta.parseContentRange(null))
    }

    @Test
    fun `normalizeEtag strips weak markers, quotes, and compression suffixes`() {
        assertEquals("abc123", HttpMeta.normalizeEtag("W/\"abc123\""))
        assertEquals("abc123", HttpMeta.normalizeEtag("\"abc123-gzip\""))
        assertTrue(HttpMeta.etagsCompatible("W/\"abc123\"", "\"abc123\""))
        assertFalse(HttpMeta.etagsCompatible("\"v1\"", "\"v2\""))
        assertTrue(HttpMeta.etagsCompatible(null, "\"v2\""))
    }

    @Test
    fun `parseRetryAfterMs handles delta seconds and HTTP dates`() {
        assertEquals(15_000L, HttpMeta.parseRetryAfterMs("15", nowMs = 1_000L))
        assertEquals(0L, HttpMeta.parseRetryAfterMs("not-a-date", nowMs = 1_000L))
        // 1970-01-01T00:00:10Z -> 10_000 ms; with nowMs=4_000L -> 6_000 ms.
        assertEquals(6_000L, HttpMeta.parseRetryAfterMs("Thu, 01 Jan 1970 00:00:10 GMT", nowMs = 4_000L))
    }

    @Test
    fun `parseContentDispositionFilename decodes RFC 5987, quoted, and RFC 2047 names safely`() {
        assertEquals(
            "report final.pdf",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"fallback.pdf\"; filename*=UTF-8''report%20final.pdf"),
        )
        assertEquals(
            "semi;colon.tar.gz",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"semi;colon.tar.gz\""),
        )
        assertEquals(
            "arch.iso",
            HttpMeta.parseContentDispositionFilename("inline; filename=arch.iso"),
        )
        // RFC 2047 base64 ("hello.txt")
        assertEquals(
            "hello.txt",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"=?UTF-8?B?aGVsbG8udHh0?=\""),
        )
        // Traversal characters are sanitized.
        assertEquals(
            ".._.._evil.sh",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"../../evil.sh\""),
        )
    }

    @Test
    fun `isZeroByteContentRange, perRangeEtag, validatorsCompatible, and status helpers match Plexo rules`() {
        assertTrue(HttpMeta.isZeroByteContentRange("bytes */0"))
        assertFalse(HttpMeta.isZeroByteContentRange("bytes */1024"))
        assertFalse(HttpMeta.isZeroByteContentRange("bytes 0-0/1"))

        assertTrue(HttpMeta.isPerRangeEtag("\"r0\"", "\"r0\"", "\"r1\""))
        assertFalse(HttpMeta.isPerRangeEtag("\"r0\"", "\"r1\"", "\"r2\""))
        assertFalse(HttpMeta.isPerRangeEtag("\"same\"", "\"same\"", "\"same\""))

        assertTrue(HttpMeta.validatorsCompatible(null, "Wed, 21 Oct 2026 07:28:00 GMT", null, "Wed, 21 Oct 2026 07:28:00 GMT"))
        assertFalse(HttpMeta.validatorsCompatible(null, "Wed, 21 Oct 2026 07:28:00 GMT", null, "Thu, 22 Oct 2026 07:28:00 GMT"))
        assertFalse(HttpMeta.validatorsCompatible("\"e1\"", "same-date", "\"e2\"", "same-date"))

        assertTrue(HttpMeta.isTransientStatus(429))
        assertTrue(HttpMeta.isTransientStatus(503))
        assertFalse(HttpMeta.isTransientStatus(404))
        assertTrue(HttpMeta.isPermanentClientError(404))
        assertTrue(HttpMeta.isPermanentClientError(403))
        assertFalse(HttpMeta.isPermanentClientError(429))
    }
}
