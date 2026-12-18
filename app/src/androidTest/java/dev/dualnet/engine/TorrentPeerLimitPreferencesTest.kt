package dev.dualnet.engine

import android.content.Context
import android.content.SharedPreferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TorrentPeerLimitPreferencesTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().context
    private val name = "torrent_peer_limit_test_${System.nanoTime()}"
    private lateinit var prefs: SharedPreferences

    @Before fun setUp() {
        prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
    }

    @After fun tearDown() {
        context.deleteSharedPreferences(name)
    }

    @Test fun savedLimitIsReadBack() {
        assertEquals(500, TorrentPeerLimit.read(prefs))
        assertTrue(prefs.edit().putInt(TorrentPeerLimit.KEY, 5_000).commit())
        assertEquals(5_000, TorrentPeerLimit.read(context.getSharedPreferences(name, Context.MODE_PRIVATE)))
    }

    @Test fun invalidStoredValuesUseDefault() {
        assertTrue(prefs.edit().putInt(TorrentPeerLimit.KEY, 5_001).commit())
        assertEquals(500, TorrentPeerLimit.read(prefs))
        assertTrue(prefs.edit().putString(TorrentPeerLimit.KEY, "invalid").commit())
        assertEquals(500, TorrentPeerLimit.read(prefs))
    }
}
