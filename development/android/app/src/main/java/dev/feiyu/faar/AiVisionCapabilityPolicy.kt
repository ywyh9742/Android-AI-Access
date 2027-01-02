package dev.feiyu.faar

/**
 * Separates permission to request a visual snapshot from knowledge about a model's
 * advertised image capability. Provider APIs do not expose a universal capability
 * discovery endpoint, so the real acceptance check happens on the image request.
 */
object AiVisionCapabilityPolicy {
    /** Any configured model may request a snapshot; Android permission gates still apply. */
    fun canExposeVisualTool(choice: AiModelChoice): Boolean =
        choice.modelId.isNotBlank()

    /** Best-effort model catalogue hint only. This must never gate visual-tool registration. */
    fun isKnownVisionModel(choice: AiModelChoice): Boolean {
        val model = choice.modelId.trim().lowercase().replace('_', '-')
        if (model.isBlank()) return false
        if (hasCommonVisionMarker(model)) return true

        return when (choice.providerId.trim().lowercase()) {
            "openai" -> model.startsWith("gpt-4o") || model.startsWith("gpt-4.1") ||
                model.startsWith("gpt-5") || model.startsWith("gpt-6") ||
                model.startsWith("o3") || model.startsWith("o4")
            "anthropic" -> model.startsWith("claude-3") ||
                model.startsWith("claude-4") || model.startsWith("claude-5") ||
                model.startsWith("claude-sonnet-4") || model.startsWith("claude-opus-4") ||
                model.startsWith("claude-haiku-4")
            "gemini" -> model.startsWith("gemini-1.5") || model.startsWith("gemini-2") ||
                model.startsWith("gemini-3")
            "qwen" -> model.contains("qwen-vl") || model.contains("qwen2-vl") ||
                model.contains("qwen2.5-vl") || model.contains("qwen3-vl") ||
                model.startsWith("qwen3.5")
            "deepseek" -> model.contains("deepseek-vl") ||
                model == "deepseek-flash" || model.startsWith("deepseek-flash-")
            else -> model.startsWith("gpt-4o") || model.startsWith("gpt-4.1") ||
                model.startsWith("gpt-5") || model.startsWith("gpt-6") ||
                model.startsWith("claude-3") || model.startsWith("claude-4") ||
                model.startsWith("gemini-1.5") || model.startsWith("gemini-2") ||
                model.startsWith("gemini-3")
        }
    }

    private fun hasCommonVisionMarker(model: String): Boolean =
        listOf(
            "vision", "-vl", "llava", "internvl", "minicpm-v",
            "pixtral", "molmo", "idefics", "qvq"
        ).any(model::contains)
}
