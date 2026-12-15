# DualNet Real Application — Design

**Date**: 2026-12-12
**Status**: Draft for approval (brainstorming output; Spec Kit specs
002–004 will be derived from this design, one per module)
**Approach chosen by user**: A — bonded download manager (no relay/server at any scope; Constitution v2.0.0)

**Decisions recorded 2026-12-12** (brainstorming builder-check round):
SC-001 combined PASS gates 003 (002 proceeds now); cellular consent is
per-start/resume with decline = Wi-Fi-only start, cellular hedging needs
a separate opt-in (default off), daily cap default 1 GB counting all
cellular bytes, resetting at local midnight; queue runs one active
download at a time with auto-start of the next (cellular consent
rechecked — a cellular-needing auto-start waits in an awaiting-consent
state); URL scope is direct + redirect-following links (original and
final URL both stored, no cookies/auth/browser capture). Builder calls
(recorded here, correctable at approval): per-network Range-probe
agreement with mismatched networks excluded, non-Range fallback prefers
unmetered validated Wi-Fi then consented cellular; resume requires size
match always plus sample-compare whenever validators are absent/weak
or changed, publish verifies size + chunk-map integrity (server digest
only when actually supplied).

## Intent and why

DualNet exists to make a single phone download faster by using its
Wi-Fi and cellular radios *simultaneously*, the way Plexo combines
connections on a desktop. The probe (001) proved the measurement
plumbing on the reference POCO (cellular alone: 127–167 MB/s;
correct FAIL diagnosis when Wi-Fi has no internet), built the
Plexo-style mobile UI, and shipped a signed release APK. The real
application turns that diagnostic into a product the owner actually
uses to download files: paste a link, get the file faster, with
pause/resume and honest per-network accounting.

Success for v1: on the reference device, a user can start a download
from a direct HTTP(S) link, watch it progress per network, pause and
resume it (including across app death), and — on an internet Wi-Fi —
finish it measurably faster than either single network alone, with
cellular use only ever under explicit per-run consent.

## Goals, non-goals, anti-goals

Goals (v1):

- Direct-link downloads split across Wi-Fi + cellular via HTTP Range
  requests, with a shared work-stealing chunk queue (faster network
  naturally does more chunks).
- Adaptive per-network stream counts, cheap stall refresh, and
  strictly gated tail duplication (hedging), following Plexo's
  constants as a starting point, retuned for mobile.
- Pause/resume across restarts without losing progress; content-change
  detection invalidates resume instead of corrupting output.
- Graceful degradation: single network, non-Range servers, dropped
  networks, and no-internet Wi-Fi all produce correct behaviour.
- Queue UI reusing the probe's Plexo-style screens: downloads list,
  per-download detail (segments, per-network rows, contribution),
  Networks tab, Settings (cellular consent, caps, concurrency).
- Foreground-service downloads (`dataSync` type) with progress
  notifications, surviving backgrounding.

Non-goals (permanent): any VPN, tunnel, relay, or multipath server (a relay detour reduces speed — Constitution V v2.0.0);
Usenet; browser capture/extension; cloud accounts or
any DualNet-operated server; public Play Store release (sideload
first); iOS/desktop.

**Amended 2026-12-15**: BitTorrent and `magnet:` links were on this
list and are now an approved second backend (spec 005) — the owner
wants one app that downloads *any* file fast, direct links and
swarms alike. Note the honest limit: a swarm is already parallel
across peers, so the Wi-Fi + cellular bonding promise applies to
direct HTTP(S) links; torrent traffic binds to the active path.

Anti-goals (failure even if it "works"): silently turning on
cellular; corrupting files on resume; a combined-speed claim based
on one network in disguise; duplicate-byte waste on metered links;
UI that pretends downloads are running when they are not.

## Constraints

- Constitution v2.0.0 applies unchanged: probe-first evidence,
  per-network binding (never `bindProcessToNetwork`), cellular is
  the user's money (per-run consent, caps, no silent metered use),
  direct-origin first (no relay), Range-or-fallback + resume
  integrity, one capability per gated Spec Kit spec.
- Reference device POCO 25057PC09I, Android 16, HyperOS; build on
  JDK 17 / Gradle wrapper 9.6.0 / AGP 9.5.3; compileSdk 37,
  targetSdk 36, minSdk 26; OkHttp 5.5.1 per-network clients.
- **Open empirical risk, now an explicit gate**: combined Wi-Fi+cellular
  PASS (SC-001) has not yet been measured (no internet Wi-Fi run yet).
  User decision 2026-12-12: 002 proceeds now, but 003 implementation is
  blocked until an SC-001 PASS on internet Wi-Fi (Constitution I). The
  engine must still degrade correctly to single-network if combined
  merely equals the fastest single (the gate is about proof, and
  single-network fallback remains a feature).
