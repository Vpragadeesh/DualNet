package dev.dualnet.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.NetworkSpecifier
import android.net.TelephonyNetworkSpecifier
import android.os.Build
import android.telephony.SubscriptionManager
import dev.dualnet.core.http.handleId
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import java.io.Closeable
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * A validated network held by one consumer. [close] unregisters the
 * owned request exactly once; fast-path holds own no request.
 */
class HeldNetwork(
    val network: Network,
    private val onRelease: () -> Unit = {},
) : Closeable {
    private val released = AtomicBoolean(false)

    override fun close() {
        if (released.compareAndSet(false, true)) {
            runCatching { onRelease() }
        }
    }
}

/**
 * Reusable network registry (002): live deduplicated snapshot stream,
 * validated-network acquisition with hold/release, per-network DNS /
 * interface evidence.
 *
 * VALIDATED is a mutable capability: observed in callbacks, never put
 * in a NetworkRequest. Metered = absence of NOT_METERED.
 */
class NetworkRegistry(context: Context) : Closeable {

    private val appContext = context.applicationContext
    private val cm: ConnectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _networks = MutableStateFlow<List<NetworkSnapshotEntry>>(emptyList())

    /** Live snapshot stream (conflated, deduplicated by handle). */
    val networks: StateFlow<List<NetworkSnapshotEntry>> = _networks.asStateFlow()

