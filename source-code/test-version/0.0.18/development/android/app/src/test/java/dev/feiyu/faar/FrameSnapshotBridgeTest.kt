package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FrameSnapshotBridgeTest {
    @Test
    fun captureIsNotReportedReadyBeforeDecoderProducesARealFrame() {
        val bridge = FrameSnapshotBridge(720, 1280, "0123456789abcdef0123456789abcdef0123456789abcdef")
        assertFalse(bridge.decoderReady)
        assertFalse(bridge.hasFreshFrame)
        assertTrue(bridge.latestSnapshot() == null)
    }
}
