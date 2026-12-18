package dev.dualnet.engine

import dev.dualnet.core.storage.sanitizeName
import java.net.URLDecoder
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Locale
import java.util.TimeZone

/** Parsed HTTP `Content-Range: bytes <start>-<end>/<total|*>`. */
data class ContentRange(
    val start: Long,
    val end: Long,
    /** Null when the server sent `*`. */
    val total: Long?,
)

/** Pure HTTP metadata parsers ported from Plexo (`fileVersion.ts`, `contentDisposition.ts`, `chunkDownloader.ts`). */
object HttpMeta {

    private val CONTENT_RANGE_REGEX =
        Regex("^\\s*bytes\\s+(\\d+)-(\\d+)/(\\d+|\\*)\\s*$", RegexOption.IGNORE_CASE)

    fun parseContentRange(header: String?): ContentRange? {
        if (header.isNullOrBlank()) return null
        val match = CONTENT_RANGE_REGEX.matchEntire(header) ?: return null
        val start = match.groupValues[1].toLongOrNull() ?: return null
        val end = match.groupValues[2].toLongOrNull() ?: return null
        if (end < start) return null
        val rawTotal = match.groupValues[3]
        val total = if (rawTotal == "*") null else rawTotal.toLongOrNull() ?: return null
        return ContentRange(start, end, total)
    }

    /**
     * Strip weak-validator prefixes (`W/`), surrounding quotes, and content-coding
     * suffixes (`-gzip`, `-br`, etc.) that vary across load-balanced nodes without
     * changing the underlying bytes.
     */
    fun normalizeEtag(etag: String?): String? {
        val raw = etag?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        var s = raw
        if (s.startsWith("W/", ignoreCase = true)) s = s.substring(2).trimStart()
        if (s.length >= 2 && s.startsWith('"') && s.endsWith('"')) {
            s = s.substring(1, s.length - 1)
        }
        s = s.replace(Regex("[-;](gzip|br|deflate|zstd)$", RegexOption.IGNORE_CASE), "")
        return s.takeIf { it.isNotEmpty() }
    }

    private val ZERO_BYTE_RANGE_REGEX = Regex("^\\s*bytes\\s+\\*/0\\s*$", RegexOption.IGNORE_CASE)

    fun isZeroByteContentRange(header: String?): Boolean =
        header != null && ZERO_BYTE_RANGE_REGEX.matches(header)

    fun etagsCompatible(a: String?, b: String?): Boolean {
        val na = normalizeEtag(a) ?: return true
        val nb = normalizeEtag(b) ?: return true
        return na == nb
    }

    /**
     * Port of Plexo's `compareVersion`: checks ETag first, falling back to `Last-Modified`
     * when neither side provides an ETag (or comparing both validators consistently).
     */
    fun validatorsCompatible(
        expectedEtag: String?,
        expectedLastModified: String?,
        seenEtag: String?,
        seenLastModified: String?,
    ): Boolean {
        val e1 = normalizeEtag(expectedEtag)
        val e2 = normalizeEtag(seenEtag)
        if (e1 != null && e2 != null) return e1 == e2
        val m1 = expectedLastModified?.trim()?.takeIf { it.isNotEmpty() }
        val m2 = seenLastModified?.trim()?.takeIf { it.isNotEmpty() }
        if (m1 != null && m2 != null) return m1 == m2
        return true
    }

    /**
     * Plexo #156: detect hosts (e.g. pCloud) that issue a distinct ETag per requested byte range.
     * Repeating the first range yields the same ETag while asking the second range returns a
     * different non-empty ETag (unlike load-balanced nodes where even a repeat differs).
     */
    fun isPerRangeEtag(
        firstRangeZeroEtag: String?,
        repeatRangeZeroEtag: String?,
        nextRangeEtag: String?,
    ): Boolean {
        val e0 = normalizeEtag(firstRangeZeroEtag) ?: return false
        val r0 = normalizeEtag(repeatRangeZeroEtag) ?: return false
        val e1 = normalizeEtag(nextRangeEtag) ?: return false
        return r0 == e0 && e1 != e0
    }

