package dev.feiyu.faar

import android.graphics.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ScreenTextRecognitionTest {
    @Test
    fun accessibilityBoundsAreScaledIntoDecodedFrameCoordinates() {
        val scaled = ScreenTextRecognition.scaleBoundsToFrame(
            Rect(1600, 720, 2400, 1080),
            displayWidth = 3200,
            displayHeight = 1440,
            frameWidth = 1280,
            frameHeight = 576
        )
        assertEquals(Rect(640, 288, 960, 432), scaled)
    }

    @Test
    fun invalidDisplayOrFrameDimensionsDoNotProduceRedactionBounds() {
        assertNull(ScreenTextRecognition.scaleBoundsToFrame(
            Rect(0, 0, 100, 100), 0, 100, 100, 100
        ))
        assertNull(ScreenTextRecognition.scaleBoundsToFrame(
            Rect(0, 0, 100, 100), 100, 100, 0, 100
        ))
    }
}
