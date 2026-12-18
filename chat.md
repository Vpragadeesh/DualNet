# DualNet session log — 2026-12-15 → 2026-12-16

## Part 1 — UI-driven Start download test (ADB, no manual UI use)

**Setup:** device POCO 25057PC09I (Android 16, Wi-Fi hotspot `linux`), app driven with
`adb shell input tap/text`, `uiautomator dump` for coordinates.

### Verified working

| Check | Evidence |
|---|---|
| Start button starts a real download | Engine log: `rangeCheck WIFI ... capable=true total=6250332160`, `admitted=[WIFI, CELLULAR]` |
| Simultaneous Wi-Fi + cellular bonding | Both radios range-checked the same 6.25 GB file with the **same ETag**, admitted together; `wlan1` + `rmnet_data3` |
| Traffic actually split | Cellular daily counter rose **33.6 MB** of ~59.5 MB total → cellular carried ~56% |
| Throughput | ~3.4 MB/s early, degraded to ~0.04 MB/s (proxy/mirror throttling, not the app) |
| Notification behaviour | `flags=ONGOING_EVENT\|ONLY_ALERT_ONCE\|NO_CLEAR\|FOREGROUND_SERVICE` — no re-alerting (BUG-19 fix holds) |
| Pause/resume state safety | Staging **181,503,085 B** + manifest intact after force-stop; relaunching the same URL was accepted (ETag matched) instead of restarting from 0 |

### Link notes
- `proof.ovh.net` — worked at first (3.4 MB/s), then the proxy **blocked it** mid-run
- `download.thinkbroadband.com` — TCP open but **HTTP 403** from the proxy
- **`mirror.init7.net`** — reliable, supports Range (Ubuntu ISOs) — used for the successful bonding run

### Caveats found
1. `uiautomator` cannot dump the app while a download runs (UI repaints 2×/s, window never idles) → button
   coordinates must be guessed from the last idle dump; a Pause tap missed once because the view was scrolled.
2. The 6.25 GB Ubuntu ISO partial (181 MB) was left staging; it auto-resumes on every app launch.

---

## Part 2 — Implementing the "lightning speed" parts

Planned-but-unbuilt pieces implemented: **adaptive per-network stream counts, stall refresh,
gated tail duplication (hedging)**.

### New pure components (unit-tested)
- `app/src/main/java/dev/dualnet/engine/StreamGovernor.kt` — grows a network's stream count while
  per-stream throughput holds; reverts and marks the path **saturated** when one more stream costs
  more than it gains (efficiency < 0.85 after growth); shrinks on stalls; clears saturation when the
  path recovers (efficiency ≥ 0.95).
