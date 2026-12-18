# Flud-style torrent UI inside the “Your file” card — design (option C)

## Intent and why

The user supplied ten Flud screenshots (`flud/`) showing a torrent list
(All/Queued/Finished) and a torrent detail screen with six tabs —
Details, Status, Files, Trackers, Peers, Pieces — and asked for that UI
inside DualNet’s application, specifically inside the “Your file” card
(the download card headed by `fileNameText` in `activity_main.xml`).

Of the three approaches considered — (A) a native panel fed only by
today’s `DownloadProgress`, (B) showing the screenshots themselves, and
(C) full live parity — the user chose **C**: extend the torrent engine
to expose the data Flud shows, then build the panel on it. B was already
tried (a screenshot strip) and removed at the user’s request. A would
leave Peers/Trackers/Pieces as permanent empty states.

## Goals

- A Flud-style tabbed panel inside the download (“Your file”) card,
  between the file header row and `urlInput`, full card width.
- Six tabs in Flud order: **Details, Status, Files, Trackers, Peers,
  Pieces**. Default selected tab: **Status** (the state shown in
  `screenshot-current.png`).
- Every value live from DualNet’s own engines. No Flud example data
  (no fake Ubuntu filename, peer counts, tracker URLs or hashes).
- For direct HTTP(S) downloads: Status/Details/Files show real values;
  torrent-only fields show an honest empty/no-data state, never zeros
  dressed up as facts.

## Non-goals

- The All/Queued/Finished list screen and “Add torrent” FAB — DualNet
  has a single active download, not a torrent list.
- Editing from Flud’s screens: file select/prioritise, rename, storage
  path edit, sequential-download and first/last-piece toggles, seeding
  limits, Add peers / Add trackers actions. Panels are display-only in
  this change; no dead interactive controls beyond the tabs themselves.
- Any change to download, networking, bonding or session behaviour;
  notifications; dependencies. No device install without permission.

## Constraints

- Reuse DualNet theme tokens (`?attr/dn_*`, `MicroLabel`,
  `bg_card`/`bg_pill_neutral`) so dark/AMOLED/light all work. Do not
  copy Flud’s branding colours (its blue/magenta) as literals.
- Existing Pause/Share/Start controls keep order, size and actions.
  Inserting the panel above `urlInput` shifts the button-row index in
  `UiPolishResourcesTest` (path element `6 → 7` for
  cancel/share/start only); update those three pinned tuples, nothing
  else in that test.
- Keep the engine’s 500 ms loop cheap: libtorrent calls that are not
  plain counter reads are sampled at a reduced cadence (see below).
- No new dependencies; jlibtorrent 2.1.3.3 already exposes everything
  needed (verified against its API jar: `TorrentStatus.numPeers()`,
  `listPeers()`, `numSeeds()`, `listSeeds()`, `totalPayloadUpload()`,
  `uploadPayloadRate()`, `activeDuration()`, `seedingDuration()`,
  `pieces()` with `QUERY_PIECES`; `TorrentHandle.trackers()`,
  `pieceAvailability()`, `havePiece(int)`, `fileProgress()`;
  `AnnounceEntry.url()/isWorking()/scrapeComplete()`).

## Data model: extend `DownloadProgress` (defaults keep callers compiling)

Add torrent-only fields, all nullable/empty-default so
`DownloadEngine.snapshot()`, the `DownloadService` fallback progress and
existing tests need no changes:

- `uploadedBytes: Long? = null`, `uploadSpeedBps: Long? = null`
- `numPeers: Int?`, `listPeers: Int?`, `numSeeds: Int?`, `listSeeds: Int?`
  (connected counts first, Flud-style `(total)` in parentheses)
- `activeDurationSec: Long?`, `seedingDurationSec: Long?`
  (builder: confirm the jlibtorrent unit is seconds before formatting)
- `availability: Float? = null` — mean copies from
  `handle.pieceAvailability()`, sampled ≤ every 5 s, null before metadata
- `completedPieces: Int?`, `totalPieces: Int?`, `pieceLengthBytes: Long?`
- `pieceBitfield: BooleanArray? = null` — one entry per piece, sampled
  ≤ every 5 s via `status(QUERY_PIECES).pieces().getBit(i)`; null for
  HTTP until the UI derives a chunk map (below). Note: a `BooleanArray`
  in a data class has reference equality — acceptable because progress
  objects are only stored/emitted, never compared or put in sets
  (builder to re-verify no equality reliance).
- `peers: List<TorrentPeerFact> = emptyList()` and
  `trackers: List<TrackerFact> = emptyList()`, as nested data classes in
  `DownloadProgress.kt`:
  - `TorrentPeerFact(remote, client, downSpeedBps, upSpeedBps,
    downloadedBytes, uploadedBytes, progress: Float)`
  - `TrackerFact(url, working: Boolean?, scrapeComplete: Int?,
    scrapeIncomplete: Int?)` — `working` from `AnnounceEntry.isWorking()`
