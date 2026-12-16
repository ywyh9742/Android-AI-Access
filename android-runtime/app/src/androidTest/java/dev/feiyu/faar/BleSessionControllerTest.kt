package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Test

class BleSessionControllerTest {
    @After
    fun tearDown() { BleSessionController.clear() }

    @Test
    fun endingCurrentSessionInvalidatesGenerationButKeepsCollectedSnapshotIdentity() {
        BleSessionController.clear()
        BleSessionController.beginConnection("Test device", "AA:BB:CC:DD:EE:FF")
        BleSessionController.updateConnectionState(true)
        val generation = BleSessionController.sessionGeneration()

        BleSessionController.endSession(generation)

        assertTrue(BleSessionController.sessionGeneration() > generation)
        assertFalse(BleSessionController.connected)
        assertEquals("Test device", BleSessionController.deviceName)
        assertEquals("AA:BB:CC:DD:EE:FF", BleSessionController.deviceAddress)
    }

    @Test
    fun staleSessionCannotInvalidateNewerConnection() {
        BleSessionController.clear()
        BleSessionController.beginConnection("First", "00:00:00:00:00:01")
        val firstGeneration = BleSessionController.sessionGeneration()

        BleSessionController.beginConnection("Second", "00:00:00:00:00:02")
        val secondGeneration = BleSessionController.sessionGeneration()
        BleSessionController.updateConnectionState(true)

        BleSessionController.endSession(firstGeneration)

        assertEquals(secondGeneration, BleSessionController.sessionGeneration())
        assertTrue(BleSessionController.connected)
        assertEquals("Second", BleSessionController.deviceName)
    }
}
