package dev.feiyu.faar

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChatHistoryStoreTest {
    @Test
    fun historyRoundTripsEncryptedAndCanBeCleared() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ChatHistoryStore.clear(context)
        val history = JSONArray()
            .put(JSONObject().put("role", "user").put("content", "persisted user prompt"))
            .put(JSONObject().put("role", "assistant").put("content", "persisted assistant reply"))

        assertTrue(ChatHistoryStore.save(context, history))
        val stored = context.getSharedPreferences("faar_encrypted_chat_history", android.content.Context.MODE_PRIVATE)
            .getString("payload", "") ?: ""
        assertTrue(stored.isNotBlank())
        assertFalse(stored.contains("persisted user prompt"))
        assertFalse(stored.contains("persisted assistant reply"))
        val restored = ChatHistoryStore.load(context)
        assertEquals(2, restored.length())
        assertEquals("user", restored.getJSONObject(0).getString("role"))
        assertEquals("persisted user prompt", restored.getJSONObject(0).getString("content"))
        assertEquals("assistant", restored.getJSONObject(1).getString("role"))
        assertEquals("persisted assistant reply", restored.getJSONObject(1).getString("content"))
        assertTrue(ChatHistoryStore.clear(context))
        assertEquals(0, ChatHistoryStore.load(context).length())
    }

    @Test
    fun oversizedHistoryIsRejectedWithoutReplacingExistingCheckpoint() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ChatHistoryStore.clear(context)
        val valid = JSONArray().put(JSONObject().put("role", "user").put("content", "small"))
        assertTrue(ChatHistoryStore.save(context, valid))
        val oversized = JSONArray().put(JSONObject().put("role", "user").put("content", "x".repeat(300_000)))
        assertFalse(ChatHistoryStore.save(context, oversized))
        assertEquals("small", ChatHistoryStore.load(context).getJSONObject(0).getString("content"))
        ChatHistoryStore.clear(context)
    }
    @Test
    fun conversationsRemainSeparateAndCanBeDeletedIndividually() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ChatHistoryStore.clear(context)
        val firstId = ChatHistoryStore.activeConversationId(context)
        val first = JSONArray().put(JSONObject().put("role", "user").put("content", "first conversation"))
        assertTrue(ChatHistoryStore.saveConversation(context, firstId, first))

        val secondId = ChatHistoryStore.newConversation(context)
        assertTrue(secondId.isNotBlank())
        val second = JSONArray().put(JSONObject().put("role", "user").put("content", "second conversation"))
        assertTrue(ChatHistoryStore.saveConversation(context, secondId, second))

        assertEquals(2, ChatHistoryStore.listConversations(context).size)
        assertEquals("first conversation", ChatHistoryStore.loadConversation(context, firstId)
            .getJSONObject(0).getString("content"))
        assertEquals("second conversation", ChatHistoryStore.loadConversation(context, secondId)
            .getJSONObject(0).getString("content"))
        assertTrue(ChatHistoryStore.deleteConversation(context, firstId))
        assertEquals(1, ChatHistoryStore.listConversations(context).size)
        assertEquals(secondId, ChatHistoryStore.activeConversationId(context))
        assertEquals("second conversation", ChatHistoryStore.load(context)
            .getJSONObject(0).getString("content"))
        ChatHistoryStore.clear(context)
    }

    @Test
    fun conversationLimitIsBoundedAtTwelve() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ChatHistoryStore.clear(context)
        repeat(12) { index ->
            val id = if (index == 0) ChatHistoryStore.activeConversationId(context)
                else ChatHistoryStore.newConversation(context)
            assertTrue("conversation $index should be created", id.isNotBlank())
        }
        assertEquals(12, ChatHistoryStore.listConversations(context).size)
        assertEquals("", ChatHistoryStore.newConversation(context))
        ChatHistoryStore.clear(context)
    }

}