- HyperOS kills background work aggressively; downloads therefore
  run in a foreground service with per-chunk checkpointing.
- Signed release identity already exists (`dev.dualnet`, local
  keystore outside the repo). Debug and release signatures differ;
  device installs must be same-signature updates or explicit reinstalls.

## Approaches considered

**A. Bonded download manager (chosen).** Three sequential modules:
`network-core` (extract probe inventory/client code into a reusable,
coroutine-friendly registry), `download-engine` (scheduler +
transfer + persistence, UI-free), `download-app` (queue UI, service,
settings on the existing Plexo-style screens). Ships without any
server; each module is independently spec'd/testable via Spec Kit
002 → 003 → 004.

**B. Download manager + relay/VPN bonding (rejected permanently).**
Routing traffic through an intermediate server adds latency and a
bandwidth bottleneck between the radios and the origin, reducing the
speed DualNet exists to increase, plus hosting cost and trust.
Removed from the plan entirely (Constitution v2.0.0, 2026-12-12).

**C. Productised probe only (rejected).** Polish the speed-test into
a demo product. Fastest, but it doesn't download real files — not
the application the user asked for.

## Architecture (Approach A)

### network-core (Spec Kit 002)

Extraction, not rewrite, of probe code into reusable shape:

- `NetworkRegistry`: live snapshot stream (validated/internet/
  metered/transport/interface/private-DNS per network, VPN flagged),
  change events, `awaitValidated(transport)` returning a held
  network (existing `requestNetwork` pinning, cancellation-aware).
- `PerNetworkHttp`: OkHttp client factory (exists) moved in as the
  single construction point; connection records (bound handle,
  local interface) exposed for engine/UI attribution.
- `SpeedFormat` (exists): adaptive B/s → KB/s → MB/s → GB/s.
- Coroutines adopted here (`kotlinx-coroutines-android`): registry
  exposes a `StateFlow<List<NetworkSnapshotEntry>>`; engine work
  runs on IO dispatchers. This is the one new dependency; everything
  else reuses probe-era code paths.

### download-engine (Spec Kit 003)

UI-free single-download core first (one file end-to-end), queue
orchestration layered by `download-app`:

- **Probe**: ranged GET `bytes=0-1023` (Plexo method; distrust
  `Accept-Ranges`); 206 + Content-Range validation; 403 → retry
  without Range; per-range ETag detection; unknown length or
  non-splittable → single open-ended request. Probing is per admitted
  network: each network's total length, ETag/Last-Modified and final
  (post-redirect) URL must agree with the plan's canonical values or
  that network is excluded from this download (exclusion, not fatal,
  unless no network agrees). Non-Range fallback single stream prefers
  validated unmetered Wi-Fi, else consented cellular.
- **Plan**: block size `clamp(ceil(total / (networks × streams × 2)),
  1 MiB, 8 MiB)`; space check up front; sparse staging file with
  positional writes (no preallocation); publish = size check +
  checksum/size verify + fsync + rename.
