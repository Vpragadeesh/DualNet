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
)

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
    val dailyCellularCapBytes: Long = 1_073_741_824L, // 1 GiB default (design decision)
    val onProgress: (DownloadProgress) -> Unit = {},
)
