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
