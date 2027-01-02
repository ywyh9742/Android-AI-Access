package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GeminiApiTest {
    @Test
    fun endpointUsesNativeGenerateContentPath() {
        assertEquals(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",
            GeminiApi.endpoint("https://generativelanguage.googleapis.com/v1beta/", "gemini-2.5-flash").toString()
        )
    }

    @Test
    fun imagePartsUseGeminiInlineDataFormat() {
        val image = FileIntakeItem("a.png", "image/png", 2, "", byteArrayOf(1, 2), "image/jpeg")
        val parts = GeminiApi.contentParts("Describe this", listOf(image))
        assertEquals("Describe this", parts.getJSONObject(0).getString("text"))
        val data = parts.getJSONObject(1).getJSONObject("inlineData")
        assertEquals("image/jpeg", data.getString("mimeType"))
        assertEquals("AQI=", data.getString("data"))
    }

    @Test
    fun convertsOpenAiToolDefinitionsToGeminiDeclarations() {
        val tools = JSONArray().put(JSONObject().put("type", "function").put("function",
            JSONObject().put("name", "device_get_snapshot").put("description", "Read device")
                .put("parameters", JSONObject().put("type", "object").put("additionalProperties", false)
                    .put("properties", JSONObject().put("packageName", JSONObject().put("type", "string"))))))
        val declarations = GeminiApi.functionDeclarations(tools)
        assertEquals("device_get_snapshot", declarations.getJSONObject(0).getString("name"))
        assertEquals("OBJECT", declarations.getJSONObject(0).getJSONObject("parameters").getString("type"))
        assertEquals("STRING", declarations.getJSONObject(0).getJSONObject("parameters")
            .getJSONObject("properties").getJSONObject("packageName").getString("type"))
        assertTrue(!declarations.getJSONObject(0).getJSONObject("parameters").has("additionalProperties"))
    }

    @Test
    fun parsesTextAndFunctionCallsFromCandidateParts() {
        val content = JSONObject().put("parts", JSONArray()
            .put(JSONObject().put("text", "hello"))
            .put(JSONObject().put("functionCall", JSONObject().put("name", "device_get_snapshot").put("args", JSONObject()))))
        assertEquals("hello", GeminiApi.text(content))
        assertEquals("device_get_snapshot", GeminiApi.functionCalls(content).single().getString("name"))
        assertTrue(GeminiApi.functionResponses(
            GeminiApi.functionCalls(content),
            listOf(JSONObject().put("status", "COMPLETED"))
        ).getJSONObject(0).has("functionResponse"))
    }
}
