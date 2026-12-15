# Capability Map: DualNet

Approved direction (Constitution v1.0.0, 2026-12-12). One spec per
module, in dependency order, each gated: specify -> plan -> tasks ->
implement. Module ids are stable and never renamed.

| Module id | Responsibility | Depends on | Spec |
|---|---|---|---|
| `network-probe` | Spike: verify simultaneous Wi-Fi + cellular on the POCO, with evidence and a PASS/FAIL/INCONCLUSIVE verdict | — | `001-network-probe` (draft) |
| `network-core` | Reusable network registry: validated/metered state, per-network client construction, network change events | `network-probe` (findings) | `specs/002-network-core` (draft) |
| `download-engine` | Plexo-inspired engine (concepts ported, MIT): Range probe + fallback, shared chunk queue, adaptive streams, gated hedges, persisted resume | `network-core` | `specs/003-download-engine` |
| `download-app` | Queue UI, foreground service, live per-network speeds, limits/schedules | `download-engine` | this app module |
| `torrent-engine` | BitTorrent as a second backend: `magnet:` links, swarm download, pause/resume, peer discovery | `download-engine` (shares `DownloadBackend`, service and progress model) | `specs/005-torrent-downloads` |

Build order: `network-probe` -> `network-core` -> `download-engine` ->
`download-app`.

Removed 2026-12-12 (Constitution v2.0.0, user decision): VPN bonding and
its multipath server are permanently out of scope. A relay detour
reduces download speed; DualNet connects directly to origin servers.

Amended 2026-12-15 (user decision): BitTorrent (`magnet:` links) was
listed as a permanent non-goal and is now an approved second backend
(`torrent-engine`, spec 005). Everything else above still holds — no
relay, no DualNet-operated server, no accounts, no VPN.
