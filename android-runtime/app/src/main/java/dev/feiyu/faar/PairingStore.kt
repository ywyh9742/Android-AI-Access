package dev.feiyu.faar

import android.content.Context
import java.security.SecureRandom

object PairingStore {
    private const val PREFS = "faar_pairing"
    private const val KEY = "local_pairing_token"

    @Synchronized
    fun token(context: Context): String {
        val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        preferences.getString(KEY, null)?.let { if (it.isNotBlank()) return it }
        val bytes = ByteArray(24)
        SecureRandom().nextBytes(bytes)
        val value = bytes.joinToString("") { "%02x".format(it) }
        check(preferences.edit().putString(KEY, value).commit()) {
            "Unable to persist the local pairing token."
        }
        return value
    }

    /** Imports a previously exported 192-bit token when reinstalling the debug APK. */
    @Synchronized
    fun importToken(context: Context, value: String): Boolean {
        if (!value.matches(Regex("^[0-9a-fA-F]{48}$"))) return false
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, value.lowercase())
            .commit()
    }
}
