package dev.dualnet.core.http

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentLinkedQueue

/** 002 instrumented factory tests: per-network DNS + distinct bound interfaces. */
@RunWith(AndroidJUnit4::class)
class PerNetworkClientFactoryTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun perNetworkDnsResolvesForWifi() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val held = registry.awaitValidated(Transport.WIFI, 10_000L)
            assumeNotNull("no validated Wi-Fi in this run", held)
            val records = ConcurrentLinkedQueue<ConnectionRecord>()
            val client = PerNetworkClientFactory.clientFor(
                held!!.network, records, registry.interfaceResolver(held.network),
            )
            val addresses = client.dns.lookup("speed.cloudflare.com")
            assertTrue(addresses.isNotEmpty())
            held.close()
        }
    }

    @Test
    fun boundSocketsUseDistinctLocalInterfacesWhenBothTransportsUp() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val wifi = registry.awaitValidated(Transport.WIFI, 10_000L)
            val cellular = registry.awaitValidated(Transport.CELLULAR, 10_000L)
            assumeNotNull("Wi-Fi not validated in this run", wifi)
            assumeNotNull("cellular not validated in this run", cellular)

            fun localInterfaceOf(network: android.net.Network): String? {
                val records = ConcurrentLinkedQueue<ConnectionRecord>()
                val client = PerNetworkClientFactory.clientFor(
                    network, records, registry.interfaceResolver(network),
                )
                val socket = client.socketFactory.createSocket()
                socket.connect(InetSocketAddress("speed.cloudflare.com", 443), 10_000)
                val iface = records.lastOrNull()?.localInterface
                socket.close()
                return iface
            }

            val wifiIface = localInterfaceOf(wifi!!.network)
            val cellIface = localInterfaceOf(cellular!!.network)
            assumeNotNull("Wi-Fi socket reported no local interface", wifiIface)
            assumeNotNull("cellular socket reported no local interface", cellIface)
            assertTrue(
                "expected distinct interfaces, got wifi=$wifiIface cellular=$cellIface",
                wifiIface != cellIface,
            )
            wifi.close(); cellular.close()
        }
    }
}
