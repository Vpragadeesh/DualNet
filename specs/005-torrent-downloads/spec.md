# 005 — Torrent downloads (`magnet:` links)

**Status**: implemented (first pass), device verification blocked by network
**Approved**: 2026-12-15, owner decision — BitTorrent leaves the permanent
non-goal list (see `specs/capability-map.md`, design doc amendment)
**Depends on**: `download-engine` (`DownloadBackend`, service, progress model)

## Why

The app exists to download *any* file fast. Direct HTTP(S) links are covered
by the chunked engine; most large files are distributed as torrents, so a
`magnet:` link must work in the same app, with the same Start/Pause/Discard
controls and the same live notification.

## Scope

In:
- `magnet:` URIs (v1 hex and base32 btih), with metadata fetched from peers.
- Peer discovery that works on restricted networks: DHT + LSD enabled,
  plus well-known HTTP trackers appended when a magnet ships only `udp://`
  trackers.
- Same progress pipeline as direct downloads: PROBING → DOWNLOADING →
  PAUSED / COMPLETE / FAILED / CANCELLED, at 2 Hz.
- Pause keeps data on disk; resuming re-adds the magnet so libtorrent
  re-checks existing pieces instead of re-downloading.

Out (this pass):
- `.torrent` files (only magnet links are accepted).
- Seeding (the torrent is paused once complete).
- Per-file selection and multi-file MediaStore publishing: torrents land in
  the app's Downloads folder as the torrent lays them out.
- Bonding torrent traffic across Wi-Fi + cellular. libtorrent binds its own
  sockets; the swarm already parallelises across peers, so it saturates the
  active path instead. Direct links remain the bonded path.

## Behaviour and contracts

- Backend selection: `url.startsWith("magnet:")` → `TorrentEngine`, else
  `DownloadEngine`. Both implement `DownloadBackend` (pause/cancel/discard).
- Progress: `DownloadProgress` carries swarm bytes with an empty
  `bytesByTransport` (traffic is not attributable to one radio); the UI shows
  "TORRENT LIVE" / "BITTORRENT SWARM" instead of the per-network rows.
- Failure modes surfaced to the UI: missing btih, no destination folder,
  native library load failure, and "no peers" staying on PROBING (the engine
  logs state/peers/dht every 10 s for diagnosis).
- Legal/consent: torrents are user-supplied content; DualNet adds no index,
  search, or hosted catalogue, and never seeds.

## Verification

Unit-tested (JVM): magnet parsing (hex, base32, invalid), HTTP-tracker
augmentation idempotency, non-magnet pass-through.

Device (POCO 25057PC09I): **partially verified** — native libtorrent loads,
the magnet is parsed and added, the session reaches DOWNLOADING_METADATA.
Actual peer discovery and transfer could not be verified because the test
network blocks tracker hosts (HTTP 403 block page) and filters UDP, and
mobile data was disabled. Re-verify on an unrestricted network: metadata
arrival, piece download, pause/resume, completion.