- `files: List<TorrentFileFact> = emptyList()` with
  `TorrentFileFact(name, sizeBytes, completedBytes)` from
  `TorrentInfo` file storage + `handle.fileProgress()` (builder: verify
  the `TorrentInfo.files()`/storage accessor names in the API jar).

`DownloadService` needs no change: it forwards the whole
`latestProgress` object, and its final `base.copy(...)` preserves the
new fields automatically.

## Engine changes (`TorrentEngine` only)

- Keep a private cached torrent snapshot (plain fields on the engine)
  updated in the existing status loop; `emit()` gains those values
  instead of a dozen new parameters.
- Every tick (cheap counter reads already done for logging):
  `numPeers/listPeers/numSeeds/listSeeds`, `totalPayloadUpload`,
  `uploadPayloadRate`, `activeDuration`, `seedingDuration`.
- Every ~1 s (existing `sampleByLocalIp` cadence): also capture the
  per-peer facts it already extracts (`remote_endpoint`, client string,
  `total_download`, payload speeds) into `peers`.
- Every ≥5 s, only with metadata: `trackers()` rows,
  `pieceAvailability()` mean, `QUERY_PIECES` bitfield, piece counts and
  `pieceLength` (from `torrentFile()` once available; `TorrentInfo`
  already in hand for `.torrent` URLs).
- `DownloadEngine` (HTTP) leaves all new fields at defaults; the UI
  renders `null` as “—” / empty states and derives the Pieces panel
  from `completedBlocks/totalBlocks` (labelled as chunks, first-N
  filled) when `totalBlocks > 0`. When `totalBlocks == 0` (single-stream
  fallback servers hardcode 0/0), Pieces shows “Chunk map unavailable
  for this download.” — no byte-derived synthetic map and no
  synthesised block counts in `DownloadEngine`.
- Source kind is **not** a new `DownloadProgress` field (builder call,
  settled from the existing house pattern): the UI infers torrent vs
  HTTP from `DownloadService.sessionInfo?.url ?: lastRequest?.url` via
  `TorrentEngine.isTorrentUrl(...)`, exactly as the `isMagnet` heuristic
  in `renderDownloadProgress()` already does. `lastRequest` is set in
  both restore branches, so inference works there too. When neither
  exists (idle, post-discard), the panel uses the paste-a-link empty
  state. `DownloadService` stays untouched.
- All new libtorrent calls wrapped like the existing ones
  (`runCatching`, null-safe) so a native hiccup degrades a field, never
  the download.
- Terminal/paused emits clear live-connection fields (builder call,
  settled from Flud’s paused screenshot, which shows `0 (21)` /
  `0 (660)`): on `PAUSED`/`COMPLETE`/`FAILED`/`CANCELLED`, `emit()`
  reports `numPeers = 0`, `numSeeds = 0`, `uploadSpeedBps = 0` and
  `peers = emptyList()`, while retaining known totals
  (`listPeers`/`listSeeds`), uploaded bytes, durations, trackers and
  the piece bitfield. No stale peer list or speed beside “Paused”.

## UI (`activity_main.xml` + `MainActivity` + one new view)

- XML: inside the download card, after the header row and before
  `urlInput`, add a `fludPanelRoot` vertical LinearLayout
  (`android:visibility="gone"` initially) containing `fludTabScroll`
  (HorizontalScrollView, no scrollbar) with `fludTabRow`, a 1 dp
  `dn_border` divider, and `fludPanelBody` (vertical LinearLayout).
  Six labels don’t fit one phone width, matching Flud’s scrollable
  tab strip.
- Tabs built in code in `initFludTabs()` beside `initSegmentBar()`
  (existing pattern): TextViews, ≥48 dp touch height, 13 sp,
  unselected `dn_text_tertiary`, selected `dn_text_primary` bold with a
  bottom indicator in `dn_accent` plus TalkBack “selected” state (not
  colour alone). Clicking selects, scrolls the tab into view and
  re-renders the panel. Selected tab survives progress ticks.
