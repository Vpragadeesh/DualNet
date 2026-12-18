package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import org.junit.Assert.assertEquals
import org.junit.Test

class PeerAttributionTest {

    private val both = mapOf("192.168.1.7" to Transport.WIFI, "192.0.0.2" to Transport.CELLULAR)

    @Test
    fun `peers split by the local ip they arrived on`() {
        val split = PeerAttribution.split(
            listOf(
                PeerAttribution.Peer("192.168.1.7", 1_000L, 100L),
                PeerAttribution.Peer("192.0.0.2", 400L, 40L),
                PeerAttribution.Peer("192.168.1.7", 500L, 50L),
            ),
            both,
        )
        assertEquals(1_500L, split.wifiBytes)
        assertEquals(400L, split.cellBytes)
        assertEquals(150L, split.wifiSpeed)
        assertEquals(40L, split.cellSpeed)
    }

    @Test
    fun `unreported endpoint is dropped when two radios are bonded`() {
        val split = PeerAttribution.split(
            listOf(
                PeerAttribution.Peer(null, 900L, 90L),
                PeerAttribution.Peer("192.0.0.2", 100L, 10L),
            ),
            both,
        )
        assertEquals(0L, split.wifiBytes)
        assertEquals(100L, split.cellBytes)
    }

    @Test
    fun `unreported endpoint folds into the only bonded radio`() {
        val wifiOnly = mapOf("192.168.1.7" to Transport.WIFI)
        val split = PeerAttribution.split(
            listOf(PeerAttribution.Peer(null, 700L, 70L), PeerAttribution.Peer("1.2.3.4", 300L, 30L)),
            wifiOnly,
        )
        assertEquals(1_000L, split.wifiBytes)
        assertEquals(100L, split.wifiSpeed)
        assertEquals(0L, split.cellBytes)
    }

    @Test
    fun `no peers means no traffic`() {
        val split = PeerAttribution.split(emptyList(), both)
        assertEquals(0L, split.wifiBytes)
        assertEquals(0L, split.cellBytes)
        assertEquals(0L, split.wifiSpeed)
        assertEquals(0L, split.cellSpeed)
    }

    // --- CumulativeSplit: libtorrent per-connection counters reset on churn;
    // the plain split sum goes backwards, the cumulative one must not. ---

