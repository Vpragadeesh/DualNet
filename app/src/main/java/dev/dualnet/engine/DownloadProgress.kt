package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import java.io.File

enum class DownloadState { PROBING, DOWNLOADING, PAUSED, COMPLETE, FAILED, CANCELLED }

/** Immutable progress snapshot emitted ~2x/sec by the engine ticker. */
data class DownloadProgress(
    val state: DownloadState,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val bytesByTransport: Map<Transport, Long>,
    val speedBpsByTransport: Map<Transport, Long>,
    val combinedSpeedBps: Long,
    val completedBlocks: Int,
    val totalBlocks: Int,
    val elapsedMs: Long = 0L,
    /** Elapsed since first byte transferred (excludes probing); for completion averages. */
    val transferElapsedMs: Long = 0L,
    /** Bytes transferred in THIS session (excludes resumed bytes); completion averages must use this. */
    val sessionBytes: Long = 0L,
    val error: String? = null,
    /** Resolved filename (from Content-Disposition or torrent metadata) when known. */
    val fileName: String? = null,
    // Torrent-only facts (Flud-style panel). Null/empty for direct downloads:
    // the UI renders null as "—", never as a real zero.
    val uploadedBytes: Long? = null,
    val uploadSpeedBps: Long? = null,
    val numPeers: Int? = null,
    val listPeers: Int? = null,
    val numSeeds: Int? = null,
    val listSeeds: Int? = null,
    val activeDurationSec: Long? = null,
    val seedingDurationSec: Long? = null,
    val availability: Float? = null,
    val completedPieces: Int? = null,
    val totalPieces: Int? = null,
    val pieceLengthBytes: Long? = null,
    val pieceBitfield: BooleanArray? = null,
    val peers: List<TorrentPeerFact> = emptyList(),
    val trackers: List<TrackerFact> = emptyList(),
    val files: List<TorrentFileFact> = emptyList(),
)

/** One connected torrent peer, as displayed in the Peers tab. */
data class TorrentPeerFact(
    val remote: String,
    val client: String,
    val downSpeedBps: Long,
    val upSpeedBps: Long,
    val downloadedBytes: Long,
    val uploadedBytes: Long,
    val progress: Float,
)

/** One announced tracker; scrape counts are null when libtorrent has none. */
data class TrackerFact(
    val url: String,
    val working: Boolean?,
    val scrapeComplete: Int?,
    val scrapeIncomplete: Int?,
)

/** One file inside a torrent, with its completed byte count. */
data class TorrentFileFact(
    val name: String,
    val sizeBytes: Long,
    val completedBytes: Long,
)

/**
 * Terminal/paused snapshot: live-connection fields are cleared (a paused
 * torrent shows 0 connected but keeps known totals, as in Flud), while
 * uploaded bytes, durations, trackers and the piece bitfield are retained.
 */
fun DownloadProgress.clearedForTerminal(): DownloadProgress =
    if (state == DownloadState.PAUSED || state == DownloadState.COMPLETE ||
        state == DownloadState.FAILED || state == DownloadState.CANCELLED
    ) {
        copy(numPeers = 0, numSeeds = 0, uploadSpeedBps = 0L, peers = emptyList())
    } else {
        this
    }

/**
 * True when the torrent-panel lists/bitfield are unchanged from [other], so
 * the UI can skip rebuilding those tabs on every progress tick. The engine
 * resamples pieces only every ≥5 s (a fresh array with often identical
 * content), so the bitfield is compared by content, not identity.
 */
fun DownloadProgress.hasSameTorrentPanelContent(other: DownloadProgress?): Boolean {
    if (other == null) return false
    if (peers != other.peers || trackers != other.trackers || files != other.files) return false
    if (completedPieces != other.completedPieces || totalPieces != other.totalPieces) return false
    val mine = pieceBitfield
    val theirs = other.pieceBitfield
    return when {
        mine == null && theirs == null -> true
        mine == null || theirs == null -> false
        else -> mine.contentEquals(theirs)
    }
}

data class DownloadResult(
    val state: DownloadState,
    /** Final published file on COMPLETE; staging file otherwise. */
    val file: File,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val error: String? = null,
    /** MediaStore Downloads URI when published there (BUG-05); null on app-private fallback. */
    val publishedUri: android.net.Uri? = null,
)

data class DownloadRequest(
    val url: String,
    /** Final destination file (engine stages to `<dest>.download` then renames). */
    val destFile: File,
    val allowCellular: Boolean,
    val streamsPerNetwork: Int = 4,
    /**
     * Folder the user picked in Settings, when one is chosen and still granted.
     * Null keeps the MediaStore `Download/DualNet/` behaviour. Staging, resume
     * and block accounting never depend on it.
     */
    val destTreeUri: android.net.Uri? = null,
    val onProgress: (DownloadProgress) -> Unit = {},
)
