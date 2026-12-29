package dev.feiyu.faar

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PairingStoreTest {
    @Test
    fun migratesLegacyPlaintextTokenToKeystoreEncryptedStorage() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = context.getSharedPreferences("faar_pairing", android.content.Context.MODE_PRIVATE)
        val legacy = "0123456789abcdef0123456789abcdef0123456789abcdef"
        prefs.edit().clear().putString("local_pairing_token", legacy).commit()

        assertEquals(legacy, PairingStore.token(context))
        assertFalse(prefs.contains("local_pairing_token"))
        val encrypted = prefs.getString("local_pairing_token_encrypted_v1", "").orEmpty()
        assertTrue(encrypted.isNotBlank())
        assertFalse(encrypted.contains(legacy))
        assertEquals(legacy, PairingStore.token(context))

        prefs.edit().clear().commit()
    }

    @Test
    fun corruptedStoredCredentialFailsClosedAndCanBeReplacedByExplicitImport() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = context.getSharedPreferences("faar_pairing", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().putString("local_pairing_token_encrypted_v1", "corrupt").commit()

        var failedClosed = false
        try {
            PairingStore.token(context)
        } catch (_: Exception) {
            failedClosed = true
        }
        assertTrue(failedClosed)
        assertTrue(prefs.contains("local_pairing_token_encrypted_v1"))

        val imported = "fedcba9876543210fedcba9876543210fedcba9876543210"
        assertTrue(PairingStore.importToken(context, imported))
        assertEquals(imported, PairingStore.token(context))
        prefs.edit().clear().commit()
    }

    @Test
    fun importsOnlyValid192BitTokensAndPersistsThemEncrypted() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = context.getSharedPreferences("faar_pairing", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val imported = "abcdef0123456789abcdef0123456789abcdef0123456789"

        assertFalse(PairingStore.importToken(context, "not-a-token"))
        assertTrue(PairingStore.importToken(context, imported))
        assertEquals(imported, PairingStore.token(context))
        assertFalse(prefs.contains("local_pairing_token"))
        assertFalse(prefs.getString("local_pairing_token_encrypted_v1", "").orEmpty().contains(imported))

        prefs.edit().clear().commit()
    }
}
