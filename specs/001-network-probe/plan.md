# Implementation Plan: Network Probe (Simultaneous Connectivity Verification)

**Branch**: `001-network-probe` | **Date**: 2026-12-12 | **Spec**: spec.md

**Input**: Feature specification from `/specs/001-network-probe/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command; its definition describes the execution workflow.

## Summary

Build a throwaway-but-evidence-grade Android diagnostic that answers
Constitution I's gate question on the reference POCO: can one app use
internet Wi-Fi and cellular *simultaneously* through distinct network
paths, and is the combined throughput additive? Technical approach
(research.md R1-R10): single-module Kotlin app, plain-Views UI,
OkHttp 5.5.1 with one client per `android.net.Network` (per-network
DNS + socket factory, isolated connection pools), network inventory
via `registerNetworkCallback`, cellular held by a scoped
`requestNetwork`, measurements against a public speed endpoint under
50 MB / 30 s per-phase budgets, verdict derived by a pure,
unit-tested evaluator, results exported as redacted JSON/text.
Explicitly out of scope: reusable `network-core` library, download
scheduler, VPN, foreground service (capability map order).

## Technical Context

**Language/Version**: Kotlin via AGP 9.5.3 built-in Kotlin (KGP
2.2.10); developed/tested on JDK 17.0.21 (research R1)

**Primary Dependencies**: OkHttp 5.5.1 (`com.squareup.okhttp3:okhttp`,
Maven Central only, provenance R3a); AndroidX Test (instrumented)
and JUnit 4 (JVM). No Compose, no Room in this phase.

**Storage**: App-specific files only - per-run JSON + text report
(contract in contracts/probe-run-report.md); no database (R8)

**Testing**: `./gradlew :app:testDebugUnitTest` (verdict/format),
`:app:connectedDebugAndroidTest` (inventory/binding, Assume-guarded),
`:app:lintDebug`; acceptance = quickstart.md SC-001..SC-005 runs on
the wired POCO

**Target Platform**: Android 16 / SDK 36 reference device;
app compileSdk/targetSdk 36, minSdk 26

**Project Type**: Single-module Android application (`:app`),
diagnostic/spike that evolves in place

**Performance Goals**: Full run (3 phases) < 5 min (SC-001);
per-phase caps 50 MB or 30 s (R6); verdict evaluation is O(measurements)

**Constraints**: Foreground Activity only (no FGS); never
`bindProcessToNetwork`; no device settings modified (FR-010);
cellular consent = per-run start with explicit warning, internal
byte caps regardless of the device's `NOT_METERED` flag (R4a/R6);
exports redact all IP literals (FR-007); callbacks/requests always
unregistered (R9)

**Scale/Scope**: 1 device, 1 screen, ~8 Kotlin files under
`dev.dualnet.probe`/`dev.dualnet.http`; no users, no accounts,
no network server of our own (FR-009 public endpoint)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Pre-design check (2026-12-12):

- **I. Probe Before Product**: PASS - this feature *is* the probe;
  no scheduler work is planned before its verdict.
- **II. One Capability Per Spec**: PASS - module id `network-probe`,
  gated spec->plan->tasks; later modules deferred per capability map.
- **III. Per-Network Binding**: PASS - R3/R4 pin per-network OkHttp
  clients; `bindProcessToNetwork` explicitly forbidden in code review.
- **IV. Metered Data**: PASS with device-specific guard - consent is
  per-run start (user Q2=A); warnings/caps key off CELLULAR transport,
  not the (here misleading) NOT_METERED flag (R4a).
- **V. Direct-Origin First**: PASS - measurements go directly to a
  public origin endpoint; no DualNet relay; VPN/server untouched.
- **VI. Range-or-Fallback / Resume Integrity**: N/A by design -
  probe streams and discards counted bytes, assembles no file and
  resumes nothing; rule binds from `download-engine` onward.
- Technology constraints: PASS - Kotlin/SDK 36/JDK 17/Gradle wrapper;
  minimal permissions (INTERNET, ACCESS_NETWORK_STATE,
  CHANGE_NETWORK_STATE); no secrets; Plexo concepts not needed for
  probe mechanics beyond endpoint/measurement shape (R5).

Post-design re-check (Phase 1, 2026-12-12): all gates still pass -
research decisions R1-R10, data-model verdict rules, report contract
redaction, and quickstart device runs are consistent with the above;
no new gate debt introduced. No complexity-tracking entries needed.

## Project Structure

### Documentation (this feature)

```text
specs/001-network-probe/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/
│   └── probe-run-report.md   # Phase 1 output: exported report + internal interfaces
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
settings.gradle.kts
build.gradle.kts                     # AGP 9.5.3 (built-in Kotlin)
gradle.properties
gradle/libs.versions.toml            # pinned: OkHttp 5.5.1, JUnit 4.13.2, AndroidX Test
gradlew / gradlew.bat / gradle/wrapper/   # wrapper 9.6.0 (bootstrapped in tasks)
app/
├── build.gradle.kts                 # namespace/applicationId dev.dualnet, SDK 36/36/26
└── src/
    ├── main/
    │   ├── AndroidManifest.xml      # INTERNET, ACCESS_NETWORK_STATE, CHANGE_NETWORK_STATE
    │   ├── res/layout/activity_main.xml
    │   └── java/dev/dualnet/
    │       ├── MainActivity.kt          # Views UI: start/cancel, log, verdict, export
    │       ├── probe/
    │       │   ├── NetworkInventory.kt  # callbacks, snapshots, awaitTransport (FR-001)
    │       │   ├── ProbeRunner.kt       # alone/concurrent phases, budgets, cancel (FR-002/005)
    │       │   ├── ProbeRun.kt          # entities (data-model.md)
    │       │   ├── VerdictEvaluator.kt  # pure verdict rules (FR-004)
    │       │   └── ReportExporter.kt    # JSON/text + IP redaction (FR-006/007)
    │       └── http/
    │           ├── PerNetworkClientFactory.kt  # Dns + socketFactory per Network (R3/R7)
    │           └── CountingSink.kt             # streaming byte counter + cap (R6)
    ├── test/java/dev/dualnet/           # JVM: verdict, redaction, budget math
    └── androidTest/java/dev/dualnet/    # device: inventory, DNS, distinct interfaces
```

**Structure Decision**: Single `:app` module (probe scope). Package
boundaries `probe/` and `http/` are the extraction seams for future
`:core:network` / `:core:http` modules - dependencies flow
app -> probe -> http -> Android framework only. Application id
`dev.dualnet` is a plan-level call for this sideloaded diagnostic;
rename before any public release (recorded, not a spec change).

## Complexity Tracking

No Constitution violations. (Table intentionally empty per template
rule: fill only if violations must be justified.)
