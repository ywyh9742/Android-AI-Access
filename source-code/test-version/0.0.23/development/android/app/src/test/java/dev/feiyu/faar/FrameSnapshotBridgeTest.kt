package dev.feiyu.faar

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import java.nio.ByteBuffer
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
    @Test
    fun rgbaPlaneConversionHonorsRowStrideAndPixelStride() {
        val buffer = ByteBuffer.allocateDirect(24)
        buffer.put(byteArrayOf(
            0xff.toByte(), 0x00, 0x00, 0xff.toByte(),
            0x00, 0xff.toByte(), 0x00, 0xff.toByte(),
            0x55, 0x55, 0x55, 0x55,
            0x00, 0x00, 0xff.toByte(), 0xff.toByte(),
            0xff.toByte(), 0xff.toByte(), 0xff.toByte(), 0xff.toByte(),
            0x66, 0x66, 0x66, 0x66
        ))
        buffer.position(0)

        val pixels = RgbaFrameConverter.toArgbPixels(
            buffer = buffer,
            width = 2,
            height = 2,
            rowStride = 12,
            pixelStride = 4
        )

        assertArrayEquals(
            intArrayOf(0xffff0000.toInt(), 0xff00ff00.toInt(), 0xff0000ff.toInt(), 0xffffffff.toInt()),
            pixels
        )
    }

    @Test
    fun rgbaPlaneConversionHonorsNonZeroBufferPosition() {
        val buffer = ByteBuffer.allocateDirect(8)
        buffer.put(byteArrayOf(0x11, 0x22, 0x33, 0x44))
        buffer.put(byteArrayOf(0x0a, 0x14, 0x1e, 0x28))
        buffer.flip()
        buffer.position(4)

        val pixels = RgbaFrameConverter.toArgbPixels(
            buffer = buffer,
            width = 1,
            height = 1,
            rowStride = 4,
            pixelStride = 4
        )

        assertArrayEquals(intArrayOf(0x280a141e), pixels)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rgbaPlaneConversionRejectsTruncatedPlane() {
        RgbaFrameConverter.toArgbPixels(
            buffer = ByteBuffer.allocateDirect(15),
            width = 2,
            height = 2,
            rowStride = 8,
            pixelStride = 4
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rgbaPlaneConversionRejectsInvalidPixelStride() {
        RgbaFrameConverter.toArgbPixels(
            buffer = ByteBuffer.allocateDirect(16),
            width = 2,
            height = 2,
            rowStride = 8,
            pixelStride = 3
        )
    }

}