    private val closed = AtomicBoolean(false)

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = refresh()
        override fun onLost(network: Network) = refresh()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refresh()
        override fun onLinkPropertiesChanged(network: Network, lp: LinkProperties) = refresh()
    }

    init {
        _networks.value = currentSnapshot()
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
            .build()
        cm.registerNetworkCallback(request, callback)
    }

    /** Synchronous current snapshot, deduplicated by handle. */
    fun snapshot(): List<NetworkSnapshotEntry> = currentSnapshot()

    @Suppress("DEPRECATION")
    private fun currentSnapshot(): List<NetworkSnapshotEntry> =
        deduplicateByHandle(cm.allNetworks.mapNotNull { entryFor(it) })

    private fun refresh() {
        if (!closed.get()) {
            _networks.value = currentSnapshot()
        }
    }

    fun entryFor(network: Network): NetworkSnapshotEntry? {
        val caps = cm.getNetworkCapabilities(network) ?: return null
        val lp = cm.getLinkProperties(network)
        return snapshotEntryFromFacts(
            handle = network.handleId(),
            hasWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI),
            hasCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR),
            isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN),
            internetCapable = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
            validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
            notMetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
            interfaceName = lp?.interfaceName,
            dnsServers = lp?.dnsServers?.mapNotNull { it.hostAddress } ?: emptyList(),
            privateDnsServerName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lp?.privateDnsServerName
            } else {
                null
            },
        )
    }

    private fun isUsableDirect(caps: NetworkCapabilities, transportType: Int): Boolean =
        caps.hasTransport(transportType) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_RESTRICTED) &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.P ||
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)) &&
            !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)

    @Suppress("DEPRECATION")
    fun findValidated(transport: Transport): Network? {
        val type = transportTypeFor(transport) ?: return null
        return cm.allNetworks.firstOrNull { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@firstOrNull false
            isUsableDirect(caps, type) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
    }

    private fun transportTypeFor(transport: Transport): Int? = when (transport) {
        Transport.WIFI -> NetworkCapabilities.TRANSPORT_WIFI
        Transport.CELLULAR -> NetworkCapabilities.TRANSPORT_CELLULAR
        Transport.OTHER -> null
    }

    /**
     * Specifier forcing the default-data subscription's cellular network
     * (BUG-17): without it, a plain CELLULAR request may never be delivered
     * while Wi-Fi is connected+validated on this device.
     */
    private fun cellularSpecifier(): NetworkSpecifier? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return try {
            val subId = SubscriptionManager.getDefaultDataSubscriptionId()
            if (subId == SubscriptionManager.INVALID_SUBSCRIPTION_ID) return null
            android.util.Log.i("DualNetEngine", "cellularSpecifier defaultDataSubId=$subId")
            TelephonyNetworkSpecifier.Builder().setSubscriptionId(subId).build()
        } catch (e: Exception) {
            android.util.Log.i("DualNetEngine", "cellularSpecifier failed: ${e.message}")
            null
        }
    }

    /** Any connected (INTERNET-capable) direct network for [transport], validated preferred. */
    @Suppress("DEPRECATION")
    fun findConnected(transport: Transport): Network? {
        val type = transportTypeFor(transport) ?: return null
        val candidates = cm.allNetworks.filter { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@filter false
            isUsableDirect(caps, type)
        }
        return candidates.firstOrNull {
            cm.getNetworkCapabilities(it)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        } ?: candidates.firstOrNull()
    }

    /**
     * Keep a secondary network (e.g. cellular while Wi-Fi is default) from being
     * torn down by ConnectivityManager's linger timer mid-download: a fast-path
     * hit in [allNetworks] otherwise has no active NetworkRequest holding it up.
     */
    private fun holdFastPath(network: Network, transport: Transport): HeldNetwork {
        if (transport != Transport.CELLULAR) return HeldNetwork(network)
        val request = keepCellularAvailable()
        return HeldNetwork(network) { request.close() }
    }

    /** Keep requesting the data SIM across handovers, independently of any one network handle. */
    internal fun keepCellularAvailable(): Closeable {
        val reqBuilder = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
        cellularSpecifier()?.let { reqBuilder.setNetworkSpecifier(it) }
        val pinCallback = object : ConnectivityManager.NetworkCallback() {}
        val registered = runCatching { cm.requestNetwork(reqBuilder.build(), pinCallback) }.isSuccess
        return Closeable {
            if (registered) runCatching { cm.unregisterNetworkCallback(pinCallback) }
        }
    }

    /**
     * Acquire a connected network for [transport] without requiring VALIDATED.
     * Used by the download engine: while Wi-Fi is the default, Android may
     * never *validate* the secondary cellular network, so VALIDATED-only
     * acquisition times out forever (BUG-17). The engine's own per-network
     * HTTP range check is the functional proof of reachability.
     */
    suspend fun awaitConnected(transport: Transport, timeoutMs: Long): HeldNetwork? {
        findConnected(transport)?.let { return holdFastPath(it, transport) }
        val type = transportTypeFor(transport) ?: return null
        // Cellular: specifier-targeted request first (forces the specific SIM's
        // data network), then a plain transport request as fallback (BUG-17).
        if (type == NetworkCapabilities.TRANSPORT_CELLULAR) {
            val specBudget = minOf(timeoutMs / 2, 5_000L)
            awaitViaRequest(type, specBudget, useSpecifier = true)?.let { return it }
            return awaitViaRequest(type, timeoutMs - specBudget, useSpecifier = false)
        }
        return awaitViaRequest(type, timeoutMs, useSpecifier = false)
    }

    private suspend fun awaitViaRequest(
        type: Int,
        timeoutMs: Long,
        useSpecifier: Boolean,
        requireValidated: Boolean = false,
    ): HeldNetwork? {
        if (timeoutMs <= 0L) return null
        val reqBuilder = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(type)
        if (useSpecifier) {
            cellularSpecifier()?.let { reqBuilder.setNetworkSpecifier(it) }
        }
        val request = reqBuilder.build()
        val callbackRef = java.util.concurrent.atomic.AtomicReference<ConnectivityManager.NetworkCallback?>()
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine<Network?> { cont ->
                val requestCallback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) = checkCaps(network)
                    override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = checkCaps(network)
                    override fun onUnavailable() {
                        if (cont.isActive) cont.resume(null)
                    }

                    private fun checkCaps(network: Network) {
                        val caps = cm.getNetworkCapabilities(network) ?: return
                        if (isUsableDirect(caps, type) &&
                            (!requireValidated || caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) &&
                            cont.isActive
                        ) {
                            cont.resume(network)
                        }
                    }
                }
                callbackRef.set(requestCallback)
                cont.invokeOnCancellation {
                    runCatching { cm.unregisterNetworkCallback(requestCallback) }
                }
                try {
                    cm.requestNetwork(request, requestCallback, timeoutMs.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                } catch (_: RuntimeException) {
                    runCatching { cm.unregisterNetworkCallback(requestCallback) }
                    if (cont.isActive) cont.resume(null)
                }
            }
        }?.let { network ->
            val ownedCallback = callbackRef.get()
            HeldNetwork(network) {
                ownedCallback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
            }
        }
    }

    /** Resolve the interface owning [address] on [network], for attribution evidence. */
    fun interfaceResolver(network: Network): (InetAddress) -> String? = { address ->
        val lp: LinkProperties? = cm.getLinkProperties(network)
        lp?.linkAddresses?.firstOrNull { it.address == address }?.let { lp.interfaceName }
    }

    /**
     * Acquire a held validated+internet network for [transport].
     * Returns null on timeout; coroutine cancellation unregisters the
     * temporary request promptly.
     */
    suspend fun awaitValidated(transport: Transport, timeoutMs: Long): HeldNetwork? {
        findValidated(transport)?.let { return holdFastPath(it, transport) }
        val type = transportTypeFor(transport) ?: return null
        if (type == NetworkCapabilities.TRANSPORT_CELLULAR) {
            val specBudget = minOf(timeoutMs / 2, 5_000L)
            awaitViaRequest(type, specBudget, useSpecifier = true, requireValidated = true)?.let { return it }
            return awaitViaRequest(type, timeoutMs - specBudget, useSpecifier = false, requireValidated = true)
        }
        return awaitViaRequest(type, timeoutMs, useSpecifier = false, requireValidated = true)
    }

    /**
     * Acquire Wi-Fi and (if allowed) cellular concurrently so whichever radio
     * is ready first starts promptly without blocking 30s on an offline sibling;
     * if the first-completing probe returns null, the remaining radio keeps its
     * full timeout.
     */
    suspend fun acquireAvailable(
        allowCellular: Boolean,
        wifiTimeoutMs: Long = 30_000L,
        cellTimeoutMs: Long = 30_000L,
        secondaryGraceMs: Long = 2_000L,
    ): List<Pair<Transport, HeldNetwork>> = acquireDualWith(
        allowCellular = allowCellular,
        secondaryGraceMs = secondaryGraceMs,
        acquireWifi = { awaitConnected(Transport.WIFI, wifiTimeoutMs) },
        acquireCell = { awaitConnected(Transport.CELLULAR, cellTimeoutMs) },
    )

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }
}

