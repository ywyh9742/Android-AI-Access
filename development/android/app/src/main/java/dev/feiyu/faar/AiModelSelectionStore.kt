package dev.feiyu.faar

import org.json.JSONArray

/** One selectable model; each provider may expose a complete model catalogue. */
data class AiModelChoice(
    val providerId: String,
    val modelId: String
)

/**
 * Reads a provider's complete model list and migrates legacy single-model settings.
 * Catalogue imports merge all valid IDs in one operation while preserving existing choices.
 */
object AiModelSelectionStore {
    private const val MAX_MODELS = 200

    fun read(encodedModels: String?, legacyModel: String? = null): List<String> {
        val result = linkedSetOf<String>()
        if (!encodedModels.isNullOrBlank()) {
            try {
                val array = JSONArray(encodedModels)
                require(array.length() <= MAX_MODELS) { "模型列表超过 200 个安全上限。" }
                for (index in 0 until array.length()) {
                    val model = array.optString(index).trim()
                    if (isValidModelId(model)) result.add(model)
                }
            } catch (_: Exception) {
                // Fall back to the legacy single-model setting below.
            }
        }
        if (result.isEmpty()) {
            legacyModel?.trim()?.takeIf { isValidModelId(it) }?.let(result::add)
        }
        return result.toList()
    }

    /** Merge a provider's full catalogue in one operation; existing IDs remain unchanged. */
    fun mergeCatalog(existing: List<String>, discovered: List<String>): List<String> {
        val result = linkedSetOf<String>()
        existing.forEach { model ->
            val normalized = model.trim()
            require(isValidModelId(normalized)) { "现有模型 ID 格式无效。" }
            result.add(normalized)
        }
        discovered.forEach { model ->
            val normalized = model.trim()
            require(isValidModelId(normalized)) { "服务商返回了无效模型 ID。" }
            result.add(normalized)
        }
        require(result.isNotEmpty()) { "服务商没有返回可用模型。" }
        require(result.size <= MAX_MODELS) { "模型列表超过 200 个安全上限。" }
        return result.toList()
    }

    private fun isValidModelId(model: String): Boolean =
        model.isNotEmpty() && model.length <= 160 && model.none { it.isISOControl() }

    fun encode(models: List<String>): String = JSONArray(models.distinct()).toString()
}
