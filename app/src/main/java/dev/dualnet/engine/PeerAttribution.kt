package dev.dualnet.engine

import dev.dualnet.core.network.Transport

/**
 * Splits swarm traffic by the local IP each peer connection arrived on — the
 * same per-wire accounting Plexo does. Pure so the both-radios case can be
 * proven on the JVM; libtorrent only supplies the peer facts.
 */
object PeerAttribution {

    /** One connected peer: the local address it is bound to, plus its counters. */
    data class Peer(val localIp: String?, val totalDownload: Long, val downSpeed: Long)

    data class Split(
        val wifiBytes: Long = 0L,
        val cellBytes: Long = 0L,
        val wifiSpeed: Long = 0L,
        val cellSpeed: Long = 0L,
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
        for (peer in peers) {
            when (ipTransport[peer.localIp]) {
                Transport.WIFI -> {
                    wifiBytes += peer.totalDownload
                    wifiSpeed += peer.downSpeed
                }
                Transport.CELLULAR -> {
                    cellBytes += peer.totalDownload
                    cellSpeed += peer.downSpeed
                }
                else -> {
                    otherBytes += peer.totalDownload
                    otherSpeed += peer.downSpeed
                }
            }
        }
        if (ipTransport.size == 1) {
            if (ipTransport.values.first() == Transport.WIFI) {
                wifiBytes += otherBytes
                wifiSpeed += otherSpeed
            } else {
                cellBytes += otherBytes
                cellSpeed += otherSpeed
            }
        }
        return Split(wifiBytes, cellBytes, wifiSpeed, cellSpeed)
    }
}
