package dev.feiyu.faar

import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.media.Image
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaFormat
import android.os.Handler
import android.os.HandlerThread
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.util.concurrent.Semaphore
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Decodes the same H.264 access units that FAAR streams, then exposes the
 * newest decoded video frame as a bounded JPEG snapshot for image-capable DSH
 * models. The primary H.264 stream remains the continuous video source.
 */
class FrameSnapshotBridge(private val width: Int, private val height: Int, private val pairingToken: String) {
    companion object {
        const val PORT = 18767
        private const val MAX_JPEG_BYTES = 4 * 1024 * 1024
    }

    private val running = AtomicBoolean(false)
    private val clientSlots = Semaphore(2)
    private val clientSockets = ConcurrentHashMap.newKeySet<Socket>()
    private val imageThread = HandlerThread("FAAR-Frame-Snapshot")
    private var imageReader: ImageReader? = null
    private var decoder: MediaCodec? = null
    private var server: ServerSocket? = null
    @Volatile private var latestJpeg: ByteArray? = null
    @Volatile private var latestTimestampMs: Long = 0
    @Volatile private var lastEncodedAtMs: Long = 0
    @Volatile var decoderReady: Boolean = false
        private set
    @Volatile var decoderError: String? = null
        private set
    val hasFreshFrame: Boolean
        get() = decoderReady && latestJpeg != null && System.currentTimeMillis() - latestTimestampMs <= 5000L

    @Synchronized
    fun start() {
        if (!running.compareAndSet(false, true)) return
        try {
            imageThread.start()
            val handler = Handler(imageThread.looper)
            imageReader = ImageReader.newInstance(width, height, ImageFormat.YUV_420_888, 3).apply {
                setOnImageAvailableListener({ reader ->
                    // ImageReader callbacks run on a dedicated thread. Contain
                    // frame conversion and Image.close() failures here so an
                    // auxiliary JPEG snapshot cannot terminate the app process.
                    try {
                        val image = try { reader.acquireLatestImage() } catch (_: Exception) { null }
                        if (image != null) {
                            image.use {
                                val now = System.currentTimeMillis()
                                if (now - lastEncodedAtMs >= 200) {
                                    lastEncodedAtMs = now
                                    try {
                                        val nv21 = toNv21(it)
                                        val output = ByteArrayOutputStream()
                                        val encoded = YuvImage(nv21, ImageFormat.NV21, it.width, it.height, null)
                                            .compressToJpeg(Rect(0, 0, it.width, it.height), 72, output)
                                        if (encoded && output.size() in 1..MAX_JPEG_BYTES) {
                                            latestJpeg = output.toByteArray()
                                            latestTimestampMs = now
                                            decoderError = null
                                        } else {
                                            decoderError = "JPEG 编码未生成有效画面帧。"
                                        }
                                    } catch (error: Exception) {
                                        decoderError = (error.message ?: error.javaClass.simpleName).take(200)
                                    }
                                }
                            }
                        }
                    } catch (error: RuntimeException) {
                        decoderReady = false
                        decoderError = (error.message ?: error.javaClass.simpleName).take(200)
                    }
                }, handler)
            }
            startSnapshotServer()
        } catch (error: Exception) {
            running.set(false)
            try { server?.close() } catch (_: Exception) { }
            server = null
            try { imageReader?.close() } catch (_: Exception) { }
            imageReader = null
            try { imageThread.quitSafely() } catch (_: Exception) { }
            throw error
        }
    }

