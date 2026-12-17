package dev.feiyu.faar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AuditLogTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        AuditLog.clear(context)
    }

    @After
    fun tearDown() {
        AuditLog.clear(context)
    }

    @Test
    fun interruptedControlActionBecomesUnknownAndIsNotReconciledTwice() {
        AuditLog.record(context, "本机 AI", "plan:abc123:action-1", "IN_FLIGHT", "dispatch pending")

        AuditLog.reconcileInFlight(context)
        var events = AuditLog.read(context)
        assertEquals(2, events.length())
        assertEquals("UNKNOWN_OUTCOME", events.getJSONObject(1).optString("result"))
        assertTrue(events.getJSONObject(1).optString("detail").contains("禁止自动重放"))

        AuditLog.reconcileInFlight(context)
        events = AuditLog.read(context)
        assertEquals(2, events.length())
    }

    @Test
    fun completedControlActionIsNotChangedDuringRecovery() {
        AuditLog.record(context, "本机 AI", "plan:abc123:action-1", "IN_FLIGHT", "dispatch pending")
        AuditLog.record(context, "本机 AI", "plan:abc123:action-1", "COMPLETED", "verified")

        AuditLog.reconcileInFlight(context)
        val events = AuditLog.read(context)
        assertEquals(2, events.length())
        assertEquals("COMPLETED", events.getJSONObject(1).optString("result"))
    }
}
