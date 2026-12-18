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
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Foreground download service (BUG-01): owns the engine so downloads
 * continue with the screen off / app backgrounded, with a live
 * notification and persistent session state across Activity recreation.
 */
class DownloadService : Service() {

    companion object {
        const val ACTION_START = "dev.dualnet.action.START_DOWNLOAD"
        const val ACTION_PAUSE = "dev.dualnet.action.PAUSE_DOWNLOAD"
        const val ACTION_DISCARD = "dev.dualnet.action.DISCARD_DOWNLOAD"
        private const val CHANNEL_ID = "downloads"
        private const val NOTIFICATION_ID = 41
        private const val MAX_LOG_LINES = 40

        private const val KEY_PAUSED_URL = "session_paused_url"
        private const val KEY_PAUSED_DEST = "session_paused_dest"
        private const val KEY_PAUSED_CELLULAR = "session_paused_cellular"
        private const val KEY_PAUSED_PRODUCED = "session_paused_produced"
        private const val KEY_PAUSED_HASH = "session_paused_hash"

        data class SessionInfo(
            val url: String,
            val destPath: String,
            val allowCellular: Boolean,
            val fileName: String? = null,
            val producedPath: String? = null,
            val infoHash: String? = null,
        )

        @Volatile var latestProgress: DownloadProgress? = null
        @Volatile var listener: ((DownloadProgress) -> Unit)? = null
        @Volatile var lastResult: DownloadResult? = null
        @Volatile var engine: DownloadBackend? = null
        @Volatile var running: Boolean = false
        /** True only while an active transfer is executing (cleared before post-stop cleanup). */
        @Volatile var activeTransfer: Boolean = false
        @Volatile var sessionInfo: SessionInfo? = null

        private val serviceExecutor = Executors.newSingleThreadExecutor { r ->
            Thread(r, "dualnet-download-service")
        }
        private val queuedStarts = AtomicInteger(0)
        private val sessionGeneration = AtomicInteger(0)

        private val logBuffer = ArrayDeque<String>(MAX_LOG_LINES)

        fun appendLog(line: String) {
            synchronized(logBuffer) {
                if (logBuffer.size >= MAX_LOG_LINES) logBuffer.removeFirst()
                logBuffer.addLast(line)
            }
        }

        fun logsSnapshot(): String = synchronized(logBuffer) { logBuffer.joinToString("\n") }

        fun clearLogs() = synchronized(logBuffer) { logBuffer.clear() }

        /**
         * Discard is deferred while a download is running: deleting the staging
         * files while a worker still writes them lets the worker recreate them,
         * so the download thread performs the deletion once it has stopped.
         */
        @Volatile private var discardRequested = false

        private fun discardFor(url: String?, file: File?, producedPath: String?, infoHash: String? = null) {
            if (url != null && TorrentEngine.isTorrentUrl(url)) {
                file?.let { runCatching { it.deleteRecursively() } }
                producedPath?.let { runCatching { File(it).deleteRecursively() } }
                val hash = infoHash ?: TorrentEngine.magnetInfoHash(url)
                if (hash != null && file?.parentFile != null) {
                    TorrentEngine.clearResumeFiles(file.parentFile!!, hash)
                }
            } else {
                file?.let { DownloadEngine.discardFiles(it) }
            }
        }

        fun loadPersistedPaused(context: Context): SessionInfo? {
            val prefs = context.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE)
            val url = prefs.getString(KEY_PAUSED_URL, null) ?: return null
            val dest = prefs.getString(KEY_PAUSED_DEST, null) ?: return null
            val allowCell = prefs.getBoolean(KEY_PAUSED_CELLULAR, true)
            val produced = prefs.getString(KEY_PAUSED_PRODUCED, null)
            val hash = prefs.getString(KEY_PAUSED_HASH, null)
            return SessionInfo(url, dest, allowCell, File(dest).name, produced, hash)
        }

