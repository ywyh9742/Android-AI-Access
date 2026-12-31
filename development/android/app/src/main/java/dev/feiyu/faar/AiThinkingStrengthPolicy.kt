package dev.feiyu.faar

import org.json.JSONObject

/** Provider/model-specific thinking controls shared by the lobby and chat composer. */
object AiThinkingStrengthPolicy {
    private fun normalized(value: String): String = value.lowercase().replace('_', '-')

    fun supports(choice: AiModelChoice): Boolean {
        val model = normalized(choice.modelId)
        return when (choice.providerId) {
            "openai" -> model.matches(Regex("^(o[134]|gpt-[56])([-.]|$).*"))
            "deepseek" -> model.contains("reasoner") || model.contains("flash") || model.contains("v4")
            "qwen" -> model.contains("qwen4") || model.contains("qwen3.8")
            "anthropic" -> model.contains("claude-3-7") ||
                Regex("claude-(opus|sonnet|haiku)-4").containsMatchIn(model) ||
                Regex("claude-(opus|sonnet|haiku|fable|mythos)-5").containsMatchIn(model) ||
                model.contains("claude-mythos-preview")
            "gemini" -> (model.contains("2.5") || model.contains("gemini-3") || model.startsWith("3")) &&
                !model.contains("gemini-3-pro-image")
            else -> false
        }
    }

    fun availableEfforts(choice: AiModelChoice): List<String> {
        val model = normalized(choice.modelId)
        if (choice.providerId == "gemini" && model.contains("gemini-3") &&
            (model.contains("flash-image") || model.contains("flash-lite-image"))) {
            return listOf("standard", "deep")
        }
        return if (supports(choice)) listOf("standard", "enhanced", "deep") else emptyList()
    }

    fun effortLabels(choice: AiModelChoice): List<String> =
        availableEfforts(choice).map { when (it) {
            "enhanced" -> "增强"
            "deep" -> "深度"
            else -> "标准"
        } }

    fun effortAt(choice: AiModelChoice, position: Int): String =
        availableEfforts(choice).getOrElse(position) { availableEfforts(choice).lastOrNull() ?: "standard" }

    /** Deep reasoning is the default for models that explicitly advertise support. */
    fun defaultEffort(choice: AiModelChoice): String =
        availableEfforts(choice).lastOrNull() ?: "standard"

    fun effortPosition(choice: AiModelChoice, value: String): Int =
        availableEfforts(choice).indexOf(value).takeIf { it >= 0 } ?: 0

    fun apply(body: JSONObject, choice: AiModelChoice, strength: String) {
        if (!supports(choice)) return
        val model = normalized(choice.modelId)
        val budget = when (strength) {
            "standard" -> 1024
            "enhanced" -> 4096
            "deep" -> 32768
            else -> return
        }
        when (choice.providerId) {
            "openai" -> {
                body.remove("max_tokens")
                val deepEffort = if (model.startsWith("gpt-6") ||
                    Regex("^gpt-5\\.(4|5|6)([-.]|$)").containsMatchIn(model)) "xhigh" else "high"
                body.put("max_completion_tokens", maxOf(
                    body.optInt("max_completion_tokens", 4096),
                    if (strength == "deep") 32768 else budget + 1024
                ))
                body.put("reasoning_effort", when (strength) {
                    "standard" -> "low"
                    "enhanced" -> "medium"
                    else -> deepEffort
                })
            }
            "deepseek" -> {
                body.put("thinking", JSONObject().put("type", "enabled"))
                body.put("reasoning_effort", when (strength) {
                    "standard" -> "low"
                    "enhanced" -> "high"
                    else -> "max"
                })
                body.put("max_tokens", maxOf(body.optInt("max_tokens", 2048), if (strength == "deep") 32768 else budget + 2048))
            }
            "qwen" -> {
                // The current chat transport is non-streaming. Use reasoning_effort
                // for Qwen4/Qwen3.8; older Qwen thinking_budget controls require
                // streaming on supported deployments and are intentionally hidden.
                val effort = if (model.contains("qwen4")) {
                    when (strength) { "standard" -> "low"; "enhanced" -> "high"; else -> "xhigh" }
                } else {
                    when (strength) { "standard" -> "low"; "enhanced" -> "medium"; else -> "xhigh" }
                }
                body.put("reasoning_effort", effort)
                body.put("max_tokens", maxOf(body.optInt("max_tokens", 2048), if (strength == "deep") 32768 else budget + 2048))
            }
            "anthropic" -> {
                val adaptive = model.contains("claude-opus-4-6") || model.contains("claude-sonnet-4-6") ||
                    model.contains("claude-mythos-preview") ||
                    Regex("claude-(opus|sonnet|haiku|fable|mythos)-(4-[7-9]|[5-9])").containsMatchIn(model)
                if (adaptive) {
                    body.put("thinking", JSONObject().put("type", "adaptive"))
                    val maxEffortSupported = model.contains("claude-mythos-preview") ||
                        model.contains("claude-opus-4-6") || model.contains("claude-sonnet-4-6") ||
                        Regex("claude-(opus|sonnet|haiku|fable|mythos)-(4-(7|8|9)|[5-9])").containsMatchIn(model)
                    body.put("output_config", JSONObject().put("effort", when (strength) {
                        "standard" -> "low"
                        "enhanced" -> "medium"
                        else -> if (maxEffortSupported) "max" else "high"
                    }))
                    body.put("max_tokens", maxOf(body.optInt("max_tokens", 8192),
                        if (strength == "deep") 32768 else 8192))
                } else if (strength != "standard") {
                    body.put("thinking", JSONObject().put("type", "enabled").put("budget_tokens", budget))
                    body.put("max_tokens", maxOf(body.optInt("max_tokens", 2048), budget + 1024))
                }
            }
            "gemini" -> {
                val config = body.optJSONObject("generationConfig") ?: JSONObject()
                if (model.contains("2.5")) {
                    val maximumBudget = when {
                        model.contains("pro") -> 32768
                        model.contains("flash") -> 24576
                        else -> 24576
                    }
                    val thinkingBudget = if (strength == "deep") maximumBudget else budget
                    config.put("thinkingConfig", JSONObject().put("thinkingBudget", thinkingBudget))
                } else {
                    val imageTiered = model.contains("flash-image") || model.contains("flash-lite-image")
                    val level = when (strength) {
                        "standard" -> if (imageTiered) "MINIMAL" else "LOW"
                        "enhanced" -> if (imageTiered) "HIGH" else "MEDIUM"
                        else -> "HIGH"
                    }
                    config.put("thinkingConfig", JSONObject().put("thinkingLevel", level))
                }
                val outputCeiling = if (strength == "deep" && model.contains("2.5")) {
                    (if (model.contains("pro")) 32768 else 24576) + 2048
                } else if (strength == "deep") 32768 else budget + 1024
                config.put("maxOutputTokens", maxOf(config.optInt("maxOutputTokens", 2048), outputCeiling))
                body.put("generationConfig", config)
            }
        }
    }
}