- `app/src/main/java/dev/dualnet/engine/BlockQueue.kt` — shared work queue replacing the index
  counter: requeue a failed block for *another* network, per-block attempt accounting across all
  paths, idempotent completion (a hedge winner doesn't rewrite the manifest), gated tail hedging
  (duplicate only when the queue is drained and ≤ 2 blocks remain in flight; one duplicate per block
  max, via a `hedged` set).

### Engine rewiring (`DownloadEngine.kt`)
- Workers gate on a per-network stream **limit** (`AtomicInteger` CAS `tryEnter`) adjusted by the
  governor every 2 s (`GOVERNOR_INTERVAL_MS`) on the shared ticker executor; extra threads park.
- **Stall refresh:** per-path call registry (`callsByTransport`); a path quiet ≥ 8 s
  (`STALL_WINDOWS = 4` × 2 s) while another path moves gets its in-flight calls cancelled and its
  blocks requeued. Cancellations are classified as `StallRefreshException` so they do **not** burn
  retry attempts (a fatal-loop risk caught in review).
- **Global no-progress fatal** after ~40 s (`GLOBAL_QUIET_WINDOWS = 20`) of zero movement anywhere
  while work remains — prevents infinite requeue loops.
- Double-checked idle test (`allWorkDone`) closes the poll→claim race that could let a worker exit
  while a block was momentarily unclaimed.
- Observability logs: `streams WIFI 2 -> 3 (…KiB in …ms)`, `hedge block N onto PATH`,
  `refresh stalled path …`.
- `ProgressSampler.bytesSnapshot()` added for per-path window deltas.

### Tests
- 13 new tests (5 governor + 8 queue) in `app/src/test/java/dev/dualnet/engine/StreamGovernorTest.kt`
  → **38/38 pass**; lint clean; debug + release build OK.

### Device validation (16.5 MB `ls-lR.gz` from mirror.init7.net, driven via UI taps)
- governor: `2 → 3 → 4` (fluttering 3↔4 near saturation — works; hysteresis could smooth it later)
- hedge fired on blocks 4 and 7 at the tail
- completed, published to `Downloads/DualNet`, **MD5 identical to host copy**
  (`37ff7e59bd3080d42555be87915b067e`) — byte-perfect through requeues and hedge duplication
- cleaned up the old 181 MB ISO partial + manifest (was auto-resuming on every launch)

### Known tradeoff
Tail hedging cost 4.1 MB extra on the 16.5 MB file (~25%) — negligible on multi-GB downloads;
a small-file size gate could be added later.

### Next step (as of 2026-12-15)
Re-run the **bonded** (Wi-Fi + cellular) test to watch the governor balance stream counts across
two paths — the case the adaptive scheduler was built for.

---

## Part 3 — 2026-12-16: the bonded run, torrent bonding, folder picker, cap removal

### Bonded HTTP run (the Part 2 next step)
- Arch ISO from `mirror.init7.net`, 1,333,084,160 B: completed, **sha256
  `f8afaefe7db7f33017f6b510526f565867b4482977c68e8b2d3b6471f274f468` matched upstream**,
  published to `/storage/emulated/0/Download/DualNet/`.
- Hero during the run: **Wi-Fi 1.9 + Cellular 14.9 = 16.9 MB/s, 2 NETWORKS LIVE**.
- A second run re-proved the acquire path after the first attempt fell back to Wi-Fi only (BUG-28):
  `acquired WIFI iface=wlan0` and `acquired CELLULAR iface=rmnet_data3` 5 ms apart, both
  `rangeCheck ... total=1333084160 etag="6b0ef1f0-4f754000"`, `admitted=[WIFI, CELLULAR]`,
  then `streams CELLULAR 2 -> 3` — cellular carried chunks the whole run.
- Caveat: no alone-baselines were taken, so this is bonding evidence, not a measured speedup —
  **BUG-12 stays open**.

### Torrent bonding
- libtorrent gets the held networks' IPv4 literals in `settings_pack.outgoing_interfaces`
  (`NetworkRegistry.awaitConnected`, Wi-Fi plus cellular when allowed).
- Each peer is attributed to the wire it arrived on (`peer_info.local_endpoint()` +
  `total_download`/`payload_down_speed`) in the pure `PeerAttribution`, so the two radio rows sum
  to the combined speed instead of the combined speed being the only number.
- Device proof: `bonding held=2 outgoingIps=2 allowCellular=true`,
  `WIFI ... wlan0 ips=[10.221.126.49]`, `CELLULAR ... rmnet_data2 ips=[192.0.0.2]`,
  `splitWifi`/`splitCell` both growing, `peersIps=2`.
- Actual torrent transfer still unverified on this network — trackers return HTTP 403, UDP is
  filtered (**BUG-20**).

### Shipped while proving it

| Change | Note |
|---|---|
| Download folder picker (Settings → SAF tree) | copy on publish then delete staging; falls back to `Download/DualNet/` when the folder is revoked or deleted |
| Theme: Dark/Light dropdown, AMOLED toggle under Dark only | `dn_*` attrs, three styles; stored values migrated |
| "Allow cellular" defaults ON | |
| Speeds in KB/s → MB/s → GB/s | no B/s tier |
| Adaptive launcher icon; "Your file" card above the hero | |
| Daily cellular cap removed | whole `cellular-usage.properties` bookkeeping deleted, not raised; it never applied to Wi-Fi either |

### Bugs fixed
- **BUG-24** — stall refresh re-fired every governor tick; `onRefreshed` now runs at `cancelTransport`.
- **BUG-25** — governor grew one stream past the real ceiling; it settles at a per-path ceiling and
  re-probes one step after 10 healthy windows.
- **BUG-26** — resumed run flashed a phantom combined speed; sampling extracted to pure
  `SpeedSampler` (4 JVM tests), both EMAs prime on the first real window.
- **BUG-27** — SAF publish left a half-copied torrent tree on failure; every failure branch rolls back.
- **BUG-28** — documented, **not a defect**: a cellular `requestNetwork` can go unanswered ~30 s
  during a carrier LTE↔IWLAN handover. The fix is scheduling (start on the first held network,
  attach the second when it arrives), not a timeout.

### Test state
67 JVM tests / 0 failures, lint clean, `:app:assembleRelease` OK. All commits are local; nothing
has been pushed.

### Open — Wi-Fi does not recover after a stall refresh
On the second Arch ISO run Wi-Fi sat at 0 KB/s while cellular carried 188.9 KB/s, and
`refresh stalled path WIFI after 4 quiet windows` fired every 8.00 s from 13:35:10 to 13:37:27
without Wi-Fi ever coming back. The cadence is not log spam: `cancelTransport` cancels the path's
calls, `onRefreshed` resets the quiet count, and the path genuinely re-stalls.

Not the link: `interfaceLinkStateChanged ... up` repeats every 15–20 s but `grep -c down` over the
whole capture is **0**; origin reachable (curl 206, ping 0% loss); the Wi-Fi `Network` handle
(net 150) and `wlan0` address are fine.

Suspect: what `executeBlock` does with a call whose transport is in `stalledTransports` — the
requeued blocks may then be served only by cellular, or the Wi-Fi sockets block instead of failing
fast. That run is **paused at 252.1 MB of 1333.1 MB (27/159 chunks)** by a stray tap.

## Next step
1. Resume the run via intent/`am start`, not adb taps (HyperOS swallows them).
2. Read `executeBlock`'s requeue path for a cancelled transport, fix the root cause, add a JVM test
   if it is queue/governor logic.
3. Rebuild, reinstall, re-run the Arch ISO end-to-end: past the 1 GB mark with no cap pause, no
   repeating `refresh stalled path`, matching sha256.
4. Then close BUG-12 with measured alone vs combined throughput.

### Follow-up session (2026-12-16 afternoon): BUG-29 fixed, BUG-30 torrent discovery blocked

- **BUG-29 root cause found** (the "Wi-Fi does not recover after a stall
  refresh" item above): workers parked in synchronous `getAllByName` on the
  bound network; on a dead network netd blocks >1 min and OkHttp cancel
  cannot interrupt it. Proof: two host-named lookup threads still blocked
  ≥60 s after the download ended (tids 7031/7085). Fix: `PerNetworkDns`
  single-flight + cached + 10 s-bounded on a daemon executor
  (`PerNetworkClientFactory.kt`), 4 new JVM tests (71 total, green).
- Device: resumed Arch ISO bonded OK (both paths admitted, streams grow
  together); cellular then died carrier-side at 14:19:29 and Wi-Fi carried
  alone (53 → 73 blocks) with refresh cycling normally — no wedged workers.
  The ISO run was left downloading.
- **Magnet check (user-requested first)**: bonding holds both networks,
  per-IP listen sockets succeed, settings read-back correct, DHT running —
  but discovery is dead on every path on this network: HTTP trackers 403 via
  the Wi-Fi TLS proxy, UDP trackers/DHT unanswered on both radios, and
  native cellular egress impossible (bind()-only sockets follow the default
  fwmark route; no per-source policy rules; libtorrent cannot SO_MARK).
  Shipped: per-IP `listen_interfaces` in-pack, explicit bootstrap applied
  before `startDht()` + re-apply, UDP trackers added, alert logging,
  180 s metadata timeout (verified firing). See BUG-30. Retest on an
  unfiltered network to verify torrent transfer.
- Builds: 71 JVM tests / 0 failures, lint clean, debug + release OK.
  Installed debug (release-signed) over the release build on device.
  Nothing committed/pushed.
- HTTP completion verified: resumed run finished 159/159, published to
  `Download/DualNet/archlinux-x86_64.iso` at 14:26, sha256
  `f8afaefe7db7f33017f6b510526f565867b4482977c68e8b2d3b6471f274f468` matches
  upstream. Cellular died carrier-side mid-run (14:19:29); Wi-Fi carried the
  rest (tail hedge block 102) — graceful degradation, no wedged workers.
- Magnet acceptance remains blocked on this network (BUG-30): needs a
  retest on an unfiltered network to prove torrent transfer.
- Torrent transfer VERIFIED (2026-12-16 15:38): Arch magnet completed
  1333084160/1333084160 over cellular after carrier recovery (DHT 269
  nodes, ~198 peers, ~9 MB/s peak). Earlier cellular-bound failures were a
  dead carrier path, not an OS egress limit (BUG-30 corrected in bugs.md).
  Dual-radio split proof still pending a Wi-Fi with INTERNET + default
  route alongside live cellular.
- Dual-radio torrent VERIFIED (2026-12-16 16:06): fresh Arch magnet run
  with Wi-Fi (Dragon, 10.184.230.83) + cellular held=2 downloaded in
  parallel at equal priority — finished 1333084160/1333084160 with
  splitWifi=567 MB / splitCell=441 MB both growing throughout (~24 MB/s
  combined peaks, 163 peers, DHT 544 nodes). Magnet acceptance MET.
