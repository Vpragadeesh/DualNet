# DualNet

Native Kotlin Android downloader that increases download throughput by
using multiple networks (Wi-Fi + cellular) simultaneously. Downloads go
directly to the origin server in parallel HTTP Range chunks — no relay,
VPN, or server component exists or is planned.

The download engine design is inspired by Plexo
(<https://github.com/anmolkapil/plexo>, MIT © Anmol Kapil) —
concepts reimplemented in Kotlin, no code copied.

## Current state: real downloader

- `network-core` (`core.network`): validated-network registry with a
  live snapshot stream, hold/release acquisition, per-network clients.
- `download-engine` (`engine/`): range negotiation, chunk scheduling,
  manifest-based pause/resume, daily cellular cap, MediaStore publish
  to `Downloads/DualNet`; adaptive worker budget sized from the CPU count
  (a 1-core device runs 2 streams per network instead of 4).
  Scheduling is adaptive end to end: a `StreamGovernor` grows each
  network's stream count while per-stream throughput holds and backs off
  when the path saturates; blocks that fail on one path are requeued for
  another; a path that goes quiet while others progress is stall-refreshed
  (its in-flight calls are cancelled and its blocks requeued, without
  burning retry attempts); and when the queue drains, an idle path hedges
  the last in-flight blocks (duplicate fetch, first finisher wins).
- `torrent-engine` (`engine/TorrentEngine.kt`): `magnet:` links via
  jlibtorrent/libtorrent 2.x — swarm downloads with pause/resume, DHT/LSD
  peer discovery and HTTP-tracker fallback. BitTorrent is already parallel
  across peers, so Wi-Fi + cellular bonding applies to direct links only;
  torrents land as the torrent lays them out (may be many files).
- `download-app` (this app): Plexo-style mobile UI (combine hero,
  per-network rows, Networks/Settings tabs) backed by a `dataSync`
  foreground service (`DownloadService`).

Paste a direct link or a `magnet:` link, optionally allow cellular, tap
**Start download**. Links can also be shared into DualNet from a browser.
Completed direct downloads land in the public `Downloads/DualNet` folder
and can be shared from the app; torrents land in the app's Downloads folder
as the torrent lays them out. Specs/plans live in `specs/` (001 is retained
as historical verification record of the measurement phase).

## Build & run (wired adb)

Requirements: JDK 17, Android SDK (`ANDROID_HOME` or `local.properties`),
reference device POCO 25057PC09I on Android 16 via USB debugging.
Keep the device **unlocked** during installs (HyperOS cancels USB
installs while locked).

jlibtorrent is resolved from `libs/m2` first because `dl.frostwire.com` is
blocked on some networks. Populate that mirror once (63 MB, all ABIs; it is
git-ignored) before the first build that needs torrents:

```bash
./libs/fetch-jlibtorrent.sh      # mirrors the GitHub release AAR into libs/m2
```

```bash
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease   # signed release (see Signing below)
./gradlew :app:installDebug      # install to attached device
adb shell am start -n dev.dualnet/.MainActivity
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

## Signing

Release signing reads credentials from env vars
(`DUALNET_KEYSTORE_PASSWORD`, `DUALNET_KEY_PASSWORD`,
`DUALNET_KEYSTORE`, `DUALNET_KEY_ALIAS`), falling back to the local
password file under `~/.config/dualnet/` with the keystore at
`~/.android/dualnet-release.keystore`. **Back up both files** — losing
them means no update can ever be signed for this app identity again.

## Layout

- `app/src/main/java/dev/dualnet/core/` — network registry, per-network HTTP, speed formatting
- `app/src/main/java/dev/dualnet/engine/` — chunked download engine + manifest
- `app/src/main/java/dev/dualnet/service/` — foreground download service
- `app/src/main/java/dev/dualnet/ui/` — combine diagram view
- `specs/` — Spec Kit specs, plans, tasks, verification evidence
- `.specify/memory/constitution.md` — project principles
