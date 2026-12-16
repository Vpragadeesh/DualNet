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
}
