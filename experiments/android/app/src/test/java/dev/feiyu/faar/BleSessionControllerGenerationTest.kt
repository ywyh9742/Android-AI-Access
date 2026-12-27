package dev.feiyu.faar

import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BleSessionControllerGenerationTest {
    @Before
    fun resetBefore() {
        BleSessionController.clear()
    }

    @After
    fun resetAfter() {
        BleSessionController.clear()
    }

    @Test
    fun staleGenerationCannotRestoreConnectionOrPublishServices() {
        val generation = BleSessionController.beginConnection("sensor", "AA:BB:CC:DD:EE:FF")
        assertTrue(BleSessionController.updateConnectionState(generation, true))
        assertTrue(BleSessionController.setServices(generation, "sensor", "AA:BB:CC:DD:EE:FF", "[]"))

        BleSessionController.endSession(generation)

        assertFalse(BleSessionController.updateConnectionState(generation, true))
        assertFalse(BleSessionController.setServices(generation, "stale", "00:00:00:00:00:00", "[]"))
        assertFalse(BleSessionController.appendObservation(generation, JSONObject().put("kind", "notify")))
        assertFalse(BleSessionController.connected)
        assertTrue(BleSessionController.deviceName == "sensor")
    }

    @Test
    fun newSessionRejectsCallbacksFromPreviousGeneration() {
        val oldGeneration = BleSessionController.beginConnection("old", "AA:BB:CC:DD:EE:FF")
        BleSessionController.endSession(oldGeneration)
        val newGeneration = BleSessionController.beginConnection("new", "11:22:33:44:55:66")

        assertTrue(newGeneration > oldGeneration)
        assertFalse(BleSessionController.updateConnectionState(oldGeneration, true))
        assertFalse(BleSessionController.setServices(oldGeneration, "old", "AA:BB:CC:DD:EE:FF", "[]"))
        assertTrue(BleSessionController.updateConnectionState(newGeneration, true))
        assertTrue(BleSessionController.connected)
        assertTrue(BleSessionController.deviceName == "new")
    }
}
