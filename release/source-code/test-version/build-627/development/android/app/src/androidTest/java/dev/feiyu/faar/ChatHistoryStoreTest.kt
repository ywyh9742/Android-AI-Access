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
    fun conversationsCanBeCreatedSwitchedAndDeletedIndependently() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ChatHistoryStore.clear(context)
        val firstId = ChatHistoryStore.newConversation(context)
        val first = JSONArray().put(JSONObject().put("role", "user").put("content", "first conversation"))
        assertTrue(firstId.isNotBlank())
        assertTrue(ChatHistoryStore.saveConversation(context, firstId, first))

        val secondId = ChatHistoryStore.newConversation(context)
        val second = JSONArray().put(JSONObject().put("role", "user").put("content", "second conversation"))
        assertTrue(secondId.isNotBlank())
        assertTrue(ChatHistoryStore.saveConversation(context, secondId, second))
        assertEquals(secondId, ChatHistoryStore.activeConversationId(context))
        assertEquals("first conversation", ChatHistoryStore.loadConversation(context, firstId)
            .getJSONObject(0).getString("content"))
        assertEquals("second conversation", ChatHistoryStore.loadConversation(context, secondId)
            .getJSONObject(0).getString("content"))
        assertEquals(2, ChatHistoryStore.listConversations(context).size)

        assertTrue(ChatHistoryStore.deleteConversation(context, firstId))
        assertEquals(1, ChatHistoryStore.listConversations(context).size)
        assertEquals(secondId, ChatHistoryStore.activeConversationId(context))
        ChatHistoryStore.clear(context)
    }

    @Test
    fun encryptedPayloadContainsNoPlainConversationText() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ChatHistoryStore.clear(context)
        val id = ChatHistoryStore.newConversation(context)
        assertTrue(ChatHistoryStore.saveConversation(context, id,
            JSONArray().put(JSONObject().put("role", "user").put("content", "secret conversation title"))))
        val payload = context.getSharedPreferences("faar_encrypted_chat_history", android.content.Context.MODE_PRIVATE)
            .getString("payload", "").orEmpty()
        assertFalse(payload.contains("secret conversation title"))
        assertEquals("secret conversation title",
            ChatHistoryStore.loadConversation(context, id).getJSONObject(0).getString("content"))
        ChatHistoryStore.clear(context)
    }

}
