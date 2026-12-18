package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TorrentMagnetTest {

    private val hex = "dd8255ecdc7ca55fb0bbf81323d87062db1f6d1c"

    @Test
    fun `hex info hash is extracted from a magnet`() {
        val magnet = "magnet:?xt=urn:btih:$hex&dn=Big+Buck+Bunny&tr=udp%3A%2F%2Ftracker.opentrackr.org%3A1337"
        assertEquals(hex, TorrentEngine.magnetInfoHash(magnet))
    }

    @Test
    fun `base32 info hash is converted to hex`() {
        // Same 20-byte hash as above, in the 32-character base32 magnet form.
        val magnet = "magnet:?xt=urn:btih:3WBFL3G4PSSV7MF37AJSHWDQMLNR63I4&dn=Big+Buck+Bunny"
        assertEquals(hex, TorrentEngine.magnetInfoHash(magnet))
    }

    @Test
    fun `magnet without a usable info hash yields null`() {
        assertNull(TorrentEngine.magnetInfoHash("magnet:?dn=no+hash+here"))
        assertNull(TorrentEngine.magnetInfoHash("magnet:?xt=urn:btih:notavalidhash&dn=x"))
        assertNull(TorrentEngine.magnetInfoHash("https://example.com/file.zip"))
    }

    @Test
    fun `http trackers are appended once and stay url encoded`() {
        val magnet = "magnet:?xt=urn:btih:$hex&dn=Test"
        val augmented = TorrentEngine.magnetWithHttpTrackers(magnet)

        assertTrue(augmented.contains("tr=http%3A%2F%2Ftracker.openbittorrent.com%3A80%2Fannounce"))
        // Idempotent: adding again must not duplicate trackers.
        assertEquals(augmented, TorrentEngine.magnetWithHttpTrackers(augmented))
        // The original magnet content is preserved.
        assertTrue(augmented.startsWith(magnet))
    }

    @Test
    fun `non magnet input passes through untouched`() {
        val url = "https://proof.ovh.net/files/10Mb.dat"
        assertEquals(url, TorrentEngine.magnetWithHttpTrackers(url))
    }

    @Test
    fun `torrent url detector recognizes magnet and torrent file links only`() {
        assertTrue(TorrentEngine.isTorrentUrl("magnet:?xt=urn:btih:$hex"))
        assertTrue(TorrentEngine.isTorrentUrl("https://archlinux.org/releases/archlinux.torrent?token=1"))
        assertFalse(TorrentEngine.isTorrentUrl("https://proof.ovh.net/files/100Mb.dat"))
    }

    @Test
    fun `TorrentTrackers normalizes and deduplicates tracker URLs`() {
        assertNull(TorrentTrackers.normalizeTrackerUrl("ftp://bad.example/announce"))
        assertEquals("udp://tracker.opentrackr.org:1337/announce", TorrentTrackers.normalizeTrackerUrl("  udp://tracker.opentrackr.org:1337/announce/ "))
        val merged = TorrentTrackers.mergeTrackers(
            listOf("udp://tracker.opentrackr.org:1337/announce/"),
            listOf("UDP://tracker.opentrackr.org:1337/announce", "https://tracker.tamersunion.org:443/announce"),
        )
        assertEquals(2, merged.size)
    }
}