/**
 * Pure coordination helper for concurrent dual-transport acquisition:
 * waits up to [secondaryGraceMs] for the second radio only when the first
 * succeeded; if the first returned null, awaits the second for its full budget.
 */
internal suspend fun <T> acquireDualWith(
    allowCellular: Boolean,
    secondaryGraceMs: Long,
    acquireWifi: suspend () -> T?,
    acquireCell: suspend () -> T?,
): List<Pair<Transport, T>> = coroutineScope {
    val out = mutableListOf<Pair<Transport, T>>()
    if (!allowCellular) {
        acquireWifi()?.let { out += Transport.WIFI to it }
        return@coroutineScope out
    }
    val wifiJob = async { acquireWifi() }
    val cellJob = async { acquireCell() }
    val firstWasWifi = select<Boolean> {
        wifiJob.onAwait { true }
        cellJob.onAwait { false }
    }
    if (firstWasWifi) {
        val wifi = wifiJob.await()
        val cell = if (wifi != null) {
            withTimeoutOrNull(secondaryGraceMs) { cellJob.await() }
        } else {
            cellJob.await()
        }
        wifi?.let { out += Transport.WIFI to it }
        if (cell != null) out += Transport.CELLULAR to cell else cellJob.cancel()
    } else {
        val cell = cellJob.await()
        val wifi = if (cell != null) {
            withTimeoutOrNull(secondaryGraceMs) { wifiJob.await() }
        } else {
            wifiJob.await()
        }
        if (wifi != null) out += Transport.WIFI to wifi else wifiJob.cancel()
        cell?.let { out += Transport.CELLULAR to it }
    }
    out
}
