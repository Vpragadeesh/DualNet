package dev.dualnet.core.network

/** Transport kinds core distinguishes. VPN tunnels are flagged via [NetworkSnapshotEntry.isVpn], never a transport here. */
enum class Transport { WIFI, CELLULAR, OTHER }

/**
 * One network as the system currently sees it (001 semantics, now core-owned).
 * `metered` is the absence of NET_CAPABILITY_NOT_METERED (there is no METERED capability).
 */
data class NetworkSnapshotEntry(
    val networkHandle: Long,
    val transport: Transport,
    val transports: List<Transport>,
    val internetCapable: Boolean,
    val validated: Boolean,
    val metered: Boolean,
    val interfaceName: String?,
    val dnsServers: List<String>,
    val privateDnsServerName: String? = null,
    val isVpn: Boolean,
)
