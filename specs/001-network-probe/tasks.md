# Tasks: Network Probe (Simultaneous Connectivity Verification)

**Input**: Design documents from `/specs/001-network-probe/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Included - plan.md/research.md R10 explicitly require JVM unit tests (verdict, redaction, budgets) written before implementation, instrumented tests, lint, and quickstart device runs as acceptance evidence. Test tasks precede their implementation tasks and MUST fail first.

**Organization**: Tasks grouped by user story (spec.md priorities P1 > P2 > P3). Each story is independently testable via quickstart.md scenarios. Do NOT commit unless the user explicitly asks (repo AGENTS.md overrides template default).

**Format**: `[ID] [P?] [Story] Description with exact file path`

## Path Conventions

Single Android module per plan.md: Gradle root files at repo root,
app sources under `app/src/{main,test,androidTest}/java/dev/dualnet/`.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Buildable skeleton + verified test endpoint

- [X] T001 Bootstrap Gradle wrapper 9.6.0 (no system Gradle): run cached `gradle-9.4.1` binary `wrapper --gradle-version 9.6.0 --distribution-type bin` per quickstart.md; verify `./gradlew --version` reports Gradle 9.6.0 on JDK 17 (`gradlew`, `gradle/wrapper/*`)
- [X] T002 Create Gradle project skeleton with pinned versions per research.md R1/R3a: `settings.gradle.kts`, `build.gradle.kts` (AGP 9.5.3, built-in Kotlin - apply NO `kotlin-android` plugin), `gradle.properties`, `gradle/libs.versions.toml` (OkHttp 5.5.1 from `mavenCentral()` only, JUnit 4.13.2, AndroidX Test), `app/build.gradle.kts` (namespace/applicationId `dev.dualnet`, compileSdk/targetSdk 36, minSdk 26); verify `./gradlew :app:assembleDebug` runs (placeholder sources allowed at this step only)
- [X] T003 [P] Create `app/src/main/AndroidManifest.xml` (permissions INTERNET, ACCESS_NETWORK_STATE, CHANGE_NETWORK_STATE per research.md R9; MainActivity exported launcher) and `app/src/main/res/layout/activity_main.xml` (start/cancel buttons, log TextView, verdict view)
- [X] T004 Verify public test endpoint before coding the runner: curl prechecks from quickstart.md (single + 2 parallel `bytes=` requests); record chosen primary + fallback endpoint and observed behaviour as an "Endpoint verification" addendum in `specs/001-network-probe/research.md` (research.md R5 criteria - swapping candidate under those criteria is not a spec change)

**Checkpoint**: `./gradlew :app:assembleDebug` succeeds; endpoint choice recorded.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Entities and HTTP transport primitives every story needs.
No user-story work begins until this phase is complete.

- [X] T005 Create probe entities in `app/src/main/java/dev/dualnet/probe/ProbeRun.kt` per data-model.md: `ProbeRun.state` (RUNNING->COMPLETE|CANCELLED|ERROR, terminal immutable), `ProbeRun.verdict` (null while RUNNING, exactly one when terminal), `ProbeRun.estimatedCellularBytes`, `ProbeRun.evidenceKind`, `NetworkSnapshotEntry.internetCapable`/`validated`/`metered`/`isVpn`, `PathMeasurement.status`/`bytesTransferred`/`durationMs`/`avgThroughputBps`/`networkHandle`/`localInterface`, `Verdict.outcome`/`reason`
- [X] T006 [P] Implement `app/src/main/java/dev/dualnet/http/PerNetworkClientFactory.kt` (per-`Network` OkHttp client: Dns via `network.getAllByName`, `socketFactory` wrapper recording bound network + local interface after connect per research.md R7, `Proxy.NO_PROXY`, isolated `ConnectionPool`; never `bindProcessToNetwork`) and `app/src/main/java/dev/dualnet/http/CountingSink.kt` (streaming byte counter enforcing per-call byte cap, no file storage, research.md R6)

**Checkpoint**: Entities + per-network HTTP primitives compile and are unit-consistent with data-model.md fields.

---

## Phase 3: User Story 1 - Verify simultaneous internet on both networks (Priority: P1) 🎯 MVP

**Goal**: One user-started run measures Wi-Fi alone, cellular alone, and both concurrently, and emits PASS/FAIL/INCONCLUSIVE with distinct-path evidence (FR-001..FR-004, FR-006..FR-009).

**Independent Test**: quickstart.md SC-001 on reference device with internet Wi-Fi + cellular present, plus SC-005 evidence inspection. Precondition: Wi-Fi joined to a known internet network (device recon showed Wi-Fi off/local-only before this spec).

### Tests for User Story 1

- [X] T007 [P] [US1] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/VerdictEvaluatorTest.kt` for data-model.md PASS/FAIL-split/FAIL-no-gain derivations, citing `ProbeRun.verdict`, `PathMeasurement.networkHandle`, `PathMeasurement.avgThroughputBps`; confirm FAIL-before-implementation
- [X] T008 [P] [US1] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/ReportExporterTest.kt` for contracts/probe-run-report.md: schema fields, `dnsServers`/IP redaction (FR-007), unattempted-phase entries present; confirm FAIL-before-implementation

### Implementation for User Story 1

- [X] T009 [US1] Implement `app/src/main/java/dev/dualnet/probe/NetworkInventory.kt`: `registerNetworkCallback` (INTERNET + WIFI/CELLULAR transports), `VALIDATED` observed in `onCapabilitiesChanged` never requested, metered = absence of `NOT_METERED` (data-model.md `NetworkSnapshotEntry.metered`), VPN paths flagged via `NetworkSnapshotEntry.isVpn` and never selected, `awaitTransport` with scoped cellular `requestNetwork` (API-26 timeout overload) per research.md R4; always unregister
- [X] T010 [US1] Implement pure `app/src/main/java/dev/dualnet/probe/VerdictEvaluator.kt` per data-model.md derivation rules 1-6 (missing/not-capable -> FAIL; resource/error -> INCONCLUSIVE; shared handle or `evidenceKind == NONE` -> FAIL; combined >1.0x -> PASS), satisfying T007
- [X] T011 [US1] Implement `app/src/main/java/dev/dualnet/probe/ProbeRunner.kt`: alone Wi-Fi, alone cellular, concurrent phases using T006 clients + T004 endpoint, budgets 50 MB/30 s per phase/path (research.md R6), cellular request held only during cellular phases, `Call.cancel()` support, per-path `PathMeasurement` fill-in incl. `ProbeRun.estimatedCellularBytes`
- [X] T012 [US1] Implement `app/src/main/java/dev/dualnet/probe/ReportExporter.kt`: JSON per contracts/probe-run-report.md + derived text rendering, single-point IP redaction satisfying T008; save to app-specific files dir
- [X] T013 [US1] Wire `app/src/main/java/dev/dualnet/MainActivity.kt`: start button labelled/warned that the run may use cellular data (FR-005), cancel button, live log + per-path/verdict display, share/copy export action; callbacks lifecycle-safe (research.md R9)

**Checkpoint**: US1 functional independently - SC-001 device run produces verdict + exported report with distinct-path evidence; unit tests T007/T008 green.

---

## Phase 4: User Story 2 - Understand why simultaneity fails, when it fails (Priority: P2)

**Goal**: Every non-PASS outcome names its failed link distinctly: path absent, Wi-Fi without egress, traffic not split, resource saturated/erroring, cancelled (FR-004 reasons, FR-008, spec edge cases).

**Independent Test**: quickstart.md SC-002a (Wi-Fi off), SC-002b (no-egress Wi-Fi), SC-002c (saturated/blocked endpoint) - three distinct outcomes with named reasons.

### Tests for User Story 2

- [X] T014 [P] [US2] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/VerdictEvaluatorFailureTest.kt` for each data-model.md failure/inconclusive reason (missing transport, not internet-capable, not validated, mid-run drop, resource saturation, cancelled), citing `Verdict.reason` and `NetworkSnapshotEntry.internetCapable`/`validated`; confirm FAIL-before-implementation
- [X] T015 [P] [US2] Write instrumented tests in `app/src/androidTest/java/dev/dualnet/probe/NetworkInventoryTest.kt`: inventory contains default network, per-network DNS resolves via factory, two bound clients yield distinct `localInterface` values when both transports up (`Assume` skip when transport absent)

### Implementation for User Story 2

- [X] T016 [US2] Extend `VerdictEvaluator.kt` + `ProbeRun.kt` snapshot change-events so every data-model.md derivation branch emits its distinct `Verdict.reason`, and mid-run network loss marks affected `PathMeasurement.status` instead of crediting combined results; satisfying T014
- [ ] T017 [US2] Execute quickstart.md SC-002a/SC-002b/SC-002c device runs on the wired POCO; save exported reports to `specs/001-network-probe/verification/sc002a.json`, `sc002b.json`, `sc002c.json` (text renders alongside as `.txt`); record outcome-per-scenario in `specs/001-network-probe/verification-summary.md`

**Checkpoint**: US1 + US2 both work; each forced-failure scenario distinguished correctly (SC-002).

---

## Phase 5: User Story 3 - Probe only with my consent, and stoppable (Priority: P3)

**Goal**: Zero traffic before explicit start, prompt cancellation, cellular accounting visible on finished and cancelled runs (FR-005).

**Independent Test**: quickstart.md SC-004 - idle observation (no traffic), cancel at ~5 s into a run (transfer stops <=3 s), partial report shows cellular bytes so far.

### Tests for User Story 3

- [X] T018 [P] [US3] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/ProbeAccountingTest.kt` for budget/cancel accounting: `ProbeRun.estimatedCellularBytes` includes cancelled-run cellular bytes, byte-cap stops counting sink at cap (research.md R6), no measurement entries exist before start; confirm FAIL-before-implementation

### Implementation for User Story 3

- [X] T019 [US3] Harden `ProbeRunner.kt` + `MainActivity.kt` consent/cancel paths: start action surfaces cellular warning + per-run caps before scope begins, cancel propagates to all in-flight `Call`s within budget, cancelled run persists partial measurements labelled CANCELLED with verdict INCONCLUSIVE/"cancelled by user" (data-model.md rule 6); satisfying T018
- [X] T020 [US3] Execute quickstart.md SC-004 device verification (idle 60 s no-traffic observation + mid-run cancel latency + cellular-bytes display); save evidence exports to `specs/001-network-probe/verification/sc004.json` (+`.txt`) and note timings in `verification-summary.md`

**Checkpoint**: All three stories independently functional; SC-004 verified.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Full-suite verification and handover evidence

- [ ] T021 Run full gates: `./gradlew :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest`; fix failures in owning files (no test deletions/weakening without recorded reason in `verification-summary.md`)
- [ ] T022 Run quickstart.md SC-001 and SC-003 end-to-end on the wired POCO (internet Wi-Fi precondition); save exports to `specs/001-network-probe/verification/sc001.json`, `sc003.json` (+`.txt`) and append verdict summary (both runs' combined throughputs + agreement %) to `specs/001-network-probe/verification-summary.md`
- [X] T023 [P] Write `README.md` at repo root: DualNet one-liner (capability map order), build/install/run commands (JDK 17, wrapper, wired-adb POCO precondition), probe limitations (throwaway diagnostic, public endpoint)
- [X] T024 [P] Verify export hygiene: grep exported reports in `specs/001-network-probe/verification/` for unredacted IP literals and any secret-shaped strings; record result in `verification-summary.md` (FR-007)

**Checkpoint**: SC-001..SC-005 evidence complete; spec acceptance demonstrable from `verification/` + `verification-summary.md`.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - start immediately. T004 (endpoint) blocks T011 only.
- **Foundational (Phase 2)**: Depends on Setup. BLOCKS all user stories.
- **User Stories (Phase 3-5)**: Depend on Foundational. Priority order US1 -> US2 -> US3; US2/US3 extend US1 components (`VerdictEvaluator`, `ProbeRunner`) so sequential-by-priority is the realistic staffing even though each story is independently testable.
- **Polish (Phase 6)**: Depends on all stories.

### User Story Dependencies

- **US1 (P1)**: After Foundational. No dependency on US2/US3.
- **US2 (P2)**: After US1 (extends evaluator + inventory). Independently testable via SC-002 fixtures.
- **US3 (P3)**: After US1 (extends runner/UI). Independently testable via SC-004.

### Within Each User Story

Tests first and failing (T007/T008, T014/T015, T018) -> models/entities -> services -> UI/wiring -> device verification.

### Parallel Opportunities

- T003 with T002's Gradle files (different files)
- T006 alongside T005 (different packages)
- T007 + T008 together; T014 + T015 together; T023 + T024 together
- Cross-story parallelism is limited: US2/US3 edit US1 files, so run sequentially unless different engineers own disjoint files

## Parallel Example: User Story 1

```bash
# Launch together (different files, both must fail before implementation):
Task: "T007 VerdictEvaluatorTest in app/src/test/java/dev/dualnet/probe/VerdictEvaluatorTest.kt"
Task: "T008 ReportExporterTest in app/src/test/java/dev/dualnet/probe/ReportExporterTest.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup -> 2. Phase 2 Foundational -> 3. Phase 3 US1
4. **STOP and VALIDATE**: SC-001 device run + T007/T008 green. MVP proves/disproves simultaneity - the Constitution I gate - before US2/US3 polish.

### Incremental Delivery

1. Setup + Foundational -> foundation ready
2. US1 -> MVP evidence (verdict on happy path)
3. US2 -> failure diagnosis complete (SC-002 evidence)
4. US3 -> consent/cancel hardening (SC-004 evidence)
5. Polish -> SC-003 repeatability + full gates, handover summary

### Notes

- [P] = different files, no dependencies on incomplete tasks
- [Story] labels map to spec.md US1/US2/US3; Setup/Foundational/Polish have none
- Every constrained field from data-model.md is cited in its implementing task (T005/T009/T010/T011/T014/T016/T018/T019)
- Stop at each checkpoint; record device evidence under `specs/001-network-probe/verification/`
- Do not commit/push unless the user asks; do not weaken tests to pass gates
