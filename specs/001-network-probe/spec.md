# Feature Specification: Network Probe (Simultaneous Connectivity Verification)

**Feature Branch**: `001-network-probe`

**Created**: 2026-12-12

**Status**: Draft

**Input**: User description: "Phase 1 of DualNet: first verify simultaneous
Wi-Fi + cellular network access on the POCO M7 Plus (25057PC09I, wired adb),
before building the Plexo-inspired bonded download scheduler. DualNet is a
native Android app that will split downloads across Wi-Fi and cellular."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Verify simultaneous internet on both networks (Priority: P1)

As the device owner/developer, I want to run a measurement that uses Wi-Fi
and cellular at the same time, so that I know whether the bonded-download
design is viable on this specific phone before any scheduler is built.

**Why this priority**: Every later capability (network core, download
engine) depends on this one fact about the reference device. If it is
false, building the scheduler first would waste the whole effort.

**Independent Test**: Connect the phone to a known internet-working Wi-Fi
with cellular data available, start one probe run, and receive a report
showing Wi-Fi alone, cellular alone, and combined throughput, plus a
clear verdict.

**Acceptance Scenarios**:

1. **Given** internet-capable Wi-Fi and validated cellular are both
   available, **When** I start a probe run, **Then** each network is
   measured on its own and both are measured concurrently, and the
   report shows per-network and combined throughput.
2. **Given** a completed combined measurement, **When** the report is
   produced, **Then** it states a verdict of PASS, FAIL, or INCONCLUSIVE
   with the reason, rather than leaving me to interpret raw numbers.
3. **Given** the same conditions on a second run, **When** I repeat the
   probe, **Then** I get the same verdict, so the result is repeatable
   evidence and not a one-off accident.

---

### User Story 2 - Understand why simultaneity fails, when it fails (Priority: P2)

As the device owner/developer, when simultaneous use does not work I want
the report to tell me which link in the chain failed, so I can fix the
actual cause (no internet Wi-Fi, cellular dropped, traffic not actually
split, or test resource too slow) instead of guessing.

**Why this priority**: A bare FAIL wastes a debugging cycle. The likely
failure modes on this phone are distinguishable and each has a different
remedy.

**Independent Test**: Run the probe (a) with Wi-Fi off, (b) on a Wi-Fi
network with no internet egress, and (c) against a deliberately slow or
single-path test resource. Each run must name its failure reason.

**Acceptance Scenarios**:

1. **Given** only one internet-capable network present, **When** I run
   the probe, **Then** the verdict is FAIL or INCONCLUSIVE naming the
   missing network, and no combined measurement is claimed.
2. **Given** a Wi-Fi association with no internet reachability, **When**
   I run the probe, **Then** that network is reported as not
   internet-capable - distinct from "Wi-Fi absent".
3. **Given** both networks present but the test resource cannot deliver
   more than one path's worth of data, **When** I run the probe, **Then**
   the verdict is INCONCLUSIVE (measurement invalid), not FAIL.

---

### User Story 3 - Probe only with my consent, and stoppable (Priority: P3)

As the device owner, I want probe traffic - especially cellular traffic,
which may cost money - to happen only when I explicitly start a run, to
see how much cellular data a run used, and to stop a run immediately.

**Why this priority**: The probe is a developer tool run by the owner,
but silently spending metered data would violate the project principle
that metered data is the user's money (Constitution IV), and the same
rule must hold by design from the first build.

**Independent Test**: With the probe idle, observe that no probe traffic
occurs; start a run, then cancel it, and confirm the run stops promptly
and the report (or cancellation notice) shows the cellular bytes used so
far.

**Acceptance Scenarios**:

1. **Given** the probe has never been started, **When** time passes,
   **Then** zero probe traffic is generated on any network.
2. **Given** a run in progress, **When** I cancel it, **Then** all
   measurement activity stops promptly and partial results are kept
   and labelled as cancelled/incomplete.
3. **Given** a finished or cancelled run that used cellular, **When**
   I view the report, **Then** the estimated cellular bytes for that
   run are shown.

---

### Edge Cases

- What happens when Wi-Fi is associated but has no internet egress (the
  state observed on this device before this spec: a residual Wi-Fi
  network with no internet capability, route, or DNS)? The network must
  be classified not-internet-capable, not treated as a valid Wi-Fi path.
- What happens when cellular is present only for voice/IMS and has no
  internet capability? It must not be counted as an internet path.
- What happens when a network disappears or changes mid-run (Wi-Fi drop,
  handover)? The run must record the change, mark affected measurements,
  and not silently credit the combined result.
- What happens when the test resource is slow, throttles concurrent
  requests, or cannot serve concurrent paths? Verdict INCONCLUSIVE.
- What happens with an active VPN or private-DNS configuration that
  reroutes traffic? Such paths must be identified as such, never
  silently counted as direct Wi-Fi/cellular paths.
- What happens if the OS kills background work during a run (battery
  saver / OEM task killer)? The partial run must be recoverable as data:
  what was measured, until when, and why it stopped.
- What happens on IPv6-only or NAT/CGNAT paths where the two networks
  cannot be distinguished by egress address alone? Attribution must fall
  back to per-path local evidence, and the report must say which kind
  of evidence was used.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST inventory every network currently available
  on the device at run start, recording for each: transport type
  (Wi-Fi/cellular/other), whether it is internet-capable and validated,
  whether it is metered, and a stable local identifier for the path.
