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
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.Bundle
import android.view.Surface
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

internal object ScreenFrameFallbackPolicy {
  const val FIRST_FRAME_TIMEOUT_MS = 3_000L

  fun shouldSwitchToDirectJpeg(
   encoderStartedAtMs: Long,
   nowMs: Long,
   hasFreshFrame: Boolean,
   snapshotOnly: Boolean
  ): Boolean {
   if(snapshotOnly || hasFreshFrame || encoderStartedAtMs<=0L || nowMs<encoderStartedAtMs) return false
   return nowMs-encoderStartedAtMs>=FIRST_FRAME_TIMEOUT_MS
  }
}

class ProjectionService:Service() {
 companion object {
  const val EXTRA_RESULT_CODE="result_code"; const val EXTRA_RESULT_DATA="result_data"
  private const val CHANNEL="faar_projection"; private const val PORT=18765
  @Volatile var isRunning=false; private set
  @Volatile var frameSnapshotAvailable=false; private set
  @Volatile var videoStreamAvailable=false; private set
  @Volatile var videoStreamError:String?=null; private set
  @Volatile var lastStartupError:String?=null; private set
  @Volatile var frameSnapshotError:String?=null; private set
  @Volatile var lastStopReason:String?=null; private set
  @Volatile private var activeFrameBridge:FrameSnapshotBridge?=null
  fun latestFrameSnapshot():FrameSnapshotBridge.Snapshot? = activeFrameBridge?.latestSnapshot()
  fun hasFreshFrame():Boolean {
   val ready=activeFrameBridge?.hasFreshFrame==true
   frameSnapshotAvailable=ready
   return ready
  }
 }
 private var projection:MediaProjection?=null
 @Volatile private var codec:MediaCodec?=null
 private var display:VirtualDisplay?=null; private var server:ServerSocket?=null
 private var frameBridge:FrameSnapshotBridge?=null
 private var encoderSurface:Surface?=null
 private class VideoPeer(val socket:Socket) {
  val packets=ArrayBlockingQueue<ByteArray>(40)
  fun close() { packets.clear(); try { socket.close() } catch (_:Exception) {} }
 }
 @Volatile private var videoPeer:VideoPeer?=null
 @Volatile private var codecConfigPackets:List<ByteArray> = emptyList()
 private val running=AtomicBoolean(false)
 private val startupInProgress=AtomicBoolean(false)
 private val destroying=AtomicBoolean(false)
 private val projectionStopRequested=AtomicBoolean(false)
 private val snapshotOnlyMode=AtomicBoolean(false)
 private val codecLock=Any()
 private val pendingEncoderBitrate=AtomicInteger(0)
 @Volatile private var frameWatchdogThread:Thread?=null
 private var decoderFailureSinceMs=0L
 private var encoderStartedAtMs=0L
 @Volatile private var snapshotOnlyStartedAtMs=0L
 private var encoderRecoveryAttempts=0
 private var encoderTransientRetries=0
 private val firstFrameRecorded=AtomicBoolean(false)
 private fun recordStopReason(reason:String,result:String="STOPPED",detail:String="") {
  lastStopReason=reason
  getSharedPreferences("faar_settings",MODE_PRIVATE).edit()
   .putString("projection_last_stop_reason",reason)
   .putString("projection_last_error",detail)
   .putLong("projection_last_stop_at",System.currentTimeMillis()).apply()
  try { AuditLog.record(this,"屏幕采集会话",reason,result,detail) } catch(_:Exception) {}
 }
 private var width=720; private var height=1280; private var density=1
 private var targetBitrate=2500000; private var targetFps=20
 private var thermalManager:PowerManager?=null
 private val thermalListener=PowerManager.OnThermalStatusChangedListener { status ->
  // PowerManager may dispatch this callback on the main thread. Never call MediaCodec
  // or wait for codecLock here: the encoder drain path can be inside a vendor codec.
  val reduced=status>=PowerManager.THERMAL_STATUS_SEVERE
  pendingEncoderBitrate.set(if(reduced) (targetBitrate*0.55f).toInt() else targetBitrate)
 }
 override fun onCreate() {
  super.onCreate()
  val m=resources.displayMetrics; density=m.densityDpi
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  when(prefs.getString("video_profile","balanced")) {
   "economy" -> { targetBitrate=1200000; targetFps=15 }
   "quality" -> { targetBitrate=5000000; targetFps=30 }
   else -> { targetBitrate=2500000; targetFps=20 }
  }
  val ratio=m.widthPixels.toFloat()/m.heightPixels.toFloat()
  val maxLong=if(prefs.getString("video_profile","balanced")=="quality") 1920 else 1280
  if(ratio>1f) { width=maxLong; height=(maxLong/ratio).toInt() } else { height=maxLong; width=(maxLong*ratio).toInt() }
  width=(width/2)*2; height=(height/2)*2
  if(Build.VERSION.SDK_INT>=29) {
   thermalManager=getSystemService(POWER_SERVICE) as PowerManager
   try { thermalManager?.addThermalStatusListener(thermalListener) } catch(_:Exception) {}
  }
  createChannel()
 }
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
  if(isRunning || running.get()) return START_NOT_STICKY
  if(!startupInProgress.compareAndSet(false,true)) return START_NOT_STICKY
  try {
   if(!getSharedPreferences("faar_settings",MODE_PRIVATE).getBoolean("runtime_master_enabled",false)) {
    recordStopReason("运行总开关已关闭","BLOCKED")
    stopSelf(startId)
    return START_NOT_STICKY
   }
   lastStartupError=null
   frameSnapshotError=null
   videoStreamAvailable=false
   videoStreamError=null
   snapshotOnlyMode.set(false)
   decoderFailureSinceMs=0L
   encoderStartedAtMs=0L
   lastStopReason=null
   destroying.set(false)
   projectionStopRequested.set(false)
   getSharedPreferences("faar_settings",MODE_PRIVATE).edit()
    .remove("projection_last_stop_reason").remove("projection_last_error").remove("projection_last_stop_at").apply()
   val notification=Notification.Builder(this,CHANNEL)
    .setContentTitle("FAAR 屏幕采集服务运行中")
    .setContentText("本机屏幕识别与视频流按设备能力运行")
    .setSmallIcon(android.R.drawable.presence_video_online).setOngoing(true).build()
   startForeground(1,notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
   val resultCode=intent?.getIntExtra(EXTRA_RESULT_CODE,0) ?: 0
   val resultData=if(Build.VERSION.SDK_INT>=33)
    intent?.getParcelableExtra(EXTRA_RESULT_DATA,Intent::class.java)
   else @Suppress("DEPRECATION") (intent?.getParcelableExtra(EXTRA_RESULT_DATA) as? Intent)
   if(resultData==null || resultCode==0) {
    recordStopReason("缺少有效的屏幕采集授权数据","BLOCKED")
    stopForeground(STOP_FOREGROUND_REMOVE)
    stopSelf(startId)
    return START_NOT_STICKY
   }
   val manager=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
   val activeProjection=manager.getMediaProjection(resultCode,resultData)
    ?: throw IllegalStateException("Android 未能创建 MediaProjection 会话")
   projection=activeProjection
   activeProjection.registerCallback(object:MediaProjection.Callback() {
    override fun onStop() {
     if(destroying.get()) return
     projectionStopRequested.set(true)
     running.set(false)
     isRunning=false
     frameSnapshotAvailable=false
     recordStopReason("Android 已结束屏幕共享会话","STOPPED_BY_SYSTEM",
      "可能是用户撤销授权、系统策略结束或屏幕共享被系统停止；需结合设备日志进一步区分。")
     DeviceDiagnostics.record(this@ProjectionService,"WARN","屏幕采集会话","MediaProjection 回调报告系统已结束授权会话")
     stopSelf()
    }
   },Handler(Looper.getMainLooper()))
   startEncoder()
   if(running.get()) startFrameWatchdog()
   if(projectionStopRequested.get() || !running.get() || !isRunning) {
    throw IllegalStateException("Android 在视频启动期间结束了屏幕共享会话")
   }
   if(videoStreamAvailable && !snapshotOnlyMode.get()) {
    try { startVideoServer() }
    catch(error:Exception) {
     switchToSnapshotOnlyMode("H.264 本机视频监听不可用：${error.message ?: error.javaClass.simpleName}")
    }
   }
   if(projectionStopRequested.get() || !running.get()) {
    throw IllegalStateException("屏幕共享会话在视频服务启动期间结束")
   }
   try {
    AuditLog.record(
     this,"屏幕采集会话",
     if(videoStreamAvailable) "屏幕采集会话已启动" else "屏幕采集与本机识别模式已启动",
     if(videoStreamAvailable) "STARTED" else "DEGRADED",
     if(videoStreamAvailable) "MediaProjection 与 H.264 编码器/视频服务已启动；本机识别仍需等待实时首帧。"
      else (videoStreamError ?: "本机 JPEG 识别已启动；连续 H.264 视频流未启用。")
    )
   } catch(_:Exception) {}
  } catch(error:Exception) {
   val detail=error.message ?: error.javaClass.simpleName
   isRunning=false
   frameSnapshotAvailable=false
   videoStreamAvailable=false
   videoStreamError=detail
   running.set(false)
   if (!projectionStopRequested.get()) {
    lastStartupError=detail
    recordStopReason("屏幕采集启动失败","FAILED",detail)
   } else {
    lastStartupError=null
   }
   try { stopForeground(STOP_FOREGROUND_REMOVE) } catch(_:Exception) {}
   stopSelf(startId)
  } finally {
   startupInProgress.set(false)
  }
  return START_NOT_STICKY
 }
 private fun startEncoder() {
  encoderRecoveryAttempts=0
  encoderTransientRetries=0
  decoderFailureSinceMs=0L
  encoderStartedAtMs=0L
  frameSnapshotError=null
  firstFrameRecorded.set(false)
  DeviceDiagnostics.record(this,"INFO","屏幕采集会话","开始建立授权画面帧通道")
  val snapshotBridge=try {
   FrameSnapshotBridge(width,height,PairingStore.token(this)) {
    frameSnapshotAvailable=true
    frameSnapshotError=null
    if(firstFrameRecorded.compareAndSet(false,true)) {
     DeviceDiagnostics.record(this,"INFO","屏幕采集帧","首帧已生成；本机 OCR 可读取新鲜画面")
    }
   }.also {
    it.start()
    DeviceDiagnostics.record(this,"INFO","屏幕采集帧","JPEG 图像读取器已启动，等待画面帧")
   }
  } catch(error:Exception) {
   frameSnapshotError=error.message ?: error.javaClass.simpleName
   try { AuditLog.record(this,"帧快照桥接","启动失败","DEGRADED",error.message ?: error.javaClass.simpleName) } catch(_:Exception) {}
   null
  }
  frameBridge=snapshotBridge
  activeFrameBridge=snapshotBridge
  frameSnapshotAvailable=false
  val format=MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC,width,height).apply {
   setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
   setInteger(MediaFormat.KEY_BIT_RATE,targetBitrate); setInteger(MediaFormat.KEY_FRAME_RATE,targetFps); setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,2)
  }
  val encoder=try {
   createConfiguredAvcEncoder(format)
  } catch(error:Exception) {
   startSnapshotOnlyCapture(
    "当前设备无法建立 H.264 编码器：${error.message ?: error.javaClass.simpleName}"
   )
   return
  }
  try {
   val surface=encoder.createInputSurface()
   encoderSurface=surface
   encoder.start()
   val virtualDisplay=projection?.createVirtualDisplay(
    "FAAR-H264",width,height,density,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,surface,null,null
   ) ?: throw IllegalStateException("Android did not create the screen-capture virtual display.")
   codec=encoder
   display=virtualDisplay
   synchronized(codecLock) {
    if(projectionStopRequested.get() || destroying.get()) {
     throw IllegalStateException("MediaProjection 在编码器启动期间已结束")
    }
    running.set(true)
    isRunning=true
    videoStreamAvailable=true
    videoStreamError=null
    encoderStartedAtMs=System.currentTimeMillis()
    snapshotOnlyMode.set(false)
   }
  } catch(error:Exception) {
   if(projectionStopRequested.get() || destroying.get()) throw error
   try { display?.release() } catch(_:Exception) {}
   display=null
   val failedSurface=encoderSurface
   encoderSurface=null
   codec=null
   Thread({
    try { encoder.stop() } catch(_:Exception) {}
    try { encoder.release() } catch(_:Exception) {}
    try { failedSurface?.release() } catch(_:Exception) {}
   },"FAAR-Codec-Startup-Teardown").apply {
    isDaemon=true
    start()
   }
   try {
    startSnapshotOnlyCapture(
     "H.264 编码启动失败，已切换为本机 JPEG 识别：${error.message ?: error.javaClass.simpleName}"
    )
   } catch(fallbackError:Exception) {
    throw IllegalStateException(
     "H.264 启动失败：${error.message ?: error.javaClass.simpleName}；JPEG 降级也失败：${fallbackError.message ?: fallbackError.javaClass.simpleName}",
     fallbackError
    )
   }
   return
  }
  Thread({ drainEncoder() },"FAAR-H264-Encoder").apply {
   isDaemon=true
   start()
  }
 }

 private fun createConfiguredAvcEncoder(format:MediaFormat):MediaCodec {
  val failures=ArrayList<String>()
  val candidates=MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
   .filter { info ->
    info.isEncoder && info.supportedTypes.any {
     it.equals(MediaFormat.MIMETYPE_VIDEO_AVC,ignoreCase=true)
    }
   }
   .sortedWith(compareByDescending<MediaCodecInfo> { it.isHardwareAccelerated }.thenBy { it.name })
  for(info in candidates) {
   val capabilities=try { info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC) }
    catch(error:Exception) { failures += "${info.name}: ${error.message}"; continue }
   if(!capabilities.colorFormats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)) continue
   var candidate:MediaCodec?=null
   try {
    candidate=MediaCodec.createByCodecName(info.name)
    candidate.configure(format,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE)
    return candidate
   } catch(error:Exception) {
    failures += "${info.name}: ${error.message ?: error.javaClass.simpleName}"
    try { candidate?.stop() } catch(_:Exception) {}
    try { candidate?.release() } catch(_:Exception) {}
   }
  }
  throw IllegalStateException(
   "没有可用的 AVC Surface 编码器" +
    if(failures.isEmpty()) "（设备未提供兼容编码器）" else "：" + failures.take(4).joinToString(" | ")
  )
 }

 private fun startSnapshotOnlyCapture(reason:String) {
  if(!snapshotOnlyMode.compareAndSet(false,true)) return
  val target=frameBridge?.startDirectCapture()
   ?: throw IllegalStateException("独立 JPEG 图像读取器不可用，无法启动本机识别降级")
  // Switch the VirtualDisplay first. The JPEG reader must start receiving frames
  // before any potentially slow vendor MediaCodec teardown is attempted.
  val activeDisplay=display
  if(activeDisplay!=null) {
   activeDisplay.setSurface(target)
  } else {
   display=projection?.createVirtualDisplay(
    "FAAR-JPEG",width,height,density,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,target,null,null
   ) ?: throw IllegalStateException("Android 未能创建 JPEG 屏幕采集显示")
  }
  videoStreamAvailable=false
  encoderStartedAtMs=0L
  snapshotOnlyStartedAtMs=System.currentTimeMillis()
  frameBridge?.resetDecoderForEncoderRestart()
  var previousCodec:MediaCodec?=null
  var previousSurface:Surface?=null
  synchronized(codecLock) {
   previousCodec=codec
   codec=null
   previousSurface=encoderSurface
   encoderSurface=null
  }
  // Codec shutdown is deliberately isolated from the main thread and frame reader.
  Thread({
   try { previousCodec?.stop() } catch(_:Exception) {}
   try { previousCodec?.release() } catch(_:Exception) {}
   try { previousSurface?.release() } catch(_:Exception) {}
  },"FAAR-Codec-Teardown").apply {
   isDaemon=true
   start()
  }
  try { server?.close() } catch(_:Exception) {}
  server=null
  videoPeer?.close()
  videoPeer=null
  codecConfigPackets=emptyList()
  synchronized(codecLock) {
   if(projectionStopRequested.get() || destroying.get()) {
    throw IllegalStateException("MediaProjection 会话已结束，无法切换 JPEG 识别")
   }
   running.set(true)
   isRunning=true
   videoStreamAvailable=false
   videoStreamError=reason.take(220)
   frameSnapshotAvailable=false
   frameSnapshotError=null
  }
  try {
   AuditLog.record(this,"屏幕采集会话","启用 JPEG 本机识别模式","DEGRADED",reason.take(220))
  } catch(_:Exception) {}
  DeviceDiagnostics.record(this,"WARN","屏幕采集会话","已切换直接 JPEG 画面采集以保障本机识别：" + reason.take(180))
 }

 private fun startFrameWatchdog() {
  frameWatchdogThread?.interrupt()
  val watcher=Thread({
   var jpegFailureReported=false
   var jpegSurfaceRetryCount=0
   while(running.get() && !destroying.get()) {
    val now=System.currentTimeMillis()
    val fresh=frameBridge?.hasFreshFrame==true
    if(!snapshotOnlyMode.get() && ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(
      encoderStartedAtMs,now,fresh,false
    )) {
     val reason=frameBridge?.lastError
      ?: "独立帧看门狗检测到 H.264 路径未持续产生新鲜帧，切换直接 JPEG"
     switchToSnapshotOnlyMode(reason)
    } else if(snapshotOnlyMode.get()) {
     if(fresh) {
      jpegFailureReported=false
      frameSnapshotError=null
     } else if(snapshotOnlyStartedAtMs>0L && now-snapshotOnlyStartedAtMs>=5_000L) {
      if(!jpegFailureReported) {
       frameSnapshotError="直接 JPEG 采集已启动，但 5 秒内没有生成新鲜画面帧。请检查 MediaProjection 会话和 ImageReader。"
       DeviceDiagnostics.record(this,"ERROR","屏幕采集帧",frameSnapshotError!!)
       jpegFailureReported=true
      }
      if(jpegSurfaceRetryCount<1) {
       jpegSurfaceRetryCount++
       try {
        val target=frameBridge?.captureSurface
         ?: throw IllegalStateException("JPEG ImageReader Surface 已释放")
        display?.setSurface(null)
        Thread.sleep(120L)
        display?.setSurface(target)
        snapshotOnlyStartedAtMs=System.currentTimeMillis()
        jpegFailureReported=false
        DeviceDiagnostics.record(this,"WARN","屏幕采集帧","已执行一次 JPEG Surface 重新绑定")
       } catch(error:Exception) {
        frameSnapshotError="JPEG Surface 重新绑定失败：" + (error.message ?: error.javaClass.simpleName)
        DeviceDiagnostics.record(this,"ERROR","屏幕采集帧",frameSnapshotError!!)
       }
      }
     }
    }
    try { Thread.sleep(400L) } catch(_:InterruptedException) {
     Thread.currentThread().interrupt()
     break
    }
   }
  },"FAAR-Frame-Watchdog").apply {
   isDaemon=true
  }
  frameWatchdogThread=watcher
  watcher.start()
 }
 private fun switchToSnapshotOnlyMode(reason:String) {
  if(snapshotOnlyMode.get() || !running.get()) return
  try {
   startSnapshotOnlyCapture(
    "H.264 帧解码在此设备上不可用，已切换为直接 JPEG 识别：$reason"
   )
  } catch(error:Exception) {
   failCaptureSession("切换 JPEG 识别模式失败",error)
  }
 }
 private fun startVideoServer() {
  if(!videoStreamAvailable || snapshotOnlyMode.get()) return
  if(projectionStopRequested.get() || destroying.get()) {
   throw IllegalStateException("MediaProjection 会话已结束，不能启动视频监听")
  }
  val listener=ServerSocket()
  listener.reuseAddress=true
  listener.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"),PORT))
  server=listener
  Thread({
   try {
    while(running.get()) {
     val incoming=listener.accept()
     if (!authenticateVideoClient(incoming)) { try { incoming.close() } catch (_:Exception) {}; continue }
     val next=VideoPeer(incoming)
     val previous=videoPeer
     videoPeer=next
     codecConfigPackets.forEach { next.packets.offer(it) }
     previous?.close()
     Thread({ writeVideo(next) },"FAAR-H264-Writer").start()
    }
   } catch(error:Exception) {
    if(running.get() && !snapshotOnlyMode.get()) {
     switchToSnapshotOnlyMode("H.264 视频监听异常：${error.message ?: error.javaClass.simpleName}")
    }
   }
  },"FAAR-Video-Loopback").start()
 }
 private fun authenticateVideoClient(socket:Socket):Boolean {
  return try {
   socket.soTimeout=2000
   val bytes=ByteArrayOutputStream()
   val input=socket.getInputStream()
   val deadlineNanos=System.nanoTime()+TimeUnit.SECONDS.toNanos(2)
   while(bytes.size()<128) {
    val remainingNanos=deadlineNanos-System.nanoTime()
    if(remainingNanos<=0L) return false
    socket.soTimeout=maxOf(1,(remainingNanos/1_000_000L).coerceAtMost(2000L).toInt())
    val value=input.read()
    if(value<0) return false
    if(value==10) break
    bytes.write(value)
   }
   val supplied=bytes.toString(Charsets.UTF_8.name()).removeSuffix("\r")
   val expected=PairingStore.token(this)
   val valid=MessageDigest.isEqual(supplied.toByteArray(Charsets.UTF_8),expected.toByteArray(Charsets.UTF_8))
   if(valid) socket.soTimeout=0
   valid
  } catch(_:Exception) { false }
 }
 private fun writeVideo(peer:VideoPeer) {
  try {
   val output=peer.socket.getOutputStream()
   while(running.get() && videoPeer===peer && !peer.socket.isClosed) {
    val packet=peer.packets.poll(1,TimeUnit.SECONDS) ?: continue
    output.write(packet)
    output.flush()
   }
  } catch(_:Exception) {
  } finally {
   if(videoPeer===peer) videoPeer=null
   peer.close()
  }
 }
 private fun drainEncoder() {
  val info=MediaCodec.BufferInfo()
  while(running.get() && !snapshotOnlyMode.get()) {
   val current=codec ?: break
   if(!running.get() || snapshotOnlyMode.get() || codec!==current) break
   var snapshotFallbackReason:String?=null
   // Do not hold codecLock across dequeueOutputBuffer(). Some OEM codec
   // implementations can stall in native code far beyond the requested timeout.
   // The watchdog must remain able to redirect the VirtualDisplay to JPEG.
   val index: Int?=try {
    current.dequeueOutputBuffer(info,100_000)
   } catch(error:Exception) {
    if(running.get() && !snapshotOnlyMode.get() &&
       recoverCodecFailure("输出读取失败",error)) {
     MediaCodec.INFO_TRY_AGAIN_LATER
    } else {
     snapshotFallbackReason="H.264 编码器输出读取失败：" + (error.message ?: error.javaClass.simpleName)
     null
    }
   }
   if(index==null) {
    if(!snapshotFallbackReason.isNullOrBlank()) {
     switchToSnapshotOnlyMode(snapshotFallbackReason!!)
     break
    }
    continue
   }
   if(!running.get() || snapshotOnlyMode.get() || codec!==current) break
   if(index==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
    try {
     frameBridge?.configure(current.outputFormat)
     frameSnapshotAvailable=frameBridge?.hasFreshFrame==true
     frameSnapshotError=if(frameSnapshotAvailable) null else frameBridge?.lastError
    } catch(error:Exception) {
     snapshotFallbackReason="H.264 输出格式读取失败：" + (error.message ?: error.javaClass.simpleName)
    }
   } else if(index>=0) {
    var codecResetDuringBuffer=false
    try {
     val buffer=current.getOutputBuffer(index)
     if(buffer!=null && info.size>0) {
      buffer.position(info.offset)
      buffer.limit(info.offset+info.size)
      val bytes=ByteArray(info.size)
      buffer.get(bytes)
      frameBridge?.offer(bytes,info.presentationTimeUs,info.flags)
      frameSnapshotAvailable=frameBridge?.hasFreshFrame==true
      frameSnapshotError=if(frameSnapshotAvailable) null else frameBridge?.lastError
      val bridge=frameBridge
      if(bridge?.decoderReady==true) {
       decoderFailureSinceMs=0L
      } else if(!bridge?.lastError.isNullOrBlank()) {
       if(decoderFailureSinceMs==0L) decoderFailureSinceMs=System.currentTimeMillis()
       if(System.currentTimeMillis()-decoderFailureSinceMs>=5_000L) {
        snapshotFallbackReason=bridge?.lastError
       }
      }
      val packet=ByteBuffer.allocate(16+bytes.size)
       .putLong(info.presentationTimeUs).putInt(info.flags).putInt(bytes.size).put(bytes).array()
      if((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG)!=0) {
       codecConfigPackets=(codecConfigPackets+packet).takeLast(4)
      }
      val peer=videoPeer
      if(peer!=null && !peer.packets.offer(packet)) {
       if(videoPeer===peer) videoPeer=null
       peer.close()
      }
      encoderTransientRetries=0
     }
    } catch(error:Exception) {
     val codecError=error as? MediaCodec.CodecException
     codecResetDuringBuffer=running.get() && !snapshotOnlyMode.get() &&
      codecError?.isRecoverable==true && recoverCodecFailure("输出帧处理失败",error)
     if(running.get() && !codecResetDuringBuffer && !snapshotOnlyMode.get()) {
      snapshotFallbackReason="H.264 输出帧处理失败：" + (error.message ?: error.javaClass.simpleName)
     }
    } finally {
     if(!codecResetDuringBuffer && !snapshotOnlyMode.get() && codec===current) {
      try { current.releaseOutputBuffer(index,false) } catch(error:Exception) {
       val codecError=error as? MediaCodec.CodecException
       if(running.get() && !snapshotOnlyMode.get() &&
          !(codecError?.isRecoverable==true && recoverCodecFailure("输出缓冲区释放失败",error))) {
        snapshotFallbackReason="H.264 输出缓冲区释放失败：" + (error.message ?: error.javaClass.simpleName)
       }
      }
     }
    }
   }
   if(!running.get() || snapshotOnlyMode.get()) break
   val requestedBitrate=pendingEncoderBitrate.getAndSet(0)
   if(requestedBitrate>0 && codec===current) {
    try {
     current.setParameters(Bundle().apply {
      putInt(MediaCodec.PARAMETER_KEY_VIDEO_BITRATE,requestedBitrate)
     })
    } catch(error:Exception) {
     DeviceDiagnostics.record(this,"WARN","屏幕采集编码器","热状态码率调整失败：" +
      (error.message ?: error.javaClass.simpleName).take(120))
    }
   }
   if(snapshotFallbackReason.isNullOrBlank() &&
      ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(
       encoderStartedAtMs,System.currentTimeMillis(),frameBridge?.hasFreshFrame==true,snapshotOnlyMode.get()
      )) {
    snapshotFallbackReason=frameBridge?.lastError
     ?: "H.264 编码/解码路径在 ${ScreenFrameFallbackPolicy.FIRST_FRAME_TIMEOUT_MS}ms 内未生成首帧"
   }
   if(!snapshotFallbackReason.isNullOrBlank()) {
    switchToSnapshotOnlyMode(snapshotFallbackReason!!)
    break
   }
  }
 }
 /**
  * Recover only codec failures Android explicitly marks recoverable/transient.
  * Reuse the existing VirtualDisplay and replace its Surface: Android 14+
  * permits only one createVirtualDisplay() call for each consent session.
  */
 private fun recoverCodecFailure(stage:String,error:Exception):Boolean {
  if(!running.get() || projectionStopRequested.get() || snapshotOnlyMode.get()) return false
  val codecError=error as? MediaCodec.CodecException ?: return false
  if(codecError.isTransient) {
   if(encoderTransientRetries>=3) return false
   encoderTransientRetries++
   try { Thread.sleep(150L*encoderTransientRetries) } catch(_:InterruptedException) {
    Thread.currentThread().interrupt()
    return false
   }
   try {
    AuditLog.record(this,"屏幕采集会话","编码器瞬时重试","RETRYING",
     "stage=$stage; attempt=$encoderTransientRetries; ${error.message ?: error.javaClass.simpleName}")
   } catch(_:Exception) {}
   return running.get() && !projectionStopRequested.get()
  }
  if(!codecError.isRecoverable || encoderRecoveryAttempts>=2) return false
  encoderRecoveryAttempts++
  val current=codec ?: return false
  var replacementSurface:Surface?=null
  return try {
   val oldSurface=encoderSurface
   val format=MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC,width,height).apply {
    setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
    setInteger(MediaFormat.KEY_BIT_RATE,targetBitrate)
    setInteger(MediaFormat.KEY_FRAME_RATE,targetFps)
    setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,2)
   }
   current.stop()
   if(snapshotOnlyMode.get() || !running.get()) return false
   current.configure(format,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE)
   replacementSurface=current.createInputSurface()
   val activeDisplay=display ?: throw IllegalStateException("屏幕虚拟显示已释放，无法恢复编码器")
   if(snapshotOnlyMode.get() || !running.get()) {
    try { replacementSurface?.release() } catch(_:Exception) {}
    replacementSurface=null
    return false
   }
   activeDisplay.setSurface(replacementSurface)
   if(snapshotOnlyMode.get() || !running.get()) {
    try { activeDisplay.setSurface(frameBridge?.captureSurface) } catch(_:Exception) {}
    try { replacementSurface?.release() } catch(_:Exception) {}
    replacementSurface=null
    return false
   }
   current.start()
   encoderSurface=replacementSurface
   replacementSurface=null
   if(snapshotOnlyMode.get() || !running.get()) {
    val abandonedSurface=encoderSurface
    encoderSurface=null
    try { activeDisplay.setSurface(frameBridge?.captureSurface) } catch(_:Exception) {}
    try { abandonedSurface?.release() } catch(_:Exception) {}
    return false
   }
   try { oldSurface?.release() } catch(_:Exception) {}
   frameBridge?.resetDecoderForEncoderRestart()
   frameSnapshotAvailable=false
   frameSnapshotError=null
   codecConfigPackets=emptyList()
   val stalePeer=videoPeer
   videoPeer=null
   stalePeer?.close()
   encoderTransientRetries=0
   try {
    AuditLog.record(this,"屏幕采集会话","MediaCodec 已恢复","RECOVERED",
     "stage=$stage; attempt=$encoderRecoveryAttempts; VirtualDisplay 与原授权会话保持不变。")
   } catch(_:Exception) {}
   true
  } catch(recoveryError:Exception) {
   try { replacementSurface?.release() } catch(_:Exception) {}
   try {
    AuditLog.record(this,"屏幕采集会话","MediaCodec 恢复失败","FAILED",
     "stage=$stage; attempt=$encoderRecoveryAttempts; ${recoveryError.message ?: recoveryError.javaClass.simpleName}")
   } catch(_:Exception) {}
   false
  }
 }

 private fun failCaptureSession(stage:String,error:Exception) {
  if(!running.getAndSet(false)) return
  isRunning=false
  frameSnapshotAvailable=false
  videoStreamAvailable=false
  videoStreamError=error.message ?: error.javaClass.simpleName
  recordStopReason("屏幕采集运行故障：$stage","FAILED",error.message ?: error.javaClass.simpleName)
  Handler(Looper.getMainLooper()).post { stopSelf() }
 }
 private fun createChannel() {
  val manager=getSystemService(NOTIFICATION_SERVICE) as NotificationManager
  manager.createNotificationChannel(NotificationChannel(CHANNEL,"FAAR 屏幕采集",NotificationManager.IMPORTANCE_LOW))
 }
 override fun onDestroy() {
  destroying.set(true)
  projectionStopRequested.set(true)
  frameWatchdogThread?.interrupt()
  frameWatchdogThread=null
  pendingEncoderBitrate.set(0)
  if(lastStopReason==null && (isRunning || projection!=null)) {
   recordStopReason("屏幕采集服务已结束","STOPPED","采集服务生命周期结束；若非用户主动停止，请结合系统日志排查。")
  }
  // Projection owns only MediaProjection, encoder and video/frame endpoints.
  // BridgeServer is an independent runtime service and is controlled by the master switch.
  if(Build.VERSION.SDK_INT>=29) try { thermalManager?.removeThermalStatusListener(thermalListener) } catch(_:Exception) {}
  thermalManager=null
  isRunning=false; frameSnapshotAvailable=false; videoStreamAvailable=false
  videoStreamError=null; snapshotOnlyMode.set(false); encoderStartedAtMs=0L; running.set(false)
  val snapshotBridge=frameBridge
  if(activeFrameBridge===snapshotBridge) activeFrameBridge=null
  frameBridge=null
  videoPeer?.close(); videoPeer=null; codecConfigPackets=emptyList(); try { server?.close() } catch(_:Exception) {}; server=null
  val displayToRelease=display
  display=null
  val projectionToStop=projection
  projection=null
  var codecToRelease:MediaCodec?=null
  var surfaceToRelease:Surface?=null
  synchronized(codecLock) {
   codecToRelease=codec
   codec=null
   surfaceToRelease=encoderSurface
   encoderSurface=null
  }
  // ImageReader/decoder and projection teardown may enter vendor code too.
  // Keep the service destruction callback short and release every capture resource off-main.
  Thread({
   try { snapshotBridge?.stop() } catch(_:Exception) {}
   try { displayToRelease?.release() } catch(_:Exception) {}
   try { projectionToStop?.stop() } catch(_:Exception) {}
   try { codecToRelease?.stop() } catch(_:Exception) {}
   try { codecToRelease?.release() } catch(_:Exception) {}
   try { surfaceToRelease?.release() } catch(_:Exception) {}
  },"FAAR-Capture-Final-Teardown").apply {
   isDaemon=true
   start()
  }
  try { stopForeground(STOP_FOREGROUND_REMOVE) } catch(_:Exception) {}
  super.onDestroy()
 }
 override fun onBind(intent:Intent?)=null
}