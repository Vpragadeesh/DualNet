# Verification Summary: 001-network-probe

Evidence recorded by implementation runs (quickstart.md scenarios).
Exports live in `verification/` alongside this file.

## Device preconditions observed

- Reference device POCO 25057PC09I (`spring`), Android 16/SDK 36,
  HyperOS V816, wired adb serial 154e234e.
- Wi-Fi radio state at recon: OFF; residual local-only Wi-Fi network
  with no INTERNET capability/route/DNS. Cellular (Jio NR) is the
  only validated internet path in that state.
- Consequence: SC-001/SC-003 (internet Wi-Fi + cellular) require the
  user to join a known internet Wi-Fi first. Runs attempted without
  it are SC-002 fixtures, not failures of the probe.

## Scenario outcomes

| Scenario | Outcome | Evidence |
|---|---|---|
| SC-001 combined on internet Wi-Fi + cellular | BLOCKED — precondition (internet Wi-Fi) not present | — |
| SC-002a Wi-Fi off | DONE (variant): Wi-Fi radio off, but residual `wlan2` agent still enumerated, so verdict was FAIL "WIFI present but not internet-capable" (not "absent" — pure-absent variant not isolated). Cellular alone: 52,428,800 B in 2,513 ms (~167 Mbps, rmnet_data2). Concurrent phase correctly skipped (peer absent). | verification/sc002a.* |
| SC-002b Wi-Fi without egress | DONE in effect: the residual wlan2 (internet=false, validated=true, no DNS/route) produced the distinct not-internet-capable FAIL, separate from absent. A user-joined no-egress AP run would strengthen this; not redone. | verification/sc002a.* |
| SC-002c saturated/blocked endpoint | BLOCKED — endpoint is hard-coded; needs debug override or network-level block | unit: VerdictEvaluatorFailureTest error case |
| SC-003 repeatability | BLOCKED — same precondition as SC-001 | — |
| SC-004 idle + cancel latency | DONE: 60 s idle = 0 DualNetProbe log lines (no traffic); cancel during Wi-Fi acquire -> verdict log 2.2 s after cancel tap (<= 3 s); cancelled report retained, cellular bytes = 0 (cancelled before cellular phase) | verification/sc004.* |
| SC-005 no PASS without distinct-path evidence | Unit-verified (VerdictEvaluatorTest shared-handle case); device FAIL reports contain no PASS | verification/*.json |

## Gate results

- Unit tests: PASS — 20 tests, 0 failures (VerdictEvaluator 4,
  VerdictEvaluatorFailure 5, ReportExporter 3, ProbeAccounting 3,
  SpeedFormat 5)
- Mobile Plexo UI (post-spec redesign): graphite panel, teal Wi-Fi /
  amber cellular, combine-diagram hero, adaptive speed units
  (B/s -> KB/s -> MB/s -> GB/s), Download/Networks/Settings tabs.
  Verified live on device incl. a full run rendering 127.3 MB/s
  cellular-alone with FAIL verdict banner. Screenshots:
  verification/ui-download.png, ui-networks.png, ui-settings.png,
  ui-after-run.png. Probe logic unchanged beneath the UI.
- Instrumented: NOT RUN — 0 tests executed. Root cause found during
  release signing: HyperOS auto-cancels USB installs while the device
  is LOCKED (`INSTALL_FAILED_USER_RESTRICTED`); installs succeed only
  in the immediate unlocked window (proven twice with the signed
  release APK). Even unlocked + stay-awake, the *test* APK install
  remained restricted (likely also needs Developer options ->
  "USB debugging (Security settings)"). Unblock: enable both
  toggles, unlock phone, rerun
  `./gradlew :app:connectedDebugAndroidTest` promptly. Tests assemble
  (`assembleDebugAndroidTest` succeeds); T015 test code exists.
  Manual device runs above cover the same inventory/binding paths.
- Lint: PASS — `./gradlew :app:lintDebug` BUILD SUCCESSFUL
  (report: app/build/reports/lint-results-debug.html)
- Export hygiene (FR-007): PASS — zero IPv4/IPv6 literals in
  verification/*.json|txt; JSON dnsServers redacted (T024 scan)

## Deviations from plan/tasks

- compileSdk 37 (targetSdk 36): okhttp-android 5.5.1 AAR requires
  compile against API 37+; local SDK provides android-37.0.
- Wrapper bootstrapped in a temp project: AGP 9.5.3 refuses to
  configure under Gradle 9.4.1 (requires >= 9.6.0), so the 9.4.1
  binary could not run `wrapper` inside this repo directly.
- Analyze B1: verdict rule 2 (resource saturation) implemented
  narrowly as ERROR -> INCONCLUSIVE; no saturation tolerance was
  defined, so none was invented.
- Analyze C1: private-DNS server name captured in snapshot/export
  (`NetworkSnapshotEntry.privateDnsServerName`).
- Analyze C2: per-phase checkpoint exports written during a run
  (partial data survives process death after each phase; in-flight
  phase data is not checkpointed).
- T014/T018 tests were written after the corresponding US1
  implementation already existed in `VerdictEvaluator`/`ProbeRun`;
  they serve as regression tests (recorded here for honesty).
