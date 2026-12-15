# Quickstart: 002-network-core validation

Proves spec.md SC-001..SC-005. Assumes the tasks-phase implementation
exists. Device must be **unlocked** for installs (HyperOS cancels
USB installs while locked — learned in 001).

## Build & test gates

```bash
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:testDebugUnitTest      # 20 existing + new pure-mapping tests, all green
./gradlew :app:lintDebug              # pass
./gradlew :app:assembleDebug          # builds
# Instrumented (device unlocked, wired adb; enable Developer options ->
# "Install via USB" + "USB debugging (Security settings)" if prompted):
./gradlew :app:connectedDebugAndroidTest
```

## Device validation runs

Precondition: wired adb, device unlocked. Probe regression run
(SC-004) works in the current Wi-Fi-off state; SC-001 snapshot
compare and SC-002 acquisition need cellular validated (already our
device's state) — run them back-to-back within the same minute.

1. **Snapshot parity (SC-001)**: launch probe, note Networks tab;
   read registry snapshot via the same screen after extraction —
   transports/interfaces/internet/validated must match entry-for-entry.
2. **Acquisition (SC-002)**: Wi-Fi off → cellular acquire returns
   held validated network well within 15 s; Wi-Fi acquire times out
   unavailable; cancel-in-flight returns promptly (<2 s).
3. **Hold/release (SC-005)**: instrumented dual-hold/double-close
   tests pass; no leaked registration (second acquire cycle identical).
4. **Probe regression (SC-004)**: run the probe (cellular spend up to
   ~50 MB in this fixture — user starts it from the UI): verdict
   FAIL "WIFI present but not internet-capable", cellular-alone OK,
   same shapes as 001 verification reports.
5. **Signed release check**: rebuild signed release and reinstall
   (same signature as installed release) to confirm extraction did
   not break the release identity:
   `export DUALNET_KEYSTORE_PASSWORD=$(cat ~/.config/dualnet/release-password.txt)`
   `./gradlew :app:assembleRelease` then `adb install -r app/build/outputs/apk/release/app-release.apk`
   while the device is unlocked.

## Troubleshooting

- `INSTALL_FAILED_USER_RESTRICTED` -> device locked; unlock and
  retry immediately (see 001 verification-summary root-cause note).
- Connected tests run 0 tests -> test APK install blocked; enable
  the two Developer-options toggles above, unlock, rerun. Record
  as blocked (not passed) if still 0.
- Snapshot mismatch vs probe -> diff by handle: transport/interface/
  internet/validated per entry; duplicate handles indicate the dedup
  path regressed (see Review Focus in plan.md).
