<!--
SYNC IMPACT REPORT (remove before committing)
Version change: 1.0.0 -> 2.0.0
Rationale: User decision 2026-12-12 - remove VPN/relay bonding from the
  application and plan permanently. A relay detour adds latency and a
  bandwidth bottleneck between the device's radios and the origin, so it
  reduces the speed DualNet exists to increase. Direct-origin chunking
  needs no server at any scope.
Modified principles: II (capability list), V (Direct-Origin Only)
Removed: vpn-bonding / bonding-server from the capability map; the
  deferred server-model TODO
Added: explicit prohibition of VPN/tunnel/relay/multipath-server paths
Follow-up TODOs:
  - minSdk final value: decide in 001-network-probe plan, not here
  - Probe test endpoint (self-hosted Range server vs public file):
    decide in 001-network-probe specify/clarify
Deferred non-governance intents: none new
-->

# DualNet Constitution

DualNet is a native Kotlin Android application that increases download
throughput by using multiple networks (Wi-Fi and cellular) simultaneously.
Its download engine is inspired by the design principles of Plexo
(https://github.com/anmolkapil/plexo, MIT): parallel HTTP Range chunks over
a shared queue, adaptive streams, and slow-chunk racing. DualNet does not
copy Plexo code (Electron/TypeScript); it reimplements concepts in Kotlin
with attribution. DualNet has no VPN, tunnel, relay, or multipath-server
component at any scope: traffic always goes directly between this app
and the origin server.

## Core Principles

### I. Probe Before Product (NON-NEGOTIABLE)

Simultaneous Wi-Fi + cellular use MUST be verified by measurement on the
target device (POCO 25057PC09I, Android 16/SDK 36) before any download
scheduler is built on that assumption. A probe result is data: networks
seen, capabilities, per-network source IPs at the server, and throughput
for Wi-Fi-only, cellular-only, and combined runs. If the gate fails, the
project revisits the approach instead of building on a false premise.
Rationale: OEM routing policy (e.g. HyperOS keeping only one validated
network) can silently defeat binding code that is otherwise correct.

### II. One Capability Per Spec, Gated by Spec Kit

Work follows the approved capability map (`network-probe` >
`network-core` > `download-engine` > `download-app`). There is no VPN
or server capability in the map. Each module gets its own
spec through constitution -> specify -> plan -> tasks -> implement, and
the human reviews and approves each phase before the next starts. Module
ids are stable kebab-case and are never renamed mid-initiative.
Rationale: each module is independently shippable and testable; one
monolithic spec would hide their very different risks.

### III. Per-Network Binding, Never Global Hijack

Bonded traffic MUST be bound per connection to a specific
`android.net.Network` (e.g. `Network.openConnection` / binding the socket
the HTTP client creates), with DNS resolution performed on that same
network. Code MUST NOT call `bindProcessToNetwork` (or otherwise force
the whole process onto one network) for bonded operations, because that
destroys simultaneity. The default network remains untouched for
non-bonded traffic.
Rationale: Android selects one default network per process by default;
only explicit per-network binding keeps a second network usable.

### IV. Metered Data Is the User's Money

Cellular MUST be off by default and enabled only by explicit user choice
(per download or a standing opt-in), with user-settable data limits that
pause cellular use when reached. Features that can duplicate bytes
(especially slow-chunk racing) MUST be gated off on metered networks
unless the user explicitly allows the waste. No download may silently
spend metered data after a network switch.
Rationale: Wi-Fi and cellular have different costs; correctness includes
not surprising the user with a bill.

### V. Direct-Origin Only; No Relay, Tunnel, or Server

The download engine MUST talk directly to the origin server (HTTP Range
requests split across networks). DualNet MUST NOT contain a VPN,
tunnel, relay, or multipath-server component at any scope - not now,
not as a later initiative. Networks that are themselves other apps'
VPN tunnels are not bonded paths; they may be inventoried and flagged
so they are never mistaken for direct Wi-Fi/cellular paths.
Rationale: an intermediate relay adds latency and its own bandwidth
ceiling between the radios and the origin, so it reduces the very
speed DualNet exists to increase, while also adding server cost and
trust. The direct path is the fastest path by construction.

### VI. Range-or-Fallback and Resume Integrity

Before parallel download, the engine MUST probe Range support
(206 responses, `Accept-Ranges`, `Content-Length`). Servers without
Range support MUST use a single-stream fallback on one network.
Resume state (chunk map, validators such as ETag/`Last-Modified`, total
length) MUST be persisted so an interrupted download resumes instead of
restarting, and MUST be invalidated - not resumed - when the server
indicates the content changed. A download is complete only after its
size and (where available) checksum verify on disk.
Rationale: most real-world servers and CDNs differ in Range behavior;
silent corruption or lost progress is a correctness failure.

## Technology & Data Constraints

- Language/platform: native Kotlin for Android; compile/target SDK 36
  (device is Android 16). `minSdk` is decided in the `001-network-probe`
  plan (26 proposed) and recorded there, not assumed here.
- Build: Gradle via the committed wrapper on JDK 17. No system-Gradle
  or IDE-only steps may be required to build.
- Reference implementation: Plexo concepts under MIT attribution.
  Ideas and algorithms may be ported; Electron/TypeScript code MUST NOT
  be copied into the Kotlin codebase.
- Permissions: least privilege. Network-state and internet permissions
  for the probe/engine; foreground-service and notification permissions
  only when the download-service spec requires them; no location
  permission solely to read SSIDs unless a spec justifies it.
- Secrets: no credentials, tokens, or server keys in the repository.
  Test endpoints and credentials are supplied out-of-band.
- Verification device: the wired-adb POCO is the reference device for
  probe results. Emulator results do not satisfy the Principle I gate.

## Development Workflow

- Spec Kit flow per module: `/speckit.constitution` (this file) ->
  `/speckit.specify` -> `/speckit.clarify` (as needed) -> `/speckit.plan`
  -> `/speckit.tasks` -> `/speckit.analyze` -> `/speckit.implement`.
- Each phase ends for human review. Implementation of a module MUST NOT
  start before its spec and plan are approved.
- Every module increment ends with a build, its tests, and - for
  network behavior - a recorded on-device run (log/CSV), committed or
  attached to the spec's verification notes.
- Keep diffs minimal and scoped to the active module id; unrelated
  refactors wait for their own spec or change note.

## Governance

This constitution supersedes ad-hoc preferences and prior chat decisions
where they conflict. Amendments require a human-approved change to this
file with a version bump following semantic versioning: MAJOR for
principle removal/redefinition, MINOR for added or materially expanded
principle/section, PATCH for wording clarifications. Every
`/speckit.analyze` and code review MUST check the active spec, plan, and
diff against these principles; a violation blocks implementation until
the constitution is amended or the work is corrected.

**Version**: 2.0.0 | **Ratified**: 2026-12-12 | **Last Amended**: 2026-12-12