    /** Transient server/gateway errors worth waiting out up to the server-busy budget (Plexo `HttpStatusError.transient`). */
    fun isTransientStatus(code: Int): Boolean = code in TRANSIENT_STATUS_CODES

    /** Permanent HTTP client errors where retrying the exact URL cannot succeed. */
    fun isPermanentClientError(code: Int): Boolean = code in PERMANENT_CLIENT_ERROR_CODES

    private val TRANSIENT_STATUS_CODES = setOf(408, 429, 500, 502, 503, 504)
    private val PERMANENT_CLIENT_ERROR_CODES = setOf(400, 401, 403, 404, 410, 414, 451)

    /** Parse `Retry-After` (delta-seconds or HTTP-date) in milliseconds. */
    fun parseRetryAfterMs(header: String?, nowMs: Long = System.currentTimeMillis()): Long {
        val trimmed = header?.trim()?.takeIf { it.isNotEmpty() } ?: return 0L
        trimmed.toLongOrNull()?.let { seconds ->
            return (seconds * 1_000L).coerceAtLeast(0L)
        }
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "EEEE, dd-MMM-yy HH:mm:ss zzz",
            "EEE MMM d HH:mm:ss yyyy",
        )
        for (pattern in patterns) {
            val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("GMT")
            }
            val parsed = runCatching { fmt.parse(trimmed)?.time }.getOrNull()
            if (parsed != null) return (parsed - nowMs).coerceAtLeast(0L)
        }
        return 0L
    }

    private val EXT_PARAM_REGEX = Regex("^([A-Za-z0-9_-]+)'[^']*'([^;\\s]+)")
    private val PARAM_REGEX = Regex(
        "(?:^|;)[ \\t]*([!#$%&'*+.^_`|~0-9a-z-]+)[ \\t]*=[ \\t]*((\"(?:[^\"\\\\]|\\\\.)*\")|([^; \\t](?:[^;]*[^; \\t])?))",
        RegexOption.IGNORE_CASE,
    )
    private val ENCODED_WORD_REGEX = Regex("^=\\?([^?]+)\\?([bBqQ])\\?([^?]*)\\?=$")
    private val HAS_ENCODED_WORD = Regex("=\\?[^?]+\\?[bBqQ]\\?[^?]*\\?=")

    /**
     * Extract a sanitised filename from `Content-Disposition` (RFC 6266 / RFC 5987
     * `filename*`, quoted/unquoted `filename`, and RFC 2047 encoded words).
     */
    fun parseContentDispositionFilename(disposition: String?): String? {
        if (disposition.isNullOrBlank()) return null
        val params = LinkedHashMap<String, Pair<String, Boolean>>()
        var firstQuotedFilename: String? = null
        for (match in PARAM_REGEX.findAll(disposition)) {
            val key = match.groupValues[1].lowercase(Locale.US)
            val raw = match.groupValues[2]
            val quoted = match.groupValues[3].isNotEmpty()
            if (key == "filename" && quoted && firstQuotedFilename == null) {
                firstQuotedFilename = raw
            }
            if (key == "filename*" && (quoted || !EXT_PARAM_REGEX.containsMatchIn(raw))) continue
            params.putIfAbsent(key, raw to quoted)
        }

        val extended = params["filename*"]?.first
        val extMatch = extended?.let { EXT_PARAM_REGEX.matchEntire(it) }
        if (extMatch != null) {
            val charset = extMatch.groupValues[1]
            val encoded = extMatch.groupValues[2]
            val decoded = if (charset.equals("iso-8859-1", ignoreCase = true)) {
                decodePercentBytes(encoded, Charsets.ISO_8859_1)
            } else {
                runCatching { URLDecoder.decode(encoded.replace("+", "%2B"), "UTF-8") }.getOrElse { encoded }
            }
            return cleanDispositionName(decoded)
        }

        val quotedRaw = firstQuotedFilename
        if (quotedRaw != null && quotedRaw.length >= 2) {
            val unescaped = quotedRaw.substring(1, quotedRaw.length - 1)
                .replace(Regex("\\\\(.)"), "$1")
            if (unescaped.isNotEmpty()) {
                val decoded = runCatching {
                    URLDecoder.decode(unescaped.replace("+", "%2B"), "UTF-8")
                }.getOrElse { unescaped }
                return cleanDispositionName(decodeRfc2047Filename(decoded))
            }
        }

        val token = params["filename"]?.takeIf { !it.second }?.first
        if (!token.isNullOrEmpty()) {
            val decoded = runCatching {
                URLDecoder.decode(token.replace("+", "%2B"), "UTF-8")
            }.getOrElse { token }
            return cleanDispositionName(decodeRfc2047Filename(decoded))
        }
        return null
    }

    private fun cleanDispositionName(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val sanitized = sanitizeName(trimmed)
        return sanitized.takeIf { it != "download" || trimmed == "download" }?.take(80)
    }

    private fun decodePercentBytes(input: String, charset: Charset): String {
        val bytes = java.io.ByteArrayOutputStream(input.length)
        var i = 0
        while (i < input.length) {
            if (input[i] == '%' && i + 2 < input.length) {
                val v = input.substring(i + 1, i + 3).toIntOrNull(16)
                if (v != null) {
                    bytes.write(v)
                    i += 3
                    continue
                }
            }
            bytes.write(input[i].code and 0xFF)
            i++
        }
        return String(bytes.toByteArray(), charset)
    }

    private fun decodeRfc2047Filename(name: String): String {
        val trimmed = name.trim()
        if (!HAS_ENCODED_WORD.containsMatchIn(trimmed)) return name
        val parts = trimmed.split(Regex("(?<=\\s)|(?=\\s)"))
        val tokens = mutableListOf<String>()
        val ws = Regex("^\\s+$")
        val merged = mutableListOf<String>()
        for (p in parts) {
            if (p.isEmpty()) continue
            if (merged.isNotEmpty() && ws.matches(merged.last()) && ws.matches(p)) {
                merged[merged.lastIndex] = merged.last() + p
            } else if (merged.isNotEmpty() && !ws.matches(merged.last()) && !ws.matches(p)) {
                merged[merged.lastIndex] = merged.last() + p
            } else {
                merged += p
            }
        }
        var sawEncoded = false
        for (i in merged.indices) {
            val part = merged[i]
            if (ws.matches(part)) {
                val prev = merged.getOrNull(i - 1)
                val next = merged.getOrNull(i + 1)
                if (prev != null && next != null &&
                    ENCODED_WORD_REGEX.matches(prev) && ENCODED_WORD_REGEX.matches(next)
                ) {
                    continue
                }
                tokens += part
                continue
            }
            if (ENCODED_WORD_REGEX.matches(part)) {
                val decoded = decodeRfc2047Word(part) ?: return name
                sawEncoded = true
                tokens += decoded
            } else {
                tokens += part
            }
        }
        return if (sawEncoded) tokens.joinToString("") else name
    }

    private fun decodeRfc2047Word(word: String): String? {
        val m = ENCODED_WORD_REGEX.matchEntire(word.trim()) ?: return null
        val charsetName = m.groupValues[1]
        val enc = m.groupValues[2].uppercase(Locale.US)
        val text = m.groupValues[3]
        val rawBytes = if (enc == "B") {
            if (text.length % 4 != 0 || !Regex("^[A-Za-z0-9+/]*={0,2}$").matches(text)) return null
            runCatching { Base64.getDecoder().decode(text) }.getOrNull() ?: return null
        } else {
            if (Regex("=(?![0-9A-Fa-f]{2})").containsMatchIn(text)) return null
            val out = java.io.ByteArrayOutputStream(text.length)
            var i = 0
            while (i < text.length) {
                val c = text[i]
                when {
                    c == '_' -> { out.write(' '.code); i++ }
                    c == '=' && i + 2 < text.length -> {
                        out.write(text.substring(i + 1, i + 3).toInt(16))
                        i += 3
                    }
                    else -> { out.write(c.code and 0xFF); i++ }
                }
            }
            out.toByteArray()
        }
        return runCatching {
            val cs = Charset.forName(charsetName)
            cs.newDecoder()
                .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                .decode(java.nio.ByteBuffer.wrap(rawBytes))
                .toString()
        }.getOrNull()
    }
}
