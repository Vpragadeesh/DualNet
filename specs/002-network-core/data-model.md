# Data Model: 002-network-core

Entities are the 001 snapshot types, now owned by core. No persistence
in this module: snapshots are live views of system state.

## NetworkSnapshotEntry (moved from probe, fields unchanged)

| Field | Type | Rules |
|---|---|---|
| `networkHandle` | Long | Identity within a run/process lifetime; deduplication key (last facts win) |
| `transport` | Enum (WIFI/CELLULAR/OTHER) | Primary transport: WIFI > CELLULAR for direct networks; VPN-tunnel networks are OTHER |
| `transports` | List\<Transport\> | All direct transports present (WIFI/CELLULAR); empty→[OTHER] |
| `internetCapable` | Boolean | NET_CAPABILITY_INTERNET present |
| `validated` | Boolean | NET_CAPABILITY_VALIDATED present (observed, never requested) |
| `metered` | Boolean | Absence of NET_CAPABILITY_NOT_METERED (there is no METERED capability) |
| `interfaceName` | String? | LinkProperties interface; null if unavailable |
| `dnsServers` | List\<String\> | LinkProperties DNS host addresses; internal only — exports redact (001 FR-007) |
| `privateDnsServerName` | String? | Private-DNS hostname or null (API 28+; null below) |
| `isVpn` | Boolean | TRANSPORT_VPN present; such entries are inventoried, never acquired as Wi-Fi/cellular |

Pure mapping (R4): entry derivation from primitive facts is a pure
function; primary-transport and dedup rules above are its contract.

## HeldNetwork

| Field / state | Rules |
|---|---|
| `network` | The acquired `android.net.Network` |
| `handle` (derived) | `network.handleId()` (API 31+ handle, identity fallback below) |
| State: HELD → RELEASED | `close()` transitions once (atomic); further closes are no-ops (FR-003) |
| Fast-path hold | No outstanding request; close is a no-op release |
| Request hold | Owns one `requestNetwork` callback; close unregisters it |

## Registry snapshot flow

- Value: `List<NetworkSnapshotEntry>`, deduplicated by
  `networkHandle` (last facts win), conflated — slow collectors skip
  intermediate values, never receive stale-after-newer ordering.
- Initial value: built from current system networks at construction
  (never assumed empty).
- Updates: available/lost/capabilities/link-properties callbacks
  recompute the affected entry (or remove on lost) and emit.
- Terminal: `close()` unregisters the callback; flow value freezes
  at last snapshot. Calling `awaitValidated` after close returns
  only via the fast path if still validated, else null — plan phase
  decides exact post-close semantics; spec requires no crash/leak.

## ConnectionRecord (moved, unchanged)

| Field | Rules |
|---|---|
| `networkHandle` | `handleId()` of the bound network |
| `localAddress` | Socket local address host string after connect, null before |
| `localInterface` | Interface owning local address per that network's LinkProperties, null if unresolvable |

## Validation rules (summary)

- Snapshot never contains two entries with the same handle.
- `awaitValidated` returns non-null only for internet-capable +
  validated networks; VPN tunnels excluded (FR-006).
- Acquiring OTHER is unsupported by design (returns null immediately):
  core acquires Wi-Fi/cellular only.
