# Flud-style Torrent UI Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Put a live Flud-style six-tab torrent panel (Details/Status/Files/Trackers/Peers/Pieces) inside DualNet’s “Your file” card, fed by real libtorrent data.

**Architecture:** Extend `DownloadProgress` with nullable torrent fields (defaults leave HTTP untouched), fill them in `TorrentEngine` from a cached snapshot sampled at tiered cadences, and render the panel from those fields in `MainActivity` with a small pure formatter and a canvas piece-map view.

**Tech Stack:** Kotlin, Android Views/XML (no Compose), jlibtorrent 2.1.3.3 (already a dependency), JUnit 4 unit tests under `app/src/test`.

**Spec:** `docs/superpowers/specs/2026-12-18-flud-torrent-ui-design.md`

## Global Constraints

- No new dependencies; jlibtorrent 2.1.3.3 already exposes every method needed.
- No change to download, networking, bonding or session behaviour; notifications unchanged; `DownloadService` untouched.
- Theme tokens only (`?attr/dn_*`, `MicroLabel`, `bg_card`/`bg_pill_neutral`); no Flud branding colours as literals.
- Existing Pause/Share/Start controls keep order, size and actions; only their pinned index in `UiPolishResourcesTest` changes (`6 → 7`).
- Panel is hidden at idle; visible on start/resume and both restore branches; hidden again on discard-to-idle.
- Persisted-paused restore shows a blank panel (“—”/empty states); no reading of the saved `.torrent` in `.dualnet-resume/`.
- Expensive libtorrent reads (trackers, availability, piece bitfield, files) sampled at most every 5 s and only with metadata; every new native call `runCatching`-guarded like existing ones.
- HTTP downloads leave all torrent fields at defaults and render “—”/honest empty states; never invented values.
- Do not commit, push, or install on a device unless the user explicitly asks (project AGENTS.md overrides commit steps).

## Review Focus

- Single-stream HTTP servers (`totalBlocks == 0` for the whole download): Pieces must show “Chunk map unavailable for this download.”, never a 0/0 map — pinned in Task 6 panel copy and Task 2 formatter edge tests.
- Pre-metadata torrent (`PROBING`, totals −1/0): ETA/size/counts render “—”, no negative or “∞” nonsense — pinned by Task 2 tests for negative remaining/null inputs.
- Paused/terminal emits: no stale connected peers or up-speed beside “Paused” — pinned by Task 1 `clearedForTerminal()` tests.
- Persisted-paused restore after process death (`p == null`): panel visible but blank, no crash — pinned by Task 5 initial-`gone` resource test and Task 6 manual check.
- ~24k pieces and hundreds of peers: no jank — capped peer rows, change-only rebuilds, and a 300 dp nested-scroll piece map (Task 4 measure/draw must not create per-piece views; Task 6 caps).

---

### Task 1: `DownloadProgress` torrent fields + terminal clearing

**Files:**
- Modify: `app/src/main/java/dev/dualnet/engine/DownloadProgress.kt`
- Test: `app/src/test/java/dev/dualnet/engine/DownloadProgressTorrentFieldsTest.kt` (create)

**Interfaces:**
- Consumes: existing `DownloadProgress`, `DownloadState`.
- Produces (exact names/types later tasks rely on):
  - `TorrentPeerFact(remote: String, client: String, downSpeedBps: Long, upSpeedBps: Long, downloadedBytes: Long, uploadedBytes: Long, progress: Float)`
  - `TrackerFact(url: String, working: Boolean?, scrapeComplete: Int?, scrapeIncomplete: Int?)`
  - `TorrentFileFact(name: String, sizeBytes: Long, completedBytes: Long)`
  - New `DownloadProgress` fields, all defaulted: `uploadedBytes: Long?`, `uploadSpeedBps: Long?`, `numPeers: Int?`, `listPeers: Int?`, `numSeeds: Int?`, `listSeeds: Int?`, `activeDurationSec: Long?`, `seedingDurationSec: Long?`, `availability: Float?`, `completedPieces: Int?`, `totalPieces: Int?`, `pieceLengthBytes: Long?`, `pieceBitfield: BooleanArray?`, `peers: List<TorrentPeerFact>`, `trackers: List<TrackerFact>`, `files: List<TorrentFileFact>`
  - `fun DownloadProgress.clearedForTerminal(): DownloadProgress`

- [ ] **Step 1: Write the failing tests**

