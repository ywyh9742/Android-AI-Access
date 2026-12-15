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
  fun performTap(x:Float,y:Float,durationMs:Long=80)=dispatch(Path().apply { moveTo(x,y) },durationMs)
  fun performSwipe(x1:Float,y1:Float,x2:Float,y2:Float,durationMs:Long)=dispatch(Path().apply { moveTo(x1,y1); lineTo(x2,y2) },durationMs)
  private fun dispatch(path:Path,durationMs:Long):Boolean {
   val service=active ?: return false
   val latch=CountDownLatch(1); val completed=AtomicBoolean(false)
   val gesture=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,durationMs.coerceIn(1,2000))).build()
   Handler(Looper.getMainLooper()).post {
    val queued=service.dispatchGesture(gesture,object:GestureResultCallback() {
     override fun onCompleted(g:GestureDescription?) { completed.set(true); latch.countDown() }
     override fun onCancelled(g:GestureDescription?) { latch.countDown() }
    },null)
    if(!queued) latch.countDown()
   }
   return try { latch.await(3,TimeUnit.SECONDS) && completed.get() } catch(_:InterruptedException) { false }
  }
 }
 override fun onServiceConnected() { active=this }
 override fun onAccessibilityEvent(event:AccessibilityEvent?) {}
 override fun onInterrupt() {}
 override fun onDestroy() { if(active===this) active=null; super.onDestroy() }
}