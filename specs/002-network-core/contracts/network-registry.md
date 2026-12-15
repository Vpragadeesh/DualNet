# Contract: Network Registry + Per-Network HTTP (002)

Internal API contract consumers (probe now, download-engine next)
compile against. Signatures are fixed by this plan; bodies are
implementation-phase work.

## NetworkRegistry (`dev.dualnet.core.network`)

```kotlin
class NetworkRegistry(context: Context) : Closeable {
    /** Live, conflated, deduplicated snapshot stream (FR-004). */
    val networks: StateFlow<List<NetworkSnapshotEntry>>

    /** Synchronous current snapshot; never blocks, never throws. */
    fun snapshot(): List<NetworkSnapshotEntry>

    /**
     * Return a held validated+internet network for [transport], or
     * null on timeout. Cancellation of the calling coroutine cancels
     * the wait and unregisters the temporary request (FR-002).
     * Fast path: already-validated network -> no-op-release hold.
     */
    suspend fun awaitValidated(
        transport: Transport,
        timeoutMs: Long,
    ): HeldNetwork?

    /** (InetAddress) -> owning interface name on [network], or null. */
    fun interfaceResolver(network: Network): (InetAddress) -> String?

    /** Unregister the system callback; idempotent. */
    override fun close()
}

class HeldNetwork(val network: Network) : Closeable {
    /** Idempotent: unregisters the owned request exactly once (FR-003). */
    override fun close()
}
```

Rules:
- `Transport.OTHER` acquisition returns null immediately.
- VPN-tunnel networks are never returned by `awaitValidated`.
- `close()` on the registry does not force-close outstanding holds;
  holders own their releases.

## Pure mapping (`dev.dualnet.core.network`, JVM-testable)

```kotlin
// Primary transport + flags derivation from primitive facts (FR-008).
fun snapshotEntryFromFacts(
    handle: Long,
    hasWifi: Boolean,
    hasCellular: Boolean,
    isVpn: Boolean,
    internetCapable: Boolean,
    validated: Boolean,
    notMetered: Boolean,
    interfaceName: String?,
    dnsServers: List<String>,
    privateDnsServerName: String?,
): NetworkSnapshotEntry

/** One entry per handle; last occurrence wins. */
fun deduplicateByHandle(entries: List<NetworkSnapshotEntry>): List<NetworkSnapshotEntry>
```

## Per-network HTTP (`dev.dualnet.core.http`, moved unchanged in behaviour)

```kotlin
fun Network.handleId(): Long  // API31+ networkHandle, identityHashCode below

data class ConnectionRecord(
    val networkHandle: Long,
    val localAddress: String?,
    val localInterface: String?,
)

class PerNetworkDns(private val network: Network) : Dns {
    override fun lookup(hostname: String): List<InetAddress>
}

object PerNetworkClientFactory {
    fun clientFor(
        network: Network,
        records: ConcurrentLinkedQueue<ConnectionRecord>,
        resolveInterface: (InetAddress) -> String?,
    ): OkHttpClient
}
```

Guarantees (FR-004/005 of 001, FR-006 here): DNS only via the bound
network, sockets bound before connect, `Proxy.NO_PROXY`, fresh
`ConnectionPool` per client, never `bindProcessToNetwork`.

## SpeedFormat (`dev.dualnet.core.format`, moved unchanged)

```kotlin
object SpeedFormat {
    fun parts(bps: Long): Pair<String, String>  // (value, unit) B/s|KB/s|MB/s|GB/s
    fun format(bps: Long): String               // "166.9 MB/s"
}
```

## Probe migration contract

- `ProbeRunner.run()` keeps its blocking signature and semantics;
  internally `runBlocking`, one registry per run, closed in finally.
- `NetworkInventory` class is deleted; no alias shim.
- Report JSON/text shapes unchanged (001 contract); `isVpn` field
  retained in snapshot entries and exports.
