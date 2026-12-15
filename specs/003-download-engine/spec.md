# Feature Specification: Download Engine (Bonded File Transfer)

**Feature Branch**: `003-download-engine`
**Created**: 2026-12-12 (fast-tracked by user direction "convert to the
real downloader" — SC-001 combined PASS remains scheduled verification
on internet Wi-Fi; single-network fallback is fully functional meanwhile)
**Status**: Draft (fast-track)

## User Stories

### US1 - Download a file split across both networks (P1)
As the owner, I paste a direct/redirecting HTTP(S) URL, allow cellular
in the UI, and start; the file downloads in parallel chunks over
validated Wi-Fi and/or cellular, faster network doing more chunks.
Independent test: 10 MB public test file completes byte-identical.

### US2 - Pause, resume, honest fallback (P1)
Pause mid-download, restart the app, resume — progress retained via
manifest, content changes detected (size/validator/sample-compare)
restart cleanly instead of corrupting. Non-Range servers fall back to
single-stream; a network disappearing mid-download loses its blocks
to requeue (blocks are re-fetchable), other network continues.

### US3 - Consent and caps enforced by the engine (P2)
Cellular joins only when the request allows it; daily cap (default
1 GB, all bytes incl. retries/probes) stops cellular admission at the
cap while Wi-Fi continues; hedging duplicates on cellular only with
separate opt-in (default off).

## Functional Requirements

- FR-001 Per-network ranged-GET probe (0-1023); agreement on total +
  ETag/Last-Modified required to mix chunks; mismatching networks excluded.
- FR-002 Chunk plan 1-8 MiB blocks; shared queue; streams per network
  bound via core clients; positional writes to staging file.
- FR-003 Manifest persistence after every completed block (url, total,
  etag, blockSize, completed bitmap); resume per design-doc policy.
- FR-004 Pause stops workers preserving manifest; cancel discards staging+manifest.
- FR-005 Progress events: state, bytes/total, per-transport bytes+speed,
  combined speed, completed/total blocks — at ~2 Hz without blocking workers.
- FR-006 Publish only on size(+digest when supplied) verification: fsync + rename.
- FR-007 No process-wide binding, no settings changes, no relay/server ever.

## Success Criteria

- SC-001 10 MB test file downloads byte-identical (sha256) via engine on device.
- SC-002 Pause at ~50% then resume completes byte-identical; kill-resume
  (process death) resumes from manifest, not from zero.
- SC-003 With Wi-Fi internet available and cellular allowed, concurrent
  phase credits bytes to BOTH transports; with Wi-Fi off, cellular-only
  completes (fallback) and verdict/UI states single-network honestly.
- SC-004 Unit tests: chunk plan coverage, manifest round-trip/malformed,
  block-size clamping — green without device.

## Out of scope

Queue orchestration/multiple simultaneous downloads (004), foreground
service (004), torrents/usenet/browser capture, VPN/relay (permanent),
adaptive stream doubling/hedging refinements beyond fixed streams +
retry policy in v1 engine (documented constants in design doc remain
the tuning reference).
