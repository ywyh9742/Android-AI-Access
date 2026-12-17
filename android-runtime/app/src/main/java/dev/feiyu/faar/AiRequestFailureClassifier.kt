package dev.feiyu.faar

/** Stable provider error classification. It never retries billable requests automatically. */
object AiRequestFailureClassifier {
    fun networkMessage(error: Throwable): String {
        var root = error
        for (depth in 0 until 5) { root = root.cause ?: break }
        return when (root) {
            is java.net.UnknownHostException -> "无法解析 AI 服务商域名。请检查网络/DNS；请求未建立，不会自动重试。"
            is java.net.ConnectException -> "无法连接 AI 服务商。请检查网络和服务状态；请求未建立，不会自动重试。"
            is java.net.SocketTimeoutException ->
                "网络读取 timed out。请求可能已到达服务商并产生计费；FAAR 不会自动重放，请先检查用量再手动决定是否重试。"
            else -> "网络连接中断（${root.javaClass.simpleName}）。请求可能已发送并被服务商处理；FAAR 不会自动重放，请先检查用量再决定是否重试。"
        }
    }
    fun message(status: Int, retryAfter: String?, body: String, credential: String): String {
        val waitSeconds = retryAfter?.trim()?.toLongOrNull()?.coerceIn(1, 300)
        val detail = body
            .let { if (credential.isBlank()) it else it.replace(credential, "[redacted]") }
            .replace(Regex("(?i)(api[_-]?key|access[_-]?token|authorization)(\\s*[:=]\\s*)[^,}\\s]+"), "$1$2[redacted]")
            .replace(Regex("(?i)(bearer\\s+)[A-Za-z0-9._~+/-]+=*"), "$1[redacted]")
            .take(400)
        val base = when (status) {
            401 -> "AI 服务认证失败（HTTP 401）。检查 API Key 是否正确、是否已过期。"
            403 -> "AI 服务拒绝访问（HTTP 403）。检查账号权限、模型访问权限或服务区域限制。"
            429 -> "AI 服务限流或额度不足（HTTP 429）。不要连续重试；先检查额度和服务商限流窗口。"
            413 -> "请求内容超过服务商限制（HTTP 413）。减少上下文或附件大小后再提交。"
            400, 404, 422 -> "AI 服务拒绝了请求（HTTP $status）。检查模型 ID、API Base URL 和请求格式。"
            in 500..599, 408, 504 -> "AI 服务端或网关异常（HTTP $status）。请求可能已被服务商处理并计费；FAAR 不会自动重放，请先检查服务商用量再决定是否重试。"
            else -> "AI 请求失败（HTTP $status）。"
        }
        val retry = waitSeconds?.let { " 建议至少等待 $it 秒后再手动重试。" }.orEmpty()
        val suffix = if (detail.isBlank()) "" else "服务商详情：$detail"
        return base + retry + suffix
    }
}