    @Synchronized
    fun configure(format: MediaFormat) {
        if (!running.get() || decoder != null) return
        var candidate: MediaCodec? = null
        try {
            val decoderFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height)
            for (key in listOf("csd-0", "csd-1", "csd-2")) {
                if (format.containsKey(key)) {
                    val source = format.getByteBuffer(key)?.duplicate()
                    if (source != null) decoderFormat.setByteBuffer(key, source)
                }
            }
            val created = MediaCodec.createDecoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            candidate = created
            created.configure(decoderFormat, imageReader?.surface, null, 0)
            created.start()
            decoder = created
            decoderReady = true
        } catch (error: Exception) {
            decoderReady = false
            decoderError = (error.message ?: error.javaClass.simpleName).take(200)
            try { candidate?.stop() } catch (_: Exception) { }
            try { candidate?.release() } catch (_: Exception) { }
            decoder = null
        }
    }

    @Synchronized
    fun offer(data: ByteArray, ptsUs: Long, flags: Int) {
        val d = decoder ?: return
        if (!running.get() || (flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) return
        try {
            val inputIndex = d.dequeueInputBuffer(0)
            if (inputIndex >= 0) {
                val input = d.getInputBuffer(inputIndex)
                if (input != null && data.size <= input.capacity()) {
                    input.clear()
                    input.put(data)
                    d.queueInputBuffer(inputIndex, 0, data.size, ptsUs, 0)
                } else {
                    d.queueInputBuffer(inputIndex, 0, 0, ptsUs, 0)
                }
            }
            val info = MediaCodec.BufferInfo()
            while (true) {
                val outputIndex = d.dequeueOutputBuffer(info, 0)
                if (outputIndex < 0) break
                d.releaseOutputBuffer(outputIndex, true)
            }
        } catch (error: Exception) {
            decoderError = (error.message ?: error.javaClass.simpleName).take(200)
            // A decoder runtime failure invalidates snapshot readiness. Release the
            // broken auxiliary decoder, but never interrupt the primary H.264 stream.
            decoderReady = false
            try { d.stop() } catch (_: Exception) { }
            try { d.release() } catch (_: Exception) { }
            if (decoder === d) decoder = null
        }
    }

    private fun startSnapshotServer() {
        val listener = ServerSocket()
        listener.reuseAddress = true
        listener.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT))
        server = listener
        Thread({
            try {
                while (running.get()) {
                    val socket = listener.accept()
                    if (!clientSlots.tryAcquire()) {
                        try { socket.close() } catch (_: Exception) { }
                        continue
                    }
                    clientSockets.add(socket)
                    if (!running.get()) {
                        clientSockets.remove(socket)
                        try { socket.close() } catch (_: Exception) { }
                        clientSlots.release()
                        continue
                    }
                    try {
                        Thread({
                            try { sendLatest(socket) }
                            finally {
                                clientSockets.remove(socket)
                                clientSlots.release()
                            }
                        }, "FAAR-Frame-Snapshot-Client").start()
                    } catch (_: Exception) {
                        clientSockets.remove(socket)
                        clientSlots.release()
                        try { socket.close() } catch (_: Exception) { }
                    }
                }
            } catch (_: Exception) {
                // The service owns listener lifecycle; close() interrupts accept().
            }
        }, "FAAR-Frame-Snapshot-Server").start()
    }

    private fun sendLatest(socket: Socket) {
        socket.use { client ->
            try {
                client.soTimeout = 2000
                val auth = java.io.ByteArrayOutputStream()
                val input = client.getInputStream()
                val deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(2)
                while (auth.size() < 128) {
                    val remainingNanos = deadlineNanos - System.nanoTime()
                    if (remainingNanos <= 0L) return@use
                    client.soTimeout = maxOf(1, (remainingNanos / 1_000_000L).coerceAtMost(2000L).toInt())
                    val value = input.read()
                    if (value < 0) return@use
                    if (value == 10) break
                    auth.write(value)
                }
                val supplied = auth.toString(Charsets.UTF_8.name()).removeSuffix("\r")
                if (!MessageDigest.isEqual(supplied.toByteArray(Charsets.UTF_8), pairingToken.toByteArray(Charsets.UTF_8))) return@use
                client.soTimeout = 0
                val frame = latestJpeg
                val fresh = frame != null && System.currentTimeMillis() - latestTimestampMs <= 5000
                val timestamp = if (fresh) latestTimestampMs else 0L
                val bytes = if (fresh) frame!! else ByteArray(0)
                val header = ByteBuffer.allocate(12).putLong(timestamp).putInt(bytes.size).array()
                val out = client.getOutputStream()
                out.write(header)
                if (bytes.isNotEmpty()) out.write(bytes)
                out.flush()
            } catch (_: Exception) { }
        }
    }

    private fun toNv21(image: Image): ByteArray {
        val w = image.width
        val h = image.height
        require(w > 0 && h > 0 && w % 2 == 0 && h % 2 == 0) {
            "YUV snapshot dimensions must be positive and even."
        }
        val out = ByteArray(Math.multiplyExact(w, h) * 3 / 2)
        val planes = image.planes
        require(planes.size >= 3) { "YUV snapshot must contain three planes." }
        val yPlane = planes[0]
        val yBuffer = yPlane.buffer
        val yBase = yBuffer.position()
        val yLast = yBase.toLong() + (h - 1L) * yPlane.rowStride +
            (w - 1L) * yPlane.pixelStride
        require(yLast < yBuffer.limit()) { "Y plane buffer is shorter than its declared strides." }
        var offset = 0
        for (row in 0 until h) {
            val rowStart = yBase + row * yPlane.rowStride
            for (col in 0 until w) {
                out[offset++] = yBuffer.get(rowStart + col * yPlane.pixelStride)
            }
        }
        val uPlane = planes[1]
        val vPlane = planes[2]
        val uBuffer = uPlane.buffer
        val vBuffer = vPlane.buffer
        val uBase = uBuffer.position()
        val vBase = vBuffer.position()
        val chromaWidth = w / 2
        val chromaHeight = h / 2
        val uLast = uBase.toLong() + (chromaHeight - 1L) * uPlane.rowStride +
            (chromaWidth - 1L) * uPlane.pixelStride
        val vLast = vBase.toLong() + (chromaHeight - 1L) * vPlane.rowStride +
            (chromaWidth - 1L) * vPlane.pixelStride
        require(uLast < uBuffer.limit() && vLast < vBuffer.limit()) {
            "Chroma plane buffer is shorter than its declared strides."
        }
        for (row in 0 until chromaHeight) {
            val uRow = uBase + row * uPlane.rowStride
            val vRow = vBase + row * vPlane.rowStride
            for (col in 0 until chromaWidth) {
                out[offset++] = vBuffer.get(vRow + col * vPlane.pixelStride)
                out[offset++] = uBuffer.get(uRow + col * uPlane.pixelStride)
            }
        }
        check(offset == out.size) { "Unexpected YUV-to-NV21 output size." }
        return out
    }

    @Synchronized
    fun stop() {
        if (!running.compareAndSet(true, false)) return
        try { server?.close() } catch (_: Exception) { }
        server = null
        clientSockets.toList().forEach { try { it.close() } catch (_: Exception) { } }
        clientSockets.clear()
        try { decoder?.stop() } catch (_: Exception) { }
        try { decoder?.release() } catch (_: Exception) { }
        decoder = null
        decoderReady = false
        try { imageReader?.close() } catch (_: Exception) { }
        imageReader = null
        try { imageThread.quitSafely() } catch (_: Exception) { }
        latestJpeg = null
        latestTimestampMs = 0L
        decoderError = null
    }
}