- **Scheduler**: shared FIFO block queue, work-stealing. Streams
  start at 4/network (mobile-retuned from Plexo's 8), ceiling 8/network
  (from 32; bounded by memory — 512 KiB write buffers × streams),
  exact-doubling growth gates, refusal ceiling (403/429/503 → halve
  ceiling, +1 per 60 s recovery), disk-behind cap (halve/double).
  `Retry-After` honoured per network; transport errors retry with
  capped exponential backoff; HTTP other-errors retire a stream
  after 5 strikes.
- **Stall handling, two tiers**: *refresh* (cheap reconnect: silent
  5 s or <0.1× same-network median for 10 s, ≤2/block, not a failure)
  vs *hedge* (duplicate work only when nothing is pending, ≤2/block,
  requester ≥2× faster by ETA, never on metered cellular unless the
  user explicitly allows it, waste bounded per block).
- **Resume**: per-download manifest (JSON, atomic tmp+rename +
  staging fsync, Plexo-style v7 shape): total size, validators
  (ETag/Last-Modified/Content-Range length), per-network per-block
  byte counts, state. Invalid restored plan → discard progress and
  restart cleanly. Resume integrity policy: total size MUST match on
  re-probe (mismatch → discard/restart). If validators are present and
  unchanged, resume directly. If validators are absent/weak or changed,
  sample-compare finished regions (16 KiB samples, Plexo method) before
  resuming; any sample mismatch → discard and restart. Publish verifies
  size + chunk-map completeness, plus a server digest only when the
  server actually supplies one (Digest/Content-MD5 headers).
- **Link repair / URL lifecycle**: v1 supports direct final URLs and
  redirecting links (redirects followed per network; original URL and
  each network's final URL both stored in the manifest). No cookies,
  auth, or browser-session capture. 401/403/410 → re-resolve the
  original URL once per refused URL (dedup), adopt only after
  sample-byte comparison; if re-resolution fails the download fails
  resumably with a replace-link flow in `download-app` (004).
- **Limits & cellular consent**: token-bucket style throttle by
  not-reading (global + per-network), so throttling is never mistaken
  for a stall. Cellular admission is per-start/resume consent (decline
  → download starts Wi-Fi-only; consent does not carry to later runs).
  Hedging/duplication on cellular needs a separate opt-in, default off.
  Daily cellular cap default 1 GB counting ALL cellular bytes (probes,
  retries, hedges, duplicates, partial attempts), persisted per day,
  resetting at local midnight; streams stop at cap (download continues
  Wi-Fi-only or pauses if no Wi-Fi).
- **Attribution**: every block's bytes credited to the network that
  delivered them (per-network progress survives restart), feeding
  the UI's contribution/segments views.

### download-app (Spec Kit 004)

- Queue model: one active download at a time. On completion the next
  queued download auto-starts only if it can run without fresh cellular
  consent; otherwise it waits in an awaiting-consent state surfaced in
  UI/notification. Downloads list (queue states: queued/awaiting-
  consent/probing/downloading/paused/verifying/complete/failed),
  add-by-URL dialog, per-download detail reusing the probe's
  hero/segments/per-network rows at real download scale, Networks tab
  (exists), Settings (per-start cellular consent explanation, separate
  cellular-hedging opt-in default off, daily cap display/edit, endpoint
  info). Settings “concurrency” is streams-per-network (engine), not
  simultaneous downloads.
- `DownloadService`: foreground service, `dataSync` type (API 34+
  permission; 6 h/24 h cap handled by surfacing timeout state),
  notification with combined speed + per-network speeds, pause/
  resume/cancel actions. User-initiated starts only.
- Storage writes to user-visible Downloads via app-specific +
  MediaStore handoff on completion (exact mechanism is a plan-phase
  decision; staging file stays app-private until publish).

### Module sequence

002 `network-core` (extraction + coroutines, probe behaviour
preserved) → **SC-001 gate** → 003 `download-engine` (single file, device-verified
against a Range-capable test file and a non-Range fallback) →
004 `download-app` (queue + service + full UI). Each module gets
its own Spec Kit specify → plan → tasks → analyze → implement
cycle under Constitution II. The probe app remains installable
throughout; 004 replaces its screens in place.

## Verification shape (per module, detailed in each spec)

- JVM unit tests for pure logic: block-plan math, scheduler
  decisions (refresh/hedge gates), manifest restore validation,
  verdict/speed formatting, throttle math — with fake transports.
- Instrumented tests gated by `Assume` (transport present), noting
  the HyperOS test-APK install restriction (device must be unlocked;
  “USB debugging (Security settings)” may be required).
- Device runs (wired adb, unlocked): range/non-range fixtures,
  kill-resume, Wi-Fi-drop migration, cellular-cap stop, and the
  outstanding SC-001 combined run on internet Wi-Fi.
- Full gates each module: unit + lint + connected (when installable)
  + signed release rebuild/install check at 004.

## Risks and open questions

- Combined Wi-Fi+cellular gain is unproven on this device (SC-001
  pending) and explicitly gates 003 (see Constraints). If cellular is
  consistently faster than Wi-Fi, scheduler tuning (not architecture)
  must adapt; if SC-001 fails outright, stop and revisit per
  Constitution I rather than building the scheduler on hope.
- HTTP/2 multiplexing: per-network clients with connection pools
  may multiplex chunks over one HTTP/2 connection per network —
  correct attribution, but server stream limits become the ceiling;
  engine may force HTTP/1.1 per client if measurements require it.
- HyperOS foreground-service/kill behaviour in long downloads is
  empirical; checkpointing bounds loss to one block either way.
- MediaStore publish semantics vs direct file paths (scoped
  storage) — plan-phase decision in 004.
- Coroutine adoption (002) is the main new-dependency risk; fallback
  is keeping the probe's thread/callback shape inside the registry.

## Out of scope reminders

Any VPN/tunnel/relay/multipath server (permanently out, Constitution
v2.0.0); torrents/Usenet/browser capture; Play Store submission (signed
sideload AAB/APK exists); multi-device sync; accounts.
