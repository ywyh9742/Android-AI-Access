package dev.feiyu.faar

/** Conservative provider/model allow-list for native image input support. */
object AiVisionCapabilityPolicy {
    fun supports(choice: AiModelChoice): Boolean {
        val model = choice.modelId.lowercase().replace('_', '-')
        return when (choice.providerId.lowercase()) {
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
                model.contains("qwen3.5")
            "deepseek" -> model.contains("deepseek-vl")
            else -> model.startsWith("gpt-4o") || model.startsWith("gpt-4.1") ||
                model.startsWith("gpt-5") || model.startsWith("gpt-6") ||
                model.startsWith("claude-3") || model.startsWith("claude-4") ||
                model.startsWith("gemini-1.5") || model.startsWith("gemini-2") ||
                model.startsWith("gemini-3") ||
                listOf("vision", "-vl", "llava", "internvl", "minicpm-v")
                    .any { model.contains(it) }
        }
    }
}
