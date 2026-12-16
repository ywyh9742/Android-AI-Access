package dev.feiyu.faar
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class FaarAccessibilityService:AccessibilityService() {
 companion object {
  @Volatile var active:FaarAccessibilityService?=null
   private set
  private fun automationAllowed(service: FaarAccessibilityService): Boolean {
   val prefs = service.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
   return prefs.getBoolean("runtime_master_enabled", false) &&
    prefs.getBoolean("high_privilege_mode", false) &&
    prefs.getBoolean("allow_paired_automation", false)
  }
  private fun insideScreen(x:Float,y:Float):Boolean {
   val service=active ?: return false
   if (!automationAllowed(service)) return false
   val metrics=service.resources.displayMetrics
   return x.isFinite() && y.isFinite() && x>=0f && y>=0f && x<metrics.widthPixels && y<metrics.heightPixels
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