    @Test
    fun `cumulative totals survive peer disconnect`() {
        val acc = CumulativeSplit(both)
        var s = acc.sample(listOf(PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")))
        assertEquals(1_000L, s.cellBytes)
        // Peer gone: plain split would report 0; cumulative keeps the total.
        s = acc.sample(emptyList())
        assertEquals(1_000L, s.cellBytes)
        assertEquals(0L, s.cellSpeed)
    }

    @Test
    fun `cumulative counts new bytes when a connection counter resets`() {
        val acc = CumulativeSplit(both)
        acc.sample(listOf(PeerAttribution.Peer("192.168.1.7", 500L, 50L, "9.9.9.9:6881")))
        // The counter belongs to a new connection even if the endpoint is reused.
        var s = acc.sample(listOf(PeerAttribution.Peer("192.168.1.7", 120L, 60L, "9.9.9.9:6881")))
        assertEquals(620L, s.wifiBytes)
        s = acc.sample(listOf(PeerAttribution.Peer("192.168.1.7", 800L, 60L, "9.9.9.9:6881")))
        assertEquals(1_300L, s.wifiBytes)
        assertEquals(60L, s.wifiSpeed)
    }

    @Test
    fun `cumulative reconnect on a new port counts fresh bytes`() {
        val acc = CumulativeSplit(both)
        acc.sample(listOf(PeerAttribution.Peer("192.0.0.2", 1_000L, 0L, "1.2.3.4:6881")))
        val s = acc.sample(listOf(PeerAttribution.Peer("192.0.0.2", 250L, 0L, "1.2.3.4:50001")))
        assertEquals(1_250L, s.cellBytes)
    }

    @Test
    fun `cumulative folds unreported endpoints into the only radio`() {
        val acc = CumulativeSplit(mapOf("192.168.1.7" to Transport.WIFI))
        val s = acc.sample(listOf(PeerAttribution.Peer(null, 700L, 70L, "5.5.5.5:6881")))
        assertEquals(700L, s.wifiBytes)
        assertEquals(70L, s.wifiSpeed)
        assertEquals(1, s.wifiPeers)
        assertEquals(1, s.wifiSendingPeers)
        assertEquals(0, s.cellPeers)
        assertEquals(1, s.sendingPeers)
    }

    @Test
    fun `cumulative does not credit OTHER transport to cellular`() {
        val acc = CumulativeSplit(mapOf("10.0.0.2" to Transport.OTHER, "192.168.1.7" to Transport.WIFI))
        val s = acc.sample(listOf(PeerAttribution.Peer("10.0.0.2", 500L, 50L, "1.1.1.1:6881")))
        assertEquals(0L, s.wifiBytes)
        assertEquals(0L, s.cellBytes)
    }

    @Test
    fun `late join and radio loss keep separate totals for the same remote peer`() {
        val interfaces = mutableMapOf("192.0.0.2" to Transport.CELLULAR)
        val acc = CumulativeSplit(interfaces)
        val cellPeer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(cellPeer))

        interfaces["192.168.1.7"] = Transport.WIFI
        val wifiPeer = cellPeer.copy(localIp = "192.168.1.7", totalDownload = 250L)
        val bonded = acc.sample(listOf(cellPeer, wifiPeer))
        assertEquals(250L, bonded.wifiBytes)
        assertEquals(1_000L, bonded.cellBytes)
        assertEquals(2, bonded.sendingPeers)

        interfaces.remove("192.168.1.7")
        val recovered = acc.sample(listOf(cellPeer.copy(totalDownload = 1_100L), wifiPeer.copy(totalDownload = 300L)))
        assertEquals(250L, recovered.wifiBytes)
        assertEquals(1_100L, recovered.cellBytes)
    }

    @Test
    fun `reconnecting with the same endpoints counts new connection bytes`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(peer))
        acc.sample(emptyList())
        val result = acc.sample(listOf(peer.copy(totalDownload = 250L)))
        assertEquals(1_250L, result.cellBytes)
    }

    @Test
    fun `ipv4 mapped ipv6 endpoints are attributed to the matching radio`() {
        val acc = CumulativeSplit(both)
        val result = acc.sample(listOf(
            PeerAttribution.Peer("::ffff:192.0.0.2", 500L, 50L, "1.2.3.4:6881"),
        ))
        assertEquals(500L, result.cellBytes)
        assertEquals(50L, result.cellSpeed)
    }

    @Test
    fun `distinct connections to the same remote retain independent counters`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881", localPort = 1000)
        val result = acc.sample(listOf(peer, peer.copy(totalDownload = 250L, localPort = 2000)))
        assertEquals(1_250L, result.cellBytes)
    }

    @Test
    fun `one missed snapshot does not recount a peer's lifetime bytes`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(peer))
        // libtorrent can omit a live peer from one get_peer_info sample; the
        // connection is still there and its counter is monotonic.
        acc.sample(emptyList())
        val result = acc.sample(listOf(peer))
        assertEquals(1_000L, result.cellBytes)
    }

    @Test
    fun `baseline expires after three missed snapshots`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(peer))
        repeat(3) { acc.sample(emptyList()) }
        // The connection is gone: a reused endpoint starts a fresh counter.
        val result = acc.sample(listOf(peer.copy(totalDownload = 400L)))
        assertEquals(1_400L, result.cellBytes)
    }

    @Test
    fun `reused endpoint with a lower counter after expiry counts fresh bytes`() {
        val acc = CumulativeSplit(both)
        acc.sample(listOf(PeerAttribution.Peer("192.168.1.7", 5_000L, 10L, "9.9.9.9:6881", localPort = 40000)))
        repeat(4) { acc.sample(emptyList()) }
        val result = acc.sample(
            listOf(PeerAttribution.Peer("192.168.1.7", 120L, 60L, "9.9.9.9:6881", localPort = 40000)),
        )
        assertEquals(5_120L, result.wifiBytes)
    }

    @Test
    fun `per radio peer and sending counts with an unknown endpoint`() {
        val split = PeerAttribution.split(
            listOf(
                PeerAttribution.Peer("192.168.1.7", 1_000L, 100L, "1.2.3.4:6881"),
                PeerAttribution.Peer("192.168.1.7", 500L, 0L, "1.2.3.5:6881"),
                PeerAttribution.Peer("192.0.0.2", 400L, 40L, "5.6.7.8:6881"),
                PeerAttribution.Peer(null, 900L, 90L, "9.9.9.9:6881"),
            ),
            both,
        )
        assertEquals(2, split.wifiPeers)
        assertEquals(1, split.wifiSendingPeers)
        assertEquals(1, split.cellPeers)
        assertEquals(1, split.cellSendingPeers)
        // Unknown local IP stays unattributed when two radios are bonded, but the
        // aggregate sender count stays inclusive as it always was.
        assertEquals(3, split.sendingPeers)
    }

    @Test
    fun `cumulative per radio counts never invent an unknown endpoint attribution`() {
        val acc = CumulativeSplit(both)
        val result = acc.sample(
            listOf(
                PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881"),
                PeerAttribution.Peer(null, 700L, 70L, "5.5.5.5:6881"),
            ),
        )
        assertEquals(0, result.wifiPeers)
        assertEquals(1, result.cellPeers)
        assertEquals(1, result.cellSendingPeers)
        assertEquals(2, result.sendingPeers)
        assertEquals(1_000L, result.cellBytes)
    }

    @Test
    fun `single radio folds unknown endpoints into its counts`() {
        val split = PeerAttribution.split(
            listOf(
                PeerAttribution.Peer(null, 700L, 70L, "5.5.5.5:6881"),
                PeerAttribution.Peer("192.168.1.7", 300L, 0L, "1.2.3.4:6881"),
            ),
            mapOf("192.168.1.7" to Transport.WIFI),
        )
        assertEquals(2, split.wifiPeers)
        assertEquals(1, split.wifiSendingPeers)
        assertEquals(0, split.cellPeers)
        assertEquals(1, split.sendingPeers)
    }

    @Test
    fun `failed peer snapshot does not reset active connection counters`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(peer))
        assertEquals(1_000L, acc.totals().cellBytes)
        assertEquals(1_200L, acc.sample(listOf(peer.copy(totalDownload = 1_200L))).cellBytes)
    }
}
