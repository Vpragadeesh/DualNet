package dev.dualnet

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Switch
import android.widget.EditText
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.AdapterView
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.NetworkSnapshotEntry
import dev.dualnet.engine.DownloadState
import dev.dualnet.service.DownloadService
import dev.dualnet.engine.DownloadResult
import dev.dualnet.engine.DownloadRequest
import dev.dualnet.engine.DownloadProgress
import dev.dualnet.engine.DownloadEngine
import dev.dualnet.engine.TorrentEngine
import dev.dualnet.core.format.SpeedFormat
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import dev.dualnet.ui.CombineDiagramView
import dev.dualnet.ui.ThemeMode
import java.io.File
import java.util.Locale

/**
 * Mobile Plexo adaptation: graphite panel, teal Wi-Fi / amber cellular,
 * hero combine band, download card, per-network rows, verdict banner,
 * bottom tabs. Downloads run in DownloadService via the engine.
 */
class MainActivity : Activity() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val registry by lazy { NetworkRegistry(applicationContext) }

    private lateinit var startButton: Button
    private lateinit var cancelButton: Button
    private lateinit var shareButton: Button
    private lateinit var verdictText: TextView
    private lateinit var verdictBanner: LinearLayout
    private lateinit var logText: TextView
    private lateinit var statusPill: TextView
    private lateinit var ratioPill: TextView
    private lateinit var totalSpeedText: TextView
    private lateinit var totalUnitText: TextView
    private lateinit var statWifiText: TextView
    private lateinit var statCellText: TextView
    private lateinit var statCombinedText: TextView
    private lateinit var combineView: CombineDiagramView
    private lateinit var urlInput: EditText
    private lateinit var cellularSwitch: Switch
    private lateinit var fileNameText: TextView
    private lateinit var fileTileText: TextView
    private lateinit var downloadSubline: TextView
    private lateinit var segmentBar: LinearLayout
    private lateinit var chunkCaption: TextView
    private lateinit var wifiSpeedText: TextView
    private lateinit var wifiMetaText: TextView
    private lateinit var wifiProgress: ProgressBar
    private lateinit var cellSpeedText: TextView
    private lateinit var cellMetaText: TextView
    private lateinit var cellProgress: ProgressBar
    private lateinit var networksList: LinearLayout
    private lateinit var networksSummary: TextView
    private lateinit var saveLocationRow: LinearLayout
    private lateinit var saveLocationValue: TextView
    private lateinit var saveLocationReset: TextView
    private lateinit var themeSpinner: Spinner
    private lateinit var amoledRow: LinearLayout
    private lateinit var amoledSwitch: Switch
    private var themeMode: ThemeMode = ThemeMode.DARK
    private var amoledPref: Boolean = false

    private lateinit var screens: List<View>
    private lateinit var tabRoots: List<LinearLayout>
    private lateinit var tabIndicators: List<View>
    private lateinit var tabIcons: List<ImageView>
    private lateinit var tabLabels: List<TextView>

    @Volatile private var activeEngine: DownloadEngine? = null
    @Volatile private var pausedRequest: DownloadRequest? = null
    @Volatile private var lastRequest: DownloadRequest? = null
    @Volatile private var lastResult: DownloadResult? = null
    @Volatile private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)
        themeMode = ThemeMode.fromStored(prefs.getString(KEY_THEME, null))
        // Migrates the old cycle value: a stored AMOLED means the toggle was on.
        amoledPref = prefs.getBoolean(KEY_AMOLED, themeMode == ThemeMode.AMOLED)
        setTheme(styleFor(themeMode))
        setContentView(R.layout.activity_main)

        startButton = findViewById(R.id.startButton)
        cancelButton = findViewById(R.id.cancelButton)
        shareButton = findViewById(R.id.shareButton)
        verdictText = findViewById(R.id.verdictText)
        verdictBanner = findViewById(R.id.verdictBanner)
        logText = findViewById(R.id.logText)
        statusPill = findViewById(R.id.statusPill)
        ratioPill = findViewById(R.id.ratioPill)
        totalSpeedText = findViewById(R.id.totalSpeedText)
        totalUnitText = findViewById(R.id.totalUnitText)
        statWifiText = findViewById(R.id.statWifiText)
        statCellText = findViewById(R.id.statCellText)
        statCombinedText = findViewById(R.id.statCombinedText)
        combineView = findViewById(R.id.combineView)
        urlInput = findViewById(R.id.urlInput)
        cellularSwitch = findViewById(R.id.cellularSwitch)
        fileNameText = findViewById(R.id.fileNameText)
        fileTileText = findViewById(R.id.fileTileText)
        downloadSubline = findViewById(R.id.downloadSubline)
        segmentBar = findViewById(R.id.segmentBar)
        chunkCaption = findViewById(R.id.chunkCaption)
        wifiSpeedText = findViewById(R.id.wifiSpeedText)
        wifiMetaText = findViewById(R.id.wifiMetaText)
        wifiProgress = findViewById(R.id.wifiProgress)
        cellSpeedText = findViewById(R.id.cellSpeedText)
        cellMetaText = findViewById(R.id.cellMetaText)
        cellProgress = findViewById(R.id.cellProgress)
        networksList = findViewById(R.id.networksList)
        networksSummary = findViewById(R.id.networksSummary)
        saveLocationRow = findViewById(R.id.saveLocationRow)
        saveLocationValue = findViewById(R.id.saveLocationValue)
        saveLocationReset = findViewById(R.id.saveLocationReset)
        themeSpinner = findViewById(R.id.themeSpinner)
        amoledRow = findViewById(R.id.amoledRow)
        amoledSwitch = findViewById(R.id.amoledSwitch)

        screens = listOf(
            findViewById(R.id.screenDownload),
            findViewById(R.id.screenNetworks),
            findViewById(R.id.screenSettings),
        )
        tabRoots = listOf(
            findViewById(R.id.tabDownload),
            findViewById(R.id.tabNetworks),
            findViewById(R.id.tabSettings),
        )
        tabIndicators = listOf(
            findViewById(R.id.tabDownloadIndicator),
            findViewById(R.id.tabNetworksIndicator),
            findViewById(R.id.tabSettingsIndicator),
        )
        tabIcons = listOf(
            findViewById(R.id.tabDownloadIcon),
            findViewById(R.id.tabNetworksIcon),
            findViewById(R.id.tabSettingsIcon),
        )
        tabLabels = listOf(
            findViewById(R.id.tabDownloadLabel),
            findViewById(R.id.tabNetworksLabel),
            findViewById(R.id.tabSettingsLabel),
        )
        tabRoots.forEachIndexed { index, root ->
            root.setOnClickListener { showScreen(index) }
        }
        findViewById<Button>(R.id.refreshNetworksButton).setOnClickListener { renderNetworks() }
        setupThemeControls()
        saveLocationRow.setOnClickListener { pickDownloadFolder() }
        saveLocationReset.setOnClickListener {
            DownloadFolder.clear(this)
            renderSaveLocation()
            appendLog("save location reset to Download/DualNet")
        }
        renderSaveLocation()
        renderTheme()

        cancelButton.alpha = 0.45f
        shareButton.alpha = 0.45f
        startButton.setOnClickListener { startOrResumeDownload() }
        cancelButton.setOnClickListener { onCancelPauseClicked() }
        shareButton.setOnClickListener { shareReport() }

        // Service-owned downloads survive this activity (BUG-01).
        DownloadService.listener = { prog -> mainHandler.post { renderDownloadProgress(prog) } }
        DownloadService.latestProgress?.let { renderDownloadProgress(it) }

        showScreen(0)
        renderNetworks()
        handleSharedIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSharedIntent(intent)
    }

    /** Share → DualNet: take the first http(s) link out of the shared text and start it. */
    private fun handleSharedIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        intent.action = null // consumed: recreate() (theme change) replays this intent in onCreate
        val shared = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val url = shared.split(Regex("\\s+")).firstOrNull { token ->
            token.startsWith("http://", ignoreCase = true) ||
                token.startsWith("https://", ignoreCase = true) ||
                token.startsWith("magnet:", ignoreCase = true)
        }?.trimEnd(',', '.', ')', '"', '\'') ?: run {
            appendLog("shared text had no http(s) link")
            return
        }
        urlInput.setText(url)
        appendLog("link received: $url")
        if (!running) startOrResumeDownload()
    }

    override fun onDestroy() {
        DownloadService.listener = null
        super.onDestroy()
    }

    // ---------- tabs ----------

    private fun showScreen(index: Int) {
        screens.forEachIndexed { i, screen -> screen.visibility = if (i == index) View.VISIBLE else View.GONE }
        val accent = colorAttr(R.attr.dn_accent)
        val tertiary = colorAttr(R.attr.dn_text_tertiary)
        tabIndicators.forEachIndexed { i, indicator ->
            indicator.visibility = if (i == index) View.VISIBLE else View.INVISIBLE
        }
        tabIcons.forEachIndexed { i, icon -> icon.setColorFilter(if (i == index) accent else tertiary) }
        tabLabels.forEachIndexed { i, label -> label.setTextColor(if (i == index) accent else tertiary) }
        if (index == 1) renderNetworks()
    }

    // ---------- save location (SAF) ----------

    private fun pickDownloadFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PREFIX_URI_PERMISSION,
            )
        }
        runCatching { startActivityForResult(intent, REQUEST_TREE) }
            .onFailure { appendLog("no file picker available on this device") }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_TREE) return
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) return
        if (DownloadFolder.set(this, uri)) {
            renderSaveLocation()
            appendLog("save location: ${DownloadFolder.current(this)?.label ?: "chosen folder"}")
        } else {
            toast("That folder can't be written to — keeping the current location")
        }
    }

    // ---------- theme ----------

    private fun styleFor(mode: ThemeMode): Int = when (mode) {
        ThemeMode.DARK -> R.style.Theme_DualNet
        ThemeMode.AMOLED -> R.style.Theme_DualNet_Amoled
        ThemeMode.LIGHT -> R.style.Theme_DualNet_Light
    }

    private fun renderTheme() {
        // AMOLED is a Dark variant only: no toggle row under Light.
        amoledRow.visibility = if (themeMode == ThemeMode.LIGHT) View.GONE else View.VISIBLE
    }

    private fun saveThemePrefs() {
        getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE).edit()
            .putString(KEY_THEME, themeMode.stored)
            .putBoolean(KEY_AMOLED, amoledPref)
            .apply()
    }

    private fun setupThemeControls() {
        themeSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf(ThemeMode.DARK.label, ThemeMode.LIGHT.label),
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        themeSpinner.setSelection(if (themeMode == ThemeMode.LIGHT) 1 else 0)
        themeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                val desired = if (pos == 1) ThemeMode.LIGHT
                    else if (amoledPref) ThemeMode.AMOLED else ThemeMode.DARK
                if (desired == themeMode) return
                themeMode = desired
                saveThemePrefs()
                recreate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        amoledSwitch.isChecked = themeMode == ThemeMode.AMOLED
        amoledSwitch.setOnCheckedChangeListener { _, on ->
            if (on == (themeMode == ThemeMode.AMOLED)) return@setOnCheckedChangeListener
            amoledPref = on
            themeMode = if (on) ThemeMode.AMOLED else ThemeMode.DARK
            saveThemePrefs()
            recreate()
        }
    }

    private fun renderSaveLocation() {
        val current = DownloadFolder.current(this)
        if (current == null) {
            saveLocationValue.text = "Download/DualNet · tap to change"
            saveLocationReset.visibility = View.GONE
        } else {
            // The choice outlives a lost grant, so say which one is in force
            // instead of showing a folder the next download will not use.
            val usable = DownloadFolder.isReachable(this, current.treeUri)
            saveLocationValue.text = if (usable) {
                "${current.label} · tap to change"
            } else {
                "${current.label} (no access — using Download/DualNet)"
            }
            saveLocationReset.visibility = View.VISIBLE
        }
    }

    /**
     * The folder to request for this run, or null for `Download/DualNet/`.
     *
     * A missing grant falls back for this run only. The saved choice is kept:
     * providers can withdraw a grant and hand it back (reinstall, reboot, a
     * storage remount), and silently forgetting the folder would make the user
     * re-pick it every time instead of once.
     */
    private fun activeTreeUri(): Uri? {
        val current = DownloadFolder.current(this) ?: return null
        if (DownloadFolder.isReachable(this, current.treeUri)) return current.treeUri
        toast("Saved folder is unavailable right now — saving to Download/DualNet. Tap SAVE LOCATION to re-pick.")
        return null
    }

    @Suppress("DEPRECATION")
    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    // ---------- download control (real downloader: 003 engine) ----------

    private fun startOrResumeDownload() {
        if (running) return
        val url = urlInput.text.toString().trim()
        if (url.isEmpty()) {
            appendLog("enter a URL first")
            return
        }
        val dest = File(downloadDir(), fileNameFromUrl(url))
        val treeUri = activeTreeUri()
        val base = pausedRequest
        val request = if (base != null) {
            base.copy(
                url = url, destFile = dest, allowCellular = cellularSwitch.isChecked,
                destTreeUri = treeUri,
                onProgress = { prog -> mainHandler.post { renderDownloadProgress(prog) } },
            )
        } else {
            DownloadRequest(
                url = url, destFile = dest, allowCellular = cellularSwitch.isChecked,
                destTreeUri = treeUri,
                onProgress = { prog -> mainHandler.post { renderDownloadProgress(prog) } },
            )
        }
        pausedRequest = null
        startDownload(request)
    }

    private fun startDownload(request: DownloadRequest) {
        running = true
        lastRequest = request
        startButton.isEnabled = false
        startButton.alpha = 0.45f
        cancelButton.isEnabled = true
        cancelButton.alpha = 1f
        cancelButton.text = "Pause"
        shareButton.isEnabled = false
        shareButton.alpha = 0.45f
        resetDownloadDisplay(request)
        appendLog("download starting: ${request.url} cellular=${request.allowCellular}")
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        DownloadService.start(
            applicationContext, request.url, request.destFile.absolutePath, request.allowCellular,
            destTreeUri = request.destTreeUri?.toString(),
        )
    }

    private fun onCancelPauseClicked() {
        if (running) {
            appendLog("pausing")
            DownloadService.pause(applicationContext)
            return
        }
        val req = pausedRequest ?: return
        DownloadService.discard(applicationContext)
        pausedRequest = null
        lastResult = null
        startButton.text = "Start download"
        cancelButton.text = "Pause"
        cancelButton.isEnabled = false
        cancelButton.alpha = 0.45f
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.text = "Discarded — staging and manifest removed."
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        appendLog("discarded partial download")
    }

    private fun resetDownloadDisplay(request: DownloadRequest) {
        fileNameText.text = request.destFile.name
        fileTileText.text = tileTextFor(request.destFile.name)
        totalSpeedText.text = "—"
        totalUnitText.text = SpeedFormat.parts(0).second
        statWifiText.text = "—"
        statCellText.text = "—"
        statCombinedText.text = "—"
        wifiSpeedText.text = "—"
        cellSpeedText.text = "—"
        wifiMetaText.text = "Waiting…"
        cellMetaText.text = "Waiting…"
        wifiProgress.progress = 0
        cellProgress.progress = 0
        ratioPill.text = "MEASURING"
        statusPill.text = "PROBING"
        statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
        statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
        combineView.wifiLabel = "Wi-Fi —"
        combineView.cellularLabel = "Cellular —"
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.text = "Probing networks and negotiating ranges…"
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        downloadSubline.text = "${request.destFile.name} · probing"
        segmentBar.removeAllViews()
        segmentBar.addView(View(this).apply {
            background = drawableRes(R.drawable.bg_pill_neutral)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        })
        logText.text = ""
    }

    private fun renderDownloadProgress(p: DownloadProgress) {
        val wifiSpeed = p.speedBpsByTransport[Transport.WIFI] ?: 0L
        val cellSpeed = p.speedBpsByTransport[Transport.CELLULAR] ?: 0L
        val wifiBytes = p.bytesByTransport[Transport.WIFI] ?: 0L
        val cellBytes = p.bytesByTransport[Transport.CELLULAR] ?: 0L

        // Button states follow service-owned engine state (BUG-01).
        when (p.state) {
            DownloadState.PROBING, DownloadState.DOWNLOADING -> {
                running = true
                startButton.isEnabled = false; startButton.alpha = 0.45f
                cancelButton.isEnabled = true; cancelButton.alpha = 1f; cancelButton.text = "Pause"
            }
            DownloadState.COMPLETE -> {
                running = false
                startButton.isEnabled = true; startButton.alpha = 1f; startButton.text = "Start download"
                cancelButton.isEnabled = false; cancelButton.alpha = 0.45f; cancelButton.text = "Pause"
                shareButton.isEnabled = true; shareButton.alpha = 1f
                DownloadService.lastResult?.let { lastResult = it }
            }
            DownloadState.PAUSED -> {
                running = false
                pausedRequest = lastRequest
                startButton.isEnabled = true; startButton.alpha = 1f; startButton.text = "Resume"
                cancelButton.isEnabled = true; cancelButton.alpha = 1f; cancelButton.text = "Discard"
                shareButton.isEnabled = false; shareButton.alpha = 0.45f
            }
            DownloadState.FAILED, DownloadState.CANCELLED -> {
                running = false
                startButton.isEnabled = true; startButton.alpha = 1f; startButton.text = "Start download"
                cancelButton.isEnabled = false; cancelButton.alpha = 0.45f; cancelButton.text = "Pause"
                shareButton.isEnabled = false; shareButton.alpha = 0.45f
            }
        }

        val heroBps = if (p.state == DownloadState.COMPLETE && p.transferElapsedMs > 0 && p.sessionBytes > 0) {
            p.sessionBytes * 1_000L / p.transferElapsedMs // session transfer average (BUG-04/15), bytes/s
        } else {
            p.combinedSpeedBps
        }
        if (heroBps > 0) {
            val parts = SpeedFormat.parts(heroBps)
            totalSpeedText.text = parts.first
            totalUnitText.text = parts.second
        } else {
            totalSpeedText.text = "—"
            totalUnitText.text = SpeedFormat.parts(0).second
        }
        statWifiText.text = if (wifiSpeed > 0) SpeedFormat.format(wifiSpeed) else SpeedFormat.format(0)
        statCellText.text = if (cellSpeed > 0) SpeedFormat.format(cellSpeed) else SpeedFormat.format(0)
        statCombinedText.text = if (heroBps > 0) SpeedFormat.format(heroBps) else SpeedFormat.format(0)
        // Torrents report no chunk blocks, so that is the swarm discriminator;
        // the per-radio split is present now and must not flip this back to HTTP.
        val isTorrent = p.totalBlocks == 0 && p.downloadedBytes > 0
        ratioPill.text = when {
            isTorrent -> "BITTORRENT SWARM"
            wifiBytes > 0 && cellBytes > 0 -> "2 NETWORKS LIVE"
            wifiBytes > 0 || cellBytes > 0 -> "DIRECT · NO RELAY"
            else -> "PROBING"
        }

        combineView.wifiLabel = "Wi-Fi " + if (wifiSpeed > 0) SpeedFormat.format(wifiSpeed) else "—"
        combineView.cellularLabel = "Cellular " + if (cellSpeed > 0) SpeedFormat.format(cellSpeed) else "—"
        combineView.contentDescription =
            "Wi-Fi ${SpeedFormat.format(wifiSpeed)}, cellular ${SpeedFormat.format(cellSpeed)}, " +
                "combined ${SpeedFormat.format(p.combinedSpeedBps)}"

        // One cached snapshot per tick: snapshot() re-queries ConnectivityManager
        // (allNetworks + capabilities) and must not run 4-8x/second on the UI thread.
        val snapshot = registry.networks.value
        renderTransportRow(Transport.WIFI, wifiSpeed, wifiBytes, p, snapshot, wifiSpeedText, wifiMetaText, wifiProgress)
        renderTransportRow(Transport.CELLULAR, cellSpeed, cellBytes, p, snapshot, cellSpeedText, cellMetaText, cellProgress)
        renderDownloadSegments(wifiBytes, cellBytes, p.totalBytes)

        val totalLabel = if (p.totalBytes > 0) " of ${fmtMB(p.totalBytes)}" else ""
        val avgPart = if (p.transferElapsedMs > 0 && p.sessionBytes > 0) {
            " · avg ${SpeedFormat.format(p.sessionBytes * 1_000L / p.transferElapsedMs)}"
        } else {
            ""
        }
        downloadSubline.text =
            "${fileNameText.text} · ${p.state.name.lowercase()} · ${fmtMB(p.downloadedBytes)}$totalLabel transferred$avgPart"
        chunkCaption.text = when {
            p.totalBlocks > 0 -> "${p.completedBlocks}/${p.totalBlocks} chunks"
            isTorrent -> "torrent peers"
            else -> "probing…"
        }

        when {
            isTorrent -> {
                statusPill.text = "TORRENT LIVE"
                statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
                statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
            }
            wifiBytes > 0 && cellBytes > 0 -> {
                statusPill.text = "2 NETWORKS COMBINED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
                statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
            }
            wifiBytes > 0 || cellBytes > 0 -> {
                statusPill.text = "1 NETWORK LIVE"
                statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
                statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
            }
        }

        when (p.state) {
            DownloadState.COMPLETE -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_pass)
                verdictText.setTextColor(colorAttr(R.attr.dn_wifi_text))
                val location = DownloadFolder.current(this)?.label ?: "Downloads"
                verdictText.text = "Complete — saved to $location/${fileNameText.text}"
            }
            DownloadState.FAILED -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_fail)
                verdictText.setTextColor(colorAttr(R.attr.dn_danger_text))
                verdictText.text = "Failed — ${p.error ?: "unknown error"}"
                statusPill.text = "FAILED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_neutral)
                statusPill.setTextColor(colorAttr(R.attr.dn_danger_text))
                ratioPill.text = "FAILED"
            }
            DownloadState.PAUSED -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
                verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
                verdictText.text = "Paused — tap Resume to continue (progress saved)"
                statusPill.text = "PAUSED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
                statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
                ratioPill.text = "PAUSED"
            }
            DownloadState.CANCELLED -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
                verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
                verdictText.text = "Cancelled"
                statusPill.text = "CANCELLED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_neutral)
                statusPill.setTextColor(colorAttr(R.attr.dn_text_secondary))
                ratioPill.text = "CANCELLED"
            }
            else -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
                verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
                verdictText.text = if (isTorrent) "Downloading from swarm…" else "Downloading…"
            }
        }
    }

    private fun renderTransportRow(
        transport: Transport,
        speedBps: Long,
        bytes: Long,
        p: DownloadProgress,
        snapshot: List<NetworkSnapshotEntry>,
        speedText: TextView,
        metaText: TextView,
        progress: ProgressBar,
    ) {
        speedText.text = if (speedBps > 0) SpeedFormat.format(speedBps) else SpeedFormat.format(0)
        val entry = snapshot
            .filter { it.transport == transport }
            .firstOrNull { it.internetCapable } ?: snapshot.firstOrNull { it.transport == transport }
        val iface = entry?.interfaceName ?: "unknown interface"
        val share = if (p.downloadedBytes > 0) {
            " · ${(bytes * 100 / p.downloadedBytes)}%"
        } else {
            ""
        }
        metaText.text = "$iface · ${fmtMB(bytes)}$share"
        progress.progress = if (p.totalBytes > 0) {
            (bytes * 100 / p.totalBytes).toInt().coerceIn(0, 100)
        } else {
            0
        }
    }

    private fun renderDownloadSegments(wifiBytes: Long, cellBytes: Long, totalBytes: Long = 0L) {
        segmentBar.removeAllViews()
        val total = wifiBytes + cellBytes
        if (total <= 0L) {
            segmentBar.addView(View(this).apply {
                background = drawableRes(R.drawable.bg_pill_neutral)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            })
            return
        }
        val segments = listOf(
            Transport.WIFI to wifiBytes,
            Transport.CELLULAR to cellBytes,
        ).filter { it.second > 0 }
        segments.forEachIndexed { index, (transport, bytes) ->
            val isWifi = transport == Transport.WIFI
            val baseColor = colorAttr(if (isWifi) R.attr.dn_wifi else R.attr.dn_cellular)
            val view = View(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(3).toFloat()
                    setColor(baseColor)
                }
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, bytes.toFloat(),
                ).apply {
                    if (index < segments.lastIndex) marginEnd = dp(3)
                }
            }
            segmentBar.addView(view)
        }
        if (totalBytes > total) {
            val remainder = View(this).apply {
                background = drawableRes(R.drawable.bg_pill_neutral)
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, (totalBytes - total).toFloat(),
                )
            }
            segmentBar.addView(remainder)
        }
    }

    private fun downloadDir(): File =
        File(getExternalFilesDir(null), "Downloads").apply { mkdirs() }

    private fun fileNameFromUrl(url: String): String {
        // BitTorrent: name the folder after the torrent's display name (dn) or hash.
        if (url.startsWith("magnet:", ignoreCase = true)) {
            val displayName = Regex("[?&]dn=([^&]+)").find(url)?.groupValues?.get(1)
                ?.let { runCatching { java.net.URLDecoder.decode(it, "UTF-8") }.getOrNull() }
            val hash = TorrentEngine.magnetInfoHash(url)
            val raw = displayName?.takeIf { it.isNotBlank() }
                ?: ("torrent-" + (hash?.take(8) ?: "unknown"))
            return raw.replace(Regex("[^A-Za-z0-9._ -]"), "_").trim().ifBlank { "torrent" }.take(80)
        }
        val path = url.substringBefore('?').substringBefore('#')
        val raw = path.trimEnd('/').substringAfterLast('/')
        val clean = raw.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return clean.ifBlank { "download.bin" }.take(80)
    }

    private fun tileTextFor(name: String): String {
        val ext = name.substringAfterLast('.', "").uppercase().take(4)
        return ext.ifBlank { "FILE" }
    }

    // ---------- networks screen ----------

    private fun renderNetworks() {
        val entries = runCatching { registry.snapshot() }.getOrDefault(emptyList())
        val online = entries.count { it.internetCapable && it.validated && !it.isVpn }
        networksSummary.text = "${entries.size} networks seen · $online internet-capable and validated"
        networksList.removeAllViews()
        if (entries.isEmpty()) {
            networksList.addView(TextView(this).apply {
                text = "No networks visible to the system right now."
                setTextColor(colorAttr(R.attr.dn_text_secondary))
                textSize = 14f
                setPadding(0, dp(12), 0, dp(12))
            })
            return
        }
        entries.forEach { entry -> networksList.addView(networkCard(entry)) }
    }

    private fun networkCard(entry: NetworkSnapshotEntry): View {
        fun chip(text: String, bgRes: Int, attrRes: Int): TextView = TextView(this).apply {
            this.text = text
            background = drawableRes(bgRes)
            setTextColor(colorAttr(attrRes))
            textSize = 11f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dp(8), dp(4), dp(8), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { marginEnd = dp(6); topMargin = dp(6) }
        }

        val isWifi = entry.transport == Transport.WIFI
        val isCell = entry.transport == Transport.CELLULAR
        val name = when {
            entry.isVpn -> "VPN"
            isWifi -> "Wi-Fi"
            isCell && !entry.internetCapable -> "Cellular (no internet)"
            isCell -> "Cellular"
            else -> "Other"
        }
        val title = TextView(this).apply {
            text = name
            setTextColor(colorAttr(R.attr.dn_text_primary))
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val iface = TextView(this).apply {
            text = entry.interfaceName ?: "unknown interface"
            setTextColor(colorAttr(R.attr.dn_text_tertiary))
            textSize = 12f
        }
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addView(title)
            addView(iface)
        }
        val statusText = TextView(this).apply {
            text = when {
                entry.internetCapable && entry.validated -> "ONLINE"
                entry.internetCapable -> "UNVALIDATED"
                else -> "NO INTERNET"
            }
            gravity = Gravity.CENTER
            textSize = 12f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(
                colorAttr(
                    when {
                        entry.internetCapable && entry.validated -> if (isWifi) R.attr.dn_wifi_text else R.attr.dn_cellular_text
                        entry.internetCapable -> R.attr.dn_text_secondary
                        else -> R.attr.dn_danger_text
                    },
                ),
            )
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(View(this@MainActivity).apply {
                background = drawableRes(
                    when {
                        isWifi -> R.drawable.dot_teal
                        isCell -> R.drawable.dot_amber
                        else -> R.drawable.bg_pill_neutral
                    },
                )
                layoutParams = LinearLayout.LayoutParams(dp(10), dp(10))
            })
            val spacer = View(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(dp(10), 1)
            }
            addView(spacer)
            addView(left)
            addView(statusText)
        }
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        chips.addView(
            chip(
                if (entry.internetCapable) "Internet" else "No internet",
                if (entry.internetCapable) R.drawable.bg_pill_teal else R.drawable.bg_pill_neutral,
                if (entry.internetCapable) R.attr.dn_wifi_text else R.attr.dn_text_secondary,
            ),
        )
        chips.addView(
            chip(
                if (entry.validated) "Validated" else "Not validated",
                R.drawable.bg_pill_neutral,
                R.attr.dn_text_secondary,
            ),
        )
        chips.addView(
            chip(
                if (entry.metered) "Metered" else "Unmetered",
                R.drawable.bg_pill_neutral,
                R.attr.dn_text_secondary,
            ),
        )
        if (entry.privateDnsServerName != null) {
            chips.addView(chip("Private DNS", R.drawable.bg_pill_amber, R.attr.dn_cellular_text))
        }
        if (entry.isVpn) {
            chips.addView(chip("VPN", R.drawable.bg_pill_neutral, R.attr.dn_text_secondary))
        }

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = drawableRes(R.drawable.bg_card)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = dp(8) }
            addView(header)
            addView(chips)
        }
    }

    // ---------- persistence / share (unchanged) ----------

    private fun shareReport() {
        val result = DownloadService.lastResult ?: lastResult ?: return
        if (result.state != DownloadState.COMPLETE) return
        val req = lastRequest
        val publishedUri = result.publishedUri
        val intent = if (publishedUri != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = contentResolver.getType(publishedUri) ?: "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, publishedUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_SUBJECT, "DualNet download ${result.file.name}")
            }
        } else {
            val text = buildString {
                append("Downloaded ${result.file.name} (${fmtMB(result.totalBytes)})\n")
                if (req != null) append("From ${req.url}\n")
                val where = DownloadFolder.current(this@MainActivity)?.label
                append(if (where != null) "Saved to $where on this device." else "Saved to the DualNet Downloads folder on this device.")
            }
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "DualNet download ${result.file.name}")
                putExtra(Intent.EXTRA_TEXT, text)
            }
        }
        startActivity(Intent.createChooser(intent, "Share download"))
    }

    private fun appendLog(message: String) {
        val existing = logText.text.toString()
        logText.text = if (existing.isEmpty()) message else "$existing\n$message"
    }

    // ---------- formatting ----------

    private fun fmtMB(bytes: Long): String = String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun colorAttr(attr: Int): Int {
        val a = theme.obtainStyledAttributes(intArrayOf(attr))
        try { return a.getColor(0, 0) } finally { a.recycle() }
    }

    @Suppress("DEPRECATION")
    private fun drawableRes(id: Int) = resources.getDrawable(id, theme)

    private companion object {
        /** ACTION_OPEN_DOCUMENT_TREE result; plain Activity, so it is a request code, not a contract. */
        const val REQUEST_TREE = 0xD1
        const val KEY_THEME = "theme"
        const val KEY_AMOLED = "amoled"
    }
}
