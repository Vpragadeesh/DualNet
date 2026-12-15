package dev.dualnet.core.http

import android.net.Network
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.OkHttpClient
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.net.SocketAddress
import java.net.UnknownHostException
import javax.net.SocketFactory
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit

/** Stable per-network handle: real network handle on API 31+, object identity below (same-run equality). */
fun Network.handleId(): Long =
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) networkHandle
    else System.identityHashCode(this).toLong()

/** One recorded connection: which bound network + local address/interface it used (FR-003 evidence). */
data class ConnectionRecord(
    val networkHandle: Long,
    val localAddress: String?,
    val localInterface: String?,
)

/** DNS resolved on one specific network (research R3). */
class PerNetworkDns(private val network: Network) : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        val addresses = network.getAllByName(hostname)
        if (addresses.isEmpty()) throw UnknownHostException("no addresses for $hostname on bound network")
        return addresses.toList()
    }
}

/**
 * Socket factory that binds every socket to [network] via
 * `Network.bindSocket` BEFORE connect (never process-wide binding),
 * then records the local address/interface after connect (R7).
 */
class BoundRecordingSocketFactory(
    private val network: Network,
    private val records: ConcurrentLinkedQueue<ConnectionRecord>,
    private val resolveInterface: (InetAddress) -> String?,
) : SocketFactory() {

    private inner class RecordingSocket : Socket() {
        override fun connect(endpoint: SocketAddress, timeout: Int) {
            super.connect(endpoint, timeout)
            record()
        }

        override fun connect(endpoint: SocketAddress) {
            super.connect(endpoint)
            record()
        }

        private fun record() {
            val local = localAddress
            records += ConnectionRecord(
                networkHandle = network.handleId(),
                localAddress = local?.hostAddress,
                localInterface = local?.let { resolveInterface(it) },
            )
        }
    }

    override fun createSocket(): Socket {
        val socket = RecordingSocket()
        network.bindSocket(socket)
        return socket
    }

    override fun createSocket(host: String, port: Int): Socket =
        createSocket().apply { connect(InetSocketAddress(host, port)) }

    override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket =
        createSocket().apply { connect(InetSocketAddress(host, port)) }

    override fun createSocket(host: InetAddress, port: Int): Socket =
        createSocket().apply { connect(InetSocketAddress(host, port)) }

    override fun createSocket(
        address: InetAddress,
        port: Int,
        localAddress: InetAddress,
        localPort: Int,
    ): Socket = createSocket().apply { connect(InetSocketAddress(address, port)) }
}

/** One OkHttp client per network: own DNS, socket factory, and connection pool (no cross-network reuse). */
object PerNetworkClientFactory {

    fun clientFor(
        network: Network,
        records: ConcurrentLinkedQueue<ConnectionRecord>,
        resolveInterface: (InetAddress) -> String?,
    ): OkHttpClient = OkHttpClient.Builder()
        .dns(PerNetworkDns(network))
        .socketFactory(BoundRecordingSocketFactory(network, records, resolveInterface))
        .proxy(Proxy.NO_PROXY)
        .connectionPool(ConnectionPool())
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
}
