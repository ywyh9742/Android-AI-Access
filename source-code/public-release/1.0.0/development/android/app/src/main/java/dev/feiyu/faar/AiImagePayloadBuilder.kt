package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64

/** Builds provider-native multimodal content only for the current, consented request. */
object AiImagePayloadBuilder {
    fun openAiContent(text: String, images: List<FileIntakeItem>): JSONArray {
        val content = JSONArray().put(JSONObject().put("type", "text").put("text", text))
        images.forEach { image ->
            val bytes = image.imageBytes ?: return@forEach
            val mediaType = image.imageMimeType ?: "image/jpeg"
            val encoded = Base64.getEncoder().encodeToString(bytes)
            content.put(JSONObject()
                .put("type", "image_url")
                .put("image_url", JSONObject().put("url", "data:$mediaType;base64,$encoded")))
        }
        return content
    }

    fun openAiContent(text: String, imageBytes: ByteArray, mediaType: String): JSONArray {
        val encoded = Base64.getEncoder().encodeToString(imageBytes)
        return JSONArray()
            .put(JSONObject().put("type", "text").put("text", text))
            .put(JSONObject().put("type", "image_url")
                .put("image_url", JSONObject().put("url", "data:$mediaType;base64,$encoded")))
    }

    fun anthropicContent(text: String, images: List<FileIntakeItem>): JSONArray {
        val content = JSONArray().put(JSONObject().put("type", "text").put("text", text))
        images.forEach { image ->
            val bytes = image.imageBytes ?: return@forEach
            val mediaType = image.imageMimeType ?: "image/jpeg"
            val encoded = Base64.getEncoder().encodeToString(bytes)
            content.put(JSONObject()
                .put("type", "image")
                .put("source", JSONObject()
                    .put("type", "base64")
                    .put("media_type", mediaType)
                    .put("data", encoded)))
        }
        return content
    }

    fun anthropicContent(text: String, imageBytes: ByteArray, mediaType: String): JSONArray {
        val encoded = Base64.getEncoder().encodeToString(imageBytes)
        return JSONArray()
            .put(JSONObject().put("type", "text").put("text", text))
            .put(JSONObject().put("type", "image")
                .put("source", JSONObject().put("type", "base64")
                    .put("media_type", mediaType).put("data", encoded)))
    }
}
