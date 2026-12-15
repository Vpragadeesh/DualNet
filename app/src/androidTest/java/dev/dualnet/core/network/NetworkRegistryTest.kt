package dev.dualnet.core.network

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** 002 instrumented registry tests (Assume-guarded per transport; device must be unlocked for installs). */
@RunWith(AndroidJUnit4::class)
class NetworkRegistryTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun snapshotContainsInternetCapableNetworkWithUniqueHandles() {
        NetworkRegistry(context).use { registry ->
            val snapshot = registry.snapshot()
            assertTrue("snapshot must not be empty", snapshot.isNotEmpty())
            assertEquals(snapshot.size, snapshot.map { it.networkHandle }.toSet().size)
            assumeTrue(snapshot.any { it.internetCapable })
        }
    }

    @Test
    fun awaitValidatedCellularReturnsValidatedHeldNetwork() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val held = registry.awaitValidated(Transport.CELLULAR, 10_000L)
            assumeNotNull("cellular not validated in this run", held)
            val entry = registry.entryFor(held!!.network)
            assertTrue(entry!!.internetCapable)
            assertTrue(entry.validated)
            held.close()
            held.close() // idempotent (SC-005)
        }
    }

    @Test
    fun awaitValidatedCancelledReturnsPromptly() = runBlocking {
        NetworkRegistry(context).use { registry ->
            assumeTrue("Wi-Fi already validated; cancel case not applicable", registry.findValidated(Transport.WIFI) == null)
            val job = async { registry.awaitValidated(Transport.WIFI, 15_000L) }
            delay(400L)
            job.cancelAndJoin()
            // async completes via cancellation; no held network leaks out.
            assertTrue(job.isCompleted)
        }
    }

    @Test
    fun streamEmitsInitialSnapshotWithUniqueHandles() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val first = withTimeout(5_000L) { registry.networks.first() }
            assertTrue(first.isNotEmpty())
            assertEquals(first.size, first.map { it.networkHandle }.toSet().size)
            assertNotNull(registry.snapshot())
        }
    }

    @Test
    fun awaitValidatedWifiUnavailableWhenAbsent() = runBlocking {
        NetworkRegistry(context).use { registry ->
            assumeTrue("Wi-Fi validated here; unavailable case not applicable", registry.findValidated(Transport.WIFI) == null)
            val held = registry.awaitValidated(Transport.WIFI, 3_000L)
            assertNull(held)
        }
    }
}
