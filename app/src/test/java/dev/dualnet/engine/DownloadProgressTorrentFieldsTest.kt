package dev.dualnet.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadProgressTorrentFieldsTest {
    @Test fun defaultsAreNullTorrentFields() {
        val p = DownloadProgress(DownloadState.PROBING, -1L, 0L, emptyMap(), emptyMap(), 0L, 0, 0)
        assertNull(p.numPeers); assertNull(p.uploadedBytes); assertNull(p.pieceBitfield)
        assertTrue(p.peers.isEmpty() && p.trackers.isEmpty() && p.files.isEmpty())
    }

    @Test fun terminalClearsLiveConnectionButKeepsTotals() {
        val p = DownloadProgress(DownloadState.PAUSED, 100L, 40L, emptyMap(), emptyMap(), 0L, 0, 0,
            uploadedBytes = 9L, uploadSpeedBps = 5L, numPeers = 3, listPeers = 21, numSeeds = 2, listSeeds = 660,
            peers = listOf(TorrentPeerFact("1.2.3.4:6881", "qBittorrent", 1L, 0L, 10L, 0L, 0.5f)),
            pieceBitfield = booleanArrayOf(true, false))
        val c = p.clearedForTerminal()
        assertEquals(0, c.numPeers); assertEquals(0, c.numSeeds); assertEquals(0L, c.uploadSpeedBps)
        assertTrue(c.peers.isEmpty())
        assertEquals(21, c.listPeers); assertEquals(660, c.listSeeds); assertEquals(9L, c.uploadedBytes)
        assertArrayEquals(booleanArrayOf(true, false), c.pieceBitfield)
    }

    @Test fun downloadingUnchangedByTerminalClearing() {
        val p = DownloadProgress(DownloadState.DOWNLOADING, 100L, 40L, emptyMap(), emptyMap(), 1L, 0, 0, numPeers = 3)
        assertSame(p, p.clearedForTerminal())
    }

    @Test fun samePanelContentIgnoresOtherFieldsButSeesBitfieldChanges() {
        val base = DownloadProgress(DownloadState.DOWNLOADING, 100L, 40L, emptyMap(), emptyMap(), 1L, 0, 0,
            completedPieces = 1, totalPieces = 2,
            pieceBitfield = booleanArrayOf(true, false),
            peers = listOf(TorrentPeerFact("1.2.3.4:6881", "qB", 1L, 0L, 1L, 0L, 0.5f)))
        val sameContent = base.copy(downloadedBytes = 99L, pieceBitfield = booleanArrayOf(true, false))
        assertTrue(base.hasSameTorrentPanelContent(sameContent))
        assertTrue(!base.hasSameTorrentPanelContent(sameContent.copy(pieceBitfield = booleanArrayOf(true, true))))
        assertTrue(!base.hasSameTorrentPanelContent(sameContent.copy(completedPieces = 2)))
        assertTrue(!base.hasSameTorrentPanelContent(sameContent.copy(peers = emptyList())))
        assertTrue(!base.hasSameTorrentPanelContent(null))
    }
}
