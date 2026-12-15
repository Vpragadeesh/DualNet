# Research: 001-network-probe

Consolidated from four subagent domains (device recon, Plexo source
deep-dive, Android API research via replacement agent, scaffold
research) plus main-agent verification. Gemini's original session was
rate-limited/cancelled and replaced; conclusions below are the
replacement's, cross-checked against the Plexo and scaffold reports
where they overlap.

## R1. Toolchain pins

- **Decision**: JDK 17; Gradle wrapper **9.6.0**; AGP **9.5.3** with
  built-in Kotlin (KGP 2.2.10, no `kotlin-android` plugin);
  compileSdk/targetSdk **36**; minSdk **26**.
- **Rationale**: AGP 9.5 documents Gradle 9.6.0 as its tested default
  and JDK 17 as minimum/default (local JDK is 17.0.21). minSdk 26 is
  the first level with the `requestNetwork(..., timeoutMs)` and
  Handler overloads that the probe needs, with no compat shims; all
  core per-network APIs exist since API 21.
- **Alternatives considered**: AGP 9.4.1 + Kotlin 2.5.0 + Compose
  plugin (the fully-supported Kotlin matrix) - rejected for the probe
  because plain Views need exactly one plugin (R2). If AGP 9.5
  built-in-Kotlin scaffolding misbehaves at build time, fallback is
  AGP 9.4.1 per the scaffold report; that fallback is a tasks-phase
  decision, not a silent swap.

## R2. Probe UI: plain Views

- **Decision**: Single `Activity` with a scrollable log `TextView`, a
  start button (label warns the run may use cellular data), a cancel
  button, and verdict/throughput views. Probe core is UI-agnostic.
- **Rationale**: ~40 lines, no Compose BOM/plugin/matrix risk;
  throwaway diagnostic UI. Later download UI can adopt Compose
  without touching network code (Constitution structure decision).
- **Alternatives considered**: Jetpack Compose - rejected for Phase 1
  (extra plugin pushes Kotlin outside its tested AGP range under
  AGP 9.5); deferred to `download-app`.

## R3. HTTP stack and per-network clients

- **Decision**: **OkHttp 5.5.1** (`com.squareup.okhttp3:okhttp`,
  Maven Central only — see R3a), one `OkHttpClient` per `Network`:
  custom `Dns` delegating to `network.getAllByName(host)`,
  `socketFactory(network.socketFactory)`, `Proxy.NO_PROXY`, fresh
  `ConnectionPool` per client (no cross-network socket reuse).
  `Call.cancel()` provides prompt cancellation (FR-005).
- **Rationale**: `HttpURLConnection`'s process-global keep-alive pool
  can reuse a socket created on another network, undermining path
  attribution (FR-003). Per-network clients make binding explicit
  and auditable; `bindProcessToNetwork` is process-wide and MUST NOT
  be used (Constitution III).
- **Alternatives considered**: `Network.openConnection(url)` with
  `Connection: close` - workable for a throwaway probe but discarded
  as the engine must evolve this code in `network-core`.

### R3a. OkHttp provenance (resolves scaffold flag)

- **Decision**: Pin 5.5.1 from Maven Central.
- **Rationale**: Maven Central metadata for
  `com.squareup.okhttp3:okhttp` lists 5.5.1 as `latest`/`release`
  (2026-10-22) in unbroken lineage from 4.12.0; the 5.5.1 POM
  declares developer "Square, Inc.", Apache-2.0, and Gradle-metadata
  publishing. The `lysine-dev` SCM URL in that POM is the project's
  current upstream home (square.github.io retired), not a fork of
  the artifact. Gradle MUST resolve only from `google()` +
  `mavenCentral()`.
- **Alternatives considered**: 4.12.0 (last pre-5) - no advantage;
  5.5.1 is the release line.

## R4. Network discovery and cellular pinning

- **Decision**: Inventory via `registerNetworkCallback` with
  `NetworkRequest.Builder().addCapability(INTERNET)
  .addTransportType(WIFI).addTransportType(CELLULAR)` (transports
  are OR-ed; one request matches both). Test
  `NET_CAPABILITY_VALIDATED` inside `onCapabilitiesChanged` - it is
  mutable and MUST NOT be put in a request. Metered classification =
  absence of `NET_CAPABILITY_NOT_METERED` (there is no
  `NET_CAPABILITY_METERED`), with the caveat in R4a. To keep
  cellular up while Wi-Fi is default, issue a separate
  `requestNetwork(TRANSPORT_CELLULAR ...)` with the API-26 timeout
  overload during cellular-involving phases, log
  `onAvailable/onLost/onUnavailable`, and `unregisterNetworkCallback`
  at phase end. Manifest permission `CHANGE_NETWORK_STATE`
  (normal protection level) plus `ACCESS_NETWORK_STATE` and
  `INTERNET`. No location permission.
- **Rationale**: Official docs: while a cellular request is
  outstanding the platform maintains the best matching network even
  when another network is default; a network matching no request may
  be disconnected at any time. Timeout overload auto-releases.
- **Alternatives considered**: Playback of `dumpsys connectivity`
  only - rejected; it cannot prove app-level simultaneity
  (Constitution I requires measurement on the device paths the app
  itself uses).

### R4a. This device's cellular reports NOT_METERED

