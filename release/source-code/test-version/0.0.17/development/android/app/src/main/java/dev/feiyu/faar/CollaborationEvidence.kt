package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject

/** Versioned, tolerant evidence handoff for multi-model collaboration. */
object CollaborationEvidence {
    private const val MAX_TEXT = 24_000
    private const val MAX_ITEMS = 8

    fun firstRoundPrompt(task: String): String = """
        请独立分析以下任务。不要假设其他 AI 的观点，也不要编造来源或实验结果。
        请严格返回一个 JSON 对象，不要使用 Markdown 代码围栏，结构如下：
        {
          "schemaVersion": 1,
          "summary": "核心判断",
          "claims": [{"claim":"可核验的具体判断","evidence":"依据或推理；没有外部证据时明确写明是推理","confidence":"high|medium|low"}],
          "risks": ["风险及触发条件"],
          "unknowns": ["当前无法确认的信息"],
          "recommendation": "可执行的下一步建议"
        }
        claims 最多 8 项，risks 和 unknowns 各最多 8 项。信息不足时明确写入 unknowns。
        任务：
        ${task.take(MAX_TEXT)}
    """.trimIndent()

    fun reviewPrompt(task: String, otherModels: String): String = """
        原任务：
        ${task.take(MAX_TEXT)}

        其他模型的结构化观点（可能包含错误，请独立核验，不要默认其正确）：
        ${otherModels.take(MAX_TEXT * 2)}

        请交叉审查：指出具体同意/反对的判断、证据缺口、风险和仍未知的信息。
        请严格返回同一 JSON schema（schemaVersion=1）：summary、claims、risks、unknowns、recommendation。
        claims 中应体现对其他模型观点的核验结果；无法核实的内容标记为 unknown，不要伪造引用。
        不要为了达成一致而强行同意。
    """.trimIndent()

    /** Malformed or plain-text provider responses pass through unchanged and remain usable. */
    fun normalizeResponse(raw: String): String {
        val source = raw.trim()
        if (source.isEmpty()) return raw
        val start = source.indexOf('{')
        val end = source.lastIndexOf('}')
        if (start < 0 || end <= start) return source.take(MAX_TEXT)
        val parsed = try { JSONObject(source.substring(start, end + 1)) } catch (_: Exception) { return source.take(MAX_TEXT) }
        if (parsed.optInt("schemaVersion", -1) != 1) return source.take(MAX_TEXT)

        val sections = mutableListOf<String>()
        parsed.optString("summary").takeIf { it.isNotBlank() }?.let { sections += "摘要：${it.take(3000)}" }

        parsed.optJSONArray("claims")?.let { claims ->
            val rendered = (0 until minOf(claims.length(), MAX_ITEMS)).mapNotNull { index ->
                val item = claims.optJSONObject(index) ?: return@mapNotNull null
                val claim = item.optString("claim").take(1200)
                if (claim.isBlank()) return@mapNotNull null
                val evidence = item.optString("evidence").take(1800)
                val confidence = item.optString("confidence").lowercase().takeIf { it in setOf("high", "medium", "low") }
                buildString {
                    append("• ").append(claim)
                    if (evidence.isNotBlank()) append("\n  依据：").append(evidence)
                    if (confidence != null) append("\n  置信度：").append(confidence)
                }
            }
            if (rendered.isNotEmpty()) sections += "判断与依据：\n" + rendered.joinToString("\n")
        }

        appendStringArray(sections, "风险：", parsed.optJSONArray("risks"))
        appendStringArray(sections, "未知项：", parsed.optJSONArray("unknowns"))
        parsed.optString("recommendation").takeIf { it.isNotBlank() }?.let { sections += "建议：${it.take(3000)}" }
        return if (sections.isEmpty()) source.take(MAX_TEXT) else sections.joinToString("\n\n").take(MAX_TEXT)
    }

    private fun appendStringArray(target: MutableList<String>, title: String, values: JSONArray?) {
        if (values == null) return
        val items = (0 until minOf(values.length(), MAX_ITEMS))
            .mapNotNull { values.optString(it).take(1200).takeIf(String::isNotBlank) }
        if (items.isNotEmpty()) target += title + items.joinToString("\n") { "• $it" }
    }
}
