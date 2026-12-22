package dev.feiyu.faar

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class ChatConversationSummary(
    val id: String,
    val title: String,
    val updatedAt: Long,
    val messageCount: Int
)

/**
 * Encrypted local conversation archive.
 * Conversation content and titles are encrypted together; provider credentials and attachments are excluded.
 * Legacy single-array payloads are migrated in memory and rewritten on the next save.
 */
object ChatHistoryStore {
    private const val PREFS = "faar_encrypted_chat_history"
    private const val KEY = "faar.ai.chat.history.v1"
    private const val MAX_BYTES = 256 * 1024
    private const val MAX_CONVERSATIONS = 12

    @Synchronized
    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(KEY, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance("AES", "AndroidKeyStore")
        generator.init(android.security.keystore.KeyGenParameterSpec.Builder(
            KEY,
            android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
        ).setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun emptyRoot(): JSONObject = JSONObject()
        .put("version", 2)
        .put("activeId", "")
        .put("conversations", JSONArray())

    private fun decodeRoot(context: Context): JSONObject {
        val encoded = preferences(context).getString("payload", null) ?: return emptyRoot()
        return try {
            val packed = Base64.decode(encoded, Base64.NO_WRAP)
            if (packed.size <= 12 || packed.size > MAX_BYTES + 64) return emptyRoot()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, packed.copyOfRange(0, 12)))
            val raw = String(cipher.doFinal(packed.copyOfRange(12, packed.size)), Charsets.UTF_8)
            if (raw.trimStart().startsWith("[")) {
                val legacy = JSONArray(raw)
                val id = "legacy"
                emptyRoot().put("activeId", id).put("conversations", JSONArray().put(
                    JSONObject().put("id", id).put("title", "历史对话")
                        .put("updatedAt", System.currentTimeMillis()).put("messages", legacy)
                ))
            } else {
                JSONObject(raw).also { if (!it.has("conversations")) it.put("conversations", JSONArray()) }
            }
        } catch (_: Exception) { emptyRoot() }
    }

    private fun persist(context: Context, root: JSONObject): Boolean = try {
        val bytes = root.toString().toByteArray(Charsets.UTF_8)
        require(bytes.size <= MAX_BYTES) { "本地加密对话总量超过 256 KiB，请删除不再需要的历史会话后再保存。" }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val packed = cipher.iv + cipher.doFinal(bytes)
        preferences(context).edit().putString("payload", Base64.encodeToString(packed, Base64.NO_WRAP)).commit()
    } catch (_: Exception) { false }

    private fun messagesOf(item: JSONObject?): JSONArray =
        item?.optJSONArray("messages")?.let { JSONArray(it.toString()) } ?: JSONArray()

    private fun findConversation(root: JSONObject, id: String): JSONObject? {
        val list = root.optJSONArray("conversations") ?: return null
        for (index in 0 until list.length()) {
            val item = list.optJSONObject(index) ?: continue
            if (item.optString("id") == id) return item
        }
        return null
    }

    @Synchronized
    fun activeConversationId(context: Context): String {
        val root = decodeRoot(context)
        val active = root.optString("activeId")
        if (active.isNotBlank() && findConversation(root, active) != null) return active
        return listConversations(context).firstOrNull()?.id ?: newConversation(context)
    }

    @Synchronized
    fun listConversations(context: Context): List<ChatConversationSummary> {
        val list = decodeRoot(context).optJSONArray("conversations") ?: JSONArray()
        return (0 until list.length()).mapNotNull { index ->
            val item = list.optJSONObject(index) ?: return@mapNotNull null
            val id = item.optString("id").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val messages = messagesOf(item)
            ChatConversationSummary(
                id = id,
                title = item.optString("title", "新对话").ifBlank { "新对话" },
                updatedAt = item.optLong("updatedAt"),
                messageCount = messages.length()
            )
        }.sortedByDescending { it.updatedAt }
    }

    @Synchronized
    fun loadConversation(context: Context, id: String): JSONArray =
        messagesOf(findConversation(decodeRoot(context), id))

    @Synchronized
    fun newConversation(context: Context): String {
        val root = decodeRoot(context)
        val list = root.optJSONArray("conversations") ?: JSONArray()
        if (list.length() >= MAX_CONVERSATIONS) return ""
        val id = UUID.randomUUID().toString()
        list.put(JSONObject().put("id", id).put("title", "新对话")
            .put("updatedAt", System.currentTimeMillis()).put("messages", JSONArray()))
        root.put("conversations", list).put("activeId", id)
        return if (persist(context, root)) id else ""
    }

    @Synchronized
    fun saveConversation(context: Context, id: String, messages: JSONArray): Boolean {
        if (id.isBlank()) return false
        val root = decodeRoot(context)
        val list = root.optJSONArray("conversations") ?: JSONArray()
        var target: JSONObject? = null
        for (index in 0 until list.length()) {
            val item = list.optJSONObject(index) ?: continue
            if (item.optString("id") == id) { target = item; break }
        }
        if (target == null) {
            if (list.length() >= MAX_CONVERSATIONS) return false
            target = JSONObject().put("id", id)
            list.put(target)
        }
        val firstPrompt = (0 until messages.length()).asSequence()
            .mapNotNull { messages.optJSONObject(it) }
            .firstOrNull { it.optString("role") == "user" }
            ?.optString("content").orEmpty().replace(Regex("\\s+"), " ").trim()
        val title = firstPrompt.take(32).ifBlank { target.optString("title", "新对话") }
        target.put("title", title).put("updatedAt", System.currentTimeMillis())
            .put("messages", JSONArray(messages.toString()))
        root.put("version", 2).put("activeId", id).put("conversations", list)
        return persist(context, root)
    }

    @Synchronized
    fun deleteConversation(context: Context, id: String): Boolean {
        val root = decodeRoot(context)
        val source = root.optJSONArray("conversations") ?: JSONArray()
        val kept = JSONArray()
        for (index in 0 until source.length()) {
            val item = source.optJSONObject(index) ?: continue
            if (item.optString("id") != id) kept.put(item)
        }
        if (kept.length() == source.length()) return false
        val nextActive = if (root.optString("activeId") == id) {
            kept.optJSONObject(0)?.optString("id").orEmpty()
        } else root.optString("activeId")
        root.put("conversations", kept).put("activeId", nextActive)
        return persist(context, root)
    }

    /** Backward-compatible single-session accessors retained for existing tests/callers. */
    @Synchronized
    fun save(context: Context, history: JSONArray): Boolean {
        val id = activeConversationId(context)
        return saveConversation(context, id, history)
    }

    @Synchronized
    fun load(context: Context): JSONArray =
        loadConversation(context, activeConversationId(context))

    @Synchronized
    fun clear(context: Context): Boolean =
        preferences(context).edit().remove("payload").commit()
}
