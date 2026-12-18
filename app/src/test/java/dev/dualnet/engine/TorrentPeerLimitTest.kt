package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TorrentPeerLimitTest {
    @Test fun `default remains 500 peers`() {
        assertEquals(500, TorrentPeerLimit.DEFAULT)
    }

    @Test fun `accepts whole numbers within the permitted range`() {
        assertEquals(2, TorrentPeerLimit.parse("2"))
        assertEquals(500, TorrentPeerLimit.parse(" 500 "))
        assertEquals(5_000, TorrentPeerLimit.parse("5000"))
    }

    @Test fun `rejects invalid and out of range input`() {
        listOf("", "1", "5001", "-10", "1.5", "peers", "999999999999").forEach {
            assertNull(TorrentPeerLimit.parse(it))
        }
    }

    @Test fun `invalid stored values fall back to the default`() {
        assertEquals(500, TorrentPeerLimit.fromStored(0))
        assertEquals(500, TorrentPeerLimit.fromStored(5_001))
        assertEquals(5_000, TorrentPeerLimit.fromStored(5_000))
    }
}
