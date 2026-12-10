package com.skypilot.companion

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class SkyAccessibilityService : AccessibilityService() {
    companion object { @Volatile var instance: SkyAccessibilityService? = null }

    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { }
    override fun onInterrupt() {}
    override fun onDestroy() { if (instance === this) instance = null; super.onDestroy() }

    fun swipe(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long) {
        val metrics = resources.displayMetrics
        val path = Path().apply {
            moveTo(startX * metrics.widthPixels, startY * metrics.heightPixels)
            lineTo(endX * metrics.widthPixels, endY * metrics.heightPixels)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs.coerceAtLeast(80))
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }
}
