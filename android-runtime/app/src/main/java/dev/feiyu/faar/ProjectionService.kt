package dev.feiyu.faar

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import java.io.DataOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean

class ProjectionService : Service() {
    companion object {
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        private const val CHANNEL = "faar_projection"
        private const val PORT = 18765
    }

    private var projection: MediaProjection? = null
    private var codec: MediaCodec? = null
    private var display: VirtualDisplay? = null
    private var server: ServerSocket? = null
    private var client: Socket? = null
    private val running = AtomicBoolean(false)
    private var worker: Thread? = null
    private var width = 720
    private var height = 1280
    private var density = 1

    override fun onCreate() {
        super.onCreate()
        val metrics = resources.displayMetrics
        density = metrics.densityDpi
        val ratio = metrics.widthPixels.toFloat() / metrics.heightPixels.toFloat()
        if (ratio > 1f) { width = 1280; height = (1280 / ratio).toInt() }
        else { height = 1280; width = (1280 * ratio).toInt() }
        width = (width / 2) * 2
        height = (height / 2) * 2
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = Notification.Builder(this, CHANNEL)
            .setContentTitle("FAAR 屏幕视频服务运行中")
            .setContentText("H.264 本机视频端口：$PORT")
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setOngoing(true)
            .build()
        startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val data = if (Build.VERSION.SDK_INT >= 33) intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
            else @Suppress("DEPRECATION") (intent?.getParcelableExtra(EXTRA_RESULT_DATA) as? Intent)
        if (data == null || resultCode == 0) { stopSelf(); return START_NOT_STICKY }
        try {
            val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection = manager.getMediaProjection(resultCode, data)
            startEncoder()
            startServer()
        } catch (t: Throwable) {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startEncoder() {
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 2_500_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, 20)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
        }
        codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
            configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val surface = createInputSurface()
            start()
            display = projection?.createVirtualDisplay(
                "FAAR-H264", width, height, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, surface, null, null
            )
        }
        running.set(true)
        worker = Thread { drainEncoder() }.apply { name = "FAAR-H264-Encoder"; start() }
    }

    private fun startServer() {
        Thread {
            try {
                val s = ServerSocket()
                s.reuseAddress = true
                s.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT))
                server = s
                while (running.get()) {
                    val incoming = s.accept()
                    synchronized(this) {
                        try { client?.close() } catch (_: Exception) {}
                        client = incoming
                    }
                }
            } catch (_: Exception) { }
        }.apply { name = "FAAR-Video-Loopback"; start() }
    }

    private fun drainEncoder() {
        val info = MediaCodec.BufferInfo()
        while (running.get()) {
            val c = codec ?: break
            val index = try { c.dequeueOutputBuffer(info, 10_000) } catch (_: Exception) { break }
            if (index >= 0) {
                val buffer: ByteBuffer? = c.getOutputBuffer(index)
                if (buffer != null && info.size > 0) {
                    buffer.position(info.offset)
                    buffer.limit(info.offset + info.size)
                    val bytes = ByteArray(info.size)
                    buffer.get(bytes)
                    val flags = info.flags
                    synchronized(this) {
                        try {
                            val out = client?.getOutputStream()
                            if (out != null) {
                                val header = ByteBuffer.allocate(16)
                                    .putLong(info.presentationTimeUs)
                                    .putInt(flags)
                                    .putInt(bytes.size).array()
                                out.write(header)
                                out.write(bytes)
                                out.flush()
                            }
                        } catch (_: Exception) {
                            try { client?.close() } catch (_: Exception) {}
                            client = null
                        }
                    }
                }
                c.releaseOutputBuffer(index, false)
            }
        }
    }

    private fun createChannel() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "FAAR 屏幕采集", NotificationManager.IMPORTANCE_LOW))
    }

    override fun onDestroy() {
        running.set(false)
        try { client?.close() } catch (_: Exception) {}
        try { server?.close() } catch (_: Exception) {}
        try { display?.release() } catch (_: Exception) {}
        try { projection?.stop() } catch (_: Exception) {}
        try { codec?.stop() } catch (_: Exception) {}
        try { codec?.release() } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
