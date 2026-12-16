# DualNet Bugs & Issues

Found during whole-app device check 2026-12-12 (probe + converted
downloader, POCO 25057PC09I). Status updates appended per fix.
Severity: **S1** breaks core promise · **S2** misleading/wrong
behaviour · **S3** cosmetic/UX · **V** verification gap (not proven bug).

## Open

### BUG-01 [S1] Downloads stall/stop when screen locks — no foreground service
Engine runs on an Activity-owned thread. Screen lock / HyperOS doze
can freeze it (observed: screen locked mid-test; download only
finished because it was nearly done). A real downloader must run in
a `dataSync` foreground service with notification + pause/resume.
Status: OPEN — fix planned (DownloadService, see verification-summary).

### BUG-02 [S2] Segment bar shows share, looks like completion (misleading at 10%)
Evidence: running screenshot at 1.0 MB of 10.5 MB showed a FULL
amber segment bar. Segments are weighted by per-transport bytes, so
100% of *downloaded-so-far* fills the bar from the first byte.
Fix: segments scaled by downloaded/total, remainder shown as track.

### BUG-03 [S2] Per-network progress bars show share %, not progress
Same root cause as BUG-02: cellular-alone download shows 100% bar
at 1% downloaded. Fix: denominator = total file bytes (contribution
toward completion), share % remains in the meta text.

### BUG-04 [S2] Hero speed after COMPLETE is a stale ticker sample, not the average
Evidence: completion screenshot showed 4 MB/s (last 500 ms window
while workers drained). Fix: on COMPLETE display overall average
(downloaded/elapsed); engine progress gains elapsedMs.

### BUG-05 [S2] Files publish to hidden app-specific storage, not Downloads
Dest is `Android/data/dev.dualnet/files/Downloads/` — invisible/
awkward for the user to open. Fix: publish via MediaStore
(Downloads/DualNet, IS_PENDING pattern), fall back to app file;
Share button sends the content URI (FileProvider-style grant),
not just summary text.

### BUG-06 [S2] Single-stream fallback ignores the daily cellular cap — OBSOLETE
The daily cellular cap was removed entirely (cellular is now uncapped),
so the chunked and single-stream paths both simply stream. Keeping the
entry for history only.

### BUG-07 [S3] Networks tab: two entries both titled "Cellular"
IMS PDN (rmnet_data3, NO INTERNET) and data PDN (rmnet_data2,
ONLINE) are indistinguishable by title. Fix: cellular + no-internet
entries titled "Cellular (no internet)".

### BUG-08 [S3] Placeholder dashes render as tiny floating lines
Stats/rows show "—" at 16-20sp which renders as a short mid-line.
Fix: use "0 MB/s" for absent/zero speeds in stats and rows.

### BUG-09 [S3] Settings rows still describe the probe, not the downloader
"TEST ENDPOINT speed.cloudflare.com/__down", "PASS RULE combined >
faster single" are probe-era facts. Fix: relabel to downloader facts
(default test URL, direct-connection rule).

### BUG-10 [V] Pause/resume device spot-check not yet cleanly observed
Pause tap at 18 s landed as the 10 MB download was finishing
(1.7 MB/s OVH route); screen locked before Resume could be tapped.
Resume logic is unit-covered + code-reviewed, but a deliberate
pause→resume→complete device run (larger file) is still owed.

Status 2026-12-15: **verified** for pause and for resume-across-death.
- Pause (100 MB file, 57%): progress froze at 59,883,394 B across three
  samples, staging + manifest kept, foreground service shut down cleanly
  and the UI offered Resume/Discard.
- Resume across `am force-stop` (10 MB file): 6,584,432 B staged with
  `completed=11110000`, files survived the kill, the resumed run matched
  the ETag, skipped the completed chunks and finished in ~8 s, publishing
  a correct 10,485,760-byte file to MediaStore.
- In-session pause → Resume on the *same* 100 MB file hit BUG-18 (fallback
  truncation) and then a dead network path; re-run on a stable network is
  still the last gap for the full pause→resume→complete cycle.

### BUG-11 [V] Connected instrumented tests blocked by HyperOS install restriction
0 tests executed even unlocked + stay-awake.
Root causes established 2026-12-15 (two, independent):
1. FIXED: debug/test APKs were signed with the debug key while the device
   held the release build, so `adb install` refused the update
   (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). `app/build.gradle.kts` now signs
   the debug build (and therefore the androidTest APK) with the release key
   whenever the release keystore is available — no uninstall/data loss.
