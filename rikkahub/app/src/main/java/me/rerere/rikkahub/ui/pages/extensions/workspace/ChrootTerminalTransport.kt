package me.rerere.rikkahub.ui.pages.extensions.workspace

import com.termux.terminal.LocalPtyTransport
import com.termux.terminal.TerminalTransport
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream

/**
 * A pty whose process is the chroot wrapper (`su -c /data/local/linux/chroot-run.sh`).
 *
 * The wrapper silences the pty echo, prints the handshake marker and only then reads one
 * request line from its stdin (the pty). This transport swallows everything up to and
 * including the marker, writes the request line, and only then lets the user's input through
 * — so typing can never be read as the request and the request is never echoed. If the marker
 * does not show up (su refused, wrapper missing), what was printed is passed through and the
 * request is never sent.
 */
internal class ChrootTerminalTransport(
    private val pty: LocalPtyTransport,
    private val requestLine: String,
    private val marker: ByteArray,
    private val maxHandshakeBytes: Int = MAX_HANDSHAKE_BYTES,
) : TerminalTransport {
    private val lock = Any()
    private val writeLock = Any()

    /** True once the request line was written to the pty; user input goes through only after. */
    private var requested = false
    private val pendingInput = ByteArrayOutputStream()

    private val input = HandshakeInputStream()

    private val output = object : OutputStream() {
        override fun write(b: Int) = write(byteArrayOf(b.toByte()), 0, 1)

        override fun write(b: ByteArray, off: Int, len: Int) {
            val direct = synchronized(lock) {
                if (requested) {
                    true
                } else {
                    if (pendingInput.size() + len <= MAX_PENDING_INPUT) pendingInput.write(b, off, len)
                    false
                }
            }
            if (direct) {
                synchronized(writeLock) {
                    pty.outputStream.write(b, off, len)
                    pty.outputStream.flush()
                }
            }
        }

        override fun flush() {
            synchronized(writeLock) {
                runCatching { pty.outputStream.flush() }.let { }
            }
        }

        override fun close() = Unit
    }

    override fun start(columns: Int, rows: Int) = pty.start(columns, rows)

    override fun getInputStream(): InputStream = input

    override fun getOutputStream(): OutputStream = output

    override fun setWindowSize(columns: Int, rows: Int) = pty.setWindowSize(columns, rows)

    override fun waitFor(): Int = pty.waitFor()

    override fun kill() = pty.kill()

    override fun close() = pty.close()

    /** Writes the request line first, then whatever the user typed while waiting. */
    private fun sendRequest() {
        val pending = synchronized(lock) {
            requested = true
            pendingInput.toByteArray().also { pendingInput.reset() }
        }
        synchronized(writeLock) {
            val out = pty.outputStream
            out.write(requestLine.toByteArray(Charsets.UTF_8))
            if (pending.isNotEmpty()) out.write(pending)
            out.flush()
        }
    }

    private inner class HandshakeInputStream : InputStream() {
        private val raw: InputStream get() = pty.inputStream
        private val probe = ByteArrayOutputStream()
        private var out = ByteArray(0)
        private var outPos = 0

        @Volatile
        private var passthrough = false

        override fun available(): Int =
            (out.size - outPos) + if (passthrough) runCatching { raw.available() }.getOrDefault(0) else 0

        override fun read(): Int {
            val one = ByteArray(1)
            val n = read(one, 0, 1)
            return if (n <= 0) -1 else one[0].toInt() and 0xFF
        }

        override fun read(b: ByteArray, off: Int, count: Int): Int {
            if (count == 0) return 0
            while (true) {
                val drained = drain(b, off, count)
                if (drained > 0) return drained
                if (passthrough) return raw.read(b, off, count)
                val chunk = ByteArray(256)
                val read = raw.read(chunk)
                if (read < 0) {
                    // the wrapper/su ended before the marker: show what it printed
                    failHandshake()
                    continue
                }
                probe.write(chunk, 0, read)
                val data = probe.toByteArray()
                val at = indexOfMarker(data)
                if (at >= 0) {
                    probe.reset()
                    passthrough = true
                    sendRequest()
                    queueOut(data.copyOfRange(at + marker.size, data.size))
                    continue
                }
                if (data.size > maxHandshakeBytes) failHandshake()
            }
        }

        private fun failHandshake() {
            if (passthrough) return
            passthrough = true
            queueOut(probe.toByteArray())
            probe.reset()
        }

        private fun drain(b: ByteArray, off: Int, count: Int): Int {
            if (outPos >= out.size) return 0
            val n = minOf(count, out.size - outPos)
            System.arraycopy(out, outPos, b, off, n)
            outPos += n
            if (outPos >= out.size) {
                out = ByteArray(0)
                outPos = 0
            }
            return n
        }

        private fun queueOut(extra: ByteArray) {
            if (extra.isEmpty()) return
            val pending = out.copyOfRange(outPos, out.size)
            val merged = ByteArray(pending.size + extra.size)
            System.arraycopy(pending, 0, merged, 0, pending.size)
            System.arraycopy(extra, 0, merged, pending.size, extra.size)
            out = merged
            outPos = 0
        }

        private fun indexOfMarker(data: ByteArray): Int {
            outer@ for (i in 0..data.size - marker.size) {
                for (j in marker.indices) {
                    if (data[i + j] != marker[j]) continue@outer
                }
                return i
            }
            return -1
        }
    }

    private companion object {
        const val MAX_HANDSHAKE_BYTES = 4 * 1024
        const val MAX_PENDING_INPUT = 4 * 1024
    }
}
