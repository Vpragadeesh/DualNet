# Feature Specification: Network Core (Reusable Network Registry)

**Feature Branch**: `002-network-core`

**Created**: 2026-12-12

**Status**: Draft

**Input**: User description: "Build the real application, Approach A
(bonded download manager). First module from the approved design
(docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md):
extract the probe's network inventory and per-network HTTP machinery
into a reusable network-core that the probe keeps using unchanged
and that download-engine will build on. No scheduler yet — that is
003, gated on the outstanding SC-001 combined PASS."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - One truthful snapshot of the device's networks (Priority: P1)

As the application (probe today, download engine next), I want a
single registry call that returns every network the device currently
sees, described the same way the probe describes them — transport,
internet-capable, validated, metered, interface name, private-DNS
hostname, and whether the path is itself a VPN tunnel — so no
consumer re-implements Android network enumeration inconsistently.

**Why this priority**: Two implementations of "which networks exist"
would silently diverge (the probe already taught us duplicates and
stale entries creep in). Every later capability reads this snapshot.

**Independent Test**: On the reference device, read the registry
snapshot and compare with the probe's snapshot from the same moment:
same transports, interfaces, and internet/validated status per network.

**Acceptance Scenarios**:

1. **Given** the device has cellular data and a residual Wi-Fi
   network, **When** a consumer reads the snapshot, **Then** it
   contains one entry per distinct network (no duplicate handles),
   each with transport, internet-capable, validated, metered,
   interface name, private-DNS name (or none), and VPN flag.
2. **Given** a network that is another app's VPN tunnel, **When** the
   snapshot is read, **Then** that entry is flagged as VPN and is
   never presented as a Wi-Fi or cellular path.
3. **Given** no usable networks, **When** the snapshot is read,
   **Then** it returns an empty/accurate list rather than throwing.

---

### User Story 2 - Acquire a validated network, hold it, release it (Priority: P1)

As the application, I want to request a validated Wi-Fi or cellular
network, do work bound to it, and release it — with timeout and
cancellation honoured — so measurements and (later) downloads can
pin traffic to a specific radio without hijacking the whole process.

**Why this priority**: Per-network binding is Constitution III; the
hold/release lifecycle is what keeps cellular up while Wi-Fi is the
default, and leaks here would drain battery or strand radios.

**Independent Test**: Request validated cellular on the device with
Wi-Fi off; confirm it returns while cellular is validated; cancel a
second request during acquisition and confirm prompt return; close
the hold and confirm acquisition resources are released.

**Acceptance Scenarios**:

1. **Given** a validated cellular network exists, **When** I acquire
   cellular, **Then** I receive a held network whose snapshot entry
   is internet-capable and validated.
2. **Given** the transport never validates, **When** acquisition
   times out, **Then** acquisition returns "unavailable" (no partial
   handle) and any temporary request is unregistered.
3. **Given** acquisition is in progress, **When** the caller cancels,
   **Then** acquisition returns promptly (well under the timeout)
   with "unavailable" and no leaked registration.
4. **Given** a held network, **When** the caller closes the hold,
   **Then** the underlying request is unregistered exactly once,
   even if close is called again.

---

### User Story 3 - Live network changes without polling (Priority: P2)

As the application, I want to subscribe to network changes
(available, lost, capabilities, link properties) and receive updated
snapshots, so the UI and later the scheduler react to Wi-Fi drops
and cellular arrivals immediately instead of polling.

**Why this priority**: The probe already logs these events mid-run;
the engine's drop migration and the Networks tab refresh both need
the same feed.

**Independent Test**: Subscribe, toggle Wi-Fi radio off/on (or move
between networks), and observe snapshot updates arriving per change;
unsubscribe and observe no further events.

**Acceptance Scenarios**:

1. **Given** an active subscription, **When** a network is lost or
   gains validation, **Then** subscribers receive an updated snapshot
   reflecting that change without requesting a new snapshot.
2. **Given** an unsubscribed consumer, **When** networks change,
   **Then** no further updates are delivered to it.
3. **Given** rapid successive changes, **When** updates arrive,
   **Then** the latest snapshot always reflects current reality
   (no duplicate-handle entries accumulate).

---

### User Story 4 - Per-network HTTP clients that cannot leak (Priority: P2)

As the application, I want a factory that builds an HTTP client
bound to one acquired network — DNS resolved on that network,
sockets bound to it before connect, isolated connection pool — so
traffic attribution per network is trustworthy for measurements
and, later, for chunk crediting.

**Why this priority**: A client that silently falls back to the
default network would invalidate every measurement and every
per-network byte credit in the engine.

**Independent Test**: Build a client for validated cellular, resolve
the probe endpoint's host through it, and open a connection;
evidence (bound handle + local interface) matches the cellular
snapshot entry, not Wi-Fi/default.

**Acceptance Scenarios**:

1. **Given** a held cellular network, **When** its client resolves a
   hostname, **Then** resolution uses that network's DNS servers.
2. **Given** a client connection, **When** it connects, **Then** the
   recorded local interface belongs to the bound network.
