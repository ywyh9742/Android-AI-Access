package dev.feiyu.faar
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class FaarAccessibilityService:AccessibilityService() {
 companion object {
  @Volatile var active:FaarAccessibilityService?=null
   private set
  private fun automationAllowed(service: FaarAccessibilityService): Boolean {
   val prefs = service.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
   return PairedAutomationPolicy.isAllowed(
    runtimeMasterEnabled = prefs.getBoolean("runtime_master_enabled", false),
    highPrivilegeEnabled = prefs.getBoolean("high_privilege_mode", false),
    consentEnabled = prefs.getBoolean("allow_paired_automation", false),
    accessibilityServiceEnabled = active === service
   )
  }
  private fun insideScreen(x:Float,y:Float):Boolean {
   val service=active ?: return false
   if (!automationAllowed(service)) return false
   val metrics=service.resources.displayMetrics
   return x.isFinite() && y.isFinite() && x>=0f && y>=0f && x<metrics.widthPixels && y<metrics.heightPixels
  }
  fun snapshotUi(maxNodes:Int=60):JSONObject {
   val service=active ?: return JSONObject().put("available",false).put("reason","ACCESSIBILITY_SERVICE_INACTIVE")
   val prefs=service.getSharedPreferences("faar_settings",android.content.Context.MODE_PRIVATE)
   if(!prefs.getBoolean("runtime_master_enabled",false)) return JSONObject().put("available",false).put("reason","FAAR_MASTER_SWITCH_DISABLED")
   if(Looper.myLooper()==Looper.getMainLooper()) return JSONObject().put("available",false).put("reason","MAIN_THREAD_CALL_NOT_ALLOWED")
   val result=java.util.concurrent.atomic.AtomicReference<JSONObject>()
   val latch=CountDownLatch(1)
   val posted=Handler(Looper.getMainLooper()).post {
    val queue=java.util.ArrayDeque<Triple<AccessibilityNodeInfo,Int,Int>>()
    try {
     val root=service.rootInActiveWindow
     if(root==null) result.set(JSONObject().put("available",false).put("reason","NO_ACTIVE_WINDOW"))
     else {
      val nodes=JSONArray()
      val nodeLimit=maxNodes.coerceIn(1,80)
      queue.add(Triple(root,-1,0))
      var visited=0
      var truncated=false
      while(queue.isNotEmpty() && visited<nodeLimit) {
       val entry=queue.removeFirst(); val node=entry.first; val index=visited++
       try {
        val bounds=Rect(); node.getBoundsInScreen(bounds)
        val editable=node.isEditable; val password=node.isPassword || (node.inputType and 0x80)!=0
        val item=JSONObject().put("id",index).put("parentId",entry.second).put("depth",entry.third)
         .put("className",node.className?.toString()?.take(100) ?: "")
         .put("packageName",node.packageName?.toString()?.take(120) ?: "")
         .put("bounds",JSONObject().put("left",bounds.left).put("top",bounds.top).put("right",bounds.right).put("bottom",bounds.bottom))
         .put("clickable",node.isClickable).put("scrollable",node.isScrollable).put("enabled",node.isEnabled)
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
      result.set(JSONObject().put("available",true).put("nodeCount",nodes.length()).put("truncated",truncated || pendingNodes).put("nodes",nodes))
     }
    } catch(error:Exception) {
     while(queue.isNotEmpty()) {
      @Suppress("DEPRECATION")
      try { queue.removeFirst().first.recycle() } catch (_: Exception) { }
     }
     result.set(JSONObject().put("available",false).put("reason",error.javaClass.simpleName))
    } finally { latch.countDown() }
   }
   if(!posted || !latch.await(2500,TimeUnit.MILLISECONDS)) return JSONObject().put("available",false).put("reason","UI_SNAPSHOT_TIMEOUT")
   return result.get() ?: JSONObject().put("available",false).put("reason","UI_SNAPSHOT_UNAVAILABLE")
  }
  fun performTap(x:Float,y:Float,durationMs:Long=80)=if(insideScreen(x,y)) dispatch(Path().apply { moveTo(x,y) },durationMs) else false
  fun performSwipe(x1:Float,y1:Float,x2:Float,y2:Float,durationMs:Long)=if(insideScreen(x1,y1)&&insideScreen(x2,y2)) dispatch(Path().apply { moveTo(x1,y1); lineTo(x2,y2) },durationMs) else false
  private fun dispatch(path:Path,durationMs:Long):Boolean {
   val service=active ?: return false
   // This synchronous bridge is called from worker threads; waiting on the main
   // thread would deadlock the callback that completes the gesture.
   if(Looper.myLooper()==Looper.getMainLooper()) return false
   val latch=CountDownLatch(1); val completed=AtomicBoolean(false)
   val gesture=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,durationMs.coerceIn(1,2000))).build()
   val posted = Handler(Looper.getMainLooper()).post {
    // Re-check the complete authorization at the dispatch boundary. The
    // preference/service state may have changed after coordinate validation.
    if (!automationAllowed(service)) {
     latch.countDown()
     return@post
    }
    try {
     val queued=service.dispatchGesture(gesture,object:GestureResultCallback() {
      override fun onCompleted(g:GestureDescription?) { completed.set(true); latch.countDown() }
      override fun onCancelled(g:GestureDescription?) { latch.countDown() }
     },null)
     if(!queued) latch.countDown()
    } catch (_: Exception) {
     latch.countDown()
    }
   }
   if (!posted) return false
   return try { latch.await(3,TimeUnit.SECONDS) && completed.get() } catch(_:InterruptedException) {
    Thread.currentThread().interrupt()
    false
   }
  }
 }
 override fun onServiceConnected() { active=this }
 override fun onAccessibilityEvent(event:AccessibilityEvent?) {}
 override fun onInterrupt() {}
 override fun onDestroy() { if(active===this) active=null; super.onDestroy() }
}