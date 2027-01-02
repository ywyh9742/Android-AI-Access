package dev.feiyu.faar

import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.media.Image
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaCodecList
import android.media.MediaFormat
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface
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
 * Converts one RGBA_8888 plane into Android ARGB pixel integers.
 * Row and pixel strides are validated before any indexed buffer access.
 */
internal object RgbaFrameConverter {
    fun toArgbPixels(
        buffer: ByteBuffer,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int
    ): IntArray {
        require(width > 0 && height > 0) { "RGBA dimensions must be positive." }
        require(pixelStride >= 4) { "RGBA pixel stride must be at least four bytes." }
        val minimumRowBytes = (width - 1L) * pixelStride + 4L
        require(rowStride.toLong() >= minimumRowBytes) { "RGBA row stride is too short." }
        val base = buffer.position().toLong()
        val lastExclusive = base + (height - 1L) * rowStride + minimumRowBytes
        require(lastExclusive <= buffer.limit().toLong()) {
            "RGBA plane buffer is shorter than its declared strides."
        }
        val pixels = IntArray(Math.multiplyExact(width, height))
        var output = 0
        for (row in 0 until height) {
            val rowStart = base + row.toLong() * rowStride
            for (column in 0 until width) {
                val offset = (rowStart + column.toLong() * pixelStride).toInt()
                val red = buffer.get(offset).toInt() and 0xff
                val green = buffer.get(offset + 1).toInt() and 0xff
                val blue = buffer.get(offset + 2).toInt() and 0xff
                val alpha = buffer.get(offset + 3).toInt() and 0xff
                pixels[output++] = (alpha shl 24) or (red shl 16) or (green shl 8) or blue
            }
        }
        return pixels
    }
}

/**
 * Exposes fresh JPEG snapshots for compatible external clients and in-app local OCR.
 * The H.264 decoder uses its own ImageReader; direct MediaProjection fallback uses
 * a separate ImageReader Surface so the two producers never share one BufferQueue.
 */
