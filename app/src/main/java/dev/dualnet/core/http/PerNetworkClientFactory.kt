package dev.dualnet.core.http

import android.net.Network
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Protocol
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.net.SocketAddress
import java.net.UnknownHostException
import javax.net.SocketFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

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

/**
 * DNS resolved on one specific network (research R3).
 *
 * Lookups run on a daemon executor with a timeout, single-flight per host,
 * and successful results are cached for this client's lifetime: a bound
 * network whose DNS servers go unreachable makes `getAllByName` block in
 * netd for over a minute, and OkHttp's cancel cannot interrupt that wait —
 * the worker parked there forever (the "Wi-Fi never recovers after a stall
 * refresh" bug: even the stall-refresh cancel left lookup threads leaked
 * past the end of the download). Bounding the wait lets the worker fail
 * fast and retry; caching removes per-block DNS entirely after first success.
 * shortcut: on timeout the executor thread stays blocked in netd until it
 * returns; single-flight bounds that leak to one thread per host per client.
 */
class PerNetworkDns(
    private val resolve: (String) -> List<InetAddress>,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
) : Dns {

    constructor(network: Network, timeoutMs: Long = DEFAULT_TIMEOUT_MS) :
        this({ host -> network.getAllByName(host).toList() }, timeoutMs)

    private val cache = ConcurrentHashMap<String, List<InetAddress>>()
    private val inFlight = ConcurrentHashMap<String, CompletableFuture<List<InetAddress>>>()

    fun clearCache() {
        cache.clear()
    }

    override fun lookup(hostname: String): List<InetAddress> {
        cache[hostname]?.takeIf { it.isNotEmpty() }?.let { return it }
        val future = inFlight.computeIfAbsent(hostname) { key ->
            val created = CompletableFuture.supplyAsync({ resolve(key) }, LOOKUP_EXECUTOR)
            // Remove even when completion happens after a caller timed out, so a
            // previously wedged lookup cannot leave a stale/failed future pinned.
            created.whenComplete { _, _ -> inFlight.remove(key, created) }
            created
        }
        try {
            val rawAddresses = future.get(timeoutMs, TimeUnit.MILLISECONDS)
            if (rawAddresses.isEmpty()) {
                throw UnknownHostException("no addresses for $hostname on bound network")
            }
            val addresses = interleaveAddressFamilies(rawAddresses)
            cache[hostname] = addresses
            return addresses
        } catch (e: TimeoutException) {
            throw UnknownHostException("DNS lookup timed out for $hostname")
        } catch (e: ExecutionException) {
            val cause = e.cause
            throw (cause as? UnknownHostException)
                ?: UnknownHostException(cause?.message ?: "DNS lookup failed for $hostname")
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw UnknownHostException("DNS lookup interrupted for $hostname")
        } finally {
            if (future.isDone) inFlight.remove(hostname, future)
        }
    }

    companion object {
        private const val DEFAULT_TIMEOUT_MS = 10_000L

        private val LOOKUP_EXECUTOR = Executors.newCachedThreadPool { r ->
            Thread(r, "dualnet-dns").apply { isDaemon = true }
        }
    }
}

/**
 * Socket factory that binds every socket to [network] via
 * `Network.bindSocket` BEFORE connect (never process-wide binding),
 * then records the local address/interface after connect (R7).
 */
class BoundRecordingSocketFactory(
    private val network: Network,
    private val records: ConcurrentLinkedQueue<ConnectionRecord>?,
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
            val queue = records ?: return
            val local = localAddress
            queue += ConnectionRecord(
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

/**
 * Interleave the leading address family with any alternate family (`[A0, B0, A1, B1, ...]`)
 * so OkHttp Happy Eyeballs reaches IPv6 quickly when carrier/hotspot IPv4 stalls (or vice versa).
 */
internal fun interleaveAddressFamilies(addresses: List<InetAddress>): List<InetAddress> {
    if (addresses.size <= 1) return addresses
    val firstClass = addresses[0]::class.java
    val primary = addresses.filter { it::class.java == firstClass }
    val secondary = addresses.filter { it::class.java != firstClass }
    if (secondary.isEmpty()) return addresses
    val out = ArrayList<InetAddress>(addresses.size)
    val max = maxOf(primary.size, secondary.size)
    for (i in 0 until max) {
        if (i < primary.size) out += primary[i]
        if (i < secondary.size) out += secondary[i]
    }
    return out
}

/** One OkHttp client per network: own DNS, socket factory, and connection pool (no cross-network reuse). */
object PerNetworkClientFactory {

    internal const val DEFAULT_USER_AGENT = "DualNet/1.0"

    fun clientFor(
        network: Network,
        records: ConcurrentLinkedQueue<ConnectionRecord>? = null,
        resolveInterface: (InetAddress) -> String?,
    ): OkHttpClient = OkHttpClient.Builder()
        .dns(PerNetworkDns(network))
        .socketFactory(BoundRecordingSocketFactory(network, records, resolveInterface))
        .proxy(Proxy.NO_PROXY)
        // Separate HTTP/1.1 sockets prevent HTTP/2 single-connection head-of-line stalls across streams.
        .protocols(listOf(Protocol.HTTP_1_1))
        .fastFallback(true)
        .addInterceptor { chain ->
            val request = chain.request()
            val out = if (request.header("User-Agent") == null) {
                request.newBuilder().header("User-Agent", DEFAULT_USER_AGENT).build()
            } else {
                request
            }
            chain.proceed(out)
        }
        .dispatcher(Dispatcher().apply {
            maxRequests = 64
            maxRequestsPerHost = 64
        })
        .connectionPool(ConnectionPool())
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun shutdown(client: OkHttpClient) {
        runCatching { client.dispatcher.cancelAll() }
        runCatching { client.dispatcher.executorService.shutdown() }
        runCatching { client.connectionPool.evictAll() }
    }
}
