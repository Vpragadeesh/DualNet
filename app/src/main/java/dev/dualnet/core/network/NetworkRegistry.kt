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

    fun findValidated(transport: Transport): Network? {
        val type = when (transport) {
            Transport.WIFI -> NetworkCapabilities.TRANSPORT_WIFI
            Transport.CELLULAR -> NetworkCapabilities.TRANSPORT_CELLULAR
            Transport.OTHER -> return null
        }
        return cm.allNetworks.firstOrNull { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@firstOrNull false
            caps.hasTransport(type) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) &&
                !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        }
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
            android.util.Log.i("DualNetEngine", "cellularSpecifier defaultDataSubId=$subId")
            TelephonyNetworkSpecifier.Builder().setSubscriptionId(subId).build()
        } catch (e: Exception) {
            android.util.Log.i("DualNetEngine", "cellularSpecifier failed: ${e.message}")
            try { TelephonyNetworkSpecifier.Builder().build() } catch (_: Exception) { null }
        }
    }

    /** Any connected (INTERNET-capable) direct network for [transport], validated preferred. */
    fun findConnected(transport: Transport): Network? {
        val type = when (transport) {
            Transport.WIFI -> NetworkCapabilities.TRANSPORT_WIFI
            Transport.CELLULAR -> NetworkCapabilities.TRANSPORT_CELLULAR
            Transport.OTHER -> return null
        }
        val candidates = cm.allNetworks.filter { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@filter false
            caps.hasTransport(type) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        }
        return candidates.firstOrNull {
            cm.getNetworkCapabilities(it)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        } ?: candidates.firstOrNull()
    }

    /**
     * Acquire a connected network for [transport] without requiring VALIDATED.
     * Used by the download engine: while Wi-Fi is the default, Android may
     * never *validate* the secondary cellular network, so VALIDATED-only
     * acquisition times out forever (BUG-17). The engine's own per-network
     * HTTP range check is the functional proof of reachability.
     */
    suspend fun awaitConnected(transport: Transport, timeoutMs: Long): HeldNetwork? {
        findConnected(transport)?.let { return HeldNetwork(it) }
        val type = when (transport) {
            Transport.WIFI -> NetworkCapabilities.TRANSPORT_WIFI
            Transport.CELLULAR -> NetworkCapabilities.TRANSPORT_CELLULAR
            Transport.OTHER -> return null
        }
        // Cellular: specifier-targeted request first (forces the specific SIM's
        // data network), then a plain transport request as fallback (BUG-17).
        if (type == NetworkCapabilities.TRANSPORT_CELLULAR) {
            awaitViaRequest(type, timeoutMs / 2, useSpecifier = true)?.let { return it }
            return awaitViaRequest(type, timeoutMs - timeoutMs / 2, useSpecifier = false)
        }
        return awaitViaRequest(type, timeoutMs, useSpecifier = false)
    }

    private suspend fun awaitViaRequest(
        type: Int,
        timeoutMs: Long,
        useSpecifier: Boolean,
    ): HeldNetwork? {
        val reqBuilder = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(type)
        if (useSpecifier) {
            cellularSpecifier()?.let { reqBuilder.setNetworkSpecifier(it) }
        }
        val request = reqBuilder.build()
        val callbackRef = java.util.concurrent.atomic.AtomicReference<ConnectivityManager.NetworkCallback?>()
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                val requestCallback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) = checkCaps(network)
                    override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = checkCaps(network)

                    private fun checkCaps(network: Network) {
                        val caps = cm.getNetworkCapabilities(network) ?: return
                        if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                            caps.hasTransport(type) &&
                            !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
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
                cm.requestNetwork(request, requestCallback, timeoutMs.toInt())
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
     * temporary request promptly. Fast path (already validated)
     * needs no outstanding request.
     */
    suspend fun awaitValidated(transport: Transport, timeoutMs: Long): HeldNetwork? {
        findValidated(transport)?.let { return HeldNetwork(it) }

        val type = when (transport) {
            Transport.WIFI -> NetworkCapabilities.TRANSPORT_WIFI
            Transport.CELLULAR -> NetworkCapabilities.TRANSPORT_CELLULAR
            Transport.OTHER -> return null
        }
        val reqBuilder = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(type)
        if (type == NetworkCapabilities.TRANSPORT_CELLULAR) {
            cellularSpecifier()?.let { reqBuilder.setNetworkSpecifier(it) }
        }
        val request = reqBuilder.build()

        val callbackRef = java.util.concurrent.atomic.AtomicReference<ConnectivityManager.NetworkCallback?>()
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                val requestCallback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) = checkCaps(network)
                    override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                        checkCaps(network)
                    }

                    override fun onLost(network: Network) {
                        // Another candidate may still arrive; keep waiting until timeout.
                    }

                    private fun checkCaps(network: Network) {
                        val caps = cm.getNetworkCapabilities(network) ?: return
                        if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) &&
                            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                            !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
                            cont.isActive
                        ) {
                            cont.resume(network)
                        }
                    }
                }
                callbackRef.set(requestCallback)
                cont.invokeOnCancellation {
                    // Timeout auto-releases too; runCatching makes double-unregister harmless.
                    runCatching { cm.unregisterNetworkCallback(requestCallback) }
                }
                cm.requestNetwork(request, requestCallback, timeoutMs.toInt())
            }
        }?.let { network ->
            // Ownership transfers to the HeldNetwork: unregistering its callback
            // releases the request that pins this network.
            val ownedCallback = callbackRef.get()
            HeldNetwork(network) {
                ownedCallback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
            }
        }
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }
}