- `renderFludPanel(p: DownloadProgress?)`, called from
  `renderDownloadProgress()` and on tab change / reset:
  - **Status** (default): filename (from `p.fileName`/`fileNameText`),
    state word (Paused/Downloading/… mapped from `DownloadState`),
    percentage, thin progress line (`dn_track_bg`/`dn_accent`), down
    and up speeds (`SpeedFormat`, up “—” when null), then Flud’s
    two-column grid in `MicroLabel` pairs: Downloaded `done/total`,
    ETA (remaining ÷ speed, `∞` when speed is 0 as Flud shows, `—`
    when total unknown), Leechers `numPeers (listPeers)`, Seeders
    `numSeeds (listSeeds)`, Uploaded, Share ratio (uploaded ÷
    downloaded, `—` when downloaded is 0), Active time, Seeding time,
    Availability (2 dp), Pieces `completed/total (piece length)`.
    HTTP: torrent rows read `—`, Pieces row reads chunk counts.
  - **Details**: Name, Storage path (`DownloadFolder.current` label or
    `destFile` parent), Total size, Hash (`DownloadService.sessionInfo
    .infoHash`, `—` for HTTP), Date added (now − `elapsedMs`). No edit
    pencils (non-goal above).
  - **Files**: heading “SELECT FILES TO DOWNLOAD” is Flud’s; ours is
    display-only, so use a plain heading. One row per file: name,
    thin progress, `completed/size`, and a checked-but-disabled
    checkbox with content description “Included in this download”.
    HTTP = the single destination file at 100% when complete else
    `downloadedBytes/totalBytes`. No files yet → “No files yet — paste
    a link or magnet to begin.”
  - **Trackers**: one row per tracker: URL (single line, ellipsised)
    and status line — “OK” when working, scrape seed/leecher counts
    when present, else “Not contacted yet”. HTTP →
    “No trackers for a direct download.” Builder call: Flud also shows
    `**DHT**/**LSD**/**PeX**` OK rows; jlibtorrent exposes no such
    entries — default is to omit them rather than invent them.
  - **Peers**: empty → “This torrent has not connected to any peers
    yet.” (HTTP → “Peers only apply to torrent downloads.”). Rows:
    remote `ip:port`, down/up speeds, downloaded/uploaded, client.
    Capped at 50 rows plus a “+N more peers” line (builder call);
    lists are rebuilt only when their content changes, not on every
    500 ms tick.
  - **Pieces**: counts line (`PIECES x/total`, `PIECE SIZE`) + piece
    map. New `dev.dualnet.ui.PieceMapView` (Canvas, modelled on
    `CombineDiagramView`): ~24 columns, 2 dp gaps, done cells in
    `dn_accent`, pending in `dn_track_bg`, content description
    “Piece map: X of Y pieces complete”. The full-height map sits in a
    fixed 300 dp `NestedScrollView` inside the panel (builder call),
    so ~24k pieces don’t stretch the card to ~1000 rows; the counts
    line above it always shows the totals. HTTP: chunk map labelled
    “Chunk map”, or the unavailable state when `totalBlocks == 0`.
- Formatting lives in a small pure `TorrentPanelFormat` object
  (`fmtSize` KB/MB/GB — `fmtMB` always-MB is wrong for Flud-style
  values — `fmtDuration`, `fmtEta`, availability/share-ratio strings)
  so it is unit-testable without Android.
- Visibility (user decision): the panel is **not** shown at idle.
  `fludPanelRoot` is `GONE` initially and in `resetIdleDisplay()`
  (including discard-to-idle); it becomes visible in
  `resetDownloadDisplay()` (start/resume), in the active-`sessionInfo`
  branch of `restoreSessionState()`, and in the persisted-paused
  branch of `restoreSessionState()`. Pause/Share/Start therefore stay
  above the fold before any download exists.
- Restored persisted-paused session (no live progress): the panel is
  visible but blank (user decision) — `renderFludPanel(null)` shows
  the filename from `fileNameText` and `—`/empty states everywhere
  else, beside the existing “Paused — tap Resume” banner. No reading
  of the saved `.torrent` in `.dualnet-resume/`; values fill in when
  Resume produces real progress. The active-session restore branch
  likewise shows the panel (blank until the first progress tick) even
  when `latestProgress` is still null.

## Verification

- New unit tests: `TorrentPanelFormatTest` (size/duration/ETA/ratio
  edges incl. 0 and unknown), defaults test that a bare
  `DownloadProgress` has null torrent fields.
- `FludPanelResourcesTest`: panel ids exist, sit inside the download
  card between `fileNameText` and `urlInput` in document order, and
  `fludPanelRoot` starts `gone`.
- Update the three button-path tuples in `UiPolishResourcesTest`.
- `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`.
- With permission only: install on the connected device, run one
  magnet and one direct link, switch all six tabs in dark and light
  themes, confirm the piece map spawns no jank at ~24k pieces and no values
  are invented for HTTP.

## Risks

- Sampling cost: bitfield/availability reads are the expensive part;
  the ≥5 s cadence and metadata guard are load-bearing, not polish.
- `activeDuration()` unit and `TorrentInfo` file accessor names are
  builder-verification items (§Data model), not assumptions to ship on.
- Peer IPs/trackers shown on the user’s own screen only — same
  exposure as Flud; no logging of the new lists beyond existing logs.
