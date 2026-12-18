package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress

class TorrentAddressTest {
    @Test
    fun `prefers one ipv4 address over ipv6 and other ipv4 addresses`() {
        val addresses = listOf("2001:db8::1", "192.0.0.2", "192.0.0.3").map(InetAddress::getByName)
        assertEquals(listOf(addresses[1]), torrentRadioAddresses(addresses))
    }

    @Test
    fun `falls back to one non local ipv6 address on ipv6 only networks`() {
        val addresses = listOf("fe80::1", "fd00::1", "2001:db8::1", "2001:db8::2").map(InetAddress::getByName)
        assertEquals(listOf(addresses[2]), torrentRadioAddresses(addresses))
    }

    @Test
    fun `rejects loopback and link local addresses`() {
        val addresses = listOf("127.0.0.1", "169.254.1.1", "fe80::1", "fd00::1").map(InetAddress::getByName)
        assertEquals(emptyList<InetAddress>(), torrentRadioAddresses(addresses))
    }
}
