package com.mpc.twoparty

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import okio.ByteString.Companion.toByteString
import java.nio.ByteBuffer
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * WebSocket-based MPC connection routed through the cloud relay server.
 *
 * Binary frames are forwarded transparently by the relay.
 * The public API is identical to the original TCP version so [Protocols] needs no changes.
 *
 * Frame layout: each helper (writeLong, writeInt …) sends exactly one WebSocket binary frame.
 * Reads drain frames from an internal [LinkedBlockingQueue] filled by the WebSocket callback thread.
 */
class MpcConnection(private val ws: WebSocket) {

    // Raw byte frames arriving from the relay are queued here
    val inbox = LinkedBlockingQueue<ByteArray>()

    // Remaining bytes from the front-most frame (for partial reads)
    private var buf: ByteBuffer = ByteBuffer.allocate(0)

    // Called from [RelayListener] for every incoming binary frame
    internal fun onFrame(bytes: ByteArray) { inbox.put(bytes) }
    internal fun onLost()                 { inbox.put(ByteArray(0)) } // poison pill

    // ── Low-level I/O ─────────────────────────────────────────────────────────

    /** Block until [n] bytes available, spanning multiple frames as needed. */
    private fun readBytes(n: Int): ByteArray {
        val result = ByteArray(n)
        var filled = 0
        while (filled < n) {
            if (!buf.hasRemaining()) {
                val frame = inbox.poll(60, TimeUnit.SECONDS)
                    ?: throw RuntimeException("Read timeout — relay disconnected?")
                if (frame.isEmpty()) throw RuntimeException("Peer disconnected")
                buf = ByteBuffer.wrap(frame)
            }
            val take = minOf(buf.remaining(), n - filled)
            buf.get(result, filled, take)
            filled += take
        }
        return result
    }

    // ── Public API ────────────────────────────────────────────────────────────

    fun writeLong(v: Long) {
        val b = ByteArray(8); ByteBuffer.wrap(b).putLong(v)
        ws.send(b.toByteString())
    }

    fun readLong(): Long = ByteBuffer.wrap(readBytes(8)).getLong()

    fun writeInt(v: Int) {
        val b = ByteArray(4); ByteBuffer.wrap(b).putInt(v)
        ws.send(b.toByteString())
    }

    fun readInt(): Int = ByteBuffer.wrap(readBytes(4)).getInt()

    fun writeByte(v: Byte) { ws.send(byteArrayOf(v).toByteString()) }

    fun readByte(): Byte = readBytes(1)[0]

    fun writeLongArray(arr: LongArray) {
        val b = ByteArray(arr.size * 8)
        val bb = ByteBuffer.wrap(b)
        arr.forEach { bb.putLong(it) }
        ws.send(b.toByteString())
    }

    fun readLongArray(size: Int): LongArray {
        val b = readBytes(size * 8)
        val bb = ByteBuffer.wrap(b)
        return LongArray(size) { bb.getLong() }
    }

    fun close() = runCatching { ws.close(1000, "done") }

    // ── Factory ───────────────────────────────────────────────────────────────

    companion object {
        private val client = OkHttpClient.Builder()
            .pingInterval(30, TimeUnit.SECONDS)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)   // no idle timeout — MPC can be slow
            .build()

        /**
         * Open a WebSocket to the relay, JOIN [roomCode] as [role], and suspend
         * until the relay responds with `{"type":"ready"}` (both parties present).
         */
        suspend fun connectViaRelay(roomCode: String, role: Role): MpcConnection =
            suspendCancellableCoroutine { cont ->
                val req = Request.Builder().url(RELAY_WSS_URL).build()
                var conn: MpcConnection? = null

                val wsListener = object : WebSocketListener() {
                    override fun onOpen(ws: WebSocket, response: Response) {
                        conn = MpcConnection(ws)
                        val roleStr = if (role == Role.HOST) "host" else "joiner"
                        ws.send("""{"type":"join","room":"$roomCode","role":"$roleStr"}""")
                    }

                    override fun onMessage(ws: WebSocket, text: String) {
                        // Waiting for relay "ready" signal
                        if (text.contains("\"ready\"") && cont.isActive) {
                            cont.resume(conn!!)
                        } else if (text.contains("\"error\"") && cont.isActive) {
                            cont.resumeWithException(RuntimeException("Relay error: $text"))
                        }
                    }

                    override fun onMessage(ws: WebSocket, bytes: ByteString) {
                        // Binary MPC data arriving AFTER ready
                        conn?.onFrame(bytes.toByteArray())
                    }

                    override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                        if (cont.isActive)
                            cont.resumeWithException(RuntimeException("Relay connect failed: ${t.message}"))
                        conn?.onLost()
                    }

                    override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                        ws.close(1000, null)
                        conn?.onLost()
                    }
                }

                val ws = client.newWebSocket(req, wsListener)
                cont.invokeOnCancellation { ws.cancel() }
            }
    }
}
