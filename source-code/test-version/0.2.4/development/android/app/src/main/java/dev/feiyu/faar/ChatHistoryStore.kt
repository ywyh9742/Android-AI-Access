package dev.feiyu.faar

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypted, bounded local AI chat recovery.
 * Only conversation role/content is persisted; provider credentials and staged attachments are excluded.
 */
object ChatHistoryStore {
    private const val PREFS = "faar_encrypted_chat_history"
    private const val KEY = "faar.ai.chat.history.v1"
    private const val MAX_BYTES = 64 * 1024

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

    @Synchronized
    fun save(context: Context, history: JSONArray): Boolean = try {
        val bytes = history.toString().toByteArray(Charsets.UTF_8)
        require(bytes.size <= MAX_BYTES) { "Chat history exceeds encrypted persistence limit." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val packed = cipher.iv + cipher.doFinal(bytes)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("payload", Base64.encodeToString(packed, Base64.NO_WRAP)).commit()
    } catch (_: Exception) { false }

    @Synchronized
    fun load(context: Context): JSONArray {
        return try {
            val encoded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("payload", null) ?: return JSONArray()
            val packed = Base64.decode(encoded, Base64.NO_WRAP)
            if (packed.size <= 12 || packed.size > MAX_BYTES + 64) return JSONArray()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, packed.copyOfRange(0, 12)))
            JSONArray(String(cipher.doFinal(packed.copyOfRange(12, packed.size)), Charsets.UTF_8))
        } catch (_: Exception) { JSONArray() }
    }

    @Synchronized
    fun clear(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().remove("payload").commit()
}
