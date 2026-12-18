package dev.dualnet.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TorrentPanelFormatTest {
    @Test fun fmtSizeCases() {
        assertEquals("—", TorrentPanelFormat.fmtSize(null))
        assertEquals("—", TorrentPanelFormat.fmtSize(-1L))
        assertEquals("999 B", TorrentPanelFormat.fmtSize(999L))
        assertEquals("1.5 KB", TorrentPanelFormat.fmtSize(1_500L))
        assertEquals("5.8 GB", TorrentPanelFormat.fmtSize(5_800_000_000L))
        assertEquals("0 B/5.8 GB", TorrentPanelFormat.fmtSizePair(0L, 5_800_000_000L))
    }

    @Test fun fmtDurationCases() {
        assertEquals("—", TorrentPanelFormat.fmtDuration(null))
        assertEquals("0 s", TorrentPanelFormat.fmtDuration(0L))
        assertEquals("45 s", TorrentPanelFormat.fmtDuration(45L))
        assertEquals("1 m 19 s", TorrentPanelFormat.fmtDuration(79L))
        assertEquals("1 h 1 m", TorrentPanelFormat.fmtDuration(3661L))
    }

    @Test fun fmtEtaCases() {
        assertEquals("—", TorrentPanelFormat.fmtEta(-1L, 100L))
        assertEquals("∞", TorrentPanelFormat.fmtEta(1_000L, 0L))
        assertEquals("∞", TorrentPanelFormat.fmtEta(1_000L, null))
        assertEquals("1 m 0 s", TorrentPanelFormat.fmtEta(60_000L, 1_000L))
    }

    @Test fun countRatioPercentCases() {
        assertEquals("0 (21)", TorrentPanelFormat.fmtCountPair(0, 21))
        assertEquals("—", TorrentPanelFormat.fmtCountPair(null, 21))
        assertEquals("3", TorrentPanelFormat.fmtCountPair(3, null))
        assertEquals("0.005", TorrentPanelFormat.fmtShareRatio(1_100L, 220_000L))
        assertEquals("—", TorrentPanelFormat.fmtShareRatio(1_100L, 0L))
        assertEquals("33%", TorrentPanelFormat.fmtPercent(1L, 3L))
        assertEquals("—", TorrentPanelFormat.fmtPercent(5L, 0L))
    }
}
