package dev.feiyu.faar

import android.graphics.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ScreenTextRecognitionTest {
    @Test
    fun directJpegFallbackStartsAfterBoundedFirstFrameWait() {
        assertFalse(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(0L, 10_000L, false, false))
        assertFalse(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(1_000L, 3_999L, false, false))
        assertTrue(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(1_000L, 4_000L, false, false))
        assertFalse(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(1_000L, 9_000L, true, false))
        assertFalse(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(1_000L, 9_000L, false, true))
        assertFalse(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(5_000L, 4_000L, false, false))
    }

    @Test
    fun watchdogFallsBackWhenThePreviouslyFreshFrameBecomesStale() {
        assertTrue(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(
            encoderStartedAtMs = 1_000L,
            nowMs = 9_000L,
            hasFreshFrame = false,
            snapshotOnly = false
        ))
        assertFalse(ScreenFrameFallbackPolicy.shouldSwitchToDirectJpeg(
            encoderStartedAtMs = 1_000L,
            nowMs = 9_000L,
            hasFreshFrame = true,
            snapshotOnly = false
        ))
    }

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
