package dev.feiyu.faar

import org.json.JSONArray

/** One selectable model; a provider may expose many independently added model IDs. */
data class AiModelChoice(
    val providerId: String,
    val modelId: String
)

/**
 * Reads the provider's model list and migrates the legacy single-model setting.
 * Each add operation appends exactly one model ID; duplicates are ignored.
 */
object AiModelSelectionStore {
    fun read(encodedModels: String?, legacyModel: String? = null): List<String> {
        val result = linkedSetOf<String>()
        if (!encodedModels.isNullOrBlank()) {
            try {
                val array = JSONArray(encodedModels)
                for (index in 0 until array.length()) {
                    val model = array.optString(index).trim()
                    if (model.isNotEmpty()) result.add(model)
                }
            } catch (_: Exception) {
                // Fall back to the legacy single-model setting below.
            }
        }
        if (result.isEmpty()) {
            legacyModel?.trim()?.takeIf { it.isNotEmpty() }?.let(result::add)
        }
        return result.toList()
    }

    fun addOne(existing: List<String>, modelId: String): List<String> {
        val model = modelId.trim()
        require(model.isNotEmpty()) { "模型 ID 不能为空。" }
        require(model.length <= 160 && model.none { it.isISOControl() }) { "模型 ID 格式无效。" }
        require(existing.none { it == model }) { "这个模型已经添加过了。" }
        return (existing + model).distinct()
    }

    fun encode(models: List<String>): String = JSONArray(models.distinct()).toString()
}
