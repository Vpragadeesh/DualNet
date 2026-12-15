# Implementation Plan: Download Engine (003)

**Spec**: spec.md · **Design**: docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md
**Constitution**: v2.0.0 (Direct-Origin Only; per-network binding; cellular consent)

## Architecture
UI-free engine on network-core: per-network Range probe → agreement →
chunk plan → per-network worker threads pulling a shared block queue →
positional writes to staging file → manifest after each block →
verify + rename publish. Progress via ticker thread snapshots.

## Files
- Create `engine/ChunkPlan.kt` — pure block math (JVM-tested)
- Create `engine/DownloadManifest.kt` — pure manifest line format (JVM-tested)
- Create `engine/DownloadEngine.kt` — probe/plan/workers/resume/publish (Android)
- Create `engine/DownloadProgress.kt` — progress/result data types
- Test `app/src/test/.../engine/ChunkPlanTest.kt`, `DownloadManifestTest.kt`

## Global Constraints
- Streams/network fixed 4 in v1 engine (design adaptive doubling deferred
  to 004 tuning; ceiling argument: memory + server limits on mobile).
- Block retries: 3/block, backoff 500ms·2^n (cap 5s), Retry-After honored ≤5s.
- Daily cellular cap 1 GB all-bytes persisted in engine prefs file
  (`cellular-usage.properties`: date=bytes) — simple, no Room in v1.
- Hedge/duplicate fetching NOT in v1 engine (design tier-2 deferred);
  refresh = block retry on a fresh call, which the retry loop provides.

## Review Focus
1. Mixing ranges from disagreeing replicas → per-network probe agreement excludes mismatches.
2. Resume corruption (holes in sparse staging read as zeros) → only manifest-completed blocks trusted; size+sample policy.
3. Worker write races → FileChannel positional writes only; manifest writes synchronized.
4. Cancel/pause leaving orphan calls → active-call set cancelled on stop.
5. Content-Length lies / short reads → block byte-count verified per block before marking complete.
