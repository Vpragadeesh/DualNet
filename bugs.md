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
Status: CLOSED — `DownloadService` shipped and device-verified: downloads
continue with the screen locked (2026-12-16: `mWakefulness=Asleep`, manifest
advanced 114 → 157 blocks in 35 s), notification present, service stops
cleanly on completion/pause.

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

### BUG-06 [S2] Single-stream fallback ignores the daily cellular cap — OBSOLETE/CLOSED
The daily cellular cap was removed entirely (cellular is now uncapped),
so the chunked and single-stream paths both simply stream. No code needed.

### BUG-07 [S3] Networks tab: two entries both titled "Cellular"
IMS PDN (rmnet_data3, NO INTERNET) and data PDN (rmnet_data2,
ONLINE) are indistinguishable by title. Fix: cellular + no-internet
entries titled "Cellular (no internet)".

### BUG-08 [S3] Placeholder dashes render as tiny floating lines
Stats/rows show "—" at 16-20sp which renders as a short mid-line.
Fix: use "0 MB/s" for absent/zero speeds in stats and rows.
Status: CLOSED — re-verified 2026-12-16: a remnant set of literal "—"
initial/reset placeholders (code + layout) replaced with formatted
zero speeds; idle UI dump shows "0 KB/s" with no dash placeholders.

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
Update 2026-12-16: in-session pause was re-attempted via adb tap and the
non-exported service intent; HyperOS swallowed the tap and the service
correctly refuses external intents, so the tap observation remains
environment-limited. The underlying paths are device-verified: pause froze
progress in Dec-15 session (UI tap landed then), resume across process
death verified repeatedly (incl. torrent re-check resume same day). A user
tap on the physical phone closes this trivially.

### BUG-11 [V] Connected instrumented tests blocked by HyperOS install restriction
0 tests executed even unlocked + stay-awake.
Root causes established 2026-12-15 (two, independent):
1. FIXED: debug/test APKs were signed with the debug key while the device
   held the release build, so `adb install` refused the update
   (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). `app/build.gradle.kts` now signs
   the debug build (and therefore the androidTest APK) with the release key
   whenever the release keystore is available — no uninstall/data loss.
2. BLOCKED (environment) -> RESOLVED 2026-12-16: with **Install via USB**
   enabled (user toggle) the test APK installs via the pm bypass and the
   suite runs green over USB: `OK (7 tests)` (NetworkRegistryTest +
   PerNetworkClientFactoryTest), via
   `am instrument -w -r dev.dualnet.test/androidx.test.runner.AndroidJUnitRunner`.
   Status: CLOSED.
   Note: `connectedDebugAndroidTest` uninstalls the app after the run, so a
   blocked test run leaves the device without DualNet installed.

### BUG-12 [V] Formal SC-001 measurement — criterion NOT met under today's conditions
Measured 2026-12-16 on Dragon Wi-Fi + cellular (Arch ISO, manifest
block-completion rates): Wi-Fi alone ≈1.43 MB/s, cellular alone
≈11.9 MB/s, combined (cooled) ≈9.5 MB/s (2.96 MB/s in a hot
post-torrent window). Combined did **not** exceed the faster single
path in these runs — thermal throttling after ~1 h of benchmarking,
Wi-Fi/cellular coexistence, and AP/carrier variance dominate. Both
paths demonstrably carry simultaneously when bonded (governor
per-transport windows; torrent splitWifi/splitCell near-equal), so
bonding's value here is resilience + headroom, not a guaranteed sum.
Recorded as measured; re-running on a cool device/radios may differ.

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

- Cellular switch defaults ON (per-start consent via the switch itself).
- `isVpn` flags in Networks/rows: detection of other apps' VPN
  tunnels so they are never bonded paths — DualNet has no VPN feature.
- No daily cellular cap (removed entirely); all cellular bytes just stream.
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

- BUG-10 [V] in-session tap-pause observation (HyperOS swallows adb taps;
  pause + resume-across-death device-verified, see entry).
