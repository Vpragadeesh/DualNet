# Tasks: Download Engine (003, fast-tracked)

- [X] T001 [P] ChunkPlan pure math + tests in `engine/ChunkPlan.kt` / `ChunkPlanTest.kt` (block size clamp, exact coverage)
- [X] T002 [P] DownloadManifest line format + tests in `engine/DownloadManifest.kt` / `DownloadManifestTest.kt` (round-trip, malformed -> null)
- [X] T003 DownloadProgress + DownloadEngine probe/agreement/fallback logic in `engine/DownloadEngine.kt`
- [X] T004 Worker pool, block download+positional write, manifest-per-block, pause/cancel/resume in `DownloadEngine.kt`
- [X] T005 Publish verify (size, fsync, rename) + cellular daily cap accounting in `DownloadEngine.kt`
- [X] T006 Unit tests green; lint green
- [ ] T007 Device test: 10 MB public file via cellular (Wi-Fi off), sha256 vs host; pause/resume spot-check
