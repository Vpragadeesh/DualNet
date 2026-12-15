package dev.dualnet.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test fun defaultIsDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored(null))
    @Test fun unknownFallsBackToDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored("bogus"))
    @Test fun cycleOrderWraps() {
        assertEquals(ThemeMode.AMOLED, ThemeMode.DARK.next())
        assertEquals(ThemeMode.LIGHT, ThemeMode.AMOLED.next())
        assertEquals(ThemeMode.DARK, ThemeMode.LIGHT.next())
    }
    @Test fun storedRoundTrips() = ThemeMode.entries.forEach {
        assertEquals(it, ThemeMode.fromStored(it.stored))
    }
}
