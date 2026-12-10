package com.skypilot.companion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.SystemClock

class ScreenCaptureService : Service() {
    companion object {
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        private const val CHANNEL_ID = "skypilot_capture"
        private const val NOTIFICATION_ID = 7
        private const val FRAME_INTERVAL_MS = 200L
        private const val MAX_FRAME_WIDTH = 960
    }

    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var workerThread: HandlerThread? = null
    private var worker: Handler? = null
    private var lastFrameAt = 0L
    private var stopping = false

    override fun onCreate() {
        super.onCreate()
        workerThread = HandlerThread("SkyPilotFrameCapture").also { it.start() }
        worker = Handler(workerThread!!.looper)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("SkyPilot 正在后台观察")
            .setContentText("屏幕画面仅在本机内存处理；停止服务可结束观察")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else startForeground(NOTIFICATION_ID, notification)

        if (projection != null) return START_NOT_STICKY
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val data = if (Build.VERSION.SDK_INT >= 33) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION") (intent?.getParcelableExtra(EXTRA_RESULT_DATA) as? Intent)
        }
        if (resultCode == 0 || data == null) { stopCapture(); return START_NOT_STICKY }

        try {
            val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection = manager.getMediaProjection(resultCode, data)
            val metrics = resources.displayMetrics
            val width = metrics.widthPixels
            val height = metrics.heightPixels
            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 3)
            imageReader?.setOnImageAvailableListener({ consumeLatestFrame(it) }, worker)
            projection?.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() { stopCapture() }
            }, worker)
            virtualDisplay = projection?.createVirtualDisplay("SkyPilotContinuousCapture", width, height, metrics.densityDpi, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, imageReader?.surface, null, worker)
        } catch (_: Exception) { stopCapture() }
        return START_NOT_STICKY
    }

    private fun consumeLatestFrame(reader: ImageReader) {
        val now = SystemClock.elapsedRealtime()
        val image = try { reader.acquireLatestImage() } catch (_: Exception) { null } ?: return
        try {
            if (now - lastFrameAt < FRAME_INTERVAL_MS) return
            lastFrameAt = now
            imageToBitmap(image)?.let { CaptureFrameRepository.publish(it) }
        } finally { image.close() }
    }

    private fun imageToBitmap(image: Image): Bitmap? {
        val plane = image.planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride
        val width = image.width
        val height = image.height
        if (pixelStride < 4 || width <= 0 || height <= 0) return null
        val paddedWidth = width + (rowStride - pixelStride * width) / pixelStride
        val pixels = IntArray(paddedWidth * height)
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        for (y in 0 until height) for (x in 0 until width) {
            val i = y * rowStride + x * pixelStride
            if (i + 3 < bytes.size) {
                val r = bytes[i].toInt() and 255
                val g = bytes[i + 1].toInt() and 255
                val b = bytes[i + 2].toInt() and 255
                val a = bytes[i + 3].toInt() and 255
                pixels[y * paddedWidth + x] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        val full = Bitmap.createBitmap(pixels, paddedWidth, height, Bitmap.Config.ARGB_8888)
        val cropped = if (paddedWidth != width) Bitmap.createBitmap(full, 0, 0, width, height) else full
        if (cropped !== full) full.recycle()
        if (width <= MAX_FRAME_WIDTH) return cropped
        val scaledHeight = (height * (MAX_FRAME_WIDTH.toFloat() / width)).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(cropped, MAX_FRAME_WIDTH, scaledHeight, true)
        if (scaled !== cropped) cropped.recycle()
        return scaled
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL_ID, "SkyPilot 后台观察", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun stopCapture() {
        if (stopping) return
        stopping = true
        virtualDisplay?.release(); virtualDisplay = null
        imageReader?.setOnImageAvailableListener(null, null)
        imageReader?.close(); imageReader = null
        projection?.stop(); projection = null
        CaptureFrameRepository.clear()
        if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE) else { @Suppress("DEPRECATION") stopForeground(true) }
        stopSelf()
    }

    override fun onDestroy() {
        stopCapture()
        workerThread?.quitSafely()
        workerThread = null
        worker = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