```kotlin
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
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*DownloadProgressTorrentFieldsTest'`
Expected: FAIL — unresolved fields/helper.

- [ ] **Step 3: Implement in `DownloadProgress.kt`**

Add the three fact data classes and the defaulted fields after `fileName`. Add the helper: if `state` is not in `{PAUSED, COMPLETE, FAILED, CANCELLED}` return `this`; else `copy(numPeers = 0, numSeeds = 0, uploadSpeedBps = 0L, peers = emptyList())` — everything else retained. Do not add a source-kind field.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests '*DownloadProgressTorrentFieldsTest'`
Expected: PASS. Existing named-arg constructions in `DownloadEngine.snapshot()` and `DownloadService` still compile (defaults).

### Task 2: `TorrentPanelFormat` pure formatter

**Files:**
- Create: `app/src/main/java/dev/dualnet/ui/TorrentPanelFormat.kt`
- Test: `app/src/test/java/dev/dualnet/ui/TorrentPanelFormatTest.kt` (create)

**Interfaces:**
- Consumes: nothing.
- Produces: `object TorrentPanelFormat` with `fmtSize(bytes: Long?): String`, `fmtSizePair(done: Long?, total: Long?): String`, `fmtDuration(totalSec: Long?): String`, `fmtEta(remainingBytes: Long, speedBps: Long?): String`, `fmtCountPair(connected: Int?, known: Int?): String`, `fmtShareRatio(uploaded: Long?, downloaded: Long): String`, `fmtPercent(done: Long, total: Long): String`.

- [ ] **Step 1: Write the failing tests**

```kotlin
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
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*TorrentPanelFormatTest'`
Expected: FAIL — object does not exist.

- [ ] **Step 3: Implement `TorrentPanelFormat`**

Rules the tests pin: `fmtSize` null/negative → `—`; 1000-based units B/KB/MB/GB/TB, B as integer, others `%.1f` (`Locale.US`). `fmtDuration`: null/negative → `—`; ≥1 h → `"H h M m"`, ≥1 m → `"M m S s"`, else `"S s"`. `fmtEta`: remaining < 0 → `—`; speed null/≤0 → `∞`; else `fmtDuration` of ceiling seconds. `fmtCountPair`: connected null → `—`; known null → `"$connected"`; else `"$connected ($known)"`. `fmtShareRatio`: uploaded null or downloaded ≤ 0 → `—`; else `%.3f` of the ratio. `fmtPercent`: total ≤ 0 → `—`; else integer percent clamped 0–100.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests '*TorrentPanelFormatTest'`
Expected: PASS.

### Task 3: `TorrentEngine` cached torrent snapshot

**Files:**
- Modify: `app/src/main/java/dev/dualnet/engine/TorrentEngine.kt` (status loop ~447–538, `sampleByLocalIp`, `emit` ~574–625)

**Interfaces:**
- Consumes: Task 1 fields + `clearedForTerminal()`; existing `status: TorrentStatus`, `handle: TorrentHandle`, `sampleByLocalIp` 1 s cadence.
- Produces: `DownloadProgress` instances from `emit()` carrying the torrent fields; no signature change for `DownloadService`/`DownloadEngine`.

- [ ] **Step 1: Verify jlibtorrent accessors in the API jar**

Run: `JAR=$(find ~/.gradle/caches -name 'jlibtorrent-android-2.1.3.3-api.jar' | head -1); mkdir -p /tmp/opencode/classes && unzip -o "$JAR" 'com/frostwire/jlibtorrent/swig/peer_info.class' -d /tmp/opencode/classes >/dev/null && javap -classpath /tmp/opencode/classes com.frostwire.jlibtorrent.swig.peer_info | grep -iE 'payload|client|total_|progress'`
Expected: confirms swig `peer_info` fields `payload_down_speed`/`payload_up_speed`, `total_download`/`total_upload`, `client`, `progress` used for `TorrentPeerFact` (field access, as existing code reads `peer.total_download`/`peer.payload_down_speed` in `sampleByLocalIp`). Already verified for this plan: `TorrentStatus.numPeers/listPeers/numSeeds/listSeeds/totalPayloadUpload/uploadPayloadRate/activeDuration/seedingDuration`, `TorrentHandle.trackers()/pieceAvailability()/fileProgress()/status(status_flags_t)`, `TorrentInfo.files()` → `FileStorage.numFiles()/filePath(i)/fileSize(i)`, `AnnounceEntry.url()/isWorking()/scrapeComplete()/scrapeIncomplete()`.

- [ ] **Step 2: Add cached snapshot fields to `TorrentEngine`**

Private `@Volatile` vars mirroring Task 1 field names (`snapNumPeers`, …, `snapPeers`, `snapTrackers`, `snapFiles`, `snapPieceBitfield`, `snapCompletedPieces`, `snapTotalPieces`, `snapPieceLengthBytes`, `snapAvailability`) plus `lastExpensiveSampleAt`. `emit()` reads them when building `DownloadProgress` and returns `progress.clearedForTerminal()` applied by state, so every existing emit call site (incl. paused/finish branches) gets terminal clearing for free.

- [ ] **Step 3: Fill cheap counters every tick**

In the `status != null` block, alongside existing `total`/`done`/`speed` reads, set from `status`: `numPeers()`, `listPeers()`, `numSeeds()`, `listSeeds()`, `totalPayloadUpload()`, `uploadPayloadRate()`, `activeDuration()`, `seedingDuration()` (treated as seconds; the existing 10 s log line may include the sampled value once for eyeball verification). All inside the existing `runCatching` style.

- [ ] **Step 4: Capture peer facts in `sampleByLocalIp`**

While building `PeerAttribution.Peer` facts, also build `TorrentPeerFact(remote, client = runCatching { peer.client }.getOrNull() ?: "", downSpeedBps = payload_down_speed, upSpeedBps = payload_up_speed, downloadedBytes = total_download, uploadedBytes = peer.total_upload, progress = peer.progress)` and store the list in `snapPeers`. No change to `PeerAttribution` itself.

- [ ] **Step 5: Sample expensive facts at ≥5 s cadence, metadata-gated**

When `status.hasMetadata() && now - lastExpensiveSampleAt >= 5_000L`, all `runCatching`-guarded:
- trackers: `handle.trackers().map { TrackerFact(it.url(), it.isWorking(), it.scrapeComplete().takeIf { v -> v >= 0 }, it.scrapeIncomplete().takeIf { v -> v >= 0 }) }`
- availability: `handle.pieceAvailability()` mean as Float, null if empty
- pieces: `handle.status(TorrentHandle.QUERY_PIECES)` → `numPieces()`, `pieces().count()`, `BooleanArray(total) { pieces.getBit(it) }`
- files/piece length: `handle.torrentFile()` (fallback: the already-loaded `TorrentInfo`) → `pieceLength()`, `numPieces()`, `files()` rows zipped with `handle.fileProgress()` clamped to `0..fileSize(i)`

- [ ] **Step 6: Verify compile + Task 1 tests**

Run: `./gradlew :app:testDebugUnitTest --tests '*DownloadProgressTorrentFieldsTest' :app:assembleDebug`
Expected: PASS. (No direct engine unit test: libtorrent is Android-native; terminal-clearing behaviour is pinned pure in Task 1.)

### Task 4: `PieceMapView` canvas view

**Files:**
- Create: `app/src/main/java/dev/dualnet/ui/PieceMapView.kt`

**Interfaces:**
- Consumes: `R.attr.dn_accent`, `R.attr.dn_track_bg` (resolved like `CombineDiagramView.colorAttr`, lines 43–46).
- Produces: `class PieceMapView(context, attrs) : View` with `var pieces: BooleanArray?` (setter: if `contentEquals` with current, skip; else assign + `invalidate()` + `contentDescription` left to caller).

- [ ] **Step 1: Implement the view**

`@JvmOverloads constructor(context: Context, attrs: AttributeSet? = null)`. Paints resolved in init via `colorAttr`. `onSizeChanged`: columns = 24, gap = 2 dp, `cell = (width - (columns-1)*gap) / columns`. `onMeasure`: height = rows × (cell + gap) − gap for `pieces?.size` (0 height when null/empty). `onDraw`: one `drawRect` per piece, done → accent paint, pending → track paint. No per-piece View objects.

- [ ] **Step 2: Verify compile**

Run: `./gradlew :app:assembleDebug :app:lintDebug`
Expected: PASS, no new lint errors.

### Task 5: Panel shell in layout + resource tests

**Files:**
- Modify: `app/src/main/res/layout/activity_main.xml` (download card: after the header row ending at `downloadSubline`, before `<EditText … urlInput>`)
- Modify: `app/src/test/java/dev/dualnet/ui/UiPolishResourcesTest.kt` (three button-path tuples only)
- Test: `app/src/test/java/dev/dualnet/ui/FludPanelResourcesTest.kt` (create)

**Interfaces:**
- Consumes: existing card structure and the `UiPolishResourcesTest` XML-parsing style.
- Produces ids: `fludPanelRoot` (vertical, `visibility="gone"`, `layout_marginTop="12dp"`), `fludTabScroll` (HorizontalScrollView, `scrollbars="none"`, `clipToPadding="false"`), `fludTabRow` (horizontal LinearLayout), 1 dp divider (`?attr/dn_border`), `fludPanelBody` (vertical LinearLayout).

- [ ] **Step 1: Write the failing resource test**

```kotlin
@Test fun panelSitsInFileCardBetweenHeaderAndUrlInput() {
    val views = elements(resource("layout/activity_main.xml")) // same helper style as UiPolishResourcesTest
    val ids = views.map { it.android("id").substringAfterLast("/") }
    assertTrue("fludPanelRoot" in ids && "fludTabScroll" in ids && "fludTabRow" in ids && "fludPanelBody" in ids)
    assertTrue(ids.indexOf("fileNameText") < ids.indexOf("fludPanelRoot"))
    assertTrue(ids.indexOf("fludPanelRoot") < ids.indexOf("urlInput"))
    val root = views.first { it.android("id") == "@+id/fludPanelRoot" }
    assertEquals("gone", root.android("visibility"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*FludPanelResourcesTest'`
Expected: FAIL — ids absent.

- [ ] **Step 3: Insert the shell XML**

Insert `fludPanelRoot` as above between the header row and `urlInput`. No other layout attribute changes.

- [ ] **Step 4: Update pinned button paths and run**

In `UiPolishResourcesTest`, change only the `cancelButton`/`shareButton`/`startButton` expected paths from `[2,0,0,0,6,x]` to `[2,0,0,0,7,x]`.
Run: `./gradlew :app:testDebugUnitTest --tests '*FludPanelResourcesTest' --tests '*UiPolishResourcesTest'`
Expected: PASS.

### Task 6: Tabs + panel rendering in `MainActivity`

**Files:**
- Modify: `app/src/main/java/dev/dualnet/MainActivity.kt` (`onCreate` wiring near `initSegmentBar()`, `resetIdleDisplay`, `resetDownloadDisplay`, `restoreSessionState`, end of `renderDownloadProgress`)

**Interfaces:**
- Consumes: Task 1 progress fields, Task 2 `TorrentPanelFormat`, Task 4 `PieceMapView`, Task 5 ids; existing helpers `dp()`, `colorAttr()`, `SpeedFormat`, `DownloadFolder.current(...)`, `DownloadService.sessionInfo`.
- Produces: `fludPanelRoot/fludTabRow/fludPanelBody` fields, `selectedFludTab` (default Status), `initFludTabs()`, `renderFludPanel(p: DownloadProgress?)`, `setFludPanelVisible(Boolean)`.

- [ ] **Step 1: Wire fields and visibility**

`findViewById` the three containers. `setFludPanelVisible(false)` in `resetIdleDisplay()` (+ `fludLastProgress = null`); `true` in `resetDownloadDisplay()`, at the top of both `restoreSessionState()` branches (active-session branch renders `renderFludPanel(null)` when `latestProgress` is null; persisted branch renders `renderFludPanel(null)` — blank until Resume), and in `renderDownloadProgress`.
Kind helper: `isTorrentKind() = TorrentEngine.isTorrentUrl(DownloadService.sessionInfo?.url ?: lastRequest?.url ?: "")`.

- [ ] **Step 2: Build tabs in `initFludTabs()` (call after `initSegmentBar()`)**

Labels in order: Details, Status, Files, Trackers, Peers, Pieces (selected default index 1). Each tab = vertical LinearLayout (minHeight 48 dp) holding a centred 13 sp TextView (uppercase label, horizontal padding 14 dp) over a 2 dp indicator View (`dn_accent` when selected, transparent otherwise). Click: set `selectedFludTab`, restyle (selected label bold + `dn_text_primary`, others `dn_text_tertiary`), `fludTabScroll.smoothScrollTo(tab.left - dp(16), 0)` in `post{}`, `renderFludPanel(fludLastProgress)`. Set container `contentDescription` like `"Status tab, selected"`.

- [ ] **Step 3: Implement panel builders**

Helpers in `MainActivity` (programmatic views, existing pattern): `fludStatPairRow(lLabel, lValue, rLabel, rValue)` (two weight-1 columns, 11 sp bold tertiary labels, 15 sp primary values), `fludLabelValue(label, value)`, `fludEmpty(message)`, section title (13 sp bold). `renderFludPanel` clears `fludPanelBody` and dispatches on `selectedFludTab`; Peers/Trackers branches skip rebuild when the list equals the last rendered list (cached vars).

- [ ] **Step 4: Status tab (default)**

Name heading (`p?.fileName ?: fileNameText.text`), state word (map `DownloadState` → Probing/Downloading/Paused/Complete/Failed/Cancelled; `p == null` → Paused if `pausedRequest != null` else `—`) right-aligned with `TorrentPanelFormat.fmtPercent`, 4 dp two-tone progress line (accent weight = percent), speeds row `↓ <SpeedFormat.format(down)>` / `↑ <up or —>`, then stat pairs: DOWNLOADED (`fmtSizePair`)/ETA (`fmtEta(remaining, speed)`), LEECHERS/SEEDERS (`fmtCountPair`, `—` for HTTP), UPLOADED (`fmtSize(p.uploadedBytes)`)/SHARE RATIO (`fmtShareRatio`), ACTIVE TIME/SEEDING TIME (`fmtDuration`), AVAILABILITY (`%.2f` or `—`)/PIECES (torrent: `"completed/total (pieceSize)"`; HTTP: chunk counts when `totalBlocks > 0`, else `—`).

- [ ] **Step 5: Details, Files, Trackers, Peers, Pieces tabs**

Details rows: NAME, STORAGE PATH (`DownloadFolder.current(this)?.label ?: "Downloads/DualNet"`), TOTAL SIZE, NUMBER OF FILES (torrent files size, HTTP `"1"` when `p != null`, else `—`), HASH (`DownloadService.sessionInfo?.infoHash ?: "—"`), DATE ADDED (`p` → `Date(now - p.elapsedMs)` formatted `d MMM yyyy HH:mm:ss` `Locale.US`, else `—`).
Files: torrent rows from `p.files` (name, 4 dp progress, `"done/size"`, checked disabled checkbox, description `"Included in this download"`); HTTP single row from `fileNameText` + downloaded/total; empty → `"No files yet — paste a link or magnet to begin."`.
Trackers: HTTP → `"No trackers for a direct download."`; torrent empty → `"No trackers yet."`; rows: ellipsised URL + `OK` when working (append `" · N seeders"` when scrape present) else `"Not contacted yet"`.
Peers: HTTP → `"Peers only apply to torrent downloads."`; torrent empty → `"This torrent has not connected to any peers yet."`; rows capped at 50 + `"+N more peers"`, each `ip:port`, `↓/↑` speeds, downloaded/uploaded sizes, client.
Pieces: counts line; torrent uses `p.pieceBitfield` (null → `"No piece data yet."`), HTTP uses first-N-filled `BooleanArray(totalBlocks)` labelled `"Chunk map"` when `totalBlocks > 0` else `"Chunk map unavailable for this download."`. Map: `PieceMapView` inside a 300 dp `NestedScrollView`, `contentDescription = "Piece map: X of Y pieces complete"`.

- [ ] **Step 6: Hook progress + run full checks**

In `renderDownloadProgress`, after existing rendering: `fludLastProgress = p; setFludPanelVisible(true); renderFludPanel(p)`.
Run: `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`
Expected: PASS, 0 lint errors.

- [ ] **Step 7: Manual device check (only with user permission to install)**

Install debug APK on the connected device; run one magnet and one direct link; switch all six tabs in dark and light themes; confirm: panel hidden at idle, blank-but-visible on persisted-paused restore, no invented values for HTTP, smooth scrolling at ~24k pieces, Pause/Share/Start unchanged. If permission/device unavailable, record as not checked.

### Task 7: Whole-branch verification

**Files:** none (verification only)

- [ ] **Step 1: Run the full gate**

Run: `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 2: Diff scope review**

Run: `git status --short && git diff --stat`
Expected: changes only in `DownloadProgress.kt`, `TorrentEngine.kt`, `PieceMapView.kt`, `TorrentPanelFormat.kt`, `activity_main.xml`, `MainActivity.kt`, the three test files, and this plan/spec docs. No changes to `DownloadService`, `DownloadEngine`, networking, or dependencies. No commit unless the user asks.
