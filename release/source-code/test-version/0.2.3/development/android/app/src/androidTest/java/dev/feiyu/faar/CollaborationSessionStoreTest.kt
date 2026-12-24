package dev.feiyu.faar

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class CollaborationSessionStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        CollaborationSessionStore.clear(context)
    }

    @Test
    fun checkpointRoundTripsWithoutPersistingPlaintext() {
        val snapshot = CollaborationSessionSnapshot(
            sessionId = "session-test-1",
            prompt = "secret collaboration prompt",
            selectedProviders = listOf("qwen", "gemini"),
            firstRound = mapOf("qwen" to "first answer"),
            secondRound = mapOf("qwen" to "review answer"),
            stage = "SECOND_ROUND",
            updatedAtEpochMs = 123456L
        )
        CollaborationSessionStore.save(context, snapshot)
        val file = File(context.filesDir, "collaboration-session.enc")
        assertTrue(file.isFile)
        val bytes = file.readBytes().toString(Charsets.ISO_8859_1)
        assertFalse(bytes.contains("secret collaboration prompt"))
        assertFalse(bytes.contains("first answer"))

        val restored = CollaborationSessionStore.load(context)
        assertNotNull(restored)
        assertEquals(snapshot, restored)
    }

    @Test
    fun unknownProviderOutcomesSurviveEncryptedCheckpointRecovery() {
        val snapshot = CollaborationSessionSnapshot(
            "session-unknown-1", "prompt", listOf("deepseek", "gemini"),
            mapOf("deepseek" to "first answer", "gemini" to "调用结果未知：进程中断，未自动重放。"),
            mapOf("deepseek" to "复核结果未知：服务商可能已处理并计费。"),
            "SECOND_ROUND", 123457L
        )
        CollaborationSessionStore.save(context, snapshot)
        val restored = CollaborationSessionStore.load(context)
        assertNotNull(restored)
        assertEquals(snapshot, restored)
    }
    @Test
    fun clearRemovesOnlyTheCollaborationCheckpoint() {
        CollaborationSessionStore.save(context, CollaborationSessionSnapshot(
            "session-test-2", "prompt", listOf("qwen", "openai"),
            emptyMap(), emptyMap(), "FIRST_ROUND", 1L
        ))
        CollaborationSessionStore.clear(context)
        assertNull(CollaborationSessionStore.load(context))
    }
}