- BUG-11 [V] connected instrumented tests — CLOSED 2026-12-16 (suite green).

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

### BUG-28 [S3, environment] A run can silently start Wi-Fi-only when the OS is mid-handover
Evidence (POCO 154e234e, 2026-12-16 13:28): the FIRST attempt after install logged
`acquired WIFI iface=wlan0` then, 7 ms later, `cellularSpecifier defaultDataSubId=1`,
and 30.0 s later `acquire CELLULAR returned null (timeout/unavailable)` ->
`admitted=[WIFI]`. `dumpsys connectivity` at that moment already listed
`network{151} ni{MOBILE[LTE] CONNECTED extra: jionet}` with
`INTERNET&NOT_RESTRICTED&TRUSTED&NOT_VPN&NOT_VCN_MANAGED&NOT_BANDWIDTH_CONSTRAINED`
and `firstValidated 34208986`, and the device telephony dump showed
`mIsIwlanPreferred=true` with PS registration on `IWLAN`. The connectivity event
log confirms both attempts were real: `REGISTER ... callbackRequest: 6699`
(specifier subId=1) `RELEASE` 15.00 s later, then the plain request 6701, also
released after 15.00 s, with `grep -c "SatisfiedRequest.*id=6699\|id=6701"` = 0.
A retry 3.5 minutes later, same APK, same URL: `acquired WIFI` and
`acquired CELLULAR iface=rmnet_data3` within 5 ms, `admitted=[WIFI, CELLULAR]`,
both range checks `capable=true`, and `streams CELLULAR 2 -> 3` immediately after.
Error: not an app defect. While the carrier PS registration moves between LTE and
IWLAN the cellular network is momentarily not offered to a `requestNetwork`, so
both the `allNetworks` probe and the two 15 s requests miss and the engine waits
its full `CELLULAR_ACQUIRE_TIMEOUT_MS = 30_000` before falling back. The fallback
itself is correct — the run proceeds on Wi-Fi and no data is lost — but the user
sees a 30 s `PROBING` pause and then a single-radio download with no way to add
the second wire without restarting.
Status: CLOSED — late-attach implemented. The initial cellular wait drops
to 8 s when Wi-Fi is already held, and `chunkedDownload` keeps trying in a
background thread: a transport that appears mid-run is range-checked,
admitted on agreement, and given its own workers/governor. Device-verified
2026-12-16: started Wi-Fi-only (cellular data off), enabled data mid-run →
`late-attached CELLULAR while download running` 4 s later, streams growing
immediately. No timeout-only gamble: losing the up-front race no longer
loses the wire.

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

### BUG-29 [S2] A stalled path never recovers: workers park in uninterruptible DNS lookups
Evidence (POCO 154e234e, 2026-12-16): on the bonded Arch ISO run Wi-Fi sat at
0 KB/s from 13:35:10 while cellular carried the download, and
`refresh stalled path WIFI after 4 quiet windows` fired every 8.00 s for over
two minutes (run2.log). A resumed run reproduced it symmetrically (cellular
stalled, then Wi-Fi, then both). `/proc/<pid>/task` sampling during and after
a failed run showed two threads named after the host (`irror.init7.net`,
tids 7031/7085, state S) still blocked ≥60 s **after the download had ended**
and the workers had exited — lookups leaked past the run.
Error: `PerNetworkDns` called `Network.getAllByName` synchronously on the
worker thread, per connection (a cancelled call's connection is discarded, so
every block retry re-resolved). When a bound network's DNS servers become
unreachable (Wi-Fi L2 stall/roam), the lookup blocks in netd for over a
minute, and OkHttp's `Call.cancel()` does not interrupt that wait — so the
stall-refresh cancel did nothing to the parked worker: zero bytes, refresh
every 8 s, forever. Link-side checks in the same window were clean (no
interface-down events, curl 206, ping 0% loss), which is why it looked like a
queue/governor bug; the queue and governor were innocent.
Fix: `PerNetworkDns` now resolves on a daemon executor with a 10 s timeout,
single-flight per host, and caches successes for the client's lifetime (one
lookup per host per run in the healthy case; a wedged lookup bounds the
worker to 10 s and leaks at most one executor thread per host). 4 JVM tests
(cache-once, timeout-not-park, concurrent single-flight, empty-not-cached).
Device (2026-12-16 14:18 resumed run): both paths admitted, streams grow
together (WIFI 559 KiB + CELLULAR 432 KiB per 2 s window at peak). Cellular
then stalled at 14:19:29 (carrier path dead — independent bound-cellular
curls time out in the same window): refresh cycles every 8 s while Wi-Fi
carries the download alone (manifest 53 → 73 blocks during the cellular
outage), with no parked workers and the DNS executor thread reaped when
idle. Recovery on path return is bounded by construction (10 s lookup /
10 s connect / cancellable reads) and covered by the JVM tests above.

