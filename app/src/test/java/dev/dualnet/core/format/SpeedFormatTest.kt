package dev.dualnet.core.format

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeedFormatTest {

    @Test
    fun `bytes per second below one KB`() {
        assertEquals("0 KB/s", SpeedFormat.format(0L))
        assertEquals("0.5 KB/s", SpeedFormat.format(512L))
        assertEquals("1 KB/s", SpeedFormat.format(999L))
    }

    @Test
    fun `kilobytes per second in KB range`() {
        assertEquals("1 KB/s", SpeedFormat.format(1_000L))
        assertEquals("850 KB/s", SpeedFormat.format(850_000L))
    }

    @Test
    fun `megabytes per second in MB range`() {
        assertEquals("12.6 MB/s", SpeedFormat.format(12_600_000L))
        assertEquals("166.9 MB/s", SpeedFormat.format(166_904_257L))
        assertEquals("999 MB/s", SpeedFormat.format(999_000_000L))
    }

    @Test
    fun `gigabytes per second at GB range`() {
        assertEquals("1.50 GB/s", SpeedFormat.format(1_500_000_000L))
    }

    @Test
    fun `parts splits value and unit for hero display`() {
        assertEquals("166.9" to "MB/s", SpeedFormat.parts(166_904_257L))
    }
}
