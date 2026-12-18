package dev.dualnet.core.network

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NetworkAcquisitionTest {

    @Test
    fun `first radio returning null does not truncate remaining radio to grace timeout`() = runBlocking {
        val acquired = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 50L,
            acquireWifi = { delay(10L); null },
            acquireCell = { delay(250L); "cell-net" },
        )
        assertEquals(listOf(Transport.CELLULAR to "cell-net"), acquired)

        val reversed = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 50L,
            acquireWifi = { delay(250L); "wifi-net" },
            acquireCell = { delay(10L); null },
        )
        assertEquals(listOf(Transport.WIFI to "wifi-net"), reversed)
    }

    @Test
    fun `when first radio succeeds slow sibling only waits for secondary grace`() = runBlocking {
        val started = System.nanoTime()
        val acquired = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 80L,
            acquireWifi = { delay(10L); "wifi-net" },
            acquireCell = { delay(5_000L); "cell-net" },
        )
        val elapsedMs = (System.nanoTime() - started) / 1_000_000L
        assertEquals(listOf(Transport.WIFI to "wifi-net"), acquired)
        assertFalse("waited ${elapsedMs}ms for slow sibling", elapsedMs > 1_000L)
    }

    @Test
    fun `when both radios succeed within grace both are returned`() = runBlocking {
        val acquired = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 300L,
            acquireWifi = { delay(10L); "wifi-net" },
            acquireCell = { delay(30L); "cell-net" },
        )
        assertEquals(
            listOf(Transport.WIFI to "wifi-net", Transport.CELLULAR to "cell-net"),
            acquired,
        )
    }

    @Test
    fun `cellular is skipped when allowCellular is false`() = runBlocking {
        var cellCalled = false
        val acquired = acquireDualWith(
            allowCellular = false,
            secondaryGraceMs = 100L,
            acquireWifi = { "wifi-net" },
            acquireCell = { cellCalled = true; "cell-net" },
        )
        assertEquals(listOf(Transport.WIFI to "wifi-net"), acquired)
        assertFalse(cellCalled)
    }
}
