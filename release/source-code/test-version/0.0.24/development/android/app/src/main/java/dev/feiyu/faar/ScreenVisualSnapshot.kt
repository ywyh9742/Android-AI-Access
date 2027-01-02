package dev.feiyu.faar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.Base64
import kotlin.math.max

/**
 * Produces a short-lived, locally redacted screen image for a vision-capable model.
 * It fails closed when the Accessibility tree is unavailable or truncated, because
 * privacy-sensitive input regions could otherwise be missed.
 */
object ScreenVisualSnapshot {
    private const val MAX_FRAME_AGE_MS = 3_000L
    private const val MAX_DECODE_DIMENSION = 2048
    private const val MAX_OUTPUT_DIMENSION = 1600
    private const val MAX_JPEG_BYTES = 2 * 1024 * 1024

    fun captureLatest(): JSONObject {
        if (!ProjectionService.isRunning) return unavailable("SCREEN_CAPTURE_STOPPED")
        val frame = ProjectionService.latestFrameSnapshot()
            ?: return unavailable("SCREEN_FRAME_NOT_READY")
        val age = System.currentTimeMillis() - frame.timestampMs
        if (age !in 0L..MAX_FRAME_AGE_MS) return unavailable("SCREEN_FRAME_STALE")

        val ui = FaarAccessibilityService.snapshotUi(160)
        if (!ui.optBoolean("available")) {
            return unavailable("ACCESSIBILITY_SNAPSHOT_UNAVAILABLE", ui.optString("reason"))
        }
        if (ui.optBoolean("truncated")) {
            return unavailable("ACCESSIBILITY_TREE_TRUNCATED")
        }
        val display = FaarAccessibilityService.currentDisplayBounds()
            ?: return unavailable("DISPLAY_BOUNDS_UNAVAILABLE")

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(frame.jpeg, 0, frame.jpeg.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return unavailable("SCREEN_FRAME_INVALID")

        var sample = 1
        while (max(bounds.outWidth / sample, bounds.outHeight / sample) > MAX_DECODE_DIMENSION) sample *= 2
        val decodedBitmap = BitmapFactory.decodeByteArray(
            frame.jpeg, 0, frame.jpeg.size,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return unavailable("SCREEN_FRAME_INVALID")

        // BitmapFactory returns an immutable bitmap on Android. Canvas(bitmap)
        // requires a mutable target, otherwise redaction fails before any pixels
        // reach the provider. Always create an owned mutable ARGB working copy.
        val bitmap = mutableCopyForRedaction(decodedBitmap) ?: run {
            try { decodedBitmap.recycle() } catch (_: Exception) { }
            return unavailable("SCREEN_FRAME_MUTABLE_COPY_FAILED")
        }
        if (bitmap !== decodedBitmap) {
            try { decodedBitmap.recycle() } catch (_: Exception) { }
        }

        var outputBitmap: Bitmap = bitmap
        try {
            val nodes = ui.optJSONArray("nodes") ?: return unavailable("ACCESSIBILITY_NODE_LIST_UNAVAILABLE")
            val canvas = Canvas(bitmap)
            val redactionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.BLACK
                style = Paint.Style.FILL
            }
            var redacted = 0
            for (index in 0 until nodes.length()) {
                val node = nodes.optJSONObject(index) ?: continue
                if (!node.optBoolean("editable") && !node.optBoolean("password")) continue
                val rect = node.optJSONObject("bounds") ?: continue
                val screenRect = Rect(
                    rect.optInt("left"), rect.optInt("top"),
                    rect.optInt("right"), rect.optInt("bottom")
                )
                val frameRect = ScreenTextRecognition.scaleBoundsToFrame(
                    screenRect, display.width(), display.height(), bitmap.width, bitmap.height
                ) ?: continue
                frameRect.inset(-8, -8)
                frameRect.intersect(0, 0, bitmap.width, bitmap.height)
                if (!frameRect.isEmpty) {
                    canvas.drawRect(frameRect, redactionPaint)
                    redacted++
                }
            }

            val scale = minOf(1f, MAX_OUTPUT_DIMENSION.toFloat() / max(bitmap.width, bitmap.height))
            outputBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1), true)
            } else bitmap

            var jpeg = ByteArrayOutputStream().use { stream ->
                check(outputBitmap.compress(Bitmap.CompressFormat.JPEG, 82, stream))
                stream.toByteArray()
            }
            if (jpeg.size > MAX_JPEG_BYTES && outputBitmap.width > 900) {
                val reduced = Bitmap.createScaledBitmap(
                    outputBitmap, (outputBitmap.width * 0.75f).toInt().coerceAtLeast(1),
                    (outputBitmap.height * 0.75f).toInt().coerceAtLeast(1), true
                )
                if (outputBitmap !== bitmap) outputBitmap.recycle()
                outputBitmap = reduced
                jpeg = ByteArrayOutputStream().use { stream ->
                    check(outputBitmap.compress(Bitmap.CompressFormat.JPEG, 72, stream))
                    stream.toByteArray()
                }
            }
            if (jpeg.size > MAX_JPEG_BYTES) return unavailable("SCREEN_IMAGE_TOO_LARGE")

            return JSONObject()
                .put("available", true)
                .put("mimeType", "image/jpeg")
                .put("imageBase64", Base64.getEncoder().encodeToString(jpeg))
                .put("width", outputBitmap.width)
                .put("height", outputBitmap.height)
                .put("screenWidthPx", display.width())
                .put("screenHeightPx", display.height())
                .put("redactedRegionCount", redacted)
                .put("frameTimestampMs", frame.timestampMs)
                .put("frameAgeMs", (System.currentTimeMillis() - frame.timestampMs).coerceAtLeast(0L))
                .put("privacy", "editable-and-password-accessibility-bounds-redacted")
        } catch (error: Exception) {
            return unavailable("SCREEN_REDACTION_FAILED", error.message ?: error.javaClass.simpleName)
        } finally {
            if (outputBitmap !== bitmap) {
                try { outputBitmap.recycle() } catch (_: Exception) { }
            }
            try { bitmap.recycle() } catch (_: Exception) { }
        }
    }

    internal fun mutableCopyForRedaction(source: Bitmap): Bitmap? = try {
        if (source.isMutable && source.config == Bitmap.Config.ARGB_8888) source
        else source.copy(Bitmap.Config.ARGB_8888, true)
    } catch (_: Exception) {
        null
    }

    private fun unavailable(reason: String, detail: String = "") = JSONObject()
        .put("available", false)
        .put("reason", reason)
        .put("detail", detail)
}
