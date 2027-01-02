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

class ProjectionService:Service() {
 companion object {
  const val EXTRA_RESULT_CODE="result_code"; const val EXTRA_RESULT_DATA="result_data"
  private const val CHANNEL="faar_projection"; private const val PORT=18765
  @Volatile var isRunning=false; private set
  @Volatile var frameSnapshotAvailable=false; private set
  @Volatile var lastStartupError:String?=null; private set
  @Volatile var frameSnapshotError:String?=null; private set
  @Volatile var lastStopReason:String?=null; private set
  @Volatile private var activeFrameBridge:FrameSnapshotBridge?=null
  fun latestFrameSnapshot():FrameSnapshotBridge.Snapshot? = activeFrameBridge?.latestSnapshot()
  fun hasFreshFrame():Boolean = activeFrameBridge?.hasFreshFrame==true
 }
 private var projection:MediaProjection?=null; private var codec:MediaCodec?=null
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
 private val codecLock=Any()
 private var encoderRecoveryAttempts=0
 private var encoderTransientRetries=0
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
  val reduced=status>=PowerManager.THERMAL_STATUS_SEVERE
  val bitrate=if(reduced) (targetBitrate*0.55f).toInt() else targetBitrate
  synchronized(codecLock) {
   if(running.get()) try { codec?.setParameters(Bundle().apply { putInt(MediaCodec.PARAMETER_KEY_VIDEO_BITRATE,bitrate) }) } catch(_:Exception) {}
  }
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
   lastStopReason=null
   destroying.set(false)
   projectionStopRequested.set(false)
   getSharedPreferences("faar_settings",MODE_PRIVATE).edit()
    .remove("projection_last_stop_reason").remove("projection_last_error").remove("projection_last_stop_at").apply()
   val notification=Notification.Builder(this,CHANNEL)
    .setContentTitle("FAAR 屏幕视频服务运行中")
    .setContentText("H.264 18765 · JPEG 帧 18767")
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
     synchronized(codecLock) {
      if(destroying.get()) return
      projectionStopRequested.set(true)
      running.set(false)
      isRunning=false
      frameSnapshotAvailable=false
     }
     recordStopReason("Android 已结束屏幕共享会话","STOPPED_BY_SYSTEM",
      "可能是用户撤销授权、系统策略结束或屏幕共享被系统停止；需结合设备日志进一步区分。")
     stopSelf()
    }
   },Handler(Looper.getMainLooper()))
   startEncoder()
   if(projectionStopRequested.get() || !running.get() || !isRunning) {
    throw IllegalStateException("Android 在视频启动期间结束了屏幕共享会话")
   }
   startVideoServer()
   if(projectionStopRequested.get() || !running.get()) {
    throw IllegalStateException("屏幕共享会话在视频服务启动期间结束")
   }
   try { AuditLog.record(this,"屏幕采集会话","启动成功","STARTED","MediaProjection、H.264 编码器和视频服务已启动") } catch(_:Exception) {}
  } catch(error:Exception) {
   val detail=error.message ?: error.javaClass.simpleName
   isRunning=false
   frameSnapshotAvailable=false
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
  frameSnapshotError=null
  val snapshotBridge=try {
   FrameSnapshotBridge(width,height,PairingStore.token(this)).also { it.start() }
  } catch(error:Exception) {
   // JPEG snapshots are auxiliary to the primary H.264 stream.
   frameSnapshotError=error.message ?: error.javaClass.simpleName
   try { AuditLog.record(this,"帧快照桥接","启动失败","DEGRADED",error.message ?: error.javaClass.simpleName) } catch(_:Exception) {}
   null
  }
  frameBridge=snapshotBridge
  activeFrameBridge=snapshotBridge
  // A listener can start even when the AVC decoder cannot be configured.
  // Advertise snapshots only after a fresh JPEG has actually been decoded.
  frameSnapshotAvailable=false
  val format=MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC,width,height).apply {
   setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
   setInteger(MediaFormat.KEY_BIT_RATE,targetBitrate); setInteger(MediaFormat.KEY_FRAME_RATE,targetFps); setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,2)
  }
  val encoder=MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
  try {
   encoder.configure(format,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE)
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
   }
  } catch(error:Exception) {
   running.set(false)
   isRunning=false
   try { display?.release() } catch(_:Exception) {}
   display=null
   try { encoder.stop() } catch(_:Exception) {}
   try { encoderSurface?.release() } catch(_:Exception) {}
   encoderSurface=null
   try { encoder.release() } catch(_:Exception) {}
   codec=null
   throw error
  }
  Thread({ drainEncoder() },"FAAR-H264-Encoder").start()
 }
 private fun startVideoServer() {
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
    if(running.get()) failCaptureSession("视频服务异常",error)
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
  while(running.get()) {
   val current=codec ?: break
   val continueLoop=synchronized(codecLock) {
    if(!running.get() || codec!==current) {
     false
    } else {
     val index=try { current.dequeueOutputBuffer(info,100_000) } catch(error:Exception) {
      if(running.get() && recoverCodecFailure("输出读取失败",error)) {
       MediaCodec.INFO_TRY_AGAIN_LATER
      } else {
       if(running.get()) failCaptureSession("输出读取失败",error)
       null
      }
     }
     if(index==null) {
      false
     } else {
      if(index==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
       try {
        frameBridge?.configure(current.outputFormat)
        frameSnapshotAvailable=frameBridge?.hasFreshFrame==true
        frameSnapshotError=if(frameSnapshotAvailable) null else frameBridge?.lastError
       } catch(error:Exception) {
        if(running.get()) {
         failCaptureSession("输出格式读取失败",error)
        }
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
        codecResetDuringBuffer=running.get() && codecError?.isRecoverable==true &&
         recoverCodecFailure("输出帧处理失败",error)
        if(running.get() && !codecResetDuringBuffer) failCaptureSession("输出帧处理失败",error)
       } finally {
        if(!codecResetDuringBuffer) {
         try { current.releaseOutputBuffer(index,false) } catch(error:Exception) {
          val codecError=error as? MediaCodec.CodecException
          if(running.get() && !(codecError?.isRecoverable==true &&
              recoverCodecFailure("输出缓冲区释放失败",error))) {
           failCaptureSession("输出缓冲区释放失败",error)
          }
         }
        }
       }
      }
      running.get()
     }
    }
   }
   if(!continueLoop) break
  }
 }
 /**
  * Recover only codec failures Android explicitly marks recoverable/transient.
  * Reuse the existing VirtualDisplay and replace its Surface: Android 14+
  * permits only one createVirtualDisplay() call for each consent session.
  */
 private fun recoverCodecFailure(stage:String,error:Exception):Boolean {
  if(!running.get() || projectionStopRequested.get()) return false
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
   current.configure(format,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE)
   replacementSurface=current.createInputSurface()
   val activeDisplay=display ?: throw IllegalStateException("屏幕虚拟显示已释放，无法恢复编码器")
   activeDisplay.setSurface(replacementSurface)
   current.start()
   encoderSurface=replacementSurface
   replacementSurface=null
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
  if(lastStopReason==null && (isRunning || projection!=null)) {
   recordStopReason("屏幕采集服务已结束","STOPPED","采集服务生命周期结束；若非用户主动停止，请结合系统日志排查。")
  }
  // Projection owns only MediaProjection, encoder and video/frame endpoints.
  // BridgeServer is an independent runtime service and is controlled by the master switch.
  if(Build.VERSION.SDK_INT>=29) try { thermalManager?.removeThermalStatusListener(thermalListener) } catch(_:Exception) {}
  thermalManager=null
  isRunning=false; frameSnapshotAvailable=false; running.set(false)
  val snapshotBridge=frameBridge
  if(activeFrameBridge===snapshotBridge) activeFrameBridge=null
  snapshotBridge?.stop()
  frameBridge=null
  videoPeer?.close(); videoPeer=null; codecConfigPackets=emptyList(); try { server?.close() } catch(_:Exception) {}; server=null
  try { display?.release() } catch(_:Exception) {}; display=null
  try { projection?.stop() } catch(_:Exception) {}; projection=null
  synchronized(codecLock) {
   try { codec?.stop() } catch(_:Exception) {}
   try { encoderSurface?.release() } catch(_:Exception) {}; encoderSurface=null
   try { codec?.release() } catch(_:Exception) {}; codec=null
  }
  try { stopForeground(STOP_FOREGROUND_REMOVE) } catch(_:Exception) {}
  super.onDestroy()
 }
 override fun onBind(intent:Intent?)=null
}