3. **Given** two clients for different networks, **When** both are
   used concurrently, **Then** neither reuses the other's pooled
   connections.

---

### Edge Cases

- What happens when the same network is reported repeatedly (already
  observed on device: duplicate snapshot entries at registration)?
  The snapshot must deduplicate by network handle, latest facts win.
- What happens when a held network is lost mid-hold (Wi-Fi drop)?
  Holders learn via the event stream; acquisition already completed
  is not retroactively failed — consumers observe the loss event.
- What happens when capabilities change validated → not validated
  while held? Snapshot updates must reflect it immediately.
- What happens with IPv6-only or CGNAT paths? Interface/DNS evidence
  still describes the path; no IPv4 assumption anywhere.
- What happens when two consumers acquire the same transport
  concurrently? Both may hold it; releasing one must not unregister
  the other's hold (each acquisition owns its request).
- What happens if the registry is created before any network callback
  fires? Initial snapshot is built from current system state, not
  assumed empty.
- What if the platform reports a network with no link properties or
  no DNS? Entry is still produced with null/empty fields, never a crash.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST provide a snapshot of all networks
  currently available, one deduplicated entry per network, each
  carrying transport(s), internet-capable, validated, metered,
  interface name, DNS servers, private-DNS hostname (or null), and
  VPN-tunnel flag (data-model fields as in 001, minus probe-run fields).
- **FR-002**: The system MUST provide validated-network acquisition
  per transport (Wi-Fi, cellular) that returns a held network only
  when the network is internet-capable and validated, returns
  "unavailable" on timeout, and honours caller cancellation promptly.
- **FR-003**: Closing a held network MUST unregister its underlying
  request exactly once; double-close is a no-op. Releasing one
  consumer's hold MUST NOT affect another consumer's hold.
- **FR-004**: The system MUST stream snapshot updates to subscribers
  on available/lost/capabilities/link-properties changes, without
  polling, and MUST stop delivery after unsubscribe.
- **FR-005**: The system MUST construct per-network HTTP clients
  whose DNS resolves only on the bound network, whose sockets bind
  to that network before connect, with isolated connection pools per
  client, and MUST record per-connection bound-handle + local
  interface evidence for attribution.
- **FR-006**: The system MUST NOT call process-wide network binding,
  MUST NOT change any device network settings, and MUST exclude
  VPN-tunnel networks from Wi-Fi/cellular acquisition results.
- **FR-007**: The extracted core MUST preserve probe behaviour:
  the existing probe app (runner, exporter, UI) keeps working on
  the core with unchanged verdicts and reports (regression: the
  20 existing unit tests pass; a Wi-Fi-off device run still yields
  FAIL "WIFI present but not internet-capable" on this device).
- **FR-008**: Snapshot/acquisition logic that decides entry fields
  (transport classification, validated/metered derivation, dedup)
  MUST be unit-testable on the JVM without a device, via pure
  mapping from capability/link facts.

### Key Entities

- **NetworkSnapshotEntry**: as in 001 (handle, transport(s),
  internetCapable, validated, metered, interfaceName, dnsServers,
  privateDnsServerName, isVpn). Owned by core; probe/engine consume.
- **HeldNetwork**: an acquired validated network plus its release
  obligation (close exactly once). State: held → released.
- **Registry subscription**: a consumer's live feed of snapshot
  updates; ends on unsubscribe.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Core snapshot and probe snapshot taken on the device
  within the same minute agree on every network's transport,
  interface, internet-capable, and validated flags (exact match).
- **SC-002**: Acquiring validated cellular on the Wi-Fi-off device
  succeeds within the 15 s timeout; acquiring Wi-Fi in that state
  returns unavailable after timeout (or promptly on cancel, <2 s
  after cancellation is requested).
- **SC-003**: All 20 pre-existing unit tests pass unchanged, plus new
  JVM tests for the pure mapping/dedup logic; lint passes.
- **SC-004**: A probe run on the Wi-Fi-off device after extraction
  produces the same verdict and per-phase measurements shape as
  before extraction (cellular-alone OK, Wi-Fi FAIL not-capable).
- **SC-005**: Double-close and dual-hold release are exercised by
  tests (unit or instrumented) with no leaked registration observable
  (second acquire/release cycle behaves identically).

## Assumptions

- Extraction stays in the single `:app` module under a core package
  in this spec; a Gradle multi-module split is a later, separate
  decision (the probe-era package seams already anticipate it).
- Reactive delivery to consumers (design doc: coroutine StateFlow)
  is settled in the design doc; the exact API signatures are
  plan-phase outputs, not spec content.
- Probe UI screens and runner behaviour do not change in this spec
  beyond compiling/running on the extracted core.
- No scheduler, queue, VPN/relay, or settings changes in this spec
  (Constitution v2.0.0); 003 remains gated on SC-001 PASS.
- Device verification (SC-001/SC-002/SC-004 here) requires the
  device unlocked with wired adb, per HyperOS install behaviour
  recorded in 001 verification.
