package dev.feiyu.faar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class McpConnectorConfig(
    val id: String,
    val name: String,
    val endpoint: String,
    val enabled: Boolean,
    val toolCount: Int
)

data class McpToolTarget(
    val connector: McpConnectorConfig,
    val remoteName: String,
    val description: String,
    val inputSchemaJson: String
)

/** Stores MCP endpoints locally; bearer tokens reuse the encrypted Android Keystore store. */
object McpConnectorStore {
    private const val PREFS = "faar_mcp_connectors"
    private const val MAX_CONNECTORS = 5

    fun all(context: Context): List<McpConnectorConfig> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet("ids", emptySet()).orEmpty().sorted().mapNotNull { id ->
            val endpoint = prefs.getString("${id}_endpoint", null) ?: return@mapNotNull null
            val tools = try { JSONArray(prefs.getString("${id}_tools", "[]")) } catch (_: Exception) { JSONArray() }
            McpConnectorConfig(
                id,
                prefs.getString("${id}_name", id) ?: id,
                endpoint,
                prefs.getBoolean("${id}_enabled", false),
                tools.length()
            )
        }
    }

    fun save(
        context: Context,
        id: String,
        name: String,
        endpoint: String,
        token: String,
        tools: List<McpToolDefinition>
    ) {
        require(id.matches(Regex("[a-z][a-z0-9-]{0,23}"))) { "连接器 ID 仅允许小写字母、数字和连字符。" }
        McpHttpClient.validateEndpoint(endpoint)
        require(name.isNotBlank() && name.length <= 80) { "连接器名称长度必须在 1 到 80 个字符之间。" }
        require(tools.size <= 50) { "单个 MCP 服务器最多缓存 50 个工具。" }
        require(token.length <= 4096) { "MCP Bearer Token 超过 4 KiB。" }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ids = prefs.getStringSet("ids", emptySet()).orEmpty().toMutableSet()
        val alreadyConfigured = id in ids
        val wasEnabled = prefs.getBoolean("${id}_enabled", true)
        require(alreadyConfigured || ids.size < MAX_CONNECTORS) { "最多配置 5 个 MCP 连接器。" }
        if (token.isNotBlank()) require(AiProviderStore.put(context, "mcp:$id", token)) {
            "连接器令牌加密保存失败。"
        }
        val encoded = JSONArray()
        tools.forEachIndexed { index, tool ->
            encoded.put(JSONObject()
                .put("functionName", functionName(id, index))
                .put("name", tool.name)
                .put("description", tool.description.take(1000))
                .put("inputSchema", JSONObject(tool.inputSchema.toString())))
        }
        ids.add(id)
        prefs.edit()
            .putStringSet("ids", ids)
            .putString("${id}_name", name.trim())
            .putString("${id}_endpoint", endpoint.trim())
            .putString("${id}_tools", encoded.toString())
            .putBoolean("${id}_enabled", if (alreadyConfigured) wasEnabled else true)
            .apply()
    }

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("${id}_enabled", enabled).apply()
    }

    fun remove(context: Context, id: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ids = prefs.getStringSet("ids", emptySet()).orEmpty().toMutableSet()
        ids.remove(id)
        prefs.edit().remove("${id}_name").remove("${id}_endpoint").remove("${id}_tools")
            .remove("${id}_enabled").putStringSet("ids", ids).apply()
        AiProviderStore.remove(context, "mcp:$id")
    }

    fun openAiTools(context: Context): JSONArray {
        val output = JSONArray()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var schemaBudget = 0
        all(context).filter { it.enabled }.forEach { config ->
            val tools = try { JSONArray(prefs.getString("${config.id}_tools", "[]")) } catch (_: Exception) { JSONArray() }
            for (index in 0 until minOf(tools.length(), 50)) {
                if (output.length() >= 40) return output
                val tool = tools.optJSONObject(index) ?: continue
                val functionName = tool.optString("functionName")
                val schema = tool.optJSONObject("inputSchema") ?: continue
                if (!functionName.matches(Regex("[A-Za-z0-9_-]{1,64}"))) continue
                val definition = JSONObject()
                    .put("type", "function")
                    .put("function", JSONObject()
                        .put("name", functionName)
                        .put("description", "[MCP ${config.name}] ${tool.optString("description").take(1000)}")
                        .put("parameters", JSONObject(schema.toString())))
                val definitionSize = definition.toString().length
                if (schemaBudget + definitionSize > 128 * 1024) return output
                schemaBudget += definitionSize
                output.put(definition)
            }
        }
        return output
    }

    fun find(context: Context, functionName: String): Pair<McpConnectorConfig, String>? =
        findTarget(context, functionName)?.let { it.connector to it.remoteName }

    fun findTarget(context: Context, functionName: String): McpToolTarget? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        all(context).filter { it.enabled }.forEach { config ->
            val tools = try { JSONArray(prefs.getString("${config.id}_tools", "[]")) } catch (_: Exception) { JSONArray() }
            for (index in 0 until tools.length()) {
                val item = tools.optJSONObject(index) ?: continue
                if (item.optString("functionName") == functionName) {
                    val schema = item.optJSONObject("inputSchema") ?: continue
                    return McpToolTarget(
                        connector = config,
                        remoteName = item.optString("name"),
                        description = item.optString("description"),
                        inputSchemaJson = schema.toString()
                    )
                }
            }
        }
        return null
    }

    fun call(context: Context, functionName: String, arguments: JSONObject): JSONObject {
        val target = findTarget(context, functionName)
            ?: return JSONObject().put("status", "NOT_STARTED").put("summary", "MCP 工具未注册或已停用。").put("errorCode", "MCP_TOOL_NOT_FOUND")
        return call(context, functionName, arguments, target)
    }

    /** Execute only the exact connector, remote tool and schema shown for user approval. */
    fun call(
        context: Context,
        functionName: String,
        arguments: JSONObject,
        approvedTarget: McpToolTarget
    ): JSONObject {
        val current = findTarget(context, functionName)
        if (current == null ||
            current.connector.id != approvedTarget.connector.id ||
            current.connector.name != approvedTarget.connector.name ||
            current.connector.endpoint != approvedTarget.connector.endpoint ||
            current.remoteName != approvedTarget.remoteName ||
            current.description != approvedTarget.description ||
            current.inputSchemaJson != approvedTarget.inputSchemaJson
        ) {
            return JSONObject()
                .put("status", "NOT_STARTED")
                .put("summary", "用户确认后连接器配置、工具说明或参数结构发生变化；为避免调用到不同目标，本次请求已取消，请重新发起并确认。")
                .put("errorCode", "MCP_CONNECTOR_CHANGED_AFTER_APPROVAL")
        }
        val config = approvedTarget.connector
        val remoteName = approvedTarget.remoteName
        return try {
            McpHttpClient.callTool(config.endpoint, AiProviderStore.get(context, "mcp:${config.id}"), remoteName, arguments)
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
            JSONObject().put("status", "UNKNOWN_OUTCOME")
                .put("summary", "MCP 请求已取消，但远端是否收到或执行请求无法确认。请先核实远端状态，不要盲目重试。")
                .put("errorCode", "MCP_OUTCOME_UNKNOWN")
        } catch (error: java.io.IOException) {
            JSONObject().put("status", "UNKNOWN_OUTCOME")
                .put("summary", "MCP 连接中断，远端可能已经执行该操作。请先检查远端状态，不要盲目重试。")
                .put("errorCode", "MCP_OUTCOME_UNKNOWN")
                .put("detail", error.message.orEmpty().take(240))
        } catch (error: IllegalStateException) {
            val unknown = error.message.orEmpty().startsWith("MCP HTTP 5")
            JSONObject().put("status", if (unknown) "UNKNOWN_OUTCOME" else "FAILED")
                .put("summary", if (unknown) "MCP 服务端返回 5xx，操作是否生效未知。请先核实远端状态，不要盲目重试。" else error.message ?: "MCP 工具执行失败。")
                .put("errorCode", if (unknown) "MCP_OUTCOME_UNKNOWN" else "MCP_EXECUTION_FAILED")
        } catch (error: Exception) {
            JSONObject().put("status", "FAILED")
                .put("summary", error.message ?: "MCP 工具执行失败。")
                .put("errorCode", "MCP_EXECUTION_FAILED")
        }
    }

    fun invocationDescription(context: Context, functionName: String, arguments: JSONObject): String {
        val target = findTarget(context, functionName) ?: return "MCP 工具不可用。"
        return invocationDescription(context, target, arguments)
    }

    fun invocationDescription(
        context: Context,
        target: McpToolTarget,
        arguments: JSONObject
    ): String {
        val config = target.connector
        val remoteName = target.remoteName
        return buildString {
            append("连接器：").append(config.name).append(10.toChar())
            append("服务器：").append(McpHttpClient.validateEndpoint(config.endpoint).host).append(10.toChar())
            append("工具：").append(remoteName).append(10.toChar())
            append("参数：").append(arguments.toString().take(1200)).append(10.toChar()).append(10.toChar())
            append("该工具由外部服务器执行，可能读取数据或产生外部副作用；返回结果会交给当前 AI 模型。仅在你确认后才会发送请求。")
        }
    }

    private fun functionName(id: String, index: Int) = "faar_mcp_${id}_$index"
}
