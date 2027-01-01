package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AiImagePayloadBuilderTest {
    private fun image() = FileIntakeItem(
        displayName = "sample.png",
        mimeType = "image/png",
        byteCount = 12_000,
        text = "local OCR",
        imageBytes = byteArrayOf(1, 2),
        imageMimeType = "image/jpeg"
    )

    @Test
    fun openAiPayloadUsesDataUriAndKeepsTextFirst() {
        val content = AiImagePayloadBuilder.openAiContent("Describe this image", listOf(image()))
        assertEquals(2, content.length())
        assertEquals("text", content.getJSONObject(0).getString("type"))
        assertEquals("Describe this image", content.getJSONObject(0).getString("text"))
        val imageUrl = content.getJSONObject(1).getJSONObject("image_url").getString("url")
        assertTrue(imageUrl.startsWith("data:image/jpeg;base64,"))
        assertTrue(imageUrl.endsWith("AQI="))
    }

    @Test
    fun anthropicPayloadUsesBase64ImageBlock() {
        val content = AiImagePayloadBuilder.anthropicContent("Inspect it", listOf(image()))
        assertEquals(2, content.length())
        val imageBlock = content.getJSONObject(1)
        assertEquals("image", imageBlock.getString("type"))
        val source = imageBlock.getJSONObject("source")
        assertEquals("base64", source.getString("type"))
        assertEquals("image/jpeg", source.getString("media_type"))
        assertEquals("AQI=", source.getString("data"))
    }

    @Test
    fun screenVisualPayloadUsesProviderNativeImageFormats() {
        val bytes = byteArrayOf(1, 2, 3)
        val openAi = AiImagePayloadBuilder.openAiContent("Current screen", bytes, "image/jpeg")
        assertEquals("image_url", openAi.getJSONObject(1).getString("type"))
        assertTrue(openAi.getJSONObject(1).getJSONObject("image_url").getString("url").contains("AQID"))

        val anthropic = AiImagePayloadBuilder.anthropicContent("Current screen", bytes, "image/jpeg")
        assertEquals("image", anthropic.getJSONObject(1).getString("type"))
        assertEquals("AQID", anthropic.getJSONObject(1).getJSONObject("source").getString("data"))

        val gemini = GeminiApi.contentParts("Current screen", bytes, "image/jpeg")
        assertEquals("inlineData", gemini.getJSONObject(1).keys().next())
        assertEquals("AQID", gemini.getJSONObject(1).getJSONObject("inlineData").getString("data"))
    }

    @Test
    fun textOnlyRequestsDoNotCreateImageBlocks() {
        val content = AiImagePayloadBuilder.openAiContent("Only text", emptyList())
        assertEquals(1, content.length())
        assertFalse(content.getJSONObject(0).has("image_url"))
    }

    @Test
    fun imageEgressBatchHasIndependentThreeMibBound() {
        FileIntakeReader.validateImageBatchBounds(FileIntakeReader.MAX_BATCH_IMAGE_EGRESS_BYTES)
        try {
            FileIntakeReader.validateImageBatchBounds(FileIntakeReader.MAX_BATCH_IMAGE_EGRESS_BYTES + 1)
            throw AssertionError("Expected compressed image batch limit")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("3 MiB"))
        }
    }
}
