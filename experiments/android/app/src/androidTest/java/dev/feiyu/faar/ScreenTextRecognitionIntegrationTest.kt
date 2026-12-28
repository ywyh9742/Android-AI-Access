package dev.feiyu.faar

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.util.Log
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreenTextRecognitionIntegrationTest {
    @Test
    fun readsFreshAuthorizedProjectionFrameWithLocalChineseOcr() {
        assertTrue(
            "A real user-approved MediaProjection session must be active before OCR.",
            ProjectionService.isRunning
        )

        ActivityScenario.launch(MainActivity::class.java).use {
            val deadline = System.currentTimeMillis() + 20_000L
            while (!ProjectionService.hasFreshFrame() && System.currentTimeMillis() < deadline) {
                Thread.sleep(500L)
            }
            assertTrue(
                "MediaProjection must produce a fresh decoded JPEG frame before OCR.",
                ProjectionService.hasFreshFrame()
            )

            val result = ScreenTextRecognition.recognizeLatest()
            Log.i("FAAR_SCREEN_OCR_TEST", result.toString())
            assertTrue(
                "On-device Chinese OCR failed: ${result.optString("reason")} / ${result.optString("detail")}",
                result.optBoolean("available")
            )
            val text = result.optString("text")
            assertTrue(
                "OCR must recover known labels rendered by the screen-session Activity; got: $text",
                listOf("屏幕会话", "屏幕视频", "实时画面预览", "触控控制").any(text::contains)
            )
        }
    }
}
