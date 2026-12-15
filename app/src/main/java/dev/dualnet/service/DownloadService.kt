package dev.dualnet.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import dev.dualnet.MainActivity
import dev.dualnet.R
import dev.dualnet.core.format.SpeedFormat
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.storage.DownloadFolder
import dev.dualnet.engine.DownloadBackend
import dev.dualnet.engine.DownloadEngine
import dev.dualnet.engine.DownloadProgress
import dev.dualnet.engine.DownloadRequest
import dev.dualnet.engine.DownloadResult
import dev.dualnet.engine.DownloadState
import dev.dualnet.engine.TorrentEngine
import java.io.File
import java.util.Locale

/**
 * Foreground download service (BUG-01): owns the engine so downloads
 * continue with the screen off / app backgrounded, with a live
 * notification. Same-process companion state feeds the Activity UI.
 */
class DownloadService : Service() {

    companion object {
        const val ACTION_START = "dev.dualnet.action.START_DOWNLOAD"
        const val ACTION_PAUSE = "dev.dualnet.action.PAUSE_DOWNLOAD"
        const val ACTION_DISCARD = "dev.dualnet.action.DISCARD_DOWNLOAD"
        private const val CHANNEL_ID = "downloads"
        private const val NOTIFICATION_ID = 41

        @Volatile var latestProgress: DownloadProgress? = null
        @Volatile var listener: ((DownloadProgress) -> Unit)? = null
        @Volatile var lastResult: DownloadResult? = null
        @Volatile var engine: DownloadBackend? = null
        @Volatile var running: Boolean = false
        @Volatile private var lastDestPath: String? = null
        @Volatile private var lastUrl: String? = null

        /**
         * Discard is deferred while a download is running: deleting the staging
         * files while a worker still writes them lets the worker recreate them,
         * so the download thread performs the deletion once it has stopped.
         */
        @Volatile private var discardRequested = false

        private fun discardFor(url: String?, file: File) {
            if (url?.startsWith("magnet:", ignoreCase = true) == true) {
                file.deleteRecursively()
            } else {
                DownloadEngine.discardFiles(file)
            }
        }

        fun start(
            context: Context,
            url: String,
            destPath: String,
            allowCellular: Boolean,
            destTreeUri: String? = null,
        ) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_START
                putExtra("url", url)
                putExtra("destPath", destPath)
                putExtra("allowCellular", allowCellular)
                putExtra("destTreeUri", destTreeUri)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun pause(context: Context) {
            context.startService(
                Intent(context, DownloadService::class.java).setAction(ACTION_PAUSE),
            )
        }

        fun discard(context: Context) {
            context.startService(
                Intent(context, DownloadService::class.java).setAction(ACTION_DISCARD),
            )
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                engine?.pause()
                return START_NOT_STICKY
            }
            ACTION_DISCARD -> {
                val dest = lastDestPath?.let { File(it) }
                val stillWriting = engine != null
                engine?.cancel()
                when {
                    dest == null -> Unit
                    stillWriting -> discardRequested = true
                    else -> discardFor(lastUrl, dest)
                }
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                if (running) return START_NOT_STICKY
                val url = intent.getStringExtra("url") ?: return START_NOT_STICKY
                val destPath = intent.getStringExtra("destPath") ?: return START_NOT_STICKY
                val allowCellular = intent.getBooleanExtra("allowCellular", false)
                // Re-validated here, not trusted from the caller: a folder can be
                // revoked between the tap and the service starting. A null result
                // is exactly the default Download/DualNet/ path.
                val destTreeUri = intent.getStringExtra("destTreeUri")
                    ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                    ?.takeIf { DownloadFolder.isReachable(applicationContext, it) }
                lastDestPath = destPath
                lastUrl = url
                discardRequested = false
                lastNotifiedText = null
                createChannel()
                startForegroundCompat(buildNotification(url.substringAfterLast('/'), 0L, 0L, downloading = true))
                running = true
                lastResult = null
                Thread {
                    // magnet: links go to the BitTorrent backend; everything else
                    // is a direct HTTP(S) download over the bonded networks.
                    val isTorrent = url.startsWith("magnet:", ignoreCase = true)
                    val registry = if (isTorrent) null else NetworkRegistry(applicationContext)
                    val torrentEngine = if (isTorrent) TorrentEngine(applicationContext) else null
                    val httpEngine = if (isTorrent) {
                        null
                    } else {
                        DownloadEngine(applicationContext, registry!!)
                    }
                    engine = torrentEngine ?: httpEngine
                    try {
                        val request = DownloadRequest(
                            url = url,
                            destFile = File(destPath),
                            allowCellular = allowCellular,
                            destTreeUri = destTreeUri,
                            onProgress = { progress ->
                                latestProgress = progress
                                listener?.invoke(progress)
                                updateNotification(progress)
                            },
                        )
                        val result = torrentEngine?.download(request) ?: httpEngine!!.download(request)
                        lastResult = if (torrentEngine != null && destTreeUri != null) {
                            publishTorrent(result, torrentEngine, destTreeUri)
                        } else {
                            result
                        }
                    } finally {
                        engine = null
                        running = false
                        registry?.close()
                        if (discardRequested) {
                            discardRequested = false
                            lastDestPath?.let { discardFor(lastUrl, File(it)) }
                        }
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }.apply { name = "dualnet-download-service"; start() }
                return START_NOT_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    /**
     * Copy a finished torrent into the folder the user picked.
     *
     * Only a COMPLETE torrent is published; paused/cancelled never get here.
     * On success the app-private copy is deleted (the user chose copy-on-publish
     * staging). On failure everything is kept — the pieces stay on disk, so
     * re-adding the magnet re-checks and continues — and the download reports
     * FAILED rather than silently landing somewhere the user did not pick.
     */
    private fun publishTorrent(
        result: DownloadResult,
        torrent: TorrentEngine,
        treeUri: Uri,
    ): DownloadResult {
        if (result.state != DownloadState.COMPLETE) return result
        val produced = torrent.producedContent() ?: result.file
        if (!produced.exists()) {
            return result.copy(
                state = DownloadState.FAILED,
                error = "couldn't save to the chosen folder: the torrent wrote nothing to copy",
            )
        }
        return when (val outcome = DownloadFolder.publish(applicationContext, treeUri, produced, produced.name)) {
            is DownloadFolder.Outcome.Published -> {
                // Delete only the payload; saveRoot is libtorrent's own root and
                // removing it would take unrelated downloads with it.
                runCatching { produced.deleteRecursively() }
                result.copy(file = produced, publishedUri = outcome.uri)
            }
            is DownloadFolder.Outcome.Failed -> result.copy(
                state = DownloadState.FAILED,
                error = "couldn't save to the chosen folder: ${outcome.reason}",
            )
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW,
            ).apply { description = "DualNet download progress" }
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(label: String, downloaded: Long, speedBps: Long, downloading: Boolean): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val text = if (downloading) {
            "${formatMB(downloaded)} · ${SpeedFormat.format(speedBps)}"
        } else {
            label
        }
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(if (downloading) "DualNet downloading" else "DualNet")
            .setContentText(text)
            .addAction(Notification.Action.Builder(null, "Pause", pausePendingIntent()).build())
            .setContentIntent(openIntent)
            .setOngoing(downloading)
            // ~2 updates/sec must not re-alert (sound/vibrate) or churn the
            // notification shade: that wakes the system constantly and drains
            // battery on low-power devices.
            .setOnlyAlertOnce(true)
            .setDefaults(0)
            .build()
    }

    private fun pausePendingIntent(): PendingIntent {
        val intent = Intent(this, DownloadService::class.java).setAction(ACTION_PAUSE)
        return PendingIntent.getService(
            this, 1, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private var lastNotifiedText: String? = null

    private fun updateNotification(progress: DownloadProgress) {
        val label = lastDestPath?.substringAfterLast('/') ?: "download"
        val downloading = progress.state == DownloadState.DOWNLOADING || progress.state == DownloadState.PROBING
        // Throttle: only post when the visible text actually changes, so a
        // 2 Hz engine tick does not become 2 notification-system round trips.
        val text = if (downloading) {
            "${formatMB(progress.downloadedBytes)} · ${SpeedFormat.format(progress.combinedSpeedBps)}"
        } else {
            label
        }
        if (text == lastNotifiedText) return
        lastNotifiedText = text
        val notification = buildNotification(
            label, progress.downloadedBytes, progress.combinedSpeedBps, downloading,
        )
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIFICATION_ID, notification)
    }

    private fun formatMB(bytes: Long): String =
        String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
}
