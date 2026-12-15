# Verification Summary: 002-network-core (+ 003 conversion fast-track)

## Gates

- Unit tests: PASS — 32 tests, 0 failures (20 pre-existing probe/
  exporter/evaluator/format tests unchanged in assertions + 5
  SnapshotMapping + 4 ChunkPlan + 3 DownloadManifest).
- Lint: PASS (`:app:lintDebug`).
- Instrumented (connected): NOT RUN (0 tests) — test-APK install
  remains `INSTALL_FAILED_USER_RESTRICTED` even unlocked + stay-awake;
  likely needs Developer options "USB debugging (Security settings)".
  Tests assemble. Manual device runs below cover the same paths.
- Signed release reinstall: PASS — `app-release.apk` rebuilt with
  local signing (env/file password outside repo), signature verified,
  installed while device unlocked, launches (pid confirmed).

## Device download evidence (003 engine, debug build)

- URL: https://proof.ovh.net/files/10Mb.dat (10,485,760 bytes),
  cellular switch ON, Wi-Fi radio off.
- Result: COMPLETE, 10/10 chunks, file SHA-256
  e5b844cc57f57094ea4585e235f36c78c1cd222262bb89d53c94dcb4d6b3e55d
  — identical to host-downloaded reference.
- Attribution credited BOTH transports: Wi-Fi (wlan2) 6.3 MB / 60%,
  Cellular 4.2 MB / 40%. Caveat: wlan2 here is the residual/hotspot
  interface, not a verified internet station Wi-Fi, and no alone
  baselines were measured in this run — so this is encouraging
  dual-path evidence, NOT the formal SC-001 PASS (still requires an
  internet-Wi-Fi run with alone baselines).
- Screenshots: ../001-network-probe/verification/ui-download-complete.png,
  ui-download-complete-scrolled.png, ui-release-final.png.

## Open items

- T018 (002): connected tests blocked as above.
- T019 (002): post-extraction probe-runner device regression not
  rerun as a probe (UI converted to downloader; registry paths were
  exercised by the engine download run instead).
- T007 (003): pause/resume device spot-check not yet driven
  (manifest logic unit-tested; pause path code-reviewed).
- SC-001 formal PASS: join internet Wi-Fi, run probe/download,
  compare combined vs alone baselines.
