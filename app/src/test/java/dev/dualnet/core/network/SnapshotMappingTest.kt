package dev.dualnet.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T004 (RED first): pure facts -> entry mapping + dedup (FR-008). */
class SnapshotMappingTest {

    private fun facts(
        handle: Long = 200L,
        wifi: Boolean = false,
        cellular: Boolean = true,
        vpn: Boolean = false,
        internet: Boolean = true,
        validated: Boolean = true,
        notMetered: Boolean = false,
    ) = snapshotEntryFromFacts(
        handle = handle,
        hasWifi = wifi,
        hasCellular = cellular,
        isVpn = vpn,
        internetCapable = internet,
        validated = validated,
        notMetered = notMetered,
        interfaceName = "rmnet_data2",
        dnsServers = listOf("203.0.113.1"),
        privateDnsServerName = "dns.example",
    )

    @Test
    fun `cellular facts map to cellular entry metered when not notMetered`() {
        val e = facts()
        assertEquals(Transport.CELLULAR, e.transport)
        assertEquals(listOf(Transport.CELLULAR), e.transports)
        assertTrue(e.internetCapable)
        assertTrue(e.validated)
        assertTrue(e.metered)
        assertEquals("rmnet_data2", e.interfaceName)
        assertEquals("dns.example", e.privateDnsServerName)
        assertFalse(e.isVpn)
    }

    @Test
    fun `wifi wins primary when both direct transports present`() {
        val e = facts(wifi = true, cellular = true, notMetered = true)
        assertEquals(Transport.WIFI, e.transport)
        assertEquals(listOf(Transport.WIFI, Transport.CELLULAR), e.transports)
        assertFalse(e.metered)
    }

    @Test
    fun `vpn tunnel maps to OTHER with isVpn flagged`() {
        val e = facts(wifi = false, cellular = false, vpn = true)
        assertEquals(Transport.OTHER, e.transport)
        assertTrue(e.isVpn)
    }

    @Test
    fun `dedup keeps last facts per handle`() {
        val first = facts(handle = 100L, validated = false)
        val other = facts(handle = 200L)
        val last = facts(handle = 100L, validated = true)
        val deduped = deduplicateByHandle(listOf(first, other, last))
        assertEquals(2, deduped.size)
        assertTrue(deduped.first { it.networkHandle == 100L }.validated)
    }

    @Test
    fun `dedup of empty list is empty`() {
        assertTrue(deduplicateByHandle(emptyList()).isEmpty())
    }
}
