package dev.dualnet.engine

import java.io.File

/**
 * Control surface shared by the two download backends:
 *  - [DownloadEngine]: direct HTTP(S) links, Range chunks bonded over Wi-Fi + cellular
 *  - [TorrentEngine]: BitTorrent (magnet links)
 *
 * Both run blocking work on the service thread and report through
 * [DownloadRequest.onProgress]; pause/cancel are safe to call from any thread.
 */
interface DownloadBackend {
    /** Stop at the next safe point, keeping partial data + resume state. */
    fun pause()

    /** Stop and mark the download cancelled (partial data is kept for discard()). */
    fun cancel()

    /** Remove staged/partial data for [destFile] (after cancel or a failed start). */
    fun discard(destFile: File)
}
