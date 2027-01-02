package dev.feiyu.faar

import org.json.JSONObject
import java.util.Base64

/** Extracts ephemeral image bytes from a tool result before its text is sent to a provider. */
object AiToolVisualPayload {
    data class Payload(val bytes: ByteArray, val mimeType: String)

    fun extract(result: JSONObject): Payload? {
        val output = result.optJSONObject("output") ?: return null
        val encoded = output.optString("imageBase64").takeIf { it.isNotBlank() }
        val mimeType = output.optString("mimeType", "image/jpeg")
        output.remove("imageBase64")
        if (encoded == null || mimeType !in setOf("image/jpeg", "image/png", "image/webp")) return null
        val bytes = try { Base64.getDecoder().decode(encoded) } catch (_: IllegalArgumentException) { return null }
        if (bytes.isEmpty() || bytes.size > 2 * 1024 * 1024) return null
        return Payload(bytes, mimeType)
    }
}