        private fun savePersistedPaused(context: Context, info: SessionInfo) {
            context.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_PAUSED_URL, info.url)
                .putString(KEY_PAUSED_DEST, info.destPath)
                .putBoolean(KEY_PAUSED_CELLULAR, info.allowCellular)
                .putString(KEY_PAUSED_PRODUCED, info.producedPath)
                .putString(KEY_PAUSED_HASH, info.infoHash)
                .apply()
        }

        fun clearPersistedPaused(context: Context) {
            context.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE).edit()
                .remove(KEY_PAUSED_URL)
                .remove(KEY_PAUSED_DEST)
                .remove(KEY_PAUSED_CELLULAR)
                .remove(KEY_PAUSED_PRODUCED)
                .remove(KEY_PAUSED_HASH)
                .apply()
        }

        fun resetSession(context: Context) {
            latestProgress = null
            lastResult = null
            sessionInfo = null
            clearLogs()
            clearPersistedPaused(context)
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
            context.startForegroundService(intent)
        }

        fun pause(context: Context) {
            context.startService(
                Intent(context, DownloadService::class.java).setAction(ACTION_PAUSE),
            )
        }

        fun discard(
            context: Context,
            url: String? = sessionInfo?.url,
            destPath: String? = sessionInfo?.destPath,
            producedPath: String? = sessionInfo?.producedPath,
            infoHash: String? = sessionInfo?.infoHash,
        ) {
            context.startService(
                Intent(context, DownloadService::class.java).apply {
                    action = ACTION_DISCARD
                    putExtra("url", url)
                    putExtra("destPath", destPath)
                    putExtra("producedPath", producedPath)
                    putExtra("infoHash", infoHash)
                },
            )
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTimeout(startId: Int, fgsType: Int) {
        // Android 15+ enforces a 6-hour runtime limit on dataSync foreground services.
        // Pause gracefully so resume manifest/pieces are preserved without crashing.
        engine?.pause()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (running) {
            engine?.pause()
        }
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                engine?.pause()
                return START_NOT_STICKY
            }
            ACTION_DISCARD -> {
                val discardGen = sessionGeneration.get()
                val url = intent.getStringExtra("url") ?: sessionInfo?.url
                val destPath = intent.getStringExtra("destPath") ?: sessionInfo?.destPath
                val producedPath = intent.getStringExtra("producedPath") ?: sessionInfo?.producedPath
                val infoHash = intent.getStringExtra("infoHash") ?: sessionInfo?.infoHash
                val dest = destPath?.let { File(it) }
                val stillActive = engine != null || activeTransfer
                engine?.cancel()
                if (stillActive) {
                    discardRequested = true
                } else {
                    // Run on serviceExecutor so it strictly follows any in-progress cleanup.
                    serviceExecutor.execute {
                        discardFor(url, dest, producedPath, infoHash)
                        if (sessionGeneration.get() == discardGen) {
                            resetSession(applicationContext)
                        }
                    }
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelfResult(startId)
                }
                return START_NOT_STICKY
            }
            ACTION_START -> {
                if (activeTransfer) return START_NOT_STICKY
                val url = intent.getStringExtra("url") ?: return START_NOT_STICKY
                val destPath = intent.getStringExtra("destPath") ?: return START_NOT_STICKY
                val allowCellular = intent.getBooleanExtra("allowCellular", false)
                val destTreeUri = intent.getStringExtra("destTreeUri")
                    ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                    ?.takeIf { DownloadFolder.isReachable(applicationContext, it) }

                sessionGeneration.incrementAndGet()
                val initialName = File(destPath).name
                sessionInfo = SessionInfo(url, destPath, allowCellular, initialName, null)
                clearPersistedPaused(applicationContext)
                discardRequested = false
                lastNotifiedText = null
                createChannel()
                startForegroundCompat(buildNotification(initialName, 0L, 0L, downloading = true))
                activeTransfer = true
                running = true
                lastResult = null
                queuedStarts.incrementAndGet()
                serviceExecutor.execute {
                    val isTorrent = TorrentEngine.isTorrentUrl(url)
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
                                val resolvedHash = torrentEngine?.resolvedInfoHash()
                                val producedNow = torrentEngine?.producedContent()?.absolutePath
                                sessionInfo = sessionInfo?.let { cur ->
                                    cur.copy(
                                        fileName = progress.fileName ?: cur.fileName,
                                        producedPath = producedNow ?: cur.producedPath,
                                        infoHash = resolvedHash ?: cur.infoHash,
                                    )
                                }
                                latestProgress = progress
                                listener?.invoke(progress)
                                updateNotification(progress)
                            },
                        )
                        val rawResult = torrentEngine?.download(request, deferCompleteEmit = true)
                            ?: httpEngine!!.download(request)
                        val produced = torrentEngine?.producedContent()?.absolutePath
                        val resolvedHash = torrentEngine?.resolvedInfoHash()
                        if (produced != null || resolvedHash != null) {
                            sessionInfo = sessionInfo?.copy(
                                producedPath = produced ?: sessionInfo?.producedPath,
                                infoHash = resolvedHash ?: sessionInfo?.infoHash,
                            )
                        }
                        val finalResult = if (torrentEngine != null) {
                            val published = publishTorrent(rawResult, torrentEngine, destTreeUri)
                            // Sync UI/notification with actual publish outcome (COMPLETE or FAILED/PAUSED).
                            val base = latestProgress ?: DownloadProgress(
                                state = published.state,
                                totalBytes = published.totalBytes,
                                downloadedBytes = published.downloadedBytes,
                                bytesByTransport = emptyMap(),
                                speedBpsByTransport = emptyMap(),
                                combinedSpeedBps = 0L,
                                completedBlocks = 0,
                                totalBlocks = 0,
                            )
                            val finalProgress = base.copy(
                                state = published.state,
                                error = published.error,
                                fileName = published.file.name,
                            )
                            latestProgress = finalProgress
                            listener?.invoke(finalProgress)
                            updateNotification(finalProgress)
                            published
                        } else {
                            rawResult
                        }
                        lastResult = finalResult
                        if (finalResult.state == DownloadState.PAUSED) {
                            sessionInfo?.let { savePersistedPaused(applicationContext, it) }
                        } else if (finalResult.state == DownloadState.COMPLETE || finalResult.state == DownloadState.CANCELLED) {
                            clearPersistedPaused(applicationContext)
                        }
                    } finally {
                        engine = null
                        activeTransfer = false
                        registry?.close()
                        if (discardRequested) {
                            discardRequested = false
                            val info = sessionInfo
                            discardFor(info?.url, info?.destPath?.let { File(it) }, info?.producedPath, info?.infoHash)
                            resetSession(applicationContext)
                        }
                        val remaining = queuedStarts.decrementAndGet()
                        if (remaining <= 0) {
                            running = false
                            stopForeground(STOP_FOREGROUND_REMOVE)
                        }
                        stopSelfResult(startId)
                    }
                }
                return START_NOT_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    private fun publishTorrent(
        result: DownloadResult,
        torrent: TorrentEngine,
        treeUri: Uri?,
    ): DownloadResult {
        if (result.state != DownloadState.COMPLETE) return result
        val produced = torrent.producedContent() ?: result.file
        if (!produced.exists()) {
            return result.copy(
                state = DownloadState.FAILED,
                error = "couldn't save to the chosen folder: the torrent wrote nothing to copy",
            )
        }
        if (treeUri != null) {
            return when (val outcome = DownloadFolder.publish(applicationContext, treeUri, produced, produced.name)) {
                is DownloadFolder.Outcome.Published -> {
                    runCatching { produced.deleteRecursively() }
                    result.copy(file = produced, publishedUri = outcome.uri)
                }
                is DownloadFolder.Outcome.Failed -> result.copy(
                    state = DownloadState.FAILED,
                    error = "couldn't save to the chosen folder: ${outcome.reason}",
                )
            }
        }
        return when (val outcome = DownloadFolder.publishToPublicDownloads(applicationContext, produced, produced.name)) {
            is DownloadFolder.PublicOutcome.Published ->
                result.copy(file = produced, publishedUri = if (outcome.isDirectory) null else outcome.uri)
            DownloadFolder.PublicOutcome.Failed -> result.copy(file = produced, publishedUri = null)
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW,
        ).apply { description = "DualNet download progress" }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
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
        val builder = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(if (downloading) "DualNet downloading" else "DualNet")
            .setContentText(text)
            .setContentIntent(openIntent)
            .setOngoing(downloading)
            .setOnlyAlertOnce(true)
        if (downloading) {
            builder.addAction(Notification.Action.Builder(null, "Pause", pausePendingIntent()).build())
        }
        return builder.build()
    }

    private fun pausePendingIntent(): PendingIntent {
        val intent = Intent(this, DownloadService::class.java).setAction(ACTION_PAUSE)
        return PendingIntent.getService(
            this, 1, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private var lastNotifiedText: String? = null

    private fun updateNotification(progress: DownloadProgress) {
        val label = sessionInfo?.fileName
            ?: sessionInfo?.destPath?.substringAfterLast('/')
            ?: "download"
        val downloading = progress.state == DownloadState.DOWNLOADING || progress.state == DownloadState.PROBING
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
