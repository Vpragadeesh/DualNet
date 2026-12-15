# Data Model: 001-network-probe

Entities are from spec.md Key Entities. No database in this phase:
entities are in-memory during a run, then serialised to the run
report (`contracts/probe-run-report.md`). Field rules implement
FR-001..FR-010.

## ProbeRun

| Field | Type | Rules |
|---|---|---|
| `runId` | String (UUID) | Generated at start; unique per run |
| `startedAt` / `finishedAt` | Instant | `finishedAt` null while running |
| `deviceModel`, `osVersion`, `sdkInt` | String/Int | From Build props at start (FR-006) |
| `state` | Enum | `RUNNING` -> `COMPLETE` \| `CANCELLED` \| `ERROR`; terminal states immutable |
| `snapshot` | NetworkSnapshot | Inventory at start + appended change events (FR-001) |
| `measurements` | List\<PathMeasurement\> | Exactly: wifiAlone?, cellularAlone?, concurrentWifi?, concurrentCellular? - absent entries recorded with reason, never fabricated (FR-002) |
| `estimatedCellularBytes` | Long | Sum of cellular-alone + concurrent-cellular bytes, incl. cancelled runs (FR-005) |
| `verdict` | Verdict? | Null until terminal; exactly one per finished run (FR-004) |
| `evidenceKind` | Enum | `LOCAL_PATH` \| `EGRESS` \| `NONE` (FR-003, R7) |

State transitions: `RUNNING -(user cancel)-> CANCELLED`;
`RUNNING -(all phases attempted)-> COMPLETE` (verdict may still be
FAIL/INCONCLUSIVE); `RUNNING -(fatal error)-> ERROR` (verdict
INCONCLUSIVE with error reason, FR-008).

## NetworkSnapshot entry

| Field | Type | Rules |
|---|---|---|
| `networkHandle` | Long | `Network` identity for this run (local evidence, FR-003) |
| `transport` | Enum | `WIFI` \| `CELLULAR` \| `OTHER` (from capabilities; a network may transiently report several - first matching in WIFI, CELLULAR order, others listed in `transports`) |
| `internetCapable` | Boolean | `NET_CAPABILITY_INTERNET` present |
| `validated` | Boolean | `NET_CAPABILITY_VALIDATED` present at snapshot time; observed in callbacks, never requested (R4) |
| `metered` | Boolean | `!NOT_METERED` present; recorded for evidence only - cost decisions key off `transport == CELLULAR` (R4a) |
| `interfaceName` | String? | `LinkProperties.interfaceName`; null if unavailable |
| `dnsServers` | List\<String\> | Redacted in exports (FR-007) |
| `isVpn` | Boolean | `TRANSPORT_VPN` present - such paths are inventoried but never measured as Wi-Fi/cellular (edge case) |

Change events (network lost/gained/caps changed mid-run) append
timestamped entries; the run's measurements reference the snapshot
version they started under (edge case: mid-run drop).

## PathMeasurement

| Field | Type | Rules |
|---|---|---|
| `mode` | Enum | `ALONE` \| `CONCURRENT` |
| `transport` | Enum | `WIFI` \| `CELLULAR` |
| `networkHandle` | Long | Must differ between concurrent entries for a PASS (FR-003) |
| `localInterface` | String? | Interface the bound socket used (R7); null = evidence weakened, noted in verdict reason |
| `bytesTransferred` | Long | Counted by sink; capped at budget (R6) |
| `durationMs` | Long | Connect-complete to body-complete/cancel |
| `avgThroughputBps` | Long | `bytesTransferred * 8 * 1000 / durationMs`; 0 if duration 0 |
| `status` | Enum | `OK` \| `CAPPED_BYTES` \| `CAPPED_TIME` \| `CANCELLED` \| `ERROR` |
| `error` | String? | Required iff `status == ERROR` (FR-008) |

## Verdict derivation (FR-004, user decision Q3=C)

Inputs: snapshot, measurements, evidenceKind.

1. If either required transport is absent, not internet-capable, or
   not validated at its measurement time -> **FAIL**, reason names
   the transport/state (US2 scenarios 1-2).
2. Else if any required measurement is `ERROR`, or the resource
   capped both alone-paths at the same ceiling (resource-limited:
   alone throughput < 10% of that path's concurrent throughput is
   NOT used; resource saturation is inferred when alone and
   concurrent per-path throughput are equal within noise while
   combined does not exceed the faster alone path) -> **INCONCLUSIVE**
   with the resource/error reason (FR-008). Definition fixed here so
   tasks/tests implement one rule.
3. Else if concurrent entries share a `networkHandle`, or
   `evidenceKind == NONE` -> **FAIL** ("traffic did not split /
   no distinct-path evidence"), per SC-005.
4. Else if `combinedThroughput > max(aloneThroughput...)` (any
   amount, >1.0x, Q3=C) where combined = concurrent bytes /
   concurrent wall time -> **PASS**.
5. Else -> **FAIL** ("no additive gain").
6. `CANCELLED` runs: verdict INCONCLUSIVE, reason "cancelled by
   user" (US3 scenario 2) - partial measurements retained.

Combined throughput uses the concurrent phase's wall-clock window
(start of first concurrent call to end of last), so overlapping
paths are credited correctly.

## Validation rules (summary)

- No measurement entry exists without a user-started run (FR-005).
- Export serialisation redacts every IP literal (hash with a
  per-run salt prefix recorded only as `redacted`); unknown fields
  are omitted, never zero-filled (FR-007, contract).
- A run with `state == RUNNING` has no verdict; a terminal run
  always has exactly one verdict (FR-004).
