package dev.feiyu.faar

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class CollaborationSessionSnapshot(
    val sessionId: String,
    val prompt: String,
    val selectedProviders: List<String>,
    val firstRound: Map<String, String>,
    val secondRound: Map<String, String>,
    val stage: String,
    val updatedAtEpochMs: Long
)

/** Encrypted, app-private checkpoint for resuming interrupted multi-model discussions. */
object CollaborationSessionStore {
    private const val KEY_ALIAS = "faar.collaboration.session.v1"
    private const val FILE_NAME = "collaboration-session.enc"
    private const val MAX_FILE_BYTES = 1024 * 1024
    private const val MAX_PROMPT_CHARS = 20_000
    private const val MAX_OUTPUT_CHARS = 64_000
    private val lock = Any()

    fun save(context: Context, snapshot: CollaborationSessionSnapshot) = synchronized(lock) {
        require(snapshot.sessionId.isNotBlank() && snapshot.sessionId.length <= 80)
        require(snapshot.prompt.length <= MAX_PROMPT_CHARS)
        require(snapshot.selectedProviders.size in 2..6)
        require(snapshot.firstRound.values.all { it.length <= MAX_OUTPUT_CHARS })
        require(snapshot.secondRound.values.all { it.length <= MAX_OUTPUT_CHARS })
        require(snapshot.stage in setOf("FIRST_ROUND", "SECOND_ROUND", "COMPLETED"))
        val payload = JSONObject()
            .put("sessionId", snapshot.sessionId)
            .put("prompt", snapshot.prompt)
            .put("selectedProviders", JSONArray(snapshot.selectedProviders))
            .put("firstRound", mapJson(snapshot.firstRound))
            .put("secondRound", mapJson(snapshot.secondRound))
            .put("stage", snapshot.stage)
            .put("updatedAtEpochMs", snapshot.updatedAtEpochMs)
            .toString().toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(payload)
        val iv = cipher.iv
        val bytes = byteArrayOf(1, iv.size.toByte()) + iv + encrypted
        require(bytes.size <= MAX_FILE_BYTES) { "Encrypted collaboration checkpoint exceeds 1 MiB." }
        val atomic = AtomicFile(File(context.filesDir, FILE_NAME))
        val output = atomic.startWrite()
        try {
            output.write(bytes)
            atomic.finishWrite(output)
        } catch (error: Exception) {
            atomic.failWrite(output)
            throw error
        }
    }

    fun load(context: Context): CollaborationSessionSnapshot? = synchronized(lock) {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.isFile || file.length() !in 15..MAX_FILE_BYTES.toLong()) return null
        try {
            val bytes = AtomicFile(file).openRead().use { it.readBytes() }
            if (bytes.size < 15 || bytes[0].toInt() != 1) return null
            val ivSize = bytes[1].toInt() and 0xff
            if (ivSize !in 12..16 || bytes.size <= 2 + ivSize) return null
            val iv = bytes.copyOfRange(2, 2 + ivSize)
            val ciphertext = bytes.copyOfRange(2 + ivSize, bytes.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            val json = JSONObject(String(cipher.doFinal(ciphertext), Charsets.UTF_8))
            val providers = json.optJSONArray("selectedProviders") ?: JSONArray()
            val selected = (0 until providers.length()).map { providers.optString(it) }
            val first = json.optJSONObject("firstRound")?.let(::readMap).orEmpty()
            val second = json.optJSONObject("secondRound")?.let(::readMap).orEmpty()
            val snapshot = CollaborationSessionSnapshot(
                json.optString("sessionId"),
                json.optString("prompt"),
                selected,
                first,
                second,
                json.optString("stage"),
                json.optLong("updatedAtEpochMs")
            )
            if (snapshot.sessionId.isBlank() || snapshot.prompt.length > MAX_PROMPT_CHARS ||
                snapshot.selectedProviders.size !in 2..6 ||
                snapshot.stage !in setOf("FIRST_ROUND", "SECOND_ROUND", "COMPLETED") ||
                snapshot.firstRound.values.any { it.length > MAX_OUTPUT_CHARS } ||
                snapshot.secondRound.values.any { it.length > MAX_OUTPUT_CHARS }) null else snapshot
        } catch (_: Exception) {
            // A stale key or damaged checkpoint is treated as unavailable, not as a reason to crash the app.
            null
        }
    }

    fun clear(context: Context) = synchronized(lock) {
        AtomicFile(File(context.filesDir, FILE_NAME)).delete()
    }

    private fun mapJson(values: Map<String, String>): JSONObject {
        val result = JSONObject()
        values.forEach { (key, value) -> result.put(key, value) }
        return result
    }

    private fun readMap(json: JSONObject): Map<String, String> {
        val result = linkedMapOf<String, String>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = json.optString(key)
            if (key.length <= 64 && value.length <= MAX_OUTPUT_CHARS) result[key] = value
        }
        return result
    }

    private fun getOrCreateKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build())
        return generator.generateKey()
    }
}