- **Decision**: The start-run warning and cellular accounting MUST
  key off transport == CELLULAR, not off the metered flag.
- **Rationale**: Device recon shows the Jio NR path carrying
  `NOT_METERED` on this plan. Relying on the flag would silently
  hide cellular use (FR-005). Flag is still recorded in the
  snapshot for evidence.

## R5. Test resource (public, per FR-009 decision Q1=B)

- **Decision**: Primary candidate is Cloudflare's purpose-built
  speed endpoint `https://speed.cloudflare.com/__down?bytes=N`,
  verified at implementation start (tasks phase owns the checks):
  HTTPS, returns at least N bytes, tolerates concurrent requests
  from two paths, no auth. Fallback candidates: public proof files
  with Range support (e.g. OVH proof file) if `__down` blocks or
  throttles. Final endpoint + bytes behaviour are recorded in the
  implementation's verification notes; swapping candidate under
  these criteria is not a spec change.
- **Rationale**: `__down?bytes=N` caps bytes per request (cellular
  cost control, R6) with no Range requirement for throughput
  measurement; each path streams and discards (counting sink, no
  file storage - Constitution VI file-assembly rules belong to
  `download-engine`, not this probe).
- **Alternatives considered**: Self-hosted server (rejected by user
  Q1=B); public static file via Range segments (fallback only -
  unknown Range/throttle behaviour, and per-range attribution to a
  server we cannot log is unavailable anyway, FR-003 local-evidence
  path applies).

## R6. Measurement budgets (cost + time caps)

- **Decision**: Each alone phase and each concurrent path is capped
  at **50 MB or 30 s, whichever first** (counting sink stops the
  call at the byte cap); a full run is Wi-Fi-alone + cellular-alone
  + concurrent, so worst-case cellular spend is ~100 MB and total
  run time < 5 min (SC-001). Caps are shown on the start button/
  warning text before the user starts (FR-005).
- **Rationale**: Bounds cost despite the `NOT_METERED` flag (R4a)
  and bounds duration on slow paths; 50 MB is enough for a stable
  average on LTE/5G and Wi-Fi.
- **Alternatives considered**: Fixed-duration-only (10 s) - rejected:
  on a fast 5G path a duration-capped run still transfers unbounded
  bytes; byte cap is the cost control.

## R7. Attribution evidence (FR-003)

- **Decision**: Wrap each network's `socketFactory` to record, per
  connection, the bound `Network`, and after connect the socket's
  local address; map local address -> interface via that network's
  `LinkProperties`. Evidence kind reported as `local-path` (public
  resource gives us no server-side source log). Exports hash/redact
  addresses (FR-007); on-device raw report file may contain them.
- **Rationale**: FR-003 accepts local path identifiers where egress
  evidence is unavailable - the expected case under Q1=B.
- **Alternatives considered**: Server-side source-IP logging -
  unavailable without a self-hosted endpoint (rejected Q1=B).

## R8. Storage and export

- **Decision**: No database. Each run writes JSON (contract in
  `contracts/probe-run-report.md`) + a human-readable text rendering
  to app-specific storage (`getExternalFilesDir`); UI offers
  copy/share of the text report. Logcat tag `DualNetProbe` mirrors
  phase transitions for adb capture.
- **Rationale**: Probe is a spike; files are the evidence artifact
  Constitution I requires. Room/persistence belongs to
  `download-engine` resume design.
- **Alternatives considered**: Room DB - rejected (YAGNI for probe).

## R9. Permissions and lifecycle

- **Decision**: Manifest: `INTERNET`, `ACCESS_NETWORK_STATE`,
  `CHANGE_NETWORK_STATE` only. No foreground service (probe runs
  while its Activity is foreground; FGS `dataSync` rules -
  API 34+ permission, 6 h/day cap at target 35+ - are deferred to
  `download-app`). Callbacks/requests registered in `onStart`/
  phase scope and always unregistered in `finally`/`onStop`.
- **Rationale**: Least privilege (Constitution); an FGS for a
  foreground diagnostic adds Play-declaration surface for no gain.
- **Alternatives considered**: FGS dataSync - deferred per above.

## R10. Testing

- **Decision**: JUnit 4 (JVM) for verdict derivation, report
  formatting/redaction, budget/cap math (pure Kotlin, no Android
  types). AndroidX Test instrumented: inventory sees default
  network; per-network DNS resolves; two bound clients report
  distinct local interfaces when both transports are up
  (`Assume` skips when a transport is absent). Lint on. Manual
  SC-001..SC-005 runs per `quickstart.md` are the acceptance
  evidence for this spec.
- **Rationale**: Verdict logic is the correctness core and must be
  unit-testable without a device; simultaneity itself is only
  provable on device (Constitution I).

## Endpoint verification addendum (2026-12-12, T004)

- Primary: `https://speed.cloudflare.com/__down?bytes=N`
- Host-side curl: single request -> HTTP 200, exactly 1,048,576
  bytes downloaded; two parallel requests -> both HTTP 200, exact
  byte counts. No auth. Meets R5 criteria; selected as primary.
- Fallback (only if device runs show blocking/throttling):
  public Range-capable proof file (e.g. OVH) per R5.
- Note: host-side success does not prove device-path behaviour;
  SC-001 device run is the evidence (Constitution I).
