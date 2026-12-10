package com.skypilot.companion

import android.graphics.Bitmap
import java.util.concurrent.atomic.AtomicLong

object CaptureFrameRepository {
    @Volatile var latestFrame: Bitmap? = null
        private set
    @Volatile var lastFrameAtMs: Long = 0L
        private set
    val frameCount = AtomicLong(0)

    @Synchronized fun publish(bitmap: Bitmap) {
        val old = latestFrame
        latestFrame = bitmap
        lastFrameAtMs = System.currentTimeMillis()
        frameCount.incrementAndGet()
        if (old !== bitmap && old?.isRecycled == false) old.recycle()
    }

    @Synchronized fun clear() {
        latestFrame?.takeIf { !it.isRecycled }?.recycle()
        latestFrame = null
        lastFrameAtMs = 0L
    }
}
