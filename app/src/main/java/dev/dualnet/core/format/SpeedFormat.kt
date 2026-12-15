package dev.dualnet.core.format

import java.util.Locale

/**
 * Human speed formatting (Plexo-style): largest unit with a readable
 * value — B/s, KB/s, MB/s, then GB/s. Pure/junit-testable; JSON export
 * keeps raw integer bits/sec, this is presentation only.
 */
object SpeedFormat {

    /** Returns (value, unit) e.g. ("166.9", "MB/s"). */
    fun parts(bps: Long): Pair<String, String> {
        if (bps < 0) return "—" to "B/s"
        return when {
            bps < 1_000L -> bps.toString() to "B/s"
            bps < 1_000_000L -> adaptive(bps / 1_000.0) to "KB/s"
            bps < 1_000_000_000L -> adaptive(bps / 1_000_000.0) to "MB/s"
            else -> String.format(Locale.US, "%.2f", bps / 1_000_000_000.0) to "GB/s"
        }
    }

    fun format(bps: Long): String {
        val (value, unit) = parts(bps)
        return "$value $unit"
    }

    private fun adaptive(value: Double): String {
        val formatted = String.format(Locale.US, "%.1f", value)
        return if (formatted.endsWith(".0")) formatted.dropLast(2) else formatted
    }
}
