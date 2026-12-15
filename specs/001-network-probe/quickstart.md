# Quickstart: 001-network-probe validation runs

Runnable scenarios proving spec.md SC-001..SC-005 on the reference
device. Implementation details (file layout, pins) live in plan.md
and research.md; commands here assume the tasks phase has produced
the Gradle wrapper project.

## Prerequisites

- POCO 25057PC09I on wired adb: `adb devices -l` shows `device`
  state, transport `usb`. adb RSA authorisation expires weekly on
  this device - re-approve the prompt if the device shows
  `unauthorized`.
- **Wi-Fi joined to a network with working internet egress** and
  cellular data available. (Pre-spec observed state - Wi-Fi off,
  local-only residual Wi-Fi, cellular-only internet - is itself the
  SC-002a/b fixture, not a valid SC-001 setup.)
- Keep the probe Activity in foreground during runs; on HyperOS,
  lock the app in recents and set battery to "No restrictions" if a
  run is killed (recorded as an ERROR/incomplete run, per spec edge
  cases - that is data, not a test-harness bug).
- Endpoint precheck from the dev machine (pick/record candidate):
  `curl -sI 'https://speed.cloudflare.com/__down?bytes=1048576'`
  must return 200 with a body of the requested size; two parallel
  curls must both complete. If this fails, use the fallback
  candidate recorded in research R5 and note it in the run report.

## Build & install

```bash
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:assembleDebug
./gradlew :app:installDebug        # approve "install via USB" on device if prompted
adb shell am start -n dev.dualnet/.MainActivity
adb logcat -s DualNetProbe         # optional live phase log
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest   # instrumented, device attached
```

## Scenario runs (each: start run from UI, wait for verdict, export report)

| # | Setup | Expected (spec) |
|---|---|---|
| SC-001 | Internet Wi-Fi + cellular both on | Alone + concurrent measurements complete; one verdict; total < 5 min |
| SC-002a | Wi-Fi off, cellular on | FAIL or INCONCLUSIVE naming missing Wi-Fi; no combined claim |
| SC-002b | Wi-Fi associated to a no-egress network (e.g. current residual wlan2 state) | Wi-Fi classified not-internet-capable, distinct from absent |
| SC-002c | Endpoint throttled/blocked (e.g. bogus endpoint temporarily configured in a debug build) | INCONCLUSIVE with resource error, no crash |
| SC-003 | Repeat SC-001 unchanged | Same verdict; combined throughput within 25% |
| SC-004 | Idle 60 s, then cancel a run at ~5 s | No traffic before start; transfer stops ≤3 s after cancel; cellular bytes shown |
| SC-005 | Inspect SC-002 reports | No PASS without distinct-path evidence (`evidenceKind` != NONE and concurrent handles differ) |

## Export check (FR-006/FR-007)

- Share/copy the report from the UI; confirm it contains verdict +
  reason, per-path bytes/throughput, both alone modes and the
  concurrent mode, and `estimatedCellularBytes`.
- Confirm no full IP address appears anywhere in the exported text
  (`dnsServers` redacted); interface names and network handles are
  expected and are not addresses.

## Troubleshooting

- `unauthorized` in `adb devices` -> approve RSA prompt on phone;
  the 7-day authorisation may have expired.
- Run killed mid-phase -> check HyperOS battery/autostart settings
  above; the partial run must survive as a CANCELLED/ERROR report.
- Cellular phase times out while Wi-Fi is default -> expected
  candidate cause is the cellular request not being held; the
  report's `onUnavailable` reason is the evidence to attach to the
  `network-core` spec, not a probe PASS/FAIL.
- INCONCLUSIVE on every run -> endpoint problem first (precheck
  above), link problem second; do not tune the PASS margin (>1.0x,
  user decision Q3=C) to force a PASS.
