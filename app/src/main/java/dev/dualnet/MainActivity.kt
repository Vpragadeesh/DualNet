package dev.dualnet

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import dev.dualnet.core.format.SpeedFormat
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.NetworkSnapshotEntry
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import dev.dualnet.engine.DownloadProgress
import dev.dualnet.engine.DownloadRequest
import dev.dualnet.engine.DownloadResult
import dev.dualnet.engine.DownloadState
import dev.dualnet.engine.TorrentEngine
import dev.dualnet.engine.TorrentPeerLimit
import dev.dualnet.service.DownloadService
import dev.dualnet.ui.CombineDiagramView
import dev.dualnet.ui.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

/**
 * Mobile Plexo adaptation: graphite panel, teal Wi-Fi / amber cellular,
 * hero combine band, download card, per-network rows, verdict banner,
 * bottom tabs. Downloads run in DownloadService via the engine.
 */
class MainActivity : Activity() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val uiScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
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
    private lateinit var segWifi: View
    private lateinit var segCell: View
    private lateinit var segRem: View
    private var lastSegTuple: Triple<Long, Long, Long>? = null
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
    private lateinit var maxPeersButton: Button
    private lateinit var amoledRow: LinearLayout
    private lateinit var amoledDivider: View
    private lateinit var amoledSwitch: Switch
    private var themeMode: ThemeMode = ThemeMode.DARK
    private var amoledPref: Boolean = false
    private var currentScreenIndex = 0

    private lateinit var screens: List<View>
    private lateinit var tabRoots: List<LinearLayout>
    private lateinit var tabIndicators: List<View>
    private lateinit var tabIcons: List<ImageView>
    private lateinit var tabLabels: List<TextView>

    @Volatile private var pausedRequest: DownloadRequest? = null
    @Volatile private var lastRequest: DownloadRequest? = null
    @Volatile private var lastResult: DownloadResult? = null
    @Volatile private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)
        themeMode = ThemeMode.fromStored(prefs.getString(KEY_THEME, null))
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
        maxPeersButton = findViewById(R.id.maxPeersButton)
        amoledRow = findViewById(R.id.amoledRow)
        amoledDivider = findViewById(R.id.amoledDivider)
        amoledSwitch = findViewById(R.id.amoledSwitch)

        initSegmentBar()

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
        findViewById<Button>(R.id.refreshNetworksButton).setOnClickListener {
            renderNetworks(registry.snapshot())
        }
        setupThemeControls()
        renderMaxPeers()
        maxPeersButton.setOnClickListener { showMaxPeersDialog() }
        saveLocationRow.setOnClickListener { pickDownloadFolder() }
        saveLocationReset.setOnClickListener {
            DownloadFolder.clear(this)
            renderSaveLocation()
            appendLog("save location reset to Download/DualNet")
        }
        renderSaveLocation()
        renderTheme()

        cancelButton.alpha = 0.45f
        cancelButton.isEnabled = false
        shareButton.alpha = 0.45f
        shareButton.isEnabled = false
        startButton.setOnClickListener { startOrResumeDownload() }
        cancelButton.setOnClickListener { onCancelPauseClicked() }
        shareButton.setOnClickListener { shareReport() }

        urlInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val paused = pausedRequest ?: return
                if (running) return
                val current = s?.toString()?.trim().orEmpty()
                if (current == paused.url) {
                    startButton.text = "Resume"
                    cancelButton.isEnabled = true
                    cancelButton.alpha = 1f
                    cancelButton.text = "Discard"
                } else {
                    startButton.text = "Start download"
                    cancelButton.isEnabled = false
                    cancelButton.alpha = 0.45f
                    cancelButton.text = "Pause"
                }
            }
        })

        DownloadService.listener = { prog ->
            mainHandler.post {
                if (!isDestroyed && !isFinishing) renderDownloadProgress(prog)
            }
        }
        restoreSessionState()

        uiScope.launch {
            registry.networks.collect { entries ->
                if (currentScreenIndex == 1 && !isDestroyed && !isFinishing) {
                    renderNetworks(entries)
                }
            }
        }

        showScreen(0)
        renderNetworks(registry.snapshot())
        handleSharedIntent(intent)
    }

    private fun initSegmentBar() {
        segmentBar.removeAllViews()
        segWifi = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(3).toFloat()
                setColor(colorAttr(R.attr.dn_wifi))
            }
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0f)
        }
        segCell = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(3).toFloat()
                setColor(colorAttr(R.attr.dn_cellular))
            }
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0f)
        }
        segRem = View(this).apply {
            background = drawableRes(R.drawable.bg_pill_neutral)
            visibility = View.VISIBLE
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }
        segmentBar.addView(segWifi)
        segmentBar.addView(segCell)
        segmentBar.addView(segRem)
    }

    private fun restoreSessionState() {
        val info = DownloadService.sessionInfo
        if (info != null) {
            val req = DownloadRequest(
                url = info.url,
                destFile = File(info.destPath),
                allowCellular = info.allowCellular,
            )
            lastRequest = req
            lastResult = DownloadService.lastResult
            if (urlInput.text.isNullOrBlank()) urlInput.setText(info.url)
            cellularSwitch.isChecked = info.allowCellular
            val name = info.fileName ?: File(info.destPath).name
            fileNameText.text = name
            fileTileText.text = tileTextFor(name)
            logText.text = DownloadService.logsSnapshot()
            DownloadService.latestProgress?.let { renderDownloadProgress(it) }
            return
        }

        val persisted = DownloadService.loadPersistedPaused(this) ?: return
        val destFile = File(persisted.destPath)
        val hasPausedData = if (TorrentEngine.isTorrentUrl(persisted.url)) {
            persisted.producedPath?.let { File(it).exists() } == true || destFile.exists()
        } else {
            File(destFile.parentFile, destFile.name + ".manifest").exists() &&
                File(destFile.parentFile, destFile.name + ".download").exists()
        }
        if (!hasPausedData) {
            DownloadService.clearPersistedPaused(this)
            return
        }
        val req = DownloadRequest(
            url = persisted.url,
            destFile = destFile,
            allowCellular = persisted.allowCellular,
        )
        lastRequest = req
        pausedRequest = req
        urlInput.setText(persisted.url)
        cellularSwitch.isChecked = persisted.allowCellular
        val name = persisted.fileName ?: destFile.name
        fileNameText.text = name
        fileTileText.text = tileTextFor(name)
        startButton.isEnabled = true
        startButton.alpha = 1f
        startButton.text = "Resume"
        cancelButton.isEnabled = true
        cancelButton.alpha = 1f
        cancelButton.text = "Discard"
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        verdictText.text = "Paused — tap Resume to continue (progress saved)"
        statusPill.text = "PAUSED"
        statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
        statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
        ratioPill.text = "PAUSED"
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSharedIntent(intent)
    }

    /** Share -> DualNet: take the first http(s)/magnet link out of the shared text and start it. */
    private fun handleSharedIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        intent.action = null
        val shared = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val url = shared.split(Regex("\\s+")).firstOrNull { token ->
            token.startsWith("http://", ignoreCase = true) ||
                token.startsWith("https://", ignoreCase = true) ||
                token.startsWith("magnet:", ignoreCase = true)
        }?.trimEnd(',', '.', ')', '"', '\'') ?: run {
            appendLog("shared text had no http(s) or magnet link")
            return
        }
        urlInput.setText(url)
        appendLog("link received: $url")
        if (!running && !DownloadService.activeTransfer) startOrResumeDownload()
    }

    override fun onDestroy() {
        DownloadService.listener = null
        mainHandler.removeCallbacksAndMessages(null)
        uiScope.cancel()
        registry.close()
        super.onDestroy()
    }

    // ---------- tabs ----------

    private fun showScreen(index: Int) {
        currentScreenIndex = index
        screens.forEachIndexed { i, screen -> screen.visibility = if (i == index) View.VISIBLE else View.GONE }
        val accent = colorAttr(R.attr.dn_accent)
        val tertiary = colorAttr(R.attr.dn_text_tertiary)
        tabIndicators.forEachIndexed { i, indicator ->
            indicator.visibility = if (i == index) View.VISIBLE else View.INVISIBLE
        }
        tabIcons.forEachIndexed { i, icon -> icon.setColorFilter(if (i == index) accent else tertiary) }
        tabLabels.forEachIndexed { i, label -> label.setTextColor(if (i == index) accent else tertiary) }
        if (index == 1) renderNetworks(registry.snapshot())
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
        val vis = if (themeMode == ThemeMode.LIGHT) View.GONE else View.VISIBLE
        amoledRow.visibility = vis
        amoledDivider.visibility = vis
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

    private fun renderMaxPeers() {
        val prefs = getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)
        val limit = TorrentPeerLimit.read(prefs)
        maxPeersButton.text = "$limit peers"
        maxPeersButton.contentDescription = "Change maximum torrent peers, $limit currently"
    }

    private fun showMaxPeersDialog() {
        val prefs = getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Number of peers"
            contentDescription = "Maximum torrent peers"
            setText(TorrentPeerLimit.read(prefs).toString())
            setSelectAllOnFocus(true)
        }
        val padding = (24 * resources.displayMetrics.density).toInt()
        val content = LinearLayout(this).apply {
            setPadding(padding, 0, padding, 0)
            addView(input)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Max torrent peers")
            .setMessage("Enter 2–5000. Changes apply to the next torrent.")
            .setView(content)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val limit = TorrentPeerLimit.parse(input.text.toString())
                if (limit == null) {
                    input.error = "Enter a whole number from 2 to 5000"
                } else {
                    prefs.edit().putInt(TorrentPeerLimit.KEY, limit).apply()
                    renderMaxPeers()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun renderSaveLocation() {
        val current = DownloadFolder.current(this)
        if (current == null) {
            saveLocationValue.text = "Download/DualNet · tap to change"
            saveLocationReset.visibility = View.GONE
        } else {
            val usable = DownloadFolder.isReachable(this, current.treeUri)
            saveLocationValue.text = if (usable) {
                "${current.label} · tap to change"
            } else {
                "${current.label} (no access — using Download/DualNet)"
            }
            saveLocationReset.visibility = View.VISIBLE
        }
    }

    private fun activeTreeUri(): Uri? {
        val current = DownloadFolder.current(this) ?: return null
        if (DownloadFolder.isReachable(this, current.treeUri)) return current.treeUri
        toast("Saved folder is unavailable right now — saving to Download/DualNet. Tap SAVE LOCATION to re-pick.")
        return null
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    // ---------- download control ----------

    private fun startOrResumeDownload() {
        if (running || DownloadService.activeTransfer) return
        val url = urlInput.text.toString().trim()
        if (url.isEmpty()) {
            appendLog("enter a URL first")
            return
        }
        val dest = File(downloadDir(), fileNameFromUrl(url))
        val treeUri = activeTreeUri()
        val base = pausedRequest?.takeIf { it.url == url }
        val request = if (base != null) {
            base.copy(
                url = url,
                destFile = dest,
                allowCellular = cellularSwitch.isChecked,
                destTreeUri = treeUri,
            )
        } else {
            DownloadRequest(
                url = url,
                destFile = dest,
                allowCellular = cellularSwitch.isChecked,
                destTreeUri = treeUri,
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
        resetDownloadDisplay(request, keepLog = false)
        appendLog("download starting: ${request.url} cellular=${request.allowCellular}")
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        DownloadService.start(
            applicationContext,
            request.url,
            request.destFile.absolutePath,
            request.allowCellular,
            destTreeUri = request.destTreeUri?.toString(),
        )
    }

    private fun onCancelPauseClicked() {
        if (running || DownloadService.activeTransfer) {
            appendLog("pausing")
            DownloadService.pause(applicationContext)
            return
        }
        val req = pausedRequest ?: return
        val persisted = DownloadService.loadPersistedPaused(this)
        val producedPath = DownloadService.sessionInfo?.producedPath ?: persisted?.producedPath
        val infoHash = DownloadService.sessionInfo?.infoHash ?: persisted?.infoHash
        DownloadService.discard(
            applicationContext,
            url = req.url,
            destPath = req.destFile.absolutePath,
            producedPath = producedPath,
            infoHash = infoHash,
        )
        DownloadService.resetSession(applicationContext)
        pausedRequest = null
        lastRequest = null
        lastResult = null
        resetIdleDisplay("Discarded — staging and manifest removed.")
        appendLog("discarded partial download")
    }

    private fun resetIdleDisplay(verdict: String) {
        fileNameText.text = "Your file"
        fileTileText.text = "FILE"
        totalSpeedText.text = SpeedFormat.parts(0).first
        totalUnitText.text = SpeedFormat.parts(0).second
        statWifiText.text = SpeedFormat.format(0)
        statCellText.text = SpeedFormat.format(0)
        statCombinedText.text = SpeedFormat.format(0)
        wifiSpeedText.text = SpeedFormat.format(0)
        cellSpeedText.text = SpeedFormat.format(0)
        wifiMetaText.text = "No measurement yet"
        cellMetaText.text = "No measurement yet"
        wifiProgress.progress = 0
        cellProgress.progress = 0
        startButton.isEnabled = true
        startButton.alpha = 1f
        startButton.text = "Start download"
        cancelButton.isEnabled = false
        cancelButton.alpha = 0.45f
        cancelButton.text = "Pause"
        shareButton.isEnabled = false
        shareButton.alpha = 0.45f
        ratioPill.text = "NOT MEASURED"
        statusPill.text = "READY"
        statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
        statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
        combineView.wifiLabel = "Wi-Fi " + SpeedFormat.format(0)
        combineView.cellularLabel = "Cellular " + SpeedFormat.format(0)
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.text = verdict
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        downloadSubline.text = "Paste a link to begin"
        chunkCaption.text = "Direct · no relay"
        renderDownloadSegments(0L, 0L, 0L)
    }

    private fun resetDownloadDisplay(request: DownloadRequest, keepLog: Boolean) {
        fileNameText.text = request.destFile.name
        fileTileText.text = tileTextFor(request.destFile.name)
        totalSpeedText.text = SpeedFormat.parts(0).first
        totalUnitText.text = SpeedFormat.parts(0).second
        statWifiText.text = SpeedFormat.format(0)
        statCellText.text = SpeedFormat.format(0)
        statCombinedText.text = SpeedFormat.format(0)
        wifiSpeedText.text = SpeedFormat.format(0)
        cellSpeedText.text = SpeedFormat.format(0)
        wifiMetaText.text = "Waiting…"
        cellMetaText.text = "Waiting…"
        wifiProgress.progress = 0
        cellProgress.progress = 0
        ratioPill.text = "MEASURING"
        statusPill.text = "PROBING"
        statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
        statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
        combineView.wifiLabel = "Wi-Fi " + SpeedFormat.format(0)
        combineView.cellularLabel = "Cellular " + SpeedFormat.format(0)
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.text = "Probing networks and negotiating ranges…"
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        downloadSubline.text = "${request.destFile.name} · probing"
        renderDownloadSegments(0L, 0L, 0L)
        if (!keepLog) {
            DownloadService.clearLogs()
            logText.text = ""
        }
    }

    private fun renderDownloadProgress(p: DownloadProgress) {
        p.fileName?.let { name ->
            if (fileNameText.text.toString() != name) {
                fileNameText.text = name
                fileTileText.text = tileTextFor(name)
            }
        }
        val wifiSpeed = p.speedBpsByTransport[Transport.WIFI] ?: 0L
        val cellSpeed = p.speedBpsByTransport[Transport.CELLULAR] ?: 0L
        val wifiBytes = p.bytesByTransport[Transport.WIFI] ?: 0L
        val cellBytes = p.bytesByTransport[Transport.CELLULAR] ?: 0L

        when (p.state) {
            DownloadState.PROBING, DownloadState.DOWNLOADING -> {
                running = true
                startButton.isEnabled = false
                startButton.alpha = 0.45f
                cancelButton.isEnabled = true
                cancelButton.alpha = 1f
                cancelButton.text = "Pause"
                shareButton.isEnabled = false
                shareButton.alpha = 0.45f
            }
            DownloadState.COMPLETE -> {
                running = false
                pausedRequest = null
                startButton.isEnabled = true
                startButton.alpha = 1f
                startButton.text = "Start download"
                cancelButton.isEnabled = false
                cancelButton.alpha = 0.45f
                cancelButton.text = "Pause"
                shareButton.isEnabled = true
                shareButton.alpha = 1f
                DownloadService.lastResult?.let { lastResult = it }
            }
            DownloadState.PAUSED -> {
                running = false
                pausedRequest = lastRequest
                startButton.isEnabled = true
                startButton.alpha = 1f
                startButton.text = "Resume"
                cancelButton.isEnabled = true
                cancelButton.alpha = 1f
                cancelButton.text = "Discard"
                shareButton.isEnabled = false
                shareButton.alpha = 0.45f
            }
            DownloadState.FAILED, DownloadState.CANCELLED -> {
                running = false
                startButton.isEnabled = true
                startButton.alpha = 1f
                startButton.text = "Start download"
                cancelButton.isEnabled = false
                cancelButton.alpha = 0.45f
                cancelButton.text = "Pause"
                shareButton.isEnabled = false
                shareButton.alpha = 0.45f
            }
        }

        val heroBps = if (p.state == DownloadState.COMPLETE && p.transferElapsedMs > 0 && p.sessionBytes > 0) {
            p.sessionBytes * 1_000L / p.transferElapsedMs
        } else {
            p.combinedSpeedBps
        }
        val useSessionAvgPerRadio = p.state == DownloadState.COMPLETE &&
            p.transferElapsedMs > 0 &&
            (wifiBytes + cellBytes) == p.sessionBytes &&
            p.sessionBytes > 0
        val displayWifiSpeed = if (useSessionAvgPerRadio) wifiBytes * 1_000L / p.transferElapsedMs else wifiSpeed
        val displayCellSpeed = if (useSessionAvgPerRadio) cellBytes * 1_000L / p.transferElapsedMs else cellSpeed
        val parts = SpeedFormat.parts(heroBps.coerceAtLeast(0L))
        totalSpeedText.text = parts.first
        totalUnitText.text = parts.second
        statWifiText.text = SpeedFormat.format(displayWifiSpeed.coerceAtLeast(0L))
        statCellText.text = SpeedFormat.format(displayCellSpeed.coerceAtLeast(0L))
        statCombinedText.text = SpeedFormat.format(heroBps.coerceAtLeast(0L))

        val isTorrent = p.totalBlocks == 0 &&
            ((lastRequest?.url?.let { TorrentEngine.isTorrentUrl(it) } == true) || p.downloadedBytes > 0 && p.state != DownloadState.PROBING && wifiBytes == 0L && cellBytes == 0L && p.totalBlocks == 0)
        val isMagnet = (lastRequest?.url?.let { TorrentEngine.isTorrentUrl(it) } == true) ||
            (DownloadService.sessionInfo?.url?.let { TorrentEngine.isTorrentUrl(it) } == true)

        ratioPill.text = when {
            isMagnet -> "BITTORRENT SWARM"
            wifiBytes > 0 && cellBytes > 0 -> "2 NETWORKS LIVE"
            wifiBytes > 0 || cellBytes > 0 -> "DIRECT · NO RELAY"
            else -> "PROBING"
        }

        combineView.wifiLabel = "Wi-Fi " + SpeedFormat.format(displayWifiSpeed.coerceAtLeast(0L))
        combineView.cellularLabel = "Cellular " + SpeedFormat.format(displayCellSpeed.coerceAtLeast(0L))
        combineView.contentDescription =
            "Wi-Fi ${SpeedFormat.format(displayWifiSpeed)}, cellular ${SpeedFormat.format(displayCellSpeed)}, " +
                "combined ${SpeedFormat.format(heroBps)}"

        val snapshot = registry.networks.value
        renderTransportRow(Transport.WIFI, displayWifiSpeed, wifiBytes, p, snapshot, wifiSpeedText, wifiMetaText, wifiProgress)
        renderTransportRow(Transport.CELLULAR, displayCellSpeed, cellBytes, p, snapshot, cellSpeedText, cellMetaText, cellProgress)
        if (p.state == DownloadState.COMPLETE && wifiBytes == 0L && cellBytes == 0L && p.totalBytes > 0L) {
            renderDownloadSegments(p.totalBytes, 0L, p.totalBytes)
        } else {
            renderDownloadSegments(wifiBytes, cellBytes, p.totalBytes)
        }

        val totalLabel = if (p.totalBytes > 0) " of ${fmtMB(p.totalBytes)}" else ""
        val avgPart = if (p.transferElapsedMs > 0 && p.sessionBytes > 0) {
            " · avg ${SpeedFormat.format(p.sessionBytes * 1_000L / p.transferElapsedMs)}"
        } else {
            ""
        }
        downloadSubline.text =
            "${fileNameText.text} · ${p.state.name.lowercase(Locale.US)} · ${fmtMB(p.downloadedBytes)}$totalLabel transferred$avgPart"
        chunkCaption.text = when {
            p.totalBlocks > 0 -> "${p.completedBlocks}/${p.totalBlocks} chunks"
            isMagnet || isTorrent -> "torrent peers"
            p.state == DownloadState.PROBING -> "probing…"
            else -> "single stream"
        }

        when {
            isMagnet -> {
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
                val location = DownloadFolder.current(this)?.label ?: "Downloads/DualNet"
                verdictText.text = "Complete — saved to $location/${fileNameText.text}"
                statusPill.text = "COMPLETE"
                statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
                statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
                if (wifiBytes == 0L && cellBytes == 0L && !isMagnet) {
                    ratioPill.text = "COMPLETE"
                }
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
                verdictText.text = if (isMagnet) "Downloading from swarm…" else "Downloading…"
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
        speedText.text = SpeedFormat.format(speedBps.coerceAtLeast(0L))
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
        val tuple = Triple(wifiBytes, cellBytes, totalBytes)
        if (tuple == lastSegTuple) return
        lastSegTuple = tuple

        val sum = wifiBytes + cellBytes
        if (sum <= 0L) {
            segWifi.visibility = View.GONE
            segCell.visibility = View.GONE
            segRem.visibility = View.VISIBLE
            (segRem.layoutParams as LinearLayout.LayoutParams).weight = 1f
            segRem.requestLayout()
            return
        }

        segWifi.visibility = if (wifiBytes > 0L) View.VISIBLE else View.GONE
        (segWifi.layoutParams as LinearLayout.LayoutParams).apply {
            weight = wifiBytes.toFloat()
            marginEnd = if (cellBytes > 0L) dp(3) else 0
        }

        segCell.visibility = if (cellBytes > 0L) View.VISIBLE else View.GONE
        (segCell.layoutParams as LinearLayout.LayoutParams).weight = cellBytes.toFloat()

        val rem = (totalBytes - sum).coerceAtLeast(0L)
        segRem.visibility = if (rem > 0L) View.VISIBLE else View.GONE
        (segRem.layoutParams as LinearLayout.LayoutParams).weight = rem.toFloat()

        segmentBar.requestLayout()
    }

    private fun downloadDir(): File =
        File(getExternalFilesDir(null), "Downloads").apply { mkdirs() }

    private fun fileNameFromUrl(url: String): String {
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
        val ext = name.substringAfterLast('.', "").uppercase(Locale.US).take(4)
        return ext.ifBlank { "FILE" }
    }

    // ---------- networks screen ----------

    private fun renderNetworks(entries: List<NetworkSnapshotEntry>) {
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

    // ---------- share & log ----------

    private fun shareReport() {
        val result = DownloadService.lastResult ?: lastResult ?: return
        if (result.state != DownloadState.COMPLETE) return
        val req = lastRequest
        val publishedUri = result.publishedUri
        val mime = publishedUri?.let { runCatching { contentResolver.getType(it) }.getOrNull() }
        val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
        val intent = if (publishedUri != null && !isDir) {
            Intent(Intent.ACTION_SEND).apply {
                type = mime ?: "application/octet-stream"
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
        DownloadService.appendLog(message)
        logText.text = DownloadService.logsSnapshot()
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
        const val REQUEST_TREE = 0xD1
        const val KEY_THEME = "theme"
        const val KEY_AMOLED = "amoled"
    }
}
