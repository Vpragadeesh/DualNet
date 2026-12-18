package dev.dualnet.ui

import java.util.Locale

/**
 * Pure formatting for the Flud-style panel: sizes, durations, ETA and
 * torrent counters. Null/unknown renders "—"; a zero speed with bytes
 * remaining renders "∞" (as Flud shows), never a fabricated number.
 */
object TorrentPanelFormat {

    fun fmtSize(bytes: Long?): String {
        if (bytes == null || bytes < 0L) return "—"
        val units = listOf("B", "KB", "MB", "GB", "TB")
        var value = bytes.toDouble()
        var unit = 0
        while (value >= 1000.0 && unit < units.lastIndex) {
            value /= 1000.0
            unit++
        }
        return if (unit == 0) {
            "${bytes} B"
        } else {
            String.format(Locale.US, "%.1f %s", value, units[unit])
        }
    }

    fun fmtSizePair(done: Long?, total: Long?): String = "${fmtSize(done)}/${fmtSize(total)}"

    fun fmtDuration(totalSec: Long?): String {
        if (totalSec == null || totalSec < 0L) return "—"
        val hours = totalSec / 3600
        val minutes = totalSec % 3600 / 60
        val seconds = totalSec % 60
        return when {
            hours > 0 -> "$hours h $minutes m"
            minutes > 0 -> "$minutes m $seconds s"
            else -> "$seconds s"
        }
    }

    fun fmtEta(remainingBytes: Long, speedBps: Long?): String {
        if (remainingBytes < 0L) return "—"
        if (speedBps == null || speedBps <= 0L) return "∞"
        val seconds = (remainingBytes + speedBps - 1) / speedBps
        return fmtDuration(seconds)
    }

    fun fmtCountPair(connected: Int?, known: Int?): String = when {
        connected == null -> "—"
        known == null -> "$connected"
        else -> "$connected ($known)"
    }

    fun fmtShareRatio(uploaded: Long?, downloaded: Long): String {
        if (uploaded == null || downloaded <= 0L) return "—"
        return String.format(Locale.US, "%.3f", uploaded.toDouble() / downloaded.toDouble())
    }

    fun fmtPercent(done: Long, total: Long): String {
        if (total <= 0L) return "—"
        val pct = (done * 100 / total).coerceIn(0L, 100L)
        return "$pct%"
    }
}
