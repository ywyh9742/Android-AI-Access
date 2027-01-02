package dev.feiyu.faar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
class ScreenVisualSnapshotTest {
    @Test
    fun immutableDecodedFrameGetsMutableCanvasTargetForPrivacyRedaction() {
        val original = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val encoded = ByteArrayOutputStream().use { stream ->
            assertTrue(original.compress(Bitmap.CompressFormat.JPEG, 90, stream))
            stream.toByteArray()
        }
        original.recycle()

        val decoded = BitmapFactory.decodeByteArray(encoded, 0, encoded.size)
            ?: error("Test JPEG could not be decoded.")
        assertFalse(decoded.isMutable)

        val working = ScreenVisualSnapshot.mutableCopyForRedaction(decoded)
            ?: error("Immutable test bitmap could not be copied.")
        assertTrue(working.isMutable)
        assertNotSame(decoded, working)
        working.setPixel(0, 0, android.graphics.Color.BLACK)

        working.recycle()
        decoded.recycle()
    }
}
