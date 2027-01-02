package dev.feiyu.faar

import android.content.Context

data class AiProviderDefinition(
    val id: String,
    val name: String,
    val region: String,
    val baseUrl: String,
    val model: String,
    val consoleUrl: String,
    val protocol: String,
    val note: String
)

/** One authoritative registry for provider setup, readiness and chat labels. */
object AiProviderCatalog {
    val providers = listOf(
        AiProviderDefinition("deepseek", "DeepSeek", "中国大陆", "https://api.deepseek.com", "", "https://platform.deepseek.com/api_keys", "OpenAI 兼容", "通过 HTTPS API 直接连接；模型名称和可用性以控制台为准，托管 API 按服务商政策计费。"),
        AiProviderDefinition("qwen", "阿里云百炼 / Qwen", "中国大陆", "https://dashscope.aliyuncs.com/compatible-mode/v1", "", "https://bailian.console.aliyun.com/", "OpenAI 兼容", "北京地域 API Key 与国际地域 Key 不通用。"),
        AiProviderDefinition("zhipu", "智谱 BigModel / GLM", "中国大陆", "https://open.bigmodel.cn/api/paas/v4", "", "https://open.bigmodel.cn/", "OpenAI 兼容", "以智谱控制台当前开放的模型 ID 为准。"),
        AiProviderDefinition("moonshot", "月之暗面 / Kimi", "中国大陆", "https://api.moonshot.cn/v1", "", "https://platform.moonshot.cn/", "OpenAI 兼容", "大陆站与国际站账号、端点可能不同。"),
        AiProviderDefinition("siliconflow", "硅基流动 SiliconFlow", "中国大陆", "https://api.siliconflow.cn/v1", "", "https://cloud.siliconflow.cn/", "OpenAI 兼容", "模型 ID 从控制台模型广场复制。"),
        AiProviderDefinition("volcengine", "火山引擎方舟 / 豆包", "中国大陆", "https://ark.cn-beijing.volces.com/api/v3", "", "https://console.volcengine.com/ark", "OpenAI 兼容", "通常需要填写控制台创建的推理接入点 ID 作为模型名。"),
        AiProviderDefinition("baidu", "百度智能云千帆", "中国大陆", "", "", "https://qianfan.baidubce.com/", "平台专用 / 兼容接口", "不同模型和接口版本可能使用不同鉴权方式，需按控制台填写完整端点；当前聊天适配按 OpenAI 兼容格式发送。"),
        AiProviderDefinition("tencent", "腾讯混元（兼容端点）", "中国大陆", "", "", "https://console.cloud.tencent.com/hunyuan", "OpenAI 兼容端点（需手动填写）", "请在控制台确认兼容接口地址，并填写对应模型或推理接入点 ID；未填写端点时无法调用。"),
        AiProviderDefinition("openai", "OpenAI API", "国际服务", "https://api.openai.com/v1", "", "https://platform.openai.com/api-keys", "OpenAI 兼容", "需要服务所在地支持访问；不保证中国大陆网络可直连。"),
        AiProviderDefinition("anthropic", "Anthropic API / Claude", "国际服务", "https://api.anthropic.com/v1", "", "https://console.anthropic.com/", "Anthropic Messages", "使用独立协议，不能直接当作 OpenAI Chat Completions。"),
        AiProviderDefinition("gemini", "Google AI Studio / Gemini", "国际服务", "https://generativelanguage.googleapis.com/v1beta", "", "https://aistudio.google.com/apikey", "Gemini generateContent", "Google 服务在中国大陆可能无法直接访问；也可手动填写 /v1beta/openai 兼容端点。"),
        AiProviderDefinition("custom", "自定义 OpenAI 兼容服务", "自定义", "https://your-endpoint.example/v1", "", "", "OpenAI 兼容", "可填写本地模型服务、企业网关或其他兼容端点。")
    )

    val names: Map<String, String> = providers.associate { it.id to it.name }
    val ids: List<String> = providers.map { it.id }

    fun configuredProviderIds(context: Context): List<String> {
        val prefs = context.getSharedPreferences("faar_ai_provider_config", Context.MODE_PRIVATE)
        return providers.mapNotNull { provider ->
            val base = prefs.getString(provider.id + "_base", "").orEmpty()
            val model = prefs.getString(provider.id + "_model", "").orEmpty()
            val key = AiProviderStore.get(context, provider.id)
            provider.id.takeIf { AiProviderPolicy.isChatReady(provider.id, base, model, key) }
        }
    }

    fun hasConfiguredProvider(context: Context): Boolean = configuredProviderIds(context).isNotEmpty()
}
