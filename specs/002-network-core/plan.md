# Implementation Plan: Network Core (Reusable Network Registry)

> **For agentic workers:** REQUIRED SUB-SKILL: Use `/speckit.implement`
> (Spec Kit gates in Constitution II) to implement this plan task-by-task
> after `/speckit.tasks` + approval. Steps use checkbox (`- [ ]`) syntax
> for tracking in tasks.md.

**Branch**: `002-network-core` | **Date**: 2026-12-12 | **Spec**: spec.md

**Input**: Feature specification from `/specs/002-network-core/spec.md`
(design: docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md)

**Note**: This template is filled in by the `/speckit.plan` command; its definition describes the execution workflow.

## Summary

Extract the probe's proven network machinery into a reusable,
coroutine-based `network-core` inside the single `:app` module,
without changing probe behaviour: a `NetworkRegistry` exposing a
conflated `StateFlow` snapshot stream and cancellation-aware
validated-network acquisition with exactly-once hold release; pure
JVM-testable snapshot mapping/dedup; existing per-network OkHttp
factory and `SpeedFormat` moved under `core.*` packages; probe
runner/UI migrated onto the new APIs as the regression proof.
Scheduler work (003) stays gated on the outstanding SC-001 PASS.

## Technical Context

**Language/Version**: Kotlin (AGP 9.5.3 built-in Kotlin, KGP 2.2.10);
JDK 17 for builds

**Primary Dependencies**: OkHttp 5.5.1 (existing, moved package);
kotlinx-coroutines-android **1.11.0** (new, Maven Central —
research R2; fallback 1.10.2 only on metadata incompatibility);
JUnit 4 + AndroidX Test (existing)

**Storage**: None (live system state only; no persistence in 002)

**Testing**: `./gradlew :app:testDebugUnitTest` (existing 20 +
new pure-mapping tests), `:app:lintDebug`,
`:app:connectedDebugAndroidTest` (unlocked device; see quickstart),
device probe run (SC-004 regression)

**Target Platform**: Android 16/SDK 36 reference device;
compileSdk 37, targetSdk 36, minSdk 26 (unchanged)

**Project Type**: Single-module Android app (`:app`), package-level
core extraction (`dev.dualnet.core.*`), no Gradle multi-module split

**Performance Goals**: Snapshot emission on system callbacks only
(no polling); collector conflation under callback storms; probe run
wall-time unchanged within noise

**Constraints**: Constitution v2.0.0 (no `bindProcessToNetwork`; no
device settings changes; VPN-tunnel networks excluded from
acquisition; direct-origin only); probe report JSON/text shapes
unchanged; blocking `ProbeRunner.run()` entry preserved for the UI;
device must be unlocked for installs (HyperOS, 001 evidence)

**Scale/Scope**: One registry class (~150 lines), two moved packages,
one new dependency, probe call-site migration in 2 files
(`ProbeRunner`, `MainActivity` imports only), tests. No scheduler,
queue, settings, or UI visual changes.

## Global Constraints

- Constitution v2.0.0 Principles I–VI apply verbatim; in particular:
  per-connection network binding only (never process-wide), cellular
  consent/caps unchanged (probe behaviour), direct-origin only.
- No VPN/tunnel/relay/server component at any scope (v2.0.0 Principle V).
- Probe regression is a hard requirement (spec FR-007): same verdicts,
  same report shapes, existing 20 unit tests green unmodified in
  assertions (import-only changes allowed).
- Signatures in contracts/network-registry.md are fixed; later tasks
  (003 engine) compile against them.
- No new dependency beyond coroutines 1.11.0; no Room, no Compose,
  no Gradle multi-module split in this spec.
- No commits unless the user explicitly asks (repo instruction).

## Review Focus

Five failure modes the tests must pin (each gets a task/test in tasks.md):

1. Duplicate-handle snapshot storms at registration (observed on
   device in 001): snapshot must dedup by handle, last facts win —
   pure dedup test + SC-001 device parity.
2. Hold leaks on cancel/timeout/double-close, and one consumer's
   release dropping another's hold — instrumented acquire/cancel/
   dual-hold cycle (SC-002/SC-005), registry close idempotence.
3. Validated → not-validated transition while held: flow emits the
   downgrade immediately; held consumers are not silently stranded.
4. Probe regression drift after extraction (verdict/report shape
   changes): existing exporter/evaluator tests unmodified + SC-004
   device run (Wi-Fi-off FAIL, cellular OK).
