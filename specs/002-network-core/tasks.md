# Tasks: Network Core (Reusable Network Registry)

**Input**: Design documents from `/specs/002-network-core/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Included — plan.md Review Focus + spec FR-008 require JVM pure-mapping tests written first, instrumented registry tests (Assume-guarded), existing 20-test regression, lint, and quickstart device runs. Test tasks precede their implementation tasks and MUST fail first (compile-red acceptable for not-yet-existing APIs).

**Organization**: Tasks grouped by user story (spec.md P1→P2). Each story independently testable via its criteria. Do NOT commit unless the user explicitly asks (repo instruction overrides template default).

**Format**: `[ID] [P?] [Story] Description with exact file path`

## Path Conventions

Single `:app` module. New code under `app/src/main/java/dev/dualnet/core/`;
probe code stays under `dev/dualnet/probe/` importing core.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: New dependency + first mechanical move, existing tests stay green

- [X] T001 Add `kotlinx-coroutines-android` 1.11.0 to `gradle/libs.versions.toml` (version + library) and `app/build.gradle.kts` (`implementation(libs.kotlinx.coroutines.android)`); verify `./gradlew :app:assembleDebug` succeeds (fallback 1.10.2 only on Kotlin-metadata incompatibility, recorded in `specs/002-network-core/research.md` R2 addendum if used)
- [X] T002 Move `SpeedFormat` from `app/src/main/java/dev/dualnet/probe/SpeedFormat.kt` to `app/src/main/java/dev/dualnet/core/format/SpeedFormat.kt` (package `dev.dualnet.core.format`); update imports in `ProbeRunner.kt`, `ReportExporter.kt`, `MainActivity.kt`, and `app/src/test/java/dev/dualnet/probe/SpeedFormatTest.kt`; verify `./gradlew :app:testDebugUnitTest` green

**Checkpoint**: Dependency resolves; SpeedFormat relocated; suite green.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core snapshot types + pure mapping every story consumes.
No user story work begins until this phase is complete.

- [X] T003 Move `NetworkSnapshotEntry` and `Transport` from `app/src/main/java/dev/dualnet/probe/ProbeRun.kt` to new `app/src/main/java/dev/dualnet/core/network/NetworkSnapshotEntry.kt`, citing data-model.md `NetworkSnapshotEntry.networkHandle`, `NetworkSnapshotEntry.transport`, `NetworkSnapshotEntry.transports`, `NetworkSnapshotEntry.internetCapable`, `NetworkSnapshotEntry.validated`, `NetworkSnapshotEntry.metered`, `NetworkSnapshotEntry.interfaceName`, `NetworkSnapshotEntry.dnsServers`, `NetworkSnapshotEntry.privateDnsServerName`, `NetworkSnapshotEntry.isVpn`; update imports in probe files; verify unit tests green
- [X] T004 Write failing JVM tests in `app/src/test/java/dev/dualnet/core/network/SnapshotMappingTest.kt` for pure `snapshotEntryFromFacts` + `deduplicateByHandle` per contracts/network-registry.md (primary-transport selection WIFI>CELLULAR>OTHER, VPN→OTHER, metered = !notMetered, dedup last-wins, duplicate-handle storm case from Review Focus 1); confirm FAIL (unresolved) before implementation
- [X] T005 Implement `app/src/main/java/dev/dualnet/core/network/SnapshotMapping.kt` (`snapshotEntryFromFacts`, `deduplicateByHandle`) satisfying T004; verify `./gradlew :app:testDebugUnitTest` green

**Checkpoint**: Core types + pure logic exist and are tested; probe still compiles on moved types.

---

## Phase 3: User Story 1 - One truthful snapshot of the device's networks (Priority: P1) 🎯 MVP

**Goal**: Consumers read one deduplicated snapshot matching probe semantics (FR-001).

**Independent Test**: Instrumented snapshot test on device + SC-001 parity check in quickstart (core vs probe snapshot same minute).

### Tests for User Story 1

- [X] T006 [US1] Write instrumented test in `app/src/androidTest/java/dev/dualnet/core/network/NetworkRegistryTest.kt`: snapshot non-empty, handles unique, at least one internet-capable entry (`Assume` if none); confirm FAIL (registry absent) before implementation

### Implementation for User Story 1

- [X] T007 [US1] Implement `app/src/main/java/dev/dualnet/core/network/NetworkRegistry.kt` skeleton: constructor builds initial snapshot via `cm.allNetworks` + T005 mapping (citing data-model.md `NetworkSnapshotEntry.networkHandle` dedup), `snapshot()` synchronous read, `interfaceResolver(network)`, `close()` idempotent callback unregister (callback registration included, flow wiring completed in US3 T010); satisfies T006

**Checkpoint**: US1 independently functional — registry snapshot matches device networks, no duplicates.

---

## Phase 4: User Story 2 - Acquire a validated network, hold it, release it (Priority: P1)

**Goal**: Cancellation-aware validated acquisition with exactly-once release (FR-002, FR-003, FR-006 exclusion).

**Independent Test**: Instrumented acquire tests — cellular acquire succeeds validated (Wi-Fi-off device), Wi-Fi acquire unavailable on timeout, cancel returns promptly, double-close + dual-hold safe (SC-002/SC-005).

### Tests for User Story 2

- [X] T008 [US2] Add failing instrumented tests to `app/src/androidTest/java/dev/dualnet/core/network/NetworkRegistryTest.kt`: cellular `awaitValidated` returns held validated network (`Assume` cellular present), Wi-Fi returns null on short timeout when absent (`Assume` Wi-Fi absent), cancelled acquire returns null promptly, `HeldNetwork.close()` twice is safe and re-acquire after close works; confirm FAIL before implementation

### Implementation for User Story 2

- [X] T009 [US2] Implement `HeldNetwork` (in `NetworkRegistry.kt`, citing data-model.md `HeldNetwork.network` + HELD→RELEASED exactly-once close) and `awaitValidated` in `NetworkRegistry.kt`: fast path (already validated, no-op hold), else `requestNetwork` + `suspendCancellableCoroutine` resuming on INTERNET+VALIDATED caps, timeout → null, cancellation unregisters in finally, VPN/OTHER never acquired; satisfies T008

**Checkpoint**: US1+US2 functional — acquire/hold/release proven on device.

---

## Phase 5: User Story 3 - Live network changes without polling (Priority: P2)

**Goal**: Subscribers receive deduplicated snapshot updates on available/lost/caps/link changes; unsubscribe stops delivery (FR-004).

**Independent Test**: Instrumented stream test — first emission non-empty and deduplicated, cancelled collection receives nothing further.

### Implementation for User Story 3

- [X] T010 [US3] Wire registry callback to conflated `StateFlow<List<NetworkSnapshotEntry>>` in `NetworkRegistry.kt` (recompute affected entry via T005 mapping, dedup on emit, freeze on `close()`); verify T007/T008 still pass
- [X] T011 [US3] Add instrumented stream test to `NetworkRegistryTest.kt`: collect `networks` with timeout, assert first emission non-empty + handles unique, cancel collection, assert no further emissions delivered to that collector

**Checkpoint**: US3 functional — live feed without polling, no duplicate accumulation.

---

## Phase 6: User Story 4 - Per-network HTTP clients that cannot leak (Priority: P2)

**Goal**: Factory guarantees preserved verbatim under `core.http` (FR-005).

**Independent Test**: Migrated instrumented DNS + distinct-interface tests pass (Assume-guarded when a transport is absent).

### Implementation for User Story 4

- [X] T012 [US4] Move `PerNetworkClientFactory`, `CountingSink`, `DiscardSink`, `ConnectionRecord`, `handleId()` from `app/src/main/java/dev/dualnet/http/` to `app/src/main/java/dev/dualnet/core/http/` citing data-model.md `ConnectionRecord.networkHandle`, `ConnectionRecord.localAddress`, `ConnectionRecord.localInterface`; update imports in `ProbeRunner.kt` and tests; verify unit tests green
- [X] T013 [US4] Migrate instrumented DNS/distinct-interface assertions from `app/src/androidTest/java/dev/dualnet/probe/NetworkInventoryTest.kt` into `app/src/androidTest/java/dev/dualnet/core/http/PerNetworkClientFactoryTest.kt` (same assertions, core imports + registry acquisition); delete the old inventory test file only after new file compiles

**Checkpoint**: US4 functional — client guarantees intact at new location.

---

## Phase 7: Probe Migration & Regression (Cross-Cutting)

**Purpose**: Probe runs entirely on core with unchanged behaviour (FR-007). No story label: serves US1–US4 regression.

- [X] T014 Migrate `app/src/main/java/dev/dualnet/probe/ProbeRunner.kt` to `NetworkRegistry`: `run()` = `runBlocking { runInternal() }`, registry collector coroutine replacing watcher (snapshot events appended, run snapshot replaced deduped), `awaitValidated` calls without `shouldContinue` lambda (coroutine cancellation), registry `close()` in finally; verify all unit tests green
- [X] T015 Migrate `app/src/main/java/dev/dualnet/MainActivity.kt` (`NetworkInventory` → `NetworkRegistry` in renderNetworks, core imports) and delete `app/src/main/java/dev/dualnet/probe/NetworkInventory.kt`; update any remaining imports (`ProbeAccountingTest` CountingSink import); verify `./gradlew :app:testDebugUnitTest :app:assembleDebug` green
- [X] T016 Regression check: existing 20 unit tests pass with assertion-identical files (import-only diffs); record diff summary in `specs/002-network-core/verification-summary.md`

**Checkpoint**: Probe behaviour on core; zero logic changes to evaluator/exporter/UI rendering.

---

## Phase 8: Polish & Verification

**Purpose**: Full gates + device evidence (quickstart SC-001/002/004/005)

- [X] T017 Run `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`; fix failures in owning files (no test weakening without recorded reason)
- [ ] T018 Run `./gradlew :app:connectedDebugAndroidTest` with device unlocked (enable Developer options "Install via USB" + "USB debugging (Security settings)" if restricted); record executed/skipped counts in `specs/002-network-core/verification-summary.md` (blocked ≠ passed)
- [ ] T019 Device runs per quickstart.md: SC-001 snapshot parity, SC-002 acquire timings, SC-004 probe regression (Wi-Fi-off; user taps Start — cellular spend acknowledged in UI warning); save outputs + snapshot dump to `specs/002-network-core/verification/` and outcomes to `verification-summary.md`
- [X] T020 Signed release reinstall check: `DUALNET_KEYSTORE_PASSWORD` from `~/.config/dualnet/release-password.txt`, `./gradlew :app:assembleRelease`, install while unlocked (`adb install -r app/build/outputs/apk/release/app-release.apk`), launch verify; record cert fingerprint match in `verification-summary.md`

**Checkpoint**: All gates recorded; 002 done only when T018–T020 evidence exists or is explicitly recorded as blocked with unblock steps.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: After Setup. T003 (entry move) before T005 mapping uses the type; T004 tests before T005.
- **User Stories (Phases 3–6)**: After Foundational. US1 → US2 → US3 → US4 sequential (same `NetworkRegistry.kt` file — no parallel edits to it).
- **Probe Migration (Phase 7)**: After US4 (core complete).
- **Polish (Phase 8)**: Last; device runs need unlocked phone.

### User Story Dependencies

- **US1 (P1)**: Foundational only. MVP alone (snapshot parity).
- **US2 (P1)**: After US1 (same registry file/class).
- **US3 (P2)**: After US1 (flow wiring on the same callback).
- **US4 (P2)**: Independent of US2/US3 code paths (HTTP package move); can parallel US3 if staffed, but single-developer sequence is US1→US2→US3→US4.

### Within Each User Story

Tests first and failing → implementation → green. Foundational mapping tests (T004) precede all registry work.

### Parallel Opportunities

- T003's type move and T001/T002 setup touch disjoint files
- T013 (test migration) after T012 only; T016 diff-recording anytime after T014/T015
- No parallel edits to `NetworkRegistry.kt` (T007/T009/T010 sequential by design)

## Parallel Example: Phase 2

```bash
# Sequential (same types): T003 move -> T004 tests (red) -> T005 mapping (green)
Task: "T003 Move NetworkSnapshotEntry to core.network in app/src/main/java/dev/dualnet/core/network/NetworkSnapshotEntry.kt"
Task: "T004 SnapshotMappingTest in app/src/test/java/dev/dualnet/core/network/SnapshotMappingTest.kt"
Task: "T005 SnapshotMapping.kt in app/src/main/java/dev/dualnet/core/network/SnapshotMapping.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup → 2. Phase 2 Foundational → 3. Phase 3 US1
4. **STOP and VALIDATE**: snapshot parity (SC-001) on device. MVP = core snapshot exists and probe can read it (migration itself is Phase 7; until then probe still uses old inventory — intentional, keeps each phase green).

### Incremental Delivery

1. Setup + Foundational → pure core tested
2. US1 snapshot → US2 acquire/hold → US3 live flow → US4 factory move
3. Phase 7 probe migration → regression green
4. Phase 8 gates + device evidence + signed reinstall

### Notes

- [P] tasks = different files, no dependencies (T003 only in this plan, by same-file sequencing elsewhere)
- [Story] labels map to spec.md US1–US4; Setup/Foundational/Migration/Polish have none
- Every data-model.md constrained field is cited in its implementing task (T003 entry fields, T009 HeldNetwork, T012 ConnectionRecord)
- Stop at each checkpoint; device evidence under `specs/002-network-core/verification/`
- Do not commit/push unless the user asks; do not weaken tests to pass gates