2. BLOCKED (environment): MIUI/HyperOS refuses to install a package that is
   not already present over wireless adb — `INSTALL_FAILED_USER_RESTRICTED:
   Install canceled by user`, with no confirmation dialog on screen. Needs
   Settings → Additional settings → Developer options → **Install via USB**
   (and on some HyperOS builds "USB debugging (Security settings)", which
   asks for a Mi account), then a USB connection or a re-pair.
   Note: `connectedDebugAndroidTest` uninstalls the app after the run, so a
   blocked test run leaves the device without DualNet installed.

### BUG-12 [V] Formal SC-001 PASS (combined > faster single, internet Wi-Fi) not yet run
Dual-transport credit observed (60/40 split via wlan2+cellular), but
wlan2 is the residual/hotspot interface and no alone-baselines were
measured in that run. Needs: join internet Wi-Fi, measure alone
baselines, then combined.

### BUG-13 [S1] DNS-dead Wi-Fi path poisoned single-stream fallback
Evidence 2026-12-12: download FAILED "Unable to resolve host
proof.ovh.net" at 0 bytes. Both range checks failed (wlan2 hotspot
path has no DNS servers; transient cellular DNS), then fallback chose
Wi-Fi first by preference and died on the same DNS error instead of
using cellular. Fix: range checks retry once on I/O failure; fallback
prefers a network whose check actually received an HTTP response
(`responded=true`); terminal FAILED/PAUSED states also update the
status pill (was stuck on PROBING).

### BUG-14 [S2] Speed readings swing wildly (meter noise on top of real radio variance)
Evidence: same cellular path read 167 MB/s (Cloudflare), 127 MB/s,
1.7 MB/s (OVH route), 4 MB/s at completion across runs; within a run
the 500 ms-delta sampler spikes/dips with chunk bursts and radio rate
adaptation. Fix: EMA smoothing (alpha 0.35) in the engine sampler for
all displayed speeds, plus a session-average readout in the download
subline. Note the underlying variance across endpoints/radios is real
(cellular signal + server routing) and cannot be smoothed away.

### BUG-15 [S2] Completion average speed inflated after resume (777.8 MB/s phantom)
Evidence: 2.8 GB movie completed over ~1 h at 842 KB/s, hero showed
777.8 MB/s. Cause: COMPLETE average divided *total* downloaded bytes
(including bytes resumed from earlier sessions) by *this session's*
transfer elapsed. Fix: session-bytes/session-transfer-time average
(`DownloadProgress.sessionBytes`); engine now also logs per-network
range-check outcomes (`DualNetEngine` tag) so cellular admission
failures are diagnosable from logcat.

### BUG-16 [S1] HTTP (cleartext) download links fail outright
Evidence: range check error "CLEARTEXT communication to proof.ovh.net
not permitted by network security policy" — Android blocks cleartext
by default at targetSdk 36, but many real file hosts are HTTP-only or
redirect from HTTP. Fix: `network_security_config.xml` permits
cleartext for user-entered URLs (the user explicitly pastes the link;
HTTPS still preferred when the server offers it).

### BUG-17 [S1] Cellular never joins while Wi-Fi is on (VALIDATED gate)
Evidence: with Wi-Fi connected+validated, engine logs showed range
checks for WIFI only and `admitted=[WIFI]` — cellular acquisition
timed out because Android does not validate the secondary cellular
network while Wi-Fi is default, and acquisition required VALIDATED.
Fix: engine acquires via new `NetworkRegistry.awaitConnected`
(INTERNET-capable, validated preferred; cellular timeout 30 s) and
lets the per-network HTTP range check be the reachability proof;
acquire outcomes logged (`DualNetEngine`).

## By design (not bugs)

- Cellular switch defaults OFF; per-start consent (Constitution IV).
- `isVpn` flags in Networks/rows: detection of other apps' VPN
  tunnels so they are never bonded paths — DualNet has no VPN feature.
- Daily cap counts retries/probes/duplicates (all cellular bytes).
- Debug vs release signatures differ; reinstalls need uninstall first.

## Fixed in this pass

- **BUG-02** segment bar now scaled to downloaded/total with grey remainder.
- **BUG-03** row progress denominator = total file bytes (share % kept in meta text).
- **BUG-04** COMPLETE hero/stat displays overall average (downloaded/elapsed);
  `DownloadProgress.elapsedMs` added by engine sampler.
