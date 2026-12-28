package dev.feiyu.faar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Performs one-shot on-device OCR over the newest user-authorized MediaProjection frame.
 * The screenshot stays on-device; only the bounded recognized text is returned to the caller.
 */
object ScreenTextRecognition {
    private const val MAX_OCR_DIMENSION = 2048
    private const val MAX_TEXT_CHARS = 12_000

    fun recognizeLatest(context: Context): JSONObject {
        val snapshot = ProjectionService.latestFrameSnapshot()
            ?: return unavailable("SCREEN_FRAME_NOT_READY", "No fresh decoded screen frame is available.")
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
            val sensitiveBounds = readSensitiveBounds()
            recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
            val recognized = Tasks.await(
                recognizer.process(InputImage.fromBitmap(bitmap, 0)),
                15,
                TimeUnit.SECONDS
            )
            val visibleBlocks = recognized.textBlocks.filterNot { block ->
                val blockBounds = block.boundingBox
                blockBounds != null && sensitiveBounds.any { Rect.intersects(blockBounds, it) }
            }
            val fullText = visibleBlocks.map { it.text.trim() }
                .filter { it.isNotEmpty() }
                .joinToString("\n")
            return JSONObject()
                .put("available", true)
                .put("text", fullText.take(MAX_TEXT_CHARS))
                .put("truncated", fullText.length > MAX_TEXT_CHARS)
                .put("blockCount", visibleBlocks.size)
                .put("frameTimestampMs", snapshot.timestampMs)
                .put("frameAgeMs", (System.currentTimeMillis() - snapshot.timestampMs).coerceAtLeast(0L))
                .put("sensitiveRegionHandling", if (FaarAccessibilityService.isConnected()) {
                    "editable-and-password-node-overlaps-excluded-when-reported"
                } else {
                    "accessibility-unavailable-user-confirmed-full-screen-read"
                })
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

    private fun readSensitiveBounds(): List<Rect> {
        if (!FaarAccessibilityService.isConnected()) return emptyList()
        val snapshot = FaarAccessibilityService.snapshotUi(80)
        if (!snapshot.optBoolean("available")) return emptyList()
        val nodes = snapshot.optJSONArray("nodes") ?: return emptyList()
        val result = ArrayList<Rect>()
        for (index in 0 until nodes.length()) {
            val node = nodes.optJSONObject(index) ?: continue
            if (!node.optBoolean("editable") && !node.optBoolean("password")) continue
            val bounds = node.optJSONObject("bounds") ?: continue
            val rect = Rect(
                bounds.optInt("left"), bounds.optInt("top"),
                bounds.optInt("right"), bounds.optInt("bottom")
            )
            if (!rect.isEmpty) result += rect
        }
        return result
    }

    private fun unavailable(reason: String, detail: String): JSONObject =
        JSONObject().put("available", false).put("reason", reason).put("detail", detail.take(180))
}
