package dev.dualnet.engine

import dev.dualnet.core.network.Transport

/**
 * Splits swarm traffic by the local IP each peer connection arrived on — the
 * same per-wire accounting Plexo does. Pure so the both-radios case can be
 * proven on the JVM; libtorrent only supplies the peer facts.
 */
object PeerAttribution {

    /** One connected peer: the local address it is bound to, plus its counters. */
    data class Peer(
        val localIp: String?,
        val totalDownload: Long,
        val downSpeed: Long,
        /** Remote endpoint ("ip:port") identifying this connection, for cumulative tracking. */
        val remote: String = "",
        val localPort: Int = 0,
    )

    data class Split(
        val wifiBytes: Long = 0L,
        val cellBytes: Long = 0L,
        val wifiSpeed: Long = 0L,
        val cellSpeed: Long = 0L,
        val sendingPeers: Int = 0,
        val wifiPeers: Int = 0,
        val cellPeers: Int = 0,
        val wifiSendingPeers: Int = 0,
        val cellSendingPeers: Int = 0,
    )

    /**
     * Peers whose local endpoint is not (yet) reported are folded into the only
     * held radio when exactly one is bonded: with a single source address every
     * such socket can only be on that wire.
     */
    fun split(peers: List<Peer>, ipTransport: Map<String, Transport>): Split {
        var wifiBytes = 0L
        var cellBytes = 0L
        var wifiSpeed = 0L
        var cellSpeed = 0L
        var otherBytes = 0L
        var otherSpeed = 0L
        var wifiPeers = 0
        var cellPeers = 0
        var wifiSending = 0
        var cellSending = 0
        var otherPeers = 0
        var otherSending = 0
        for (peer in peers) {
            val sending = if (peer.downSpeed > 0) 1 else 0
            when (ipTransport[peer.localIp]) {
                Transport.WIFI -> {
                    wifiBytes += peer.totalDownload
                    wifiSpeed += peer.downSpeed
                    wifiPeers++
                    wifiSending += sending
                }
                Transport.CELLULAR -> {
                    cellBytes += peer.totalDownload
                    cellSpeed += peer.downSpeed
                    cellPeers++
                    cellSending += sending
                }
                else -> {
                    otherBytes += peer.totalDownload
                    otherSpeed += peer.downSpeed
                    otherPeers++
                    otherSending += sending
                }
            }
        }
        val totalSending = wifiSending + cellSending + otherSending
        if (ipTransport.size == 1) {
            if (ipTransport.values.first() == Transport.WIFI) {
                wifiBytes += otherBytes
                wifiSpeed += otherSpeed
                wifiPeers += otherPeers
                wifiSending += otherSending
            } else {
                cellBytes += otherBytes
                cellSpeed += otherSpeed
                cellPeers += otherPeers
                cellSending += otherSending
            }
        }
        return Split(
            wifiBytes, cellBytes, wifiSpeed, cellSpeed,
            sendingPeers = totalSending,
            wifiPeers = wifiPeers, cellPeers = cellPeers,
            wifiSendingPeers = wifiSending, cellSendingPeers = cellSending,
        )
    }
}

/**
 * Cumulative version of [PeerAttribution.split]: libtorrent's per-peer
 * `total_download` resets whenever a connection churns, so the plain split
 * sum goes *backwards* as peers disconnect/reconnect and every rate derived
 * from its delta swings wildly (137 MB → 52 MB → 5 MB in one swarm sample
 * sequence on device). This tracker keeps the last counter for each connection
 * key and tolerates brief snapshot omissions without recounting lifetime bytes.
 */
class CumulativeSplit(private val ipTransport: Map<String, Transport>) {

    private val lastDownload = HashMap<Triple<String?, Int, String>, Long>()
    private val missedSamples = HashMap<Triple<String?, Int, String>, Int>()
    private var wifiCum = 0L
    private var cellCum = 0L

    fun totals(): PeerAttribution.Split = PeerAttribution.Split(wifiBytes = wifiCum, cellBytes = cellCum)

    fun sample(peers: List<PeerAttribution.Peer>): PeerAttribution.Split {
        var wifiSpeed = 0L
        var cellSpeed = 0L
        var sendingPeers = 0
        var wifiPeers = 0
        var cellPeers = 0
        var wifiSending = 0
        var cellSending = 0
        val seen = mutableSetOf<Triple<String?, Int, String>>()
        val onlyTransport = ipTransport.values.firstOrNull()?.takeIf { transport ->
            ipTransport.values.all { it == transport }
        }
        for (peer in peers) {
            if (peer.downSpeed > 0) sendingPeers++
            val localIp = peer.localIp?.removePrefix("::ffff:")
            val key = Triple(localIp, peer.localPort, peer.remote)
            seen += key
            missedSamples.remove(key)
            val prev = lastDownload.put(key, peer.totalDownload) ?: 0L
            val delta = if (peer.totalDownload >= prev) peer.totalDownload - prev else peer.totalDownload
            val effective = ipTransport[localIp]
                ?: onlyTransport.takeIf { localIp == null }
            when (effective) {
                Transport.WIFI -> {
                    wifiSpeed += peer.downSpeed
                    wifiPeers++
                    if (peer.downSpeed > 0) wifiSending++
                }
                Transport.CELLULAR -> {
                    cellSpeed += peer.downSpeed
                    cellPeers++
                    if (peer.downSpeed > 0) cellSending++
                }
                else -> Unit
            }
            if (effective == null) continue
            when (effective) {
                Transport.WIFI -> wifiCum += delta
                Transport.CELLULAR -> cellCum += delta
                Transport.OTHER -> Unit
            }
        }
        // libtorrent can omit a live peer from one get_peer_info sample; expiring
        // its baseline immediately would recount its lifetime total on return.
        for (key in lastDownload.keys - seen) {
            val missed = (missedSamples[key] ?: 0) + 1
            if (missed >= MISSED_SAMPLE_GRACE) {
                lastDownload.remove(key)
                missedSamples.remove(key)
            } else {
                missedSamples[key] = missed
            }
        }
        return PeerAttribution.Split(
            wifiCum, cellCum, wifiSpeed, cellSpeed, sendingPeers,
            wifiPeers = wifiPeers, cellPeers = cellPeers,
            wifiSendingPeers = wifiSending, cellSendingPeers = cellSending,
        )
    }

    private companion object {
        /** Absent snapshots tolerated before a connection baseline is expired. */
        const val MISSED_SAMPLE_GRACE = 3
    }
}
