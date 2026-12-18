package dev.dualnet.engine

import java.net.URI
import java.net.URLEncoder

/**
 * Tracker URL normalization, validation, and deduplicated magnet enrichment
 * ported from Plexo (`torrentTrackers.ts`). Pure & JVM-testable.
 */
object TorrentTrackers {

    private val VALID_SCHEMES = setOf("http", "https", "udp")
    private const val MAX_URL_LENGTH = 2048

    val DEFAULT_PUBLIC_TRACKERS = listOf(
        "http://tracker.openbittorrent.com:80/announce",
        "http://tracker.opentrackr.org:1337/announce",
        "udp://tracker.opentrackr.org:1337/announce",
        "udp://open.demonii.com:1337/announce",
        "udp://tracker.torrent.eu.org:451/announce",
        "https://tracker.tamersunion.org:443/announce",
    )

    fun normalizeTrackerUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_URL_LENGTH } ?: return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme !in VALID_SCHEMES) return null
        if (uri.host.isNullOrBlank()) return null
        return trimmed.trimEnd('/')
    }

    fun mergeTrackers(existing: List<String>, additional: List<String>): List<String> {
        val out = existing.toMutableList()
        val seen = HashSet<String>(existing.size + additional.size)
        for (url in existing) {
            seen += (normalizeTrackerUrl(url) ?: url).lowercase()
        }
        for (raw in additional) {
            val norm = normalizeTrackerUrl(raw) ?: continue
            if (seen.add(norm.lowercase())) {
                out += norm
            }
        }
        return out
    }

    fun enrichMagnetUri(magnetUri: String, extra: List<String> = DEFAULT_PUBLIC_TRACKERS): String {
        if (!magnetUri.startsWith("magnet:", ignoreCase = true)) return magnetUri
        val existing = Regex("[?&]tr=([^&]+)", RegexOption.IGNORE_CASE)
            .findAll(magnetUri)
            .mapNotNull { runCatching { java.net.URLDecoder.decode(it.groupValues[1], "UTF-8") }.getOrNull() }
            .mapNotNull(::normalizeTrackerUrl)
            .map { it.lowercase() }
            .toMutableSet()
        val builder = StringBuilder(magnetUri)
        for (raw in extra) {
            val norm = normalizeTrackerUrl(raw) ?: continue
            if (!existing.add(norm.lowercase())) continue
            val encoded = URLEncoder.encode(norm, "UTF-8")
            builder.append(if (builder.contains('?')) '&' else '?').append("tr=").append(encoded)
        }
        return builder.toString()
    }
}
