package dev.feiyu.faar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * Performs one-shot on-device OCR over the newest user-authorized MediaProjection frame.
 * The screenshot stays on-device; only the bounded recognized text is returned to the caller.
 */
object ScreenTextRecognition {
    private const val MAX_OCR_DIMENSION = 2048
    private const val MAX_TEXT_CHARS = 12_000
    private const val OCR_TASK_TIMEOUT_SECONDS = 60

    fun recognizeLatest(): JSONObject {
        if (!ProjectionService.isRunning) {
            return unavailable("SCREEN_CAPTURE_STOPPED", "The screen capture session is no longer active.")
        }
        val snapshot = ProjectionService.latestFrameSnapshot()
            ?: return unavailable(
                "SCREEN_FRAME_NOT_READY",
                "No fresh decoded screen frame is available. Wait for the live screen preview to show a current frame, then retry."
            )
        val frameAgeMs = System.currentTimeMillis() - snapshot.timestampMs
        if (frameAgeMs !in 0L..5_000L) {
            return unavailable("SCREEN_FRAME_STALE", "The decoded screen frame is older than five seconds. Wait for a new frame and retry.")
        }
        if (!ProjectionService.isRunning) {
            return unavailable("SCREEN_CAPTURE_STOPPED", "The screen capture session stopped before OCR began.")
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(snapshot.jpeg, 0, snapshot.jpeg.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return unavailable("SCREEN_FRAME_INVALID", "The latest screen frame could not be decoded.")
        }

        var sample = 1
        while (maxOf(bounds.outWidth / sample, bounds.outHeight / sample) > MAX_OCR_DIMENSION) {
            sample *= 2
        }
        val bitmap = BitmapFactory.decodeByteArray(
            snapshot.jpeg, 0, snapshot.jpeg.size,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return unavailable("SCREEN_FRAME_INVALID", "The latest screen frame could not be decoded.")

        var recognizer: com.google.mlkit.vision.text.TextRecognizer? = null
        try {
            val sensitiveRegions = readSensitiveBounds(bitmap.width, bitmap.height)
            recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
            val recognized = Tasks.await(
                recognizer.process(InputImage.fromBitmap(bitmap, 0)),
                OCR_TASK_TIMEOUT_SECONDS.toLong(),
                TimeUnit.SECONDS
            )
            val visibleBlocks = recognized.textBlocks.filterNot { block ->
                val blockBounds = block.boundingBox
                blockBounds != null && sensitiveRegions.bounds.any { Rect.intersects(blockBounds, it) }
            }
            val fullText = visibleBlocks.map { it.text.trim() }
                .filter { it.isNotEmpty() }
                .joinToString("\n")
            if (fullText.isBlank()) {
                return unavailable(
                    "SCREEN_OCR_NO_TEXT",
                    "A fresh frame was processed, but no readable text was detected. Check screen visibility, language, and frame orientation."
                )
            }
            return JSONObject()
                .put("available", true)
                .put("text", fullText.take(MAX_TEXT_CHARS))
                .put("truncated", fullText.length > MAX_TEXT_CHARS)
                .put("blockCount", visibleBlocks.size)
                .put("frameTimestampMs", snapshot.timestampMs)
                .put("frameAgeMs", (System.currentTimeMillis() - snapshot.timestampMs).coerceAtLeast(0L))
                .put("sensitiveRegionHandling", sensitiveRegions.status)
        } catch (interrupted: InterruptedException) {
            Thread.currentThread().interrupt()
            return unavailable("SCREEN_OCR_INTERRUPTED", "Screen OCR was interrupted.")
        } catch (error: Exception) {
            return unavailable("SCREEN_OCR_FAILED", error.message ?: error.javaClass.simpleName)
        } finally {
            try { recognizer?.close() } catch (_: Exception) { }
            try { bitmap.recycle() } catch (_: Exception) { }
        }
    }

    private data class SensitiveRegions(val bounds: List<Rect>, val status: String)

    internal fun scaleBoundsToFrame(
        screenBounds: Rect,
        displayWidth: Int,
        displayHeight: Int,
        frameWidth: Int,
        frameHeight: Int
    ): Rect? {
        if (displayWidth <= 0 || displayHeight <= 0 || frameWidth <= 0 || frameHeight <= 0) return null
        val left = (screenBounds.left.toFloat() * frameWidth / displayWidth).roundToInt().coerceIn(0, frameWidth)
        val top = (screenBounds.top.toFloat() * frameHeight / displayHeight).roundToInt().coerceIn(0, frameHeight)
        val right = (screenBounds.right.toFloat() * frameWidth / displayWidth).roundToInt().coerceIn(0, frameWidth)
        val bottom = (screenBounds.bottom.toFloat() * frameHeight / displayHeight).roundToInt().coerceIn(0, frameHeight)
        return Rect(left, top, right, bottom).takeIf { !it.isEmpty }
    }

    private fun readSensitiveBounds(frameWidth: Int, frameHeight: Int): SensitiveRegions {
        if (!FaarAccessibilityService.isConnected()) {
            return SensitiveRegions(emptyList(), "accessibility-unavailable-user-confirmed-full-screen-read")
        }
        val displayBounds = FaarAccessibilityService.currentDisplayBounds()
            ?: return SensitiveRegions(emptyList(), "display-bounds-unavailable-user-confirmed-full-screen-read")
        val snapshot = FaarAccessibilityService.snapshotUi(80)
        if (!snapshot.optBoolean("available")) {
            return SensitiveRegions(emptyList(), "accessibility-snapshot-unavailable-user-confirmed-full-screen-read")
        }
        val nodes = snapshot.optJSONArray("nodes")
            ?: return SensitiveRegions(emptyList(), "accessibility-node-list-unavailable-user-confirmed-full-screen-read")
        val result = ArrayList<Rect>()
        for (index in 0 until nodes.length()) {
            val node = nodes.optJSONObject(index) ?: continue
            if (!node.optBoolean("editable") && !node.optBoolean("password")) continue
            val bounds = node.optJSONObject("bounds") ?: continue
            val screenRect = Rect(
                bounds.optInt("left"), bounds.optInt("top"),
                bounds.optInt("right"), bounds.optInt("bottom")
            )
            val frameRect = scaleBoundsToFrame(
                screenRect, displayBounds.width(), displayBounds.height(), frameWidth, frameHeight
            )
            if (frameRect != null) result += frameRect
        }
        return SensitiveRegions(result, "editable-and-password-node-bounds-scaled-to-frame-and-overlaps-excluded")
    }

    private fun unavailable(reason: String, detail: String): JSONObject =
        JSONObject().put("available", false).put("reason", reason).put("detail", detail.take(180))
}
