package dev.dualnet.core.http

import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CountingSinkTest {

    @Test
    fun `counting sink throws at byte cap and does not count beyond it`() {
        val sink = CountingSink(DiscardSink, maxBytes = 10L)
        val buf = Buffer()
        buf.write(ByteArray(8))
        sink.write(buf, 8L)
        assertEquals(8L, sink.bytesWritten)

        val buf2 = Buffer()
        buf2.write(ByteArray(8))
        val ex = assertThrows(IOException::class.java) { sink.write(buf2, 8L) }
        assertTrue(ex.message!!.contains("byte cap"))
        assertEquals(8L, sink.bytesWritten)
    }
}