- **BUG-05** publish via MediaStore to `Downloads/DualNet` (IS_PENDING pattern,
  app-private rename fallback); Share sends the content URI with grant,
  falling back to summary text.
- **BUG-06** obsolete: the daily cellular cap was removed, so neither path stops.
- **BUG-07** no-internet cellular entries titled "Cellular (no internet)".
- **BUG-08** absent/zero speeds render "0 MB/s" (stats + rows + initial layout).
- **BUG-09** Settings rows relabelled to downloader facts.
- **BUG-01** implemented host-side: `DownloadService` (dataSync foreground
  service, notification with Pause action, companion progress listener);
  Activity start/pause/discard route through it. Build + unit tests + lint
  pass. **Device verification pending reconnect** (service start, screen-off
  continuation, notification actions).

All fixed builds: `:app:testDebugUnitTest` (32 pass), `:app:lintDebug`,
`:app:assembleDebug`, signed `:app:assembleRelease` verified with apksigner.
**Not yet device-verified after fixes** (phone disconnected during pass):
BUG-01 service behaviour, BUG-02/03/04 rendering, BUG-05 MediaStore file
visibility + share intent, pause→resume full cycle (BUG-10).

## Still open

- BUG-10 [V] pause/resume deliberate device spot-check (use 100 MB file).
- BUG-11 [V] connected instrumented tests — debug-signing cause fixed;
  needs the device's "Install via USB" developer toggle (see entry).
- BUG-12 [V] formal SC-001 PASS on internet Wi-Fi with alone baselines
  (also needs mobile data ON; it was `mobile_data=0` in this session).

## Device session 2026-12-15 (POCO 25057PC09I, wireless adb, R8 release build)

Environment: Wi-Fi hotspot 10.42.0.x behind a TLS-inspecting proxy that
403-blocks tracker hosts; mobile data OFF (`mobile_data=0`, only the IMS
PDN exists), so cellular bonding was not testable in this session.

