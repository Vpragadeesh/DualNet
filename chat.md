# DualNet session log — 2026-12-15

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

## Next step
Re-run the **bonded** (Wi-Fi + cellular) test to watch the governor balance stream counts across
two paths — the case the adaptive scheduler was built for.