class FrameSnapshotBridge(
    private val width: Int,
    private val height: Int,
    private val pairingToken: String,
    private val onFreshFrame: (() -> Unit)? = null
) {
    companion object {
        const val PORT = 18767
        private const val MAX_JPEG_BYTES = 4 * 1024 * 1024
    }

    data class Snapshot(val jpeg: ByteArray, val timestampMs: Long)

    private val running = AtomicBoolean(false)
    private val clientSlots = Semaphore(2)
    private val clientSockets = ConcurrentHashMap.newKeySet<Socket>()
    private val imageThread = HandlerThread("FAAR-Frame-Snapshot")
    private var imageReader: ImageReader? = null
    @Volatile private var directCaptureReader: ImageReader? = null
    private val directReaderLock = Any()
    private val directCaptureActive = AtomicBoolean(false)
    val captureSurface: Surface? get() = directCaptureReader?.surface
    private var decoder: MediaCodec? = null
    private var sourceFormat: MediaFormat? = null
    private var lastConfigureAttemptMs: Long = 0L
    private var server: ServerSocket? = null
    @Volatile private var latestFrame: Snapshot? = null
    @Volatile private var lastEncodedAtMs: Long = 0
    @Volatile private var lastDirectEncodedAtMs: Long = 0
    @Volatile var lastError: String? = null
        private set
    @Volatile var decoderReady: Boolean = false
        private set

    /** True only while a decoded JPEG frame is still within the freshness window. */
    val hasFreshFrame: Boolean
        get() {
            val timestamp = latestFrame?.timestampMs ?: 0L
            return latestFrame != null && timestamp > 0L &&
                System.currentTimeMillis() - timestamp in 0L..5_000L
        }

    /** Returns a defensive copy of the newest frame, only while it is fresh. */
    fun latestSnapshot(): Snapshot? {
        val frame = latestFrame ?: return null
        if (System.currentTimeMillis() - frame.timestampMs !in 0L..5_000L) return null
        return Snapshot(frame.jpeg.copyOf(), frame.timestampMs)
    }

    @Synchronized
    fun start() {
        if (!running.compareAndSet(false, true)) return
        lastError = null
        try {
            imageThread.start()
            val handler = Handler(imageThread.looper)
            imageReader = createFrameReader(handler, direct = false)
            startSnapshotServer()
        } catch (error: Exception) {
            running.set(false)
            try { server?.close() } catch (_: Exception) { }
            server = null
            imageReader?.let { reader ->
                synchronized(reader) {
                    try { reader.setOnImageAvailableListener(null, null) } catch (_: Exception) { }
                    try { reader.close() } catch (_: Exception) { }
                }
            }
            imageReader = null
            synchronized(directReaderLock) {
                directCaptureActive.set(false)
                directCaptureReader?.let { reader ->
                    synchronized(reader) {
                        try { reader.setOnImageAvailableListener(null, null) } catch (_: Exception) { }
                        try { reader.close() } catch (_: Exception) { }
                    }
                }
                directCaptureReader = null
            }
            try { imageThread.quitSafely() } catch (_: Exception) { }
            throw error
        }
    }

    /**
     * Creates a second ImageReader for direct MediaProjection output.
     *
     * The primary reader's Surface is already owned by the H.264 decoder.
     * Reusing that same Surface as the VirtualDisplay target would connect two
     * producers to one BufferQueue on affected Android/OEM implementations.
     * A separate reader keeps JPEG fallback independent of both codec paths.
     */
    fun startDirectCapture(): Surface {
        check(running.get()) { "Frame snapshot bridge is not running." }
        directCaptureReader?.let { return it.surface }
        synchronized(directReaderLock) {
            check(running.get()) { "Frame snapshot bridge stopped before direct capture started." }
            directCaptureReader?.let { return it.surface }
            directCaptureActive.set(true)
            val handler = Handler(imageThread.looper)
            val reader = createFrameReader(handler, direct = true)
            directCaptureReader = reader
            return reader.surface
        }
    }

    private fun createFrameReader(handler: Handler, direct: Boolean): ImageReader {
        return ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 3).apply {
            setOnImageAvailableListener({ reader ->
                // Serialize acquire/plane access against ImageReader.close(). Some OEM
                // implementations can invalidate native plane storage during teardown.
                synchronized(reader) {
                    if (!running.get()) return@synchronized
                    val image = try { reader.acquireLatestImage() } catch (_: Exception) { null }
                    if (image != null) {
                        image.use {
                            // Once direct capture is selected, ignore delayed frames from
                            // the old decoder so they cannot overwrite a newer live JPEG frame.
                            if (direct != directCaptureActive.get()) return@use
                            val now = System.currentTimeMillis()
                            val previous = if (direct) lastDirectEncodedAtMs else lastEncodedAtMs
                            if (now - previous >= 200) {
                                if (direct) lastDirectEncodedAtMs = now else lastEncodedAtMs = now
                                try {
                                    val jpeg = toJpeg(it)
                                    if (jpeg.size <= MAX_JPEG_BYTES) {
                                        latestFrame = Snapshot(jpeg, now)
                                        lastError = null
                                        onFreshFrame?.invoke()
                                    } else {
                                        lastError = "RGBA snapshot JPEG exceeds the configured size limit."
                                    }
                                } catch (error: Exception) {
                                    lastError = error.message ?: error.javaClass.simpleName
                                }
                            }
                        }
                    }
                }
            }, handler)
        }
    }

    fun configure(format: MediaFormat) {
        if (!running.get() || decoder != null) return
        sourceFormat = format
        val now = System.currentTimeMillis()
        if (now - lastConfigureAttemptMs < 1_500L) return
        lastConfigureAttemptMs = now
        fun decoderFormat(): MediaFormat {
            return MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                for (key in listOf("csd-0", "csd-1", "csd-2")) {
                    if (format.containsKey(key)) {
                        val source = format.getByteBuffer(key)?.duplicate()
                        if (source != null) setByteBuffer(key, source)
                    }
                }
            }
        }
        var defaultCodecName: String? = null
        var defaultError: String? = null
        var candidate: MediaCodec? = null
        try {
            val created = MediaCodec.createDecoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            candidate = created
            defaultCodecName = created.name
            created.configure(decoderFormat(), imageReader?.surface, null, 0)
            created.start()
            decoder = created
            decoderReady = true
            lastError = null
            return
        } catch (error: Exception) {
            defaultError = error.message ?: error.javaClass.simpleName
            try { candidate?.stop() } catch (_: Exception) { }
            try { candidate?.release() } catch (_: Exception) { }
            candidate = null
        }
        val fallbackErrors = ArrayList<String>()
        val fallbackDecoders = try {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
                .filter { info ->
                    !info.isEncoder &&
                        info.name != defaultCodecName &&
                        info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, ignoreCase = true) }
                }
                .sortedWith(compareByDescending<android.media.MediaCodecInfo> { it.isHardwareAccelerated }.thenBy { it.name })
        } catch (_: Exception) {
            emptyList()
        }
        for (info in fallbackDecoders) {
            var fallback: MediaCodec? = null
            try {
                fallback = MediaCodec.createByCodecName(info.name)
                fallback.configure(decoderFormat(), imageReader?.surface, null, 0)
                fallback.start()
                decoder = fallback
                decoderReady = true
                lastError = null
                return
            } catch (error: Exception) {
                fallbackErrors += "${info.name}: ${error.message ?: error.javaClass.simpleName}"
                try { fallback?.stop() } catch (_: Exception) { }
                try { fallback?.release() } catch (_: Exception) { }
            }
        }
        decoder = null
        decoderReady = false
        lastError = buildString {
            append("默认 AVC 解码器不可用：").append(defaultError ?: "未知错误")
            if (fallbackErrors.isEmpty()) append("；系统未提供其他可用的 AVC 解码器")
            else append("；软件解码器尝试失败：").append(fallbackErrors.take(3).joinToString(" | "))
        }.take(240)
    }
    @Synchronized
    fun offer(data: ByteArray, ptsUs: Long, flags: Int) {
        if (!running.get() || (flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) return
        if (decoder == null) sourceFormat?.let { configure(it) }
        val d = decoder ?: return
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
            // A decoder runtime failure invalidates snapshot readiness. Release the
            // broken auxiliary decoder, but never interrupt the primary H.264 stream.
            lastError = error.message ?: error.javaClass.simpleName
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
                val frame = latestSnapshot()
                val timestamp = frame?.timestampMs ?: 0L
                val bytes = frame?.jpeg ?: ByteArray(0)
                val header = ByteBuffer.allocate(12).putLong(timestamp).putInt(bytes.size).array()
                val out = client.getOutputStream()
                out.write(header)
                if (bytes.isNotEmpty()) out.write(bytes)
                out.flush()
            } catch (_: Exception) { }
        }
    }

    private fun toJpeg(image: Image): ByteArray {
        val w = image.width
        val h = image.height
        require(w > 0 && h > 0) { "RGBA snapshot dimensions must be positive." }
        require(image.format == PixelFormat.RGBA_8888) {
            "Unexpected snapshot format: ${image.format}; expected RGBA_8888."
        }
        val plane = image.planes.singleOrNull()
            ?: throw IllegalArgumentException("RGBA snapshot must contain exactly one plane.")
        val pixels = RgbaFrameConverter.toArgbPixels(
            plane.buffer, w, h, plane.rowStride, plane.pixelStride
        )
        val bitmap = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
        try {
            val output = ByteArrayOutputStream()
            check(bitmap.compress(Bitmap.CompressFormat.JPEG, 72, output)) {
                "Android could not encode the RGBA snapshot as JPEG."
            }
            return output.toByteArray()
        } finally {
            bitmap.recycle()
        }
    }

    /**
     * Drop the decoder state when the upstream H.264 encoder is recreated.
     * Keep both ImageReader listeners/server alive; the next output format configures
     * a fresh decoder without reopening the MediaProjection session.
     */
    @Synchronized
    fun resetDecoderForEncoderRestart() {
        val previous = decoder
        decoder = null
        sourceFormat = null
        lastConfigureAttemptMs = 0L
        decoderReady = false
        latestFrame = null
        lastEncodedAtMs = 0L
        lastError = null
        try { previous?.stop() } catch (_: Exception) { }
        try { previous?.release() } catch (_: Exception) { }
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
        sourceFormat = null
        lastConfigureAttemptMs = 0L
        decoderReady = false
        imageReader?.let { reader ->
            synchronized(reader) {
                try { reader.setOnImageAvailableListener(null, null) } catch (_: Exception) { }
                try { reader.close() } catch (_: Exception) { }
            }
        }
        imageReader = null
        synchronized(directReaderLock) {
            directCaptureActive.set(false)
            directCaptureReader?.let { reader ->
                synchronized(reader) {
                    try { reader.setOnImageAvailableListener(null, null) } catch (_: Exception) { }
                    try { reader.close() } catch (_: Exception) { }
                }
            }
            directCaptureReader = null
        }
        try { imageThread.quitSafely() } catch (_: Exception) { }
        latestFrame = null
    }
}
