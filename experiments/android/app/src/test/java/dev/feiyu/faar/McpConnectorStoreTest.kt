package dev.feiyu.faar

import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class McpConnectorStoreTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Before
    fun clearBefore() = clearStore()

    @After
    fun clearAfter() = clearStore()

    private fun clearStore() {
        context.getSharedPreferences("faar_mcp_connectors", android.content.Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun toolExecutionIsCancelledIfTheApprovedRemoteTargetChanges() {
        val schema = org.json.JSONObject().put("type", "object").put("properties", org.json.JSONObject())
        McpConnectorStore.save(
            context, "local-tools", "Local tools", "http://localhost:8080/mcp", "",
            listOf(McpToolDefinition("old_tool", "old", schema))
        )
        val functionName = "faar_mcp_local-tools_0"
        val approved = McpConnectorStore.findTarget(context, functionName)
            ?: throw AssertionError("Expected the configured MCP tool to be discoverable")

        McpConnectorStore.save(
            context, "local-tools", "Local tools", "http://localhost:8080/mcp", "",
            listOf(McpToolDefinition("new_tool", "new", schema))
        )
        val result = McpConnectorStore.call(context, functionName, org.json.JSONObject(), approved)

        assertTrue(result.optString("status") == "NOT_STARTED")
        assertTrue(result.optString("errorCode") == "MCP_CONNECTOR_CHANGED_AFTER_APPROVAL")
    }

    @Test
    fun toolExecutionIsCancelledIfTheApprovedInputSchemaChanges() {
        val originalSchema = org.json.JSONObject().put("type", "object")
            .put("properties", org.json.JSONObject().put("query", org.json.JSONObject().put("type", "string")))
        val updatedSchema = org.json.JSONObject().put("type", "object")
            .put("properties", org.json.JSONObject().put("count", org.json.JSONObject().put("type", "integer")))
        McpConnectorStore.save(
            context, "local-tools", "Local tools", "http://localhost:8080/mcp", "",
            listOf(McpToolDefinition("same_tool", "same description", originalSchema))
        )
        val functionName = "faar_mcp_local-tools_0"
        val approved = McpConnectorStore.findTarget(context, functionName)
            ?: throw AssertionError("Expected the configured MCP tool to be discoverable")

        McpConnectorStore.save(
            context, "local-tools", "Local tools", "http://localhost:8080/mcp", "",
            listOf(McpToolDefinition("same_tool", "same description", updatedSchema))
        )
        val result = McpConnectorStore.call(context, functionName, org.json.JSONObject(), approved)

        assertTrue(result.optString("status") == "NOT_STARTED")
        assertTrue(result.optString("errorCode") == "MCP_CONNECTOR_CHANGED_AFTER_APPROVAL")
    }

    @Test
    fun editingConnectorDoesNotReenableAnExplicitlyDisabledConnection() {
        McpConnectorStore.save(
            context, "local-tools", "Local tools", "http://localhost:8080/mcp", "", emptyList()
        )
        assertTrue(McpConnectorStore.all(context).single().enabled)

        McpConnectorStore.setEnabled(context, "local-tools", false)
        McpConnectorStore.save(
            context, "local-tools", "Renamed tools", "http://localhost:8080/mcp", "", emptyList()
        )

        val edited = McpConnectorStore.all(context).single()
        assertFalse(edited.enabled)
        assertTrue(edited.name == "Renamed tools")
    }
}
