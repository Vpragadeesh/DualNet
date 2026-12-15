package dev.dualnet.core.network

/**
 * Pure facts -> snapshot entry mapping (FR-008, JVM-testable).
 * Primary transport: WIFI > CELLULAR for direct networks; VPN tunnels -> OTHER.
 */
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
): NetworkSnapshotEntry {
    val transports = mutableListOf<Transport>()
    if (hasWifi) transports += Transport.WIFI
    if (hasCellular) transports += Transport.CELLULAR
    if (transports.isEmpty()) transports += Transport.OTHER
    val primary = when {
        isVpn -> Transport.OTHER
        hasWifi -> Transport.WIFI
        hasCellular -> Transport.CELLULAR
        else -> Transport.OTHER
    }
    return NetworkSnapshotEntry(
        networkHandle = handle,
        transport = primary,
        transports = transports,
        internetCapable = internetCapable,
        validated = validated,
        metered = !notMetered,
        interfaceName = interfaceName,
        dnsServers = dnsServers,
        privateDnsServerName = privateDnsServerName,
        isVpn = isVpn,
    )
}

/** One entry per handle; last occurrence wins; order of first appearance kept for others. */
fun deduplicateByHandle(entries: List<NetworkSnapshotEntry>): List<NetworkSnapshotEntry> {
    val byHandle = LinkedHashMap<Long, NetworkSnapshotEntry>()
    for (entry in entries) {
        byHandle[entry.networkHandle] = entry
    }
    return byHandle.values.toList()
}
