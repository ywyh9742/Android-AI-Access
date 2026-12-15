package dev.feiyu.faar

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class FaarAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var active: FaarAccessibilityService? = null
            private set
        fun tap(x: Float, y: Float, durationMs: Long = 80): Boolean {
            val service = active ?: return false
            val path = Path().apply { moveTo(x, y) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs.coerceIn(1, 1000)))
                .build()
            var accepted = false
            Handler(Looper.getMainLooper()).post { accepted = service.dispatchGesture(gesture, null, null) }
            return true
        }
    }
    override fun onServiceConnected() { active = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { if (active === this) active = null; super.onDestroy() }
}
