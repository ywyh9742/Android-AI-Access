package dev.feiyu.faar
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

enum class GestureDispatchOutcome { COMPLETED, NOT_DISPATCHED, UNKNOWN }

data class AccessibilityActionResult(
    val status: ExecutionStatus,
    val summary: String,
    val output: Map<String, String> = emptyMap(),
    val errorCode: String? = null
)

class FaarAccessibilityService:AccessibilityService() {
 companion object {
  @Volatile var active:FaarAccessibilityService?=null
   private set
  fun isConnected():Boolean = active != null
  fun canRetrieveWindowContent():Boolean = active?.let { service ->
   runCatching { service.serviceInfo.canRetrieveWindowContent }.getOrDefault(false)
  } ?: false
  fun canPerformGestures():Boolean = active?.let(::hasGestureCapability) == true
  private fun hasGestureCapability(service: FaarAccessibilityService): Boolean = runCatching {
   service.serviceInfo.capabilities and AccessibilityServiceInfo.CAPABILITY_CAN_PERFORM_GESTURES != 0
  }.getOrDefault(false)
  fun isEnabledInSystemSettings(context:android.content.Context):Boolean {
   val enabled=android.provider.Settings.Secure.getString(
    context.contentResolver,android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
   val expected=android.content.ComponentName(context,FaarAccessibilityService::class.java).flattenToString()
   return isComponentEnabledInSettings(enabled,expected)
  }
  internal fun isComponentEnabledInSettings(enabled:String?,expected:String):Boolean {
   if(enabled.isNullOrBlank() || expected.isBlank()) return false
   val expectedComponent = android.content.ComponentName.unflattenFromString(expected.trim())
   return enabled.split(':').any { entry ->
    val value = entry.trim()
    if(value.isBlank()) false
    else {
     val parsed = android.content.ComponentName.unflattenFromString(value)
     if(expectedComponent != null && parsed != null) parsed == expectedComponent
     else value.equals(expected.trim(),true)
    }
   }
  }
  private fun automationAllowed(service: FaarAccessibilityService): Boolean {
   val prefs = service.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
   return PairedAutomationPolicy.isAllowed(
    runtimeMasterEnabled = prefs.getBoolean("runtime_master_enabled", false),
    highPrivilegeEnabled = prefs.getBoolean("high_privilege_mode", false),
    consentEnabled = prefs.getBoolean("allow_paired_automation", false),
    accessibilityServiceEnabled = active === service,
    accessibilityGesturesAvailable = hasGestureCapability(service)
   )
  }
  internal fun isWithinDisplay(x:Float,y:Float,width:Int,height:Int):Boolean =
   x.isFinite() && y.isFinite() && width>0 && height>0 &&
    x>=0f && y>=0f && x<width.toFloat() && y<height.toFloat()

  /** Real physical display bounds shared by gesture validation and OCR redaction mapping. */
  internal fun currentDisplayBounds():Rect? {
   val service=active ?: return null
   val metrics=DisplayMetrics()
   try {
    val windowManager=service.getSystemService(android.content.Context.WINDOW_SERVICE) as WindowManager
    val display=if(Build.VERSION.SDK_INT>=30) service.display else null
    @Suppress("DEPRECATION")
    (display ?: windowManager.defaultDisplay).getRealMetrics(metrics)
   } catch (_:Exception) {
    metrics.setTo(service.resources.displayMetrics)
   }
   return if(metrics.widthPixels>0 && metrics.heightPixels>0)
    Rect(0,0,metrics.widthPixels,metrics.heightPixels) else null
  }

  private fun insideScreen(x:Float,y:Float):Boolean {
   val service=active ?: return false
   if (!automationAllowed(service) || !hasGestureCapability(service)) return false
   val bounds=currentDisplayBounds() ?: return false
   return isWithinDisplay(x,y,bounds.width(),bounds.height())
  }
  fun snapshotUi(maxNodes:Int=60):JSONObject {
   val service=active ?: return JSONObject().put("available",false).put("reason","ACCESSIBILITY_SERVICE_INACTIVE")
   val prefs=service.getSharedPreferences("faar_settings",android.content.Context.MODE_PRIVATE)
   if(!prefs.getBoolean("runtime_master_enabled",false)) return JSONObject().put("available",false).put("reason","FAAR_MASTER_SWITCH_DISABLED")
   if(!runCatching { service.serviceInfo.canRetrieveWindowContent }.getOrDefault(false)) return JSONObject().put("available",false).put("reason","WINDOW_CONTENT_RETRIEVAL_UNAVAILABLE")
   if(Looper.myLooper()==Looper.getMainLooper()) return JSONObject().put("available",false).put("reason","MAIN_THREAD_CALL_NOT_ALLOWED")
   val result=java.util.concurrent.atomic.AtomicReference<JSONObject>()
   val latch=CountDownLatch(1)
   val readLock=Any()
   var expiredBeforeRead=false
   var readStarted=false
   val posted=Handler(Looper.getMainLooper()).post {
    val shouldRead=synchronized(readLock) {
     if(expiredBeforeRead) false else { readStarted=true; true }
    }
    if(!shouldRead) {
     latch.countDown()
     return@post
    }
    val readBlockReason = when {
     active !== service -> "ACCESSIBILITY_SERVICE_DISCONNECTED"
     !prefs.getBoolean("runtime_master_enabled",false) -> "FAAR_MASTER_SWITCH_DISABLED"
     !runCatching { service.serviceInfo.canRetrieveWindowContent }.getOrDefault(false) ->
      "WINDOW_CONTENT_RETRIEVAL_UNAVAILABLE"
     else -> null
    }
    if(readBlockReason != null) {
     result.set(JSONObject().put("available",false).put("reason",readBlockReason))
     latch.countDown()
     return@post
    }
    val queue=java.util.ArrayDeque<Triple<AccessibilityNodeInfo,Int,Int>>()
    try {
     val root=service.rootInActiveWindow
     if(root==null) result.set(JSONObject().put("available",false).put("reason","NO_ACTIVE_WINDOW"))
     else {
      val foregroundPackage=root.packageName?.toString().orEmpty()
      val nodes=JSONArray()
      val nodeLimit=maxNodes.coerceIn(1,160)
      queue.add(Triple(root,-1,0))
      var visited=0
      var truncated=false
      while(queue.isNotEmpty() && visited<nodeLimit) {
       val entry=queue.removeFirst(); val node=entry.first; val index=visited++
       try {
        val bounds=Rect(); node.getBoundsInScreen(bounds)
        val editable=node.isEditable
        val inputClass=node.inputType and android.text.InputType.TYPE_MASK_CLASS
        val inputVariation=node.inputType and android.text.InputType.TYPE_MASK_VARIATION
        val password=node.isPassword ||
         (inputClass==android.text.InputType.TYPE_CLASS_TEXT && inputVariation in setOf(
          android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD,
          android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
          android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
         )) ||
         (inputClass==android.text.InputType.TYPE_CLASS_NUMBER &&
          inputVariation==android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        val item=JSONObject().put("id",index).put("parentId",entry.second).put("depth",entry.third)
         .put("className",node.className?.toString()?.take(100) ?: "")
         .put("packageName",node.packageName?.toString()?.take(120) ?: "")
         .put("bounds",JSONObject().put("left",bounds.left).put("top",bounds.top).put("right",bounds.right).put("bottom",bounds.bottom))
         .put("clickable",node.isClickable || node.actionList.any { it.id == AccessibilityNodeInfo.ACTION_CLICK })
         .put("scrollable",node.isScrollable || node.actionList.any {
          it.id == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD || it.id == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
         })
         .put("enabled",node.isEnabled).put("visible",node.isVisibleToUser)
         .put("editable",editable).put("password",password)
        if(!editable && !password) item.put("text",node.text?.toString()?.take(160) ?: "").put("contentDescription",node.contentDescription?.toString()?.take(160) ?: "")
        else item.put("text","[redacted]").put("contentDescription","[redacted]")
        nodes.put(item)
        val childCount=node.childCount
        if(entry.third<8) {
         var childIndex=0
         while(childIndex<childCount && queue.size+visited<nodeLimit) {
          val child=try { node.getChild(childIndex) } catch(_:Exception) { null }
          if(child!=null) queue.add(Triple(child,index,entry.third+1))
          childIndex++
         }
         if(childIndex<childCount) truncated=true
        } else if(childCount>0) {
         truncated=true
        }
       } finally {
        // AccessibilityNodeInfo instances must be recycled on Android 12 and
        // earlier. API 33+ makes recycle() a no-op, so this is safe everywhere.
        @Suppress("DEPRECATION")
        try { node.recycle() } catch (_: Exception) { }
       }
      }
      val pendingNodes=queue.isNotEmpty()
      while(queue.isNotEmpty()) {
       @Suppress("DEPRECATION")
       try { queue.removeFirst().first.recycle() } catch (_:Exception) { }
      }
      val displayBounds=currentDisplayBounds()
      val metrics=service.resources.displayMetrics
      val rotation=try {
       val manager=service.getSystemService(android.content.Context.WINDOW_SERVICE) as WindowManager
       @Suppress("DEPRECATION")
       manager.defaultDisplay.rotation
      } catch(_:Exception) { 0 }
      result.set(JSONObject().put("available",true).put("nodeCount",nodes.length())
       .put("truncated",truncated || pendingNodes).put("nodes",nodes)
       .put("screen",JSONObject()
        .put("widthPx",displayBounds?.width() ?: 0)
        .put("heightPx",displayBounds?.height() ?: 0)
        .put("density",metrics.density.toDouble())
        .put("rotation",rotation)
        .put("foregroundPackage",foregroundPackage)))
     }
    } catch(error:Exception) {
     while(queue.isNotEmpty()) {
      @Suppress("DEPRECATION")
      try { queue.removeFirst().first.recycle() } catch (_: Exception) { }
     }
     result.set(JSONObject().put("available",false).put("reason",error.javaClass.simpleName))
    } finally { latch.countDown() }
   }
   if(!posted) return JSONObject().put("available",false).put("reason","UI_SNAPSHOT_TIMEOUT")
   val completed = try { latch.await(2500,TimeUnit.MILLISECONDS) } catch(_:InterruptedException) {
    synchronized(readLock) { if(!readStarted) expiredBeforeRead=true }
    Thread.currentThread().interrupt()
    false
   }
   if(!completed) {
    synchronized(readLock) { if(!readStarted) expiredBeforeRead=true }
    return JSONObject().put("available",false).put("reason","UI_SNAPSHOT_TIMEOUT")
   }
   return result.get() ?: JSONObject().put("available",false).put("reason","UI_SNAPSHOT_UNAVAILABLE")
  }
  /**
   * Resolve a visible label against a fresh Accessibility snapshot, then tap its live bounds.
   * Coordinates are derived on-device; the model never has to guess pixel positions.
   */
  fun performVisualTapOutcome(
   normalizedX:Int, normalizedY:Int, frameTimestampMs:Long,
   expectedScreenWidth:Int, expectedScreenHeight:Int
  ):AccessibilityActionResult {
   if(normalizedX !in 0..999 || normalizedY !in 0..999 || frameTimestampMs<=0L) {
    return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"视觉点击坐标或截图时间戳无效。",errorCode="INVALID_VISUAL_TARGET")
   }
   val now=System.currentTimeMillis()
   if(now-frameTimestampMs !in 0L..5_000L) {
    return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"截图已超过 5 秒，拒绝使用过期视觉坐标。",errorCode="STALE_VISUAL_TARGET")
   }
   val latest=ProjectionService.latestFrameSnapshot()
    ?: return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"当前没有新鲜屏幕帧。",errorCode="SCREEN_FRAME_NOT_READY")
   if(latest.timestampMs<frameTimestampMs) {
    return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"当前屏幕帧早于模型观察到的截图。",errorCode="STALE_VISUAL_TARGET")
   }
   val display=currentDisplayBounds()
    ?: return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"无法读取当前屏幕尺寸。",errorCode="DISPLAY_BOUNDS_UNAVAILABLE")
   if(display.width()!=expectedScreenWidth || display.height()!=expectedScreenHeight) {
    return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"屏幕方向或尺寸已变化，请重新观察屏幕。",errorCode="SCREEN_GEOMETRY_CHANGED")
   }
   val point=CoordinateConverter.normalizedToAbsolute(normalizedX,normalizedY,display.width(),display.height())
   val snapshot=snapshotUi(160)
   if(!snapshot.optBoolean("available") || snapshot.optBoolean("truncated")) {
    return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"当前界面结构不可完整读取，拒绝视觉坐标点击。",errorCode="UI_SNAPSHOT_UNAVAILABLE")
   }
   return when(val resolution=SemanticActionPolicy.resolveTapAt(
    SemanticActionPolicy.parseNodes(snapshot.optJSONArray("nodes") ?: JSONArray()),point.first,point.second
   )) {
    is SemanticActionPolicy.Resolution.Found -> {
     val x=(resolution.bounds.left+resolution.bounds.right)/2f
     val y=(resolution.bounds.top+resolution.bounds.bottom)/2f
     when(val outcome=performTapOutcome(x,y)) {
      GestureDispatchOutcome.COMPLETED -> AccessibilityActionResult(
       ExecutionStatus.COMPLETED,"已点击截图坐标对应的唯一可访问性控件。",
       mapOf("target" to resolution.label,"x" to x.toString(),"y" to y.toString()))
      GestureDispatchOutcome.NOT_DISPATCHED -> AccessibilityActionResult(
       ExecutionStatus.FAILED,"Android 未接受本次视觉控件点击。",errorCode="GESTURE_NOT_DISPATCHED")
      GestureDispatchOutcome.UNKNOWN -> AccessibilityActionResult(
       ExecutionStatus.TIMED_OUT,"点击结果未知；请重新观察界面，不能盲目重试。",
       mapOf("retrySafe" to "false"),"GESTURE_OUTCOME_UNKNOWN")
     }
    }
    is SemanticActionPolicy.Resolution.Ambiguous -> AccessibilityActionResult(
     ExecutionStatus.NOT_STARTED,"截图坐标命中多个同面积可点击控件，拒绝猜测。",
     mapOf("candidates" to resolution.labels.joinToString("、")),"AMBIGUOUS_VISUAL_TARGET")
    SemanticActionPolicy.Resolution.NotFound -> AccessibilityActionResult(
     ExecutionStatus.NOT_STARTED,"截图坐标没有命中可访问性标记的可点击控件。",
     errorCode="VISUAL_TARGET_NOT_CLICKABLE")
   }
  }

  fun performSemanticTapOutcome(target:String):AccessibilityActionResult {
   val query=target.trim()
   if(query.isBlank() || query.length>120) return AccessibilityActionResult(
    ExecutionStatus.NOT_STARTED,"目标文字为空或超过 120 个字符。",errorCode="INVALID_TARGET")
   val snapshot=snapshotUi(80)
   if(!snapshot.optBoolean("available")) return AccessibilityActionResult(
    ExecutionStatus.NOT_STARTED,"当前界面结构不可读取：${snapshot.optString("reason","UI_SNAPSHOT_UNAVAILABLE")}",
    errorCode=snapshot.optString("reason","UI_SNAPSHOT_UNAVAILABLE"))
   val nodes=SemanticActionPolicy.parseNodes(snapshot.optJSONArray("nodes") ?: JSONArray())
   return when(val resolution=SemanticActionPolicy.resolveTap(nodes,query)) {
    is SemanticActionPolicy.Resolution.Found -> {
     val x=(resolution.bounds.left+resolution.bounds.right)/2f
     val y=(resolution.bounds.top+resolution.bounds.bottom)/2f
     when(val outcome=performTapOutcome(x,y)) {
      GestureDispatchOutcome.COMPLETED -> AccessibilityActionResult(
       ExecutionStatus.COMPLETED,"已按当前界面中的唯一匹配控件执行点击。",
       mapOf("target" to resolution.label,"x" to x.toString(),"y" to y.toString()))
      GestureDispatchOutcome.NOT_DISPATCHED -> AccessibilityActionResult(
       ExecutionStatus.FAILED,"Android 未接受本次控件点击。",mapOf("target" to resolution.label),
       "GESTURE_NOT_DISPATCHED")
      GestureDispatchOutcome.UNKNOWN -> AccessibilityActionResult(
       ExecutionStatus.TIMED_OUT,"点击结果未知；请重新读取当前界面后再决定下一步，不能盲目重试。",
       mapOf("target" to resolution.label,"retrySafe" to "false"),"GESTURE_OUTCOME_UNKNOWN")
     }
    }
    is SemanticActionPolicy.Resolution.Ambiguous -> AccessibilityActionResult(
     ExecutionStatus.NOT_STARTED,"当前界面存在多个匹配控件，未执行点击。",
     mapOf("candidates" to resolution.labels.joinToString("、")),"AMBIGUOUS_TARGET")
    SemanticActionPolicy.Resolution.NotFound -> AccessibilityActionResult(
     ExecutionStatus.NOT_STARTED,"当前界面没有找到可点击的唯一匹配控件。",
     mapOf("target" to query),"TARGET_NOT_FOUND")
   }
  }

  /**
   * Scrolls the current or named scrollable region. If the UI exposes no scroll node,
   * a bounded center-screen swipe is derived from the current display dimensions.
   */
  fun performSemanticScrollOutcome(direction:String,amount:String,target:String=""):AccessibilityActionResult {
   val normalizedDirection=direction.trim().lowercase(java.util.Locale.ROOT)
   val normalizedAmount=amount.trim().lowercase(java.util.Locale.ROOT)
   if(normalizedDirection !in setOf("up","down","left","right") ||
      normalizedAmount !in setOf("small","medium","large") || target.length>120) {
    return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"滚动方向、幅度或目标无效。",
     errorCode="INVALID_SCROLL_REQUEST")
   }
   val snapshot=snapshotUi(80)
   if(!snapshot.optBoolean("available")) return AccessibilityActionResult(
    ExecutionStatus.NOT_STARTED,"当前界面结构不可读取：${snapshot.optString("reason","UI_SNAPSHOT_UNAVAILABLE")}",
    errorCode=snapshot.optString("reason","UI_SNAPSHOT_UNAVAILABLE"))
   val nodes=SemanticActionPolicy.parseNodes(snapshot.optJSONArray("nodes") ?: JSONArray())
   val resolution=SemanticActionPolicy.resolveScroll(nodes,target)
   val bounds=when(resolution) {
    is SemanticActionPolicy.Resolution.Found -> resolution.bounds
    is SemanticActionPolicy.Resolution.Ambiguous -> return AccessibilityActionResult(
     ExecutionStatus.NOT_STARTED,"当前界面存在多个可滚动目标，未执行滑动。",
     mapOf("candidates" to resolution.labels.joinToString("、")),"AMBIGUOUS_TARGET")
    SemanticActionPolicy.Resolution.NotFound -> {
     if(target.isNotBlank()) return AccessibilityActionResult(
      ExecutionStatus.NOT_STARTED,"没有找到指定目标所在的可滚动区域。",
      mapOf("target" to target),"SCROLL_TARGET_NOT_FOUND")
     val screen=snapshot.optJSONObject("screen") ?: JSONObject()
     SemanticActionPolicy.fallbackContentBounds(screen.optInt("widthPx"),screen.optInt("heightPx"))
      ?: return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,
       "当前设备没有可用的屏幕区域信息。",errorCode="SCREEN_BOUNDS_UNAVAILABLE")
    }
   }
   val path=SemanticActionPolicy.scrollPath(bounds,normalizedDirection,normalizedAmount)
    ?: return AccessibilityActionResult(ExecutionStatus.NOT_STARTED,"无法根据当前区域计算安全滑动路径。",
     errorCode="INVALID_SCROLL_REGION")
   return when(val outcome=performSwipeOutcome(
    path.x1.toFloat(),path.y1.toFloat(),path.x2.toFloat(),path.y2.toFloat(),350L
   )) {
    GestureDispatchOutcome.COMPLETED -> AccessibilityActionResult(
     ExecutionStatus.COMPLETED,"已根据当前可滚动区域执行滑动。",
     mapOf("direction" to normalizedDirection,"amount" to normalizedAmount,
      "region" to "${bounds.left},${bounds.top},${bounds.right},${bounds.bottom}",
      "x1" to path.x1.toString(),"y1" to path.y1.toString(),
      "x2" to path.x2.toString(),"y2" to path.y2.toString()))
    GestureDispatchOutcome.NOT_DISPATCHED -> AccessibilityActionResult(
     ExecutionStatus.FAILED,"Android 未接受本次滑动。",
     mapOf("direction" to normalizedDirection),"GESTURE_NOT_DISPATCHED")
    GestureDispatchOutcome.UNKNOWN -> AccessibilityActionResult(
     ExecutionStatus.TIMED_OUT,"滑动结果未知；请重新读取当前界面，不能盲目重试。",
     mapOf("direction" to normalizedDirection,"retrySafe" to "false"),"GESTURE_OUTCOME_UNKNOWN")
   }
  }

  fun performTap(x:Float,y:Float,durationMs:Long=80):Boolean =
   performTapOutcome(x,y,durationMs)==GestureDispatchOutcome.COMPLETED
  fun performSwipe(x1:Float,y1:Float,x2:Float,y2:Float,durationMs:Long):Boolean =
   performSwipeOutcome(x1,y1,x2,y2,durationMs)==GestureDispatchOutcome.COMPLETED
  fun performTapOutcome(x:Float,y:Float,durationMs:Long=80):GestureDispatchOutcome =
   if(insideScreen(x,y)) dispatch(Path().apply { moveTo(x,y) },durationMs) else GestureDispatchOutcome.NOT_DISPATCHED
  fun performSwipeOutcome(x1:Float,y1:Float,x2:Float,y2:Float,durationMs:Long):GestureDispatchOutcome =
   if(insideScreen(x1,y1)&&insideScreen(x2,y2)) dispatch(Path().apply { moveTo(x1,y1); lineTo(x2,y2) },durationMs)
   else GestureDispatchOutcome.NOT_DISPATCHED

  private fun dispatch(path:Path,durationMs:Long):GestureDispatchOutcome {
   val service=active ?: return GestureDispatchOutcome.NOT_DISPATCHED
   // This synchronous bridge is called from worker threads; waiting on the main
   // thread would deadlock the callback that completes the gesture.
   if(Looper.myLooper()==Looper.getMainLooper()) return GestureDispatchOutcome.NOT_DISPATCHED
   val latch=CountDownLatch(1)
   val outcome=AtomicReference(GestureDispatchOutcome.NOT_DISPATCHED)
   val dispatchLock=Any()
   var expiredBeforeDispatch=false
   var dispatchStarted=false
   val gesture=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,durationMs.coerceIn(1,2000))).build()
   val posted = Handler(Looper.getMainLooper()).post {
    synchronized(dispatchLock) {
     // A worker timeout may happen while this runnable is still queued. If it
     // has not entered dispatch yet, expire it so it cannot tap later.
     if(expiredBeforeDispatch) {
      latch.countDown()
     } else {
      synchronized(PairedAutomationPolicy) {
       // Re-check the complete authorization at the dispatch boundary and
       // serialize it with settings revocation.
       if (!automationAllowed(service)) {
        latch.countDown()
       } else {
        dispatchStarted=true
        try {
         outcome.set(GestureDispatchOutcome.UNKNOWN)
         val queued=service.dispatchGesture(gesture,object:GestureResultCallback() {
          override fun onCompleted(g:GestureDescription?) {
           outcome.set(GestureDispatchOutcome.COMPLETED)
           latch.countDown()
          }
          override fun onCancelled(g:GestureDescription?) {
           // Android may cancel after part of a gesture has already been applied.
           outcome.set(GestureDispatchOutcome.UNKNOWN)
           latch.countDown()
          }
         },null)
         if(!queued) {
          outcome.set(GestureDispatchOutcome.NOT_DISPATCHED)
          latch.countDown()
         }
        } catch (_: Exception) {
         // The platform call failed after dispatch was attempted; do not claim
         // that replaying the gesture is safe.
         outcome.set(GestureDispatchOutcome.UNKNOWN)
         latch.countDown()
        }
       }
      }
     }
    }
   }
   if (!posted) return GestureDispatchOutcome.NOT_DISPATCHED
   return try {
    if(latch.await(3,TimeUnit.SECONDS)) outcome.get() else {
     val finalOutcome=synchronized(dispatchLock) {
      if(!dispatchStarted) {
       expiredBeforeDispatch=true
       GestureDispatchOutcome.NOT_DISPATCHED
      } else outcome.get()
     }
     finalOutcome
    }
   } catch(_:InterruptedException) {
    val finalOutcome=synchronized(dispatchLock) {
     if(!dispatchStarted) {
      expiredBeforeDispatch=true
      GestureDispatchOutcome.NOT_DISPATCHED
     } else outcome.get()
    }
    Thread.currentThread().interrupt()
    finalOutcome
   }
  }
 }
 private fun recordLifecycle(action:String,result:String,detail:String) {
  try {
   Thread({
    try {
     AuditLog.record(applicationContext,"Android 无障碍",action,result,detail)
    } catch(_:Throwable) { /* Diagnostics must never terminate the accessibility service. */ }
   },"FAAR-Accessibility-Audit").apply { isDaemon=true; start() }
  } catch(_:Throwable) { /* Service lifecycle must remain independent from audit logging. */ }
 }

 override fun onServiceConnected() {
  super.onServiceConnected()
  active=this
  recordLifecycle("服务已连接","CONNECTED","FAAR AccessibilityService 已完成系统绑定。")
 }
 override fun onAccessibilityEvent(event:AccessibilityEvent?) {}
 override fun onInterrupt() {
  recordLifecycle("系统中断服务","INTERRUPTED","Android 调用了 AccessibilityService.onInterrupt。")
 }
 override fun onUnbind(intent:android.content.Intent?):Boolean {
  if(active===this) active=null
  recordLifecycle("服务解绑","DISCONNECTED","Android AccessibilityService.onUnbind。")
  return super.onUnbind(intent)
 }
 override fun onDestroy() {
  if(active===this) active=null
  recordLifecycle("服务销毁","DESTROYED","Android AccessibilityService.onDestroy。")
  super.onDestroy()
 }
}