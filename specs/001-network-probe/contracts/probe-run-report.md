# Contract: Probe Run Report (exported JSON)

The shareable evidence artifact of a probe run (FR-006/FR-007).
Version 1. Human-readable text rendering is derived from this JSON;
it carries no fields that JSON lacks.

## Schema

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "uuid",
    "startedAt": "2026-12-12T12:00:00Z",
    "finishedAt": "2026-12-12T12:01:30Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "COMPLETE",
    "estimatedCellularBytes": 104857600,
    "evidenceKind": "LOCAL_PATH",
    "verdict": { "outcome": "PASS", "reason": "combined 1.34x faster single path; distinct local interfaces wlan0/rmnet_data2" }
  },
  "networks": [
    {
      "networkHandle": 103,
      "transport": "CELLULAR",
      "transports": ["CELLULAR"],
      "internetCapable": true,
      "validated": true,
      "metered": false,
      "interfaceName": "rmnet_data2",
      "dnsServers": ["REDACTED"],
      "isVpn": false
    }
  ],
  "measurements": [
    {
      "mode": "ALONE",
      "transport": "CELLULAR",
      "networkHandle": 103,
      "localInterface": "rmnet_data2",
      "bytesTransferred": 52428800,
      "durationMs": 8200,
      "avgThroughputBps": 51118114,
      "status": "CAPPED_BYTES",
      "error": null
    }
  ],
  "endpoint": { "url": "https://speed.cloudflare.com/__down?bytes=…", "kind": "PUBLIC" }
}
```

## Rules

- `reportVersion` MUST be present; consumers ignore unknown fields.
- Every IP literal (dnsServers, any address fields) MUST be the
  string `"REDACTED"` in exports (FR-007). On-device raw files are
  not exports.
- `measurements` MUST contain one entry per attempted phase;
  unattempted phases appear as `status: "ERROR"` with `error`
  naming the cause (e.g. `"network absent"`), never omitted
  silently (data-model rules).
- `verdict.outcome` is one of `PASS` | `FAIL` | `INCONCLUSIVE`;
  `reason` is always present and human-readable (FR-004).
- `estimatedCellularBytes` is present on cancelled runs too
  (FR-005).
- Timestamps are ISO-8601 UTC. Throughput is bits/second average
  over the measurement window.

## Internal interface contract (Kotlin, plan-level)

Implemented by `:app` probe packages; signatures are the contract
tasks must keep stable (bodies are implementation-phase work):

- `NetworkInventory.snapshot(): List<NetworkSnapshotEntry>` -
  one-shot inventory of currently available networks (FR-001).
- `NetworkInventory.awaitTransport(Transport, timeoutMs): Network?` -
  returns a validated network for the transport or null on timeout;
  backed by `requestNetwork` for CELLULAR, callback cache for WIFI.
- `ProbeRunner.run(transportPlan, budgets, onProgress): ProbeRun` -
  executes alone + concurrent phases, honours cancellation via
  `Call.cancel()`, always unregisters callbacks/requests.
- `VerdictEvaluator.evaluate(run): Verdict` - pure function
  implementing data-model derivation rules; unit-tested (R10).
- `ReportExporter.toJson(run): String` / `toText(run): String` -
  export rendering with FR-007 redaction applied in one place.