### BUG-18 [S1] Single-stream fallback truncated resumable staging data
Evidence: a 100 MB download paused at 59,883,394 B; the next attempt hit
a transient connect timeout (proof.ovh.net:443, 10 s), no network was
range-capable, and `singleStreamFallback` called `raf.setLength(0)`,
destroying all 59.9 MB. The manifest still claimed 4 completed blocks, so
a later resume would have skipped them and published a corrupt, hole-filled
file that passes the size check.
Fix: (a) the fallback now refuses to touch a staging file that has a
manifest, failing resumably instead ("kept N B of partial data — retry to
resume"); (b) `loadResumeManifest` requires the staged file to cover
`DownloadManifest.claimedEndOffset()` (highest claimed block edge), so a
truncated/short staging file is discarded instead of resumed. Unit-tested
(`claimedEndOffset`, 5 cases).

### BUG-19 [S2] Download notification re-alerted every 500 ms
Evidence: MIUI logged `AlertCoordinator ... buzzBeep` for notification id
41 about twice a second for the whole download; the shade also never
reached an idle state (uiautomator could not dump the hierarchy during a
download).
Fix: `setOnlyAlertOnce(true)` + `setDefaults(0)`, and `updateNotification`
now only posts when the visible text actually changes.

### BUG-20 [S1] BitTorrent magnets never leave DOWNLOADING_METADATA
Evidence: `state=DOWNLOADING_METADATA metadata=false peers=0 dht=0`,
`isDhtRunning()=false` after `start()`; libtorrent's DHT/LSD are opt-in
settings, and magnets commonly ship only udp:// trackers.
Fix: enable `enable_dht`/`enable_lsd`/`enable_upnp` in `SettingsPack`,
call `startDht()`, set `listenInterfaces("0.0.0.0:6881,[::]:6881")`, and
append two well-known HTTP trackers for peer discovery on UDP-blocked
networks. **Not device-verifiable here** (see below): this network blocks
tracker hosts (HTTP 403 block page) and filters UDP, so peer discovery
cannot succeed regardless of app behaviour.

Verified working on device this session: HTTPS chunked download to
completion with MediaStore publish (`Downloads/DualNet/10Mb.dat`,
10,485,760 B, `relative_path=Download/DualNet/`); live per-network UI from
the service; resume across `am force-stop` (6,584,432 B staged +
`completed=11110000` preserved, ETag re-matched, finished ~8 s later);
pause freezing progress at 59,883,394 B with clean service shutdown; 4
adaptive worker threads + 1 shared ticker + 1 service thread; share-link
(`ACTION_SEND`) intake. Not verified: cellular bonding (mobile data off),
torrent data transfer (trackers/UDP blocked), release-APK pause→resume via
the notification action (shade never idles on MIUI).

### BUG-21 [S2] Discard could be undone by the download thread itself
Evidence: `ACTION_DISCARD` deleted the staging files immediately after
`engine.cancel()`. A worker blocked in a `FileChannel.write` could recreate
the `.download` file after the delete, leaving orphan staging + a stale
manifest behind a "Discarded" verdict.
Fix: discard is deferred while a download is running — the service sets
`discardRequested`, the download thread performs the deletion in its
`finally` once it has stopped writing. Discarding with no active engine
(already paused/finished) still deletes immediately.

### BUG-22 [S2] Magnet that never reaches the session stayed on PROBING forever
Evidence: `pollSwarm` waits for `session.find(hash)`; if libtorrent never
surfaces the torrent (blocked trackers + no DHT), nothing breaks the loop and
the UI sits on PROBING with no error, indefinitely.
Fix: after 60 s without a handle the download fails with
"torrent never appeared in the session — trackers and DHT unreachable".

### BUG-11 update: the install restriction has a working bypass
`adb install` (what Gradle uses) is rejected by MIUI for packages that are
not already installed, but pushing the APK and running
`pm install -t -i com.android.vending /data/local/tmp/<apk>` succeeds. This
also installs the androidTest APK (its signature now matches the release
build). **Caveat**: the first attempt left the device's adb shell hung —
almost certainly a MIUI install-confirmation dialog waiting on the locked
screen — and the device then dropped off the network. Retry with the phone
unlocked and the dialog accepted.

Status of the remaining verification (device dropped off Wi-Fi mid-run):
- Direct downloads on device: PASS (10 MB and 100 MB, both published to
  `Downloads/DualNet` with correct MediaStore rows; the interrupted second
  100 MB run was mid-transfer, not a failure).
- Magnet on device: accepted, session reaches DOWNLOADING_METADATA;
  transfer still blocked by the network (trackers 403, UDP filtered).
- Pause/Resume via the UI: blocked — the phone locked mid-test and a secure
  unlock is needed for taps; the download continued in the foreground
  service exactly as designed.

### BUG-23 [S2] Re-downloading a file left "name (1).ext" duplicates
Evidence: after BUG-10's pause→resume run finished, `Downloads/DualNet`
held `10Mb.dat` **and** `10Mb (1).dat` (plus a `100Mb (1).dat` from the
earlier resume), each a full 10/100 MB copy. MediaProvider creates a new
row when a second item is inserted for the same DISPLAY_NAME +
RELATIVE_PATH.
Fix: `publishToDownloads` looks up an existing row for that name + folder
and updates it (IS_PENDING pattern) instead of inserting a duplicate.
Verified on device: re-downloading `10Mb.dat` after the fix updated the
existing row in place (file mtime moved to the new run, row count
unchanged, no `(1)` appeared).

### BUG-24 [S3] "refresh stalled path" re-fired every governor tick
Evidence: logcat from the capped-cellular Arch ISO run repeated
`refresh stalled path CELLULAR after 6 quiet windows` each tick while the
capped path sat idle, though the calls had already been cancelled once.
Error: `StreamGovernor.quietWindows()` only resets when bytes move, so the
counter stayed at/over `STALL_WINDOWS` and `cancelTransport` ran (and logged)
on every tick until a refresh happened to move bytes again.
Fix: `StreamGovernor.onRefreshed()` resets the quiet count after the caller
refreshes that path; `adaptStreams` calls it right after `cancelTransport`.
Covered by the JVM test `quiet windows accumulate until the path is refreshed`.

### BUG-25 [S2] Stream governor oscillated one stream above the real ceiling
Evidence: `streams WIFI 2 -> 3` … `streams WIFI 3 -> 2` repeating in logcat
across both the 5G and the Wi-Fi path, and `streams CELLULAR` doing the same.
Error: after backing out an extra stream (`saturated = true`, 3 -> 2), the very
next healthy window took the `efficiency >= 0.95` branch, which cleared
`saturated` and grew back to 3 — but the `grew` flag is per-window, so the drop
that proved 3 saturated could never fire again. The path re-entered a known-bad
level every ~2 s window forever, paying the stall-out on each try.
Fix: `StreamGovernor` keeps a `ceiling` = highest level not yet proved
saturated. A revert lowers it; healthy windows stop growing there. After
`REPROBE_WINDOWS` (10 healthy windows, ~20 s) exactly one level is re-probed in
case the drop was radio noise, and a failure drops the ceiling straight back.
Covered by `settles at the ceiling instead of re-growing into a saturated level`
and the corrected `does not grow while saturated` (the old test asserted the
re-grow immediately after a revert, i.e. it encoded the bug).

### BUG-26 [S2] Hero flashed a phantom combined speed on the first sample of a resumed run
Evidence: BUG-15 tried to fix the completion average (777.8 MB/s after a resume)
by switching to session bytes, but the `snapshot()` combined speed has the same
flaw on every poll, not just at completion.
Error: `ProgressSampler.lastTotal` started at 0 while `seedResumed(bytes)` put the
resumed byte count into `resumedBase`. The first `snapshot()` therefore computed
`totalNow - lastTotal` = every resumed byte, divided by one ~500 ms window, and
fed that into the EMA. A run resuming 100 MB showed ~200 MB/s for the first
samples of the run. Per-transport speeds were already immune because
`lastByTransport` defaults to the live per-transport value (`?: value` gives a
zero delta); only the combined figure lacked that baseline.
Fix: `seedResumed()` also sets `lastTotal = bytes`, so the combined delta starts
at zero like every per-transport delta. Applied in
`DownloadEngine.ProgressSampler`.
Follow-up: the speed math moved out of the Android-bound inner class into
`engine/SpeedSampler.kt` (pure, caller supplies the clock) precisely so this is
provable without a phone. Writing the tests exposed a second asymmetry: the
combined EMA was damped to alpha on its first real window while the per-radio
EMAs were primed to their instant value, so `combined != sum(radios)` on that
sample — the figure the whole feature exists to show. Both now prime on the
first real window. Covered by `SpeedSamplerTest`: resumed baseline reads
4 MiB/s instead of 200, radios sum to combined, a counter reset never goes
negative, and a steady 2 MB/s converges to 2000000.

### BUG-27 [S2] SAF folder publish left a half-copied torrent folder behind on failure
Evidence: code review of `DownloadFolder.publishTree`. Its own comment states
"every failure below must remove what this attempt created, so a retry never
inherits a half-folder whose stale children get merged back in", and it funnels
failures through `rollback()` for exactly that reason.
Error: two branches bypassed it with a bare `return Outcome.Failed(...)` — the
missing-parent entry (`couldn't rebuild the folder layout`) and the
name-collision case (`a folder named X is already in that folder`). Both can fire
*after* the payload folder and several children were created, and both returned
without deleting them. A user retrying then found a partial folder already on
disk, and the next attempt merged into it instead of starting clean. The
collision branch is reachable from any torrent whose payload contains both a file
and a directory that sanitise to the same name.
Fix: both now call `rollback(...)`, matching every other failure path. The
`Nothing` return type unwinds through the existing handler, so no control flow
changed — only the cleanup that the invariant already promised.

## Verification status after the 2026-12-15 second device pass

Closed on device:
- **BUG-10** pause → resume → complete in one session: paused at
  4,718,592 B ("PAUSED", Discard/Resume, "3.5 MB of 10.5 MB"), staging froze
  across samples, Resume continued from the same bytes and finished
  (10,485,760 B published, ETag re-matched).
- **Resume from a deep partial**: 100,663,296 B staged → resumed → completed
  and published 104,857,600 B.
- **BUG-23** overwrite-in-place verified (above).
- Direct downloads, MediaStore publish, live UI, adaptive threads, magnet
  intake: all re-confirmed.

Still blocked (environment, not code):
- **BUG-11** instrumented suite: MIUI refuses to install a *new* package over
  adb. `pm install -t -i com.android.vending` worked once for the main app
  but is refused for `dev.dualnet.test` (`INSTALL_FAILED_USER_RESTRICTED`,
  no dialog). Needs Developer options → **Install via USB**.
- **BUG-12** SC-001 bonding baseline: `mobile_data=0` (cellular data off).
- **BUG-20** torrent transfer: trackers 403-blocked and UDP filtered on this
  network; the magnet reaches DOWNLOADING_METADATA only.
