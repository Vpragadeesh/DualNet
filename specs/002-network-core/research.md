# Research: 002-network-core

Decisions consolidating the approved design
(docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md),
001 implementation evidence, and dependency metadata checks.

## R1. Module shape: extraction inside `:app`

- **Decision**: Single `:app` module stays. New packages
  `dev.dualnet.core.network` (registry, snapshot entry, held network,
  pure mapping), `dev.dualnet.core.http` (per-network client factory,
  counting/discard sinks, connection records, handle helper),
  `dev.dualnet.core.format` (`SpeedFormat`). Probe packages
  (`probe`, `ui`) keep their classes and import core.
- **Rationale**: Design doc extraction seams; multi-module Gradle
  split buys nothing for one app module and complicates signing/
  versioning. Package boundaries enforce the dependency direction
  app -> probe -> core.
- **Alternatives considered**: New `:core` Gradle module now —
  rejected (YAGNI; revisit if a second app/module appears).

## R2. Coroutines adoption

- **Decision**: Add `org.jetbrains.kotlinx:kotlinx-coroutines-android`
  **1.11.0** (Maven Central latest/release, 2026-05) via version
  catalog. Fallback to 1.10.2 only if Kotlin-metadata compatibility
  with built-in KGP 2.2.10 fails at compile time (recorded deviation).
- **Rationale**: Registry live updates and engine async work need
  structured concurrency; design doc settled this. 1.11.0 is the
  current release line.
- **Alternatives considered**: Keep threads/callbacks everywhere
  (probe shape) — rejected in design doc; StateFlow is the delivery
  mechanism for FR-004.

## R3. Registry API shape

- **Decision**: Concrete class `NetworkRegistry(context)` (no
  interface — one implementation). Members:
  - `networks: StateFlow<List<NetworkSnapshotEntry>>` — conflated,
    distinct-by-handle, updated from a single ConnectivityManager
    callback registered at construction; `close()` unregisters it.
  - `snapshot(): List<NetworkSnapshotEntry>` — synchronous current
    read (StateFlow value, refreshed from system state on demand).
  - `suspend fun awaitValidated(transport, timeoutMs): HeldNetwork?`
    — fast path returns already-validated network with a no-op hold;
    otherwise `requestNetwork` + `suspendCancellableCoroutine`,
    resuming when caps show INTERNET+VALIDATED, `null` on timeout
    (`withTimeoutOrNull`), cancellation unregisters (finally).
    `VALIDATED` is observed, never requested (mutable capability).
  - `interfaceResolver(network): (InetAddress) -> String?` — same
    LinkProperties matching as probe's inventory.
- **Rationale**: Maps 1:1 onto probe-proven semantics (FR-001..004)
  while giving engine/UI a subscribable snapshot. Cancellation
  replaces the probe's `shouldContinue` polling lambda.
- **Alternatives considered**: Interface + fake for tests — rejected:
  pure mapping functions (R4) are the JVM-test surface; Android
  callback behaviour is instrumented-test surface.

## R4. Pure mapping for JVM tests (FR-008)

- **Decision**: Entry construction splits into a pure function over
  primitive facts — transports set, internet/validated/notMetered/
  isVpn booleans, interface name, DNS list, private-DNS name, handle
  — returning `NetworkSnapshotEntry` (primary-transport selection:
  WIFI > CELLULAR > OTHER for non-VPN; VPN → OTHER). Plus pure
  `deduplicate(entries)` (by handle, last wins). Android layer only
  gathers facts and calls these.
- **Rationale**: `NetworkCapabilities` cannot be constructed on the
  JVM; facts extraction keeps the decision logic unit-testable
  (001 lesson: dedup/duplicate-handle defects were found on device).
- **Alternatives considered**: Robolectric — rejected (new deps,
  shadows for ConnectivityManager are brittle for this).

## R5. Held-network lifecycle

- **Decision**: `HeldNetwork` gains an `AtomicBoolean` released flag;
  `close()` unregisters exactly once (idempotent). Fast-path holds
  (already-validated network, no request outstanding) close as no-op.
  Two holds on the same transport are independent registrations when
  acquired via request, and closing one never unregisters the other
  (each `awaitValidated` that goes through `requestNetwork` owns its
  callback; fast-path holds own nothing).
- **Rationale**: FR-003 + dual-consumer edge case in spec.

## R6. Probe migration points (behaviour-preserving)

- `ProbeRunner`: inventory field → `NetworkRegistry`; watcher
  registration replaced by a coroutine collecting `networks`
  (each emission: append snapshot event, replace run snapshot
  deduped); `awaitValidated` calls drop the `shouldContinue` lambda
  (coroutine cancellation via `cancel()` → scope cancel);
  `run()` becomes `runBlocking { runInternal() }` to keep the
  blocking entry used by MainActivity's thread.
- `PerNetworkClientFactory`/`CountingSink`/`DiscardSink`/
  `ConnectionRecord`/`handleId`: move `http` → `core.http` with
  imports updated; `SpeedFormat`: move to `core.format`;
  `NetworkSnapshotEntry`/`Transport`: move to `core.network`
  (ProbeRun.kt keeps probe entities, imports snapshot types).
- `MainActivity`: `SpeedFormat` import only (no behaviour change);
  `NetworkInventory` references → `NetworkRegistry` in renderNetworks.
- Tests: existing 20 unit tests move imports only; new tests for
  R4 pure mapping + dedup. Instrumented `NetworkInventoryTest`
  migrates to registry API (snapshot/awaitValidated/DNS/distinct
  interfaces) — same assertions, new calls.
- **Alternatives considered**: Keeping old class names as aliases —
  rejected; clean rename now while consumers are few (probe only).

## R7. Registry lifecycle in probe

- **Decision**: ProbeRunner creates one registry per run, closes it
  in `finally` (with the collector scope). `snapshot()` before any
  callback fires reads current system state (allNetworks), matching
  probe behaviour. Engine (003) will own a long-lived registry.
- **Rationale**: No behaviour change for probe; no global singleton
  yet (engine/session lifetime belongs to 003's design).
