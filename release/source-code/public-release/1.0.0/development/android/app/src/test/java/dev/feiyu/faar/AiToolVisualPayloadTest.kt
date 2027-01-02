package dev.feiyu.faar

import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Test

class AiToolVisualPayloadTest {
    @Test fun extractsImageAndRemovesBase64BeforeTextToolResultIsSerialized() {
        val result = JSONObject().put("status", "COMPLETED").put("output",
            JSONObject().put("imageBase64", "AQID").put("mimeType", "image/jpeg").put("width", 100))
        val payload = AiToolVisualPayload.extract(result)
        assertArrayEquals(byteArrayOf(1, 2, 3), payload!!.bytes)
        assertEquals("image/jpeg", payload.mimeType)
        assertFalse(result.getJSONObject("output").has("imageBase64"))
        assertEquals(100, result.getJSONObject("output").getInt("width"))
    }

    @Test fun invalidOrOversizedImagesAreNotForwarded() {
        val invalid = JSONObject().put("output", JSONObject().put("imageBase64", "not base64"))
        assertNull(AiToolVisualPayload.extract(invalid))
        assertFalse(invalid.getJSONObject("output").has("imageBase64"))
        val unsupported = JSONObject().put("output",
            JSONObject().put("imageBase64", "AQID").put("mimeType", "image/gif"))
        assertNull(AiToolVisualPayload.extract(unsupported))
    }
}