5. Default-network leakage in migrated clients (DNS/socket falling
   back): instrumented per-network DNS + distinct-interface test
   migrated unchanged in assertions.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. Probe Before Product**: PASS — 002 is extraction of probe
  machinery only; 003 scheduler remains gated on SC-001 PASS.
- **II. One Capability Per Spec**: PASS — module id `network-core`,
  own gated spec/plan/tasks cycle.
- **III. Per-Network Binding**: PASS — factory/registry keep
  per-socket binding + per-network DNS; no process-wide binding.
- **IV. Metered Data**: PASS — no consent/cap behaviour changes;
  probe per-run consent untouched.
- **V. Direct-Origin Only**: PASS — no relay/server/VPN component;
  other apps' VPN tunnels excluded from acquisition (FR-006).
- **VI. Range-or-Fallback**: PASS/N-A — no download/resume logic in
  002; probe measurement semantics preserved.

Post-design re-check (Phase 1, 2026-12-12): all gates still pass.
Research R1–R7, data-model lifecycle rules, and the registry
contract introduce no new violations; no complexity entries needed.

## Project Structure

### Documentation (this feature)

```text
specs/002-network-core/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/
│   └── network-registry.md   # Phase 1 output: fixed signatures
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
gradle/libs.versions.toml          # + coroutines-android 1.11.0
app/build.gradle.kts               # + coroutines implementation dep
app/src/main/java/dev/dualnet/
├── core/
│   ├── network/
│   │   ├── NetworkRegistry.kt     # StateFlow registry, awaitValidated, HeldNetwork
│   │   ├── NetworkSnapshotEntry.kt# entry + Transport (moved from probe)
│   │   └── SnapshotMapping.kt     # pure facts->entry + dedup (JVM-testable)
│   ├── http/
│   │   ├── PerNetworkClientFactory.kt  # moved from dev.dualnet.http
│   │   └── CountingSink.kt             # moved (CountingSink + DiscardSink)
│   └── format/
│       └── SpeedFormat.kt         # moved from probe
├── probe/
│   ├── ProbeRun.kt                # probe entities remain; snapshot types imported from core
│   ├── ProbeRunner.kt             # migrated: registry collector + suspend acquire
│   ├── VerdictEvaluator.kt        # unchanged logic (imports only if needed)
│   └── ReportExporter.kt          # SpeedFormat import only
├── ui/
│   └── CombineDiagramView.kt      # unchanged
└── MainActivity.kt                # NetworkInventory -> NetworkRegistry, SpeedFormat import
app/src/test/java/dev/dualnet/
├── probe/                         # existing 20 tests (import updates only)
└── core/network/
    └── SnapshotMappingTest.kt     # NEW: pure mapping + dedup tests
app/src/androidTest/java/dev/dualnet/
└── probe/NetworkInventoryTest.kt  # migrated to registry API, same assertions
```

**Structure Decision**: Single `:app` module; core extraction by
package (`core.network`, `core.http`, `core.format`) per research
R1. Files move with git-history-friendly renames; no alias shims
(research R6).

## Implementation Phases (preview for tasks.md)

Exact checkbox tasks are generated by `/speckit.tasks` next; this
preview fixes decomposition boundaries and interfaces so tasks can
be small and independently reviewable:

- **Phase A — Dependency + pure core**: coroutines dep; move
  `SpeedFormat`; extract `snapshotEntryFromFacts` +
  `deduplicateByHandle` with failing-first JVM tests (Review Focus 1, 3).
- **Phase B — Registry**: `NetworkRegistry` (StateFlow, callback,
  awaitValidated, HeldNetwork idempotent close) + instrumented
  migration of inventory tests (Review Focus 2, 3, 5).
- **Phase C — HTTP factory move**: `core.http` relocation, imports;
  compile + existing tests green (Review Focus 5).
- **Phase D — Probe migration**: ProbeRunner to runBlocking +
  collector, MainActivity registry swap; probe regression tests
  green unmodified (Review Focus 4).
- **Phase E — Verification**: lint, connected tests (unlocked),
  SC-001/002/004 device runs per quickstart, signed release
  reinstall check.

Each phase ends buildable with tests green before the next begins.

## Complexity Tracking

No Constitution violations. (Table intentionally empty per template
rule: fill only if violations must be justified.)
