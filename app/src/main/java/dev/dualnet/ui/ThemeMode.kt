package dev.dualnet.ui

/** App appearance chosen in Settings. Pure JVM so the cycle is unit-testable. */
enum class ThemeMode(val stored: String, val label: String) {
    DARK("dark", "Dark"),
    AMOLED("amoled", "AMOLED Dark"),
    LIGHT("light", "Light");

    fun next(): ThemeMode = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.stored == value } ?: DARK
    }
}
