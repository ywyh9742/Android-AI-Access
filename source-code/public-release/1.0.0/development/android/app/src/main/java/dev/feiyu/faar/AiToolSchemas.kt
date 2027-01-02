package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject

/**
 * Provider-neutral JSON schemas for the fixed FAAR tool surface.
 * Kept separate from execution policy so schema changes cannot silently
 * change native permission or execution behavior.
 */
object AiToolSchemas {
    fun coordinateSchema(x: String, y: String) = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject()
            .put(x, JSONObject().put("type", "number").put("description", "Exact X coordinate explicitly supplied by the user."))
            .put(y, JSONObject().put("type", "number").put("description", "Exact Y coordinate explicitly supplied by the user.")))
        .put("required", JSONArray().put(x).put(y))
        .put("additionalProperties", false)

    fun controlDagSchema(allowIntents: Boolean, allowGestures: Boolean): JSONObject {
        val actions = buildList {
            if (allowIntents) addAll(listOf("android_app_launch", "android_settings_open"))
            if (allowGestures) addAll(listOf("android_tap", "android_swipe"))
        }
        val argsProperties = JSONObject()
            .put("packageName", JSONObject().put("type", "string").put("description", "Exact package name explicitly supplied by the user."))
            .put("page", JSONObject().put("type", "string").put("enum", JSONArray(listOf("app", "wifi", "bluetooth", "display", "sound"))))
            .put("x", JSONObject().put("type", "number"))
            .put("y", JSONObject().put("type", "number"))
            .put("x1", JSONObject().put("type", "number"))
            .put("y1", JSONObject().put("type", "number"))
            .put("x2", JSONObject().put("type", "number"))
            .put("y2", JSONObject().put("type", "number"))
            .put("durationMs", JSONObject().put("type", "integer").put("description", "80–2000 ms; defaults to 350."))
        val stepProperties = JSONObject()
            .put("id", JSONObject().put("type", "string").put("description", "Unique step ID within this plan."))
            .put("action", JSONObject().put("type", "string").put("enum", JSONArray(actions)))
            .put("arguments", JSONObject().put("type", "object").put("properties", argsProperties)
                .put("additionalProperties", false))
            .put("dependsOn", JSONObject().put("type", "array").put("items", JSONObject().put("type", "string"))
                .put("description", "IDs of prerequisite steps. Omit or use an empty array for an independent step."))
        val stepSchema = JSONObject().put("type", "object").put("properties", stepProperties)
            .put("required", JSONArray(listOf("id", "action", "arguments")))
            .put("additionalProperties", false)
        return JSONObject().put("type", "object")
            .put("properties", JSONObject().put("steps", JSONObject().put("type", "array")
                .put("items", stepSchema).put("minItems", 1).put("maxItems", 6)))
            .put("required", JSONArray().put("steps"))
            .put("additionalProperties", false)
    }

    fun swipeSchema() = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject()
            .put("x1", JSONObject().put("type", "number"))
            .put("y1", JSONObject().put("type", "number"))
            .put("x2", JSONObject().put("type", "number"))
            .put("y2", JSONObject().put("type", "number"))
            .put("durationMs", JSONObject().put("type", "integer").put("description", "Duration from 80 to 2000 milliseconds; defaults to 350.")))
        .put("required", JSONArray().put("x1").put("y1").put("x2").put("y2"))
        .put("additionalProperties", false)

    fun semanticTapSchema() = JSONObject()
        .put("type", "object")
        .put("description", "Provide either target OR all visual fields x, y, frameTimestampMs, screenWidthPx and screenHeightPx. Visual x/y are normalized to 0..999 against the screenshot.")
        .put("properties", JSONObject()
            .put("target", JSONObject().put("type", "string")
                .put("description", "Visible UI label or content description; use this whenever the control has a readable label.")
                .put("minLength", 1).put("maxLength", 120))
            .put("x", JSONObject().put("type", "integer").put("minimum", 0).put("maximum", 999))
            .put("y", JSONObject().put("type", "integer").put("minimum", 0).put("maximum", 999))
            .put("frameTimestampMs", JSONObject().put("type", "integer").put("description", "Exact frameTimestampMs returned with the visual screenshot."))
            .put("screenWidthPx", JSONObject().put("type", "integer").put("minimum", 1))
            .put("screenHeightPx", JSONObject().put("type", "integer").put("minimum", 1)))
        .put("required", JSONArray())
        .put("additionalProperties", false)

    fun semanticScrollSchema() = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject()
            .put("direction", JSONObject().put("type", "string")
                .put("enum", JSONArray(listOf("up", "down", "left", "right")))
                .put("description", "Direction the page content should move, not the finger direction."))
            .put("amount", JSONObject().put("type", "string")
                .put("enum", JSONArray(listOf("small", "medium", "large"))))
            .put("target", JSONObject().put("type", "string")
                .put("description", "Optional visible label identifying the scrollable region.")
                .put("maxLength", 120)))
        .put("required", JSONArray(listOf("direction", "amount")))
        .put("additionalProperties", false)

    fun nativeReadSchema() = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject()
            .put("capability_id", JSONObject().put("type", "string").put("description", "Exact capability ID from native_capability_catalog."))
            .put("operation", JSONObject().put("type", "string").put("description", "Exact read operation advertised by the capability."))
            .put("input", JSONObject().put("type", "object").put("description", "Optional scalar key/value arguments for the read operation.")))
        .put("required", JSONArray().put("capability_id").put("operation"))
        .put("additionalProperties", false)

    fun speechSchema() = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject().put("text", JSONObject()
            .put("type", "string")
            .put("description", "Chinese text to speak aloud; maximum 2000 characters.")
            .put("maxLength", 2000)))
        .put("required", JSONArray().put("text"))
        .put("additionalProperties", false)

    fun webSearchSchema() = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject().put("query", JSONObject()
            .put("type", "string")
            .put("description", "A concise web search query. Search is performed only when the user enabled web search.")))
        .put("required", JSONArray().put("query"))
        .put("additionalProperties", false)

    fun emptyObjectSchema() = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject())
        .put("additionalProperties", false)

    fun objectSchema(key: String, type: String, description: String, required: Boolean) = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject().put(key, JSONObject().put("type", type).put("description", description)))
        .put("required", if (required) JSONArray().put(key) else JSONArray())
        .put("additionalProperties", false)

    fun enumObjectSchema(key: String, values: List<String>, description: String) = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject().put(key, JSONObject()
            .put("type", "string").put("enum", JSONArray(values)).put("description", description)))
        .put("required", JSONArray().put(key))
        .put("additionalProperties", false)

    fun addOpenAiTool(target: JSONArray, name: String, description: String, parameters: JSONObject) {
        target.put(JSONObject()
            .put("type", "function")
            .put("function", JSONObject()
                .put("name", name)
                .put("description", description)
                .put("parameters", parameters)))
    }
}
