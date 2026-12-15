package dev.dualnet.core.http

import okio.Buffer
import okio.Sink
import okio.Timeout
import java.io.IOException

/** Discard sink: consumes and throws away all bytes (download byte counting). */
object DiscardSink : Sink {
    override fun write(source: Buffer, byteCount: Long) {
        source.skip(byteCount)
    }

    override fun flush() = Unit

    override fun timeout(): Timeout = Timeout.NONE

    override fun close() = Unit
}

/** Counting sink with a hard byte cap (research R6). Throws once the cap would be exceeded. */
class CountingSink(
    private val delegate: Sink,
    val maxBytes: Long,
) : Sink {

    var bytesWritten: Long = 0L
        private set

    override fun write(source: Buffer, byteCount: Long) {
        if (bytesWritten + byteCount > maxBytes) {
            throw IOException("byte cap exceeded: cap=$maxBytes")
        }
        delegate.write(source, byteCount)
        bytesWritten += byteCount
    }

    override fun flush() = delegate.flush()

    override fun timeout(): Timeout = delegate.timeout()

    override fun close() = delegate.close()
}
