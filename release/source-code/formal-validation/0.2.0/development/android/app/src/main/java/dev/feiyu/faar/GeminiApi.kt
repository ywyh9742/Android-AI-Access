package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.util.Base64

/** Native Google Gemini generateContent request/response helpers. */
object GeminiApi {
    fun endpoint(base: String, model: String): URL {
        require(model.matches(Regex("[A-Za-z0-9._-]{1,128}"))) { "Gemini model ID contains unsupported characters." }
        val root = base.trim().trimEnd('/')
        require(root.startsWith("https://")) { "Gemini API requires HTTPS." }
        val versioned = if (root.endsWith("/v1beta")) root else "$root/v1beta"
        return URL("$versioned/models/$model:generateContent")
    }

    fun contentParts(text: String, images: List<FileIntakeItem> = emptyList()): JSONArray {
        val parts = JSONArray().put(JSONObject().put("text", text))
        images.forEach { image ->
            val bytes = image.imageBytes ?: return@forEach
            parts.put(JSONObject().put("inlineData", JSONObject()
                .put("mimeType", image.imageMimeType ?: "image/jpeg")
                .put("data", Base64.getEncoder().encodeToString(bytes))))
        }
        return parts
    }

    fun contentParts(text: String, imageBytes: ByteArray, imageMimeType: String): JSONArray =
        JSONArray().put(JSONObject().put("text", text)).put(JSONObject().put("inlineData",
            JSONObject().put("mimeType", imageMimeType)
                .put("data", Base64.getEncoder().encodeToString(imageBytes))))

    private val supportedSchemaKeys = setOf("type", "description", "enum", "items", "properties", "required", "nullable", "format")

    private fun geminiSchema(source: JSONObject): JSONObject {
        val target = JSONObject()
        val keys = source.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key !in supportedSchemaKeys) continue
            when (key) {
                "properties" -> {
                    val properties = source.optJSONObject(key) ?: JSONObject()
                    val cleaned = JSONObject()
                    val propertyKeys = properties.keys()
                    while (propertyKeys.hasNext()) {
                        val property = propertyKeys.next()
                        cleaned.put(property, geminiSchema(properties.optJSONObject(property) ?: JSONObject()))
                    }
                    target.put(key, cleaned)
                }
                "items" -> target.put(key, geminiSchema(source.optJSONObject(key) ?: JSONObject()))
                "type" -> target.put(key, source.optString(key).uppercase())
                else -> target.put(key, source.opt(key))
            }
        }
        return target
    }

    fun functionDeclarations(openAiTools: JSONArray): JSONArray {
        val declarations = JSONArray()
        for (index in 0 until openAiTools.length()) {
            val function = openAiTools.optJSONObject(index)?.optJSONObject("function") ?: continue
            declarations.put(JSONObject()
                .put("name", function.optString("name"))
                .put("description", function.optString("description"))
                .put("parameters", geminiSchema(function.optJSONObject("parameters") ?: JSONObject().put("type", "object").put("properties", JSONObject()))))
        }
        return declarations
    }

    fun candidateContent(response: JSONObject): JSONObject {
        val candidates = response.optJSONArray("candidates") ?: JSONArray()
        val content = candidates.optJSONObject(0)?.optJSONObject("content")
            ?: throw IllegalStateException(response.optJSONObject("promptFeedback")?.toString() ?: "Gemini returned no candidate.")
        return content
    }

    fun functionCalls(content: JSONObject): List<JSONObject> {
        val parts = content.optJSONArray("parts") ?: JSONArray()
        return (0 until parts.length()).mapNotNull { index ->
            parts.optJSONObject(index)?.optJSONObject("functionCall")
        }
    }

    fun text(content: JSONObject): String {
        val parts = content.optJSONArray("parts") ?: JSONArray()
        return buildString {
            for (index in 0 until parts.length()) {
                val value = parts.optJSONObject(index)?.optString("text").orEmpty()
                if (value.isNotBlank()) {
                    if (isNotEmpty()) append('\n')
                    append(value)
                }
            }
        }.ifBlank { "模型没有返回文本" }
    }

    fun functionResponses(calls: List<JSONObject>, results: List<JSONObject>): JSONArray {
        val parts = JSONArray()
        calls.forEachIndexed { index, call ->
            val name = call.optString("name")
            parts.put(JSONObject().put("functionResponse", JSONObject()
                .put("name", name)
                .put("response", results.getOrNull(index) ?: JSONObject().put("status", "FAILED").put("summary", "Missing tool result."))))
        }
        return parts
    }
}