- **FR-002**: The system MUST measure throughput (bytes over time) for
  Wi-Fi alone, cellular alone, and Wi-Fi and cellular concurrently,
  against the same test resource, recording bytes, duration, and
  errors per path.
- **FR-003**: The system MUST attribute every measurement to exactly one
  network path and MUST provide evidence that concurrent measurements
  used distinct paths (distinct egress as observed by the test
  resource, or distinct local path identifiers where egress evidence
  is unavailable), stating which kind of evidence was used.
- **FR-004**: The system MUST produce exactly one verdict per run -
  PASS (distinct paths used concurrently AND combined throughput
  exceeds the faster single path by any amount, i.e. >1.0x),
  FAIL (a required path is absent, not internet-capable, dropped, or
  traffic did not split), or INCONCLUSIVE (the measurement itself was
  invalid, e.g. test resource saturated) - always with a stated reason.
- **FR-005**: The system MUST NOT generate any probe traffic before an
  explicit user action starts a run, MUST allow cancelling a run at
  any time, and MUST report estimated cellular bytes consumed by each
  run, finished or cancelled. Per-run explicit start is the required
  consent for cellular use: the start action must make clear that the
  run may use cellular data, and no separate opt-in toggle or per-run
  data budget is required.
- **FR-006**: The system MUST save each run's full results (timestamp,
  device model and OS version, network inventory, per-path and combined
  measurements, errors, cancellation state, verdict and reason) in a
  form I can copy or share for attaching to project records.
- **FR-007**: Exported/shared reports MUST NOT contain the device's full
  IP addresses, credentials, or any secret; egress evidence must be
  represented in redacted or hashed form.
- **FR-008**: The system MUST handle a missing, slow, non-concurrent-
  capable, or erroring test resource as INCONCLUSIVE with the error
  recorded - never as a crash and never as PASS/FAIL.
- **FR-009**: The system MUST measure against a public large-file test
  resource that is not controlled by us (no self-hosting). Because its
  throttling, concurrency, and range behaviour are unknown, runs
  limited by the resource MUST be classified INCONCLUSIVE (FR-008),
  and distinct-path evidence will typically rest on per-path local
  identifiers rather than server-side source logging (FR-003).
- **FR-010**: The system MUST NOT change any device network settings
  (Wi-Fi, mobile data, private DNS, VPN) as a side effect of probing;
  it observes and measures only, apart from requesting that a network
  be brought up if absent - and even then only as part of a
  user-started run.

### Key Entities

- **ProbeRun**: One user-started measurement session. Attributes:
  timestamp, device model/OS version, state (running/cancelled/
  complete/error), final verdict + reason, estimated cellular bytes.
- **NetworkSnapshot**: The inventory taken at run start (and any
  mid-run change). Attributes per entry: transport, internet-capable/
  validated flags, metered flag, local path identifier, interface.
- **PathMeasurement**: One path's result within a run. Attributes:
  network reference, mode (alone/concurrent), bytes transferred,
  duration, average throughput, status/error, egress-evidence kind.
- **Verdict**: PASS / FAIL / INCONCLUSIVE plus a human-readable reason
  naming the failed requirement (missing path, no internet egress,
  no split, resource saturated, cancelled, ...).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On the reference device with internet Wi-Fi and cellular
  both present, one user-started run completes alone + concurrent
  measurements and emits a verdict within 5 minutes of starting.
- **SC-002**: The three forced-failure runs (Wi-Fi off; Wi-Fi without
  internet egress; saturated test resource) each produce their correct
  distinct outcome (FAIL-missing, FAIL-no-egress, INCONCLUSIVE) with
  the reason named - 3 of 3 distinguished correctly.
- **SC-003**: Two consecutive runs under unchanged conditions produce
  the same verdict, and their combined-throughput figures agree within
  25% of each other.
- **SC-004**: Zero probe traffic is observable before the user starts a
  run, and cancelling a running probe stops further transfers within
  3 seconds.
- **SC-005**: A PASS verdict is issued only when distinct-path evidence
  (FR-003) is present; a run lacking such evidence can never PASS -
  verifiable by inspecting the report of each forced scenario in SC-002.

## Assumptions

- Reference device is the wired-adb POCO 25057PC09I (Android 16,
  HyperOS V816); probe evidence from any other device or emulator does
  not satisfy this spec (Constitution I).
- The user provides, at measurement time, a Wi-Fi network with working
  internet egress and a cellular subscription with data the user is
  willing to spend on tests. (Observed pre-spec state: Wi-Fi off, a
  residual local-only Wi-Fi network, cellular is the only validated
  internet path - that state yields a FAIL/inconclusive run by design,
  per User Story 2.)
- The probe is a developer diagnostic for the device owner, not a
  shipped user feature; its interface optimises for readable evidence,
  not polish.
- Clarification decisions recorded 2026-12-12: test resource is a
  public large-file resource, not self-hosted (FR-009); per-run
  explicit start is sufficient cellular consent (FR-005); PASS margin
  is any amount above 1.0x (FR-004). Acknowledged risks: the public
  resource's unknown limits may force INCONCLUSIVE verdicts and
  weaken egress evidence, and the >1.0x margin alone does not prove
  magnitude - distinct-path evidence (FR-003/SC-005) and repeatability
  (SC-003) are the guards against a noise-only PASS.
- Out of scope for this spec (later capabilities in the capability
  map): `network-core` as a reusable library, the bonded download
  scheduler/engine, any download-manager UI, and VPN bonding/server.