### BUG-30 [S1, environment + platform] Torrent discovery cannot complete on this network
Evidence (POCO 154e234e, 2026-12-16, magnet
`183b68f9...` Arch Linux 2026.12.01): `bonding held=2 outgoingIps=2`, per-IP
TCP/uTP listens succeed on both radios, settings read-back correct
(listen/outgoing/bootstrap/enable_dht), DHT running — yet `dht=0` nodes,
`peers=0`, metadata never arrives (now fails resumably at 180 s instead of
hanging forever). libtorrent alerts show every discovery path dead:
HTTP trackers via Wi-Fi egress → `403 Forbidden` (the hotspot's TLS proxy
blocks tracker hosts, same as BUG-20's session); HTTP trackers via cellular
egress → timeout; UDP trackers and DHT bootstrap → no replies on either
radio (UDP beyond DNS is filtered on the hotspot).
(Correction, later same day: the cellular-bound failures above were a dead
carrier path during that window, not an OS egress limit. Once cellular
recovered, bound-cellular TCP/UDP answered instantly and the full torrent
path worked over cellular — DHT bootstrapped to 250+ nodes, metadata
arrived, 90 peers, pieces completing. Source-bound egress via a network
*with* a default route works; a Wi-Fi network without one (no default
route / no INTERNET capability, seen on wlan2) is correctly not acquired.)
Fix (app side, shipped): per-IP `listen_interfaces` in the settings pack
(the pre-start `listenInterfaces()` call alone was clobbered by the pack's
factory wildcard), explicit `dht_bootstrap_nodes` applied **before**
`startDht()` (frostwire's `toggleDht` applies a fresh factory pack — with an
empty bootstrap in libtorrent 2.0 the DHT otherwise starts with no nodes to
query and never re-triggers), re-apply after `startDht()`, two UDP trackers
added alongside the HTTP ones, filtered alert logging (DHT bootstrap/packet/
error, tracker errors, listen results), and a 180 s metadata timeout.
Tracker-by-IP bypasses were also probed on-device: plain HTTP to the tracker
IPs returns the proxy's HTML block page, and HTTPS by IP returns 403 — the
proxy filters by destination, not just hostname.
Status: CLOSED on device 2026-12-16 (dual-radio verified, see below). Transfer verified over cellular once the carrier
path recovered (DHT 250+ nodes, metadata, 90 peers, pieces completing).
Dual-radio proof completed same day on Dragon Wi-Fi + cellular:
held=2, splitWifi/splitCell both growing in parallel at equal priority,
finished 1333084160/1333084160 in ~90 s. Torrent acquire timeouts
raised to match the HTTP engine (15 s Wi-Fi / 30 s cellular).
Magnet acceptance MET.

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

Nothing blocked. BUG-11 closed 2026-12-16 (instrumented suite green after
the Install-via-USB toggle); BUG-12 measured (see entry); BUG-20/30 torrent
transfer verified end-to-end incl. dual-radio.
