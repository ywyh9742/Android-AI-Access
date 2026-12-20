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
        val oversized = JSONArray().put(JSONObject().put("role", "user").put("content", "x".repeat(70_000)))
        assertFalse(ChatHistoryStore.save(context, oversized))
        assertEquals("small", ChatHistoryStore.load(context).getJSONObject(0).getString("content"))
        ChatHistoryStore.clear(context)
    }
}
