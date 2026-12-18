package dev.dualnet.engine

import android.content.SharedPreferences

internal object TorrentPeerLimit {
    const val KEY = "torrent_max_peers"
    const val DEFAULT = 500
    const val MIN = 2
    const val MAX = 5_000

    fun parse(value: String): Int? = value.trim().toIntOrNull()?.takeIf { it in MIN..MAX }

    fun fromStored(value: Int): Int = value.takeIf { it in MIN..MAX } ?: DEFAULT

    fun read(prefs: SharedPreferences): Int =
        fromStored(runCatching { prefs.getInt(KEY, DEFAULT) }.getOrDefault(DEFAULT))
}
