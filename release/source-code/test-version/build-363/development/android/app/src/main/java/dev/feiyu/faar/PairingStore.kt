package dev.feiyu.faar

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypted local pairing credential.
 *
 * Existing installations are migrated in place: the legacy plaintext token is
 * encrypted with an Android Keystore AES-GCM key before its old preference is
 * removed. The public token/import API stays stable for the video and command
 * loopback bridges.
 */
object PairingStore {
    private const val PREFS = "faar_pairing"
    private const val LEGACY_KEY = "local_pairing_token"
    private const val ENCRYPTED_KEY = "local_pairing_token_encrypted_v1"
    private const val KEY_ALIAS = "faar.pairing.token.v1"
    private const val TOKEN_BYTES = 24
    private const val IV_BYTES = 12

    @Synchronized
    fun token(context: Context): String {
        val preferences = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        preferences.getString(ENCRYPTED_KEY, null)?.let { return decrypt(it) }

        val legacy = preferences.getString(LEGACY_KEY, null)
        if (!legacy.isNullOrBlank() && isValidToken(legacy)) {
            val encrypted = encrypt(legacy.lowercase())
            check(preferences.edit()
                .putString(ENCRYPTED_KEY, encrypted)
                .remove(LEGACY_KEY)
                .commit()) { "Unable to migrate the local pairing token securely." }
            return legacy.lowercase()
        }

        val bytes = ByteArray(TOKEN_BYTES)
        SecureRandom().nextBytes(bytes)
        val value = bytes.joinToString("") { "%02x".format(it) }
        check(preferences.edit()
            .putString(ENCRYPTED_KEY, encrypt(value))
            .remove(LEGACY_KEY)
            .commit()) { "Unable to persist the local pairing token securely." }
        return value
    }

    /** Imports a previously exported 192-bit token when reinstalling the debug APK. */
    @Synchronized
    fun importToken(context: Context, value: String): Boolean {
        if (!isValidToken(value)) return false
        return try {
            val appContext = context.applicationContext
            val preferences = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val encrypted = try {
                encrypt(value.lowercase())
            } catch (_: Exception) {
                // Import is an explicit user recovery action. If the old Keystore
                // entry is unusable, rotate it and encrypt the supplied credential.
                val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
                encrypt(value.lowercase())
            }
            preferences.edit()
                .putString(ENCRYPTED_KEY, encrypted)
                .remove(LEGACY_KEY)
                .commit()
        } catch (_: Exception) {
            false
        }
    }

    private fun isValidToken(value: String): Boolean =
        value.matches(Regex("^[0-9a-fA-F]{48}$"))

    @Synchronized
    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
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

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val packed = cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(packed, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val packed = Base64.decode(encoded, Base64.NO_WRAP)
        require(packed.size > IV_BYTES) { "Stored pairing credential is malformed." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, packed.copyOfRange(0, IV_BYTES)))
        val value = String(cipher.doFinal(packed.copyOfRange(IV_BYTES, packed.size)), Charsets.UTF_8)
        check(isValidToken(value)) { "Stored pairing credential is invalid." }
        return value.lowercase()
    }
}
