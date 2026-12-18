package dev.dualnet.core.http

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PerNetworkDnsTest {

    private val addr = InetAddress.getByName("93.184.216.34")

    @Test
    fun `successful lookup is cached - resolve runs once`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns({ calls.incrementAndGet(); listOf(addr) }, timeoutMs = 5_000L)

        assertEquals(listOf(addr), dns.lookup("mirror.example"))
        assertEquals(listOf(addr), dns.lookup("mirror.example"))
        assertEquals(1, calls.get())
    }

    @Test
    fun `slow lookup times out instead of parking the caller`() {
        val dns = PerNetworkDns({ Thread.sleep(5_000L); listOf(addr) }, timeoutMs = 100L)

        val started = System.nanoTime()
        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        val elapsedMs = (System.nanoTime() - started) / 1_000_000L
        assertTrue("lookup took ${elapsedMs}ms, expected < 2000ms", elapsedMs < 2_000L)
    }

    @Test
    fun `concurrent lookups for one host share a single resolve`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns(
            { Thread.sleep(300L); calls.incrementAndGet(); listOf(addr) },
            timeoutMs = 5_000L,
        )
        val pool = Executors.newFixedThreadPool(4)
        try {
            val gate = CountDownLatch(1)
            val futures = (1..4).map {
                pool.submit<List<InetAddress>> {
                    gate.await()
                    dns.lookup("mirror.example")
                }
            }
            gate.countDown()
            futures.forEach { assertEquals(listOf(addr), it.get(5, TimeUnit.SECONDS)) }
            assertEquals(1, calls.get())
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `empty result is not cached - next lookup retries`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns({ calls.incrementAndGet(); emptyList() }, timeoutMs = 5_000L)

        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        assertEquals(2, calls.get())
    }

    @Test
    fun `timed-out lookup does not pin stale failure after background resolve finishes`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns(
            {
                val n = calls.incrementAndGet()
                if (n == 1) {
                    Thread.sleep(200L)
                    emptyList()
                } else {
                    listOf(addr)
                }
            },
            timeoutMs = 50L,
        )

        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        Thread.sleep(250L) // Let first resolve finish and clean up inFlight via whenComplete.
        assertEquals(listOf(addr), dns.lookup("mirror.example"))
        assertEquals(2, calls.get())
    }

    @Test
    fun `interleaveAddressFamilies places alternate family second for fast Happy Eyeballs`() {
        val v4a = InetAddress.getByName("141.95.207.211")
        val v4b = InetAddress.getByName("141.95.207.212")
        val v6a = InetAddress.getByName("2001:41d0:242:d300::")
        assertEquals(listOf(v4a, v6a, v4b), interleaveAddressFamilies(listOf(v4a, v4b, v6a)))
        assertEquals(listOf(v6a, v4a, v4b), interleaveAddressFamilies(listOf(v6a, v4a, v4b)))
        assertEquals(listOf(v4a, v4b), interleaveAddressFamilies(listOf(v4a, v4b)))
        assertEquals(listOf(addr), interleaveAddressFamilies(listOf(addr)))
    }
}
