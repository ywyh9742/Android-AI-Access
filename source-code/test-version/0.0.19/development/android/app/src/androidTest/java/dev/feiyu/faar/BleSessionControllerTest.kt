package dev.feiyu.faar

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BleSessionControllerTest {
    @After
    fun tearDown() {
        BleSessionController.clear()
    }

    @Test
    fun endingCurrentSessionInvalidatesGenerationButKeepsCollectedSnapshotIdentity() {
        BleSessionController.clear()
        val generation = BleSessionController.beginConnection(
            "Test device",
            "AA:BB:CC:DD:EE:FF"
        )
        assertTrue(BleSessionController.updateConnectionState(generation, true))

        BleSessionController.endSession(generation)

        assertTrue(BleSessionController.sessionGeneration() > generation)
        assertFalse(BleSessionController.connected)
        assertEquals("Test device", BleSessionController.deviceName)
        assertEquals("AA:BB:CC:DD:EE:FF", BleSessionController.deviceAddress)
    }

    @Test
    fun pairedAgentSnapshotContainsLocalTriageButNeverRawAddress() {
        BleSessionController.clear()
        val generation = BleSessionController.beginConnection(
            "Test device",
            "AA:BB:CC:DD:EE:FF"
        )
        assertTrue(
            BleSessionController.setServices(
                generation,
                "Test device",
                "AA:BB:CC:DD:EE:FF",
                """[{"uuid":"180f","characteristics":[{"uuid":"2a19","properties":["READ","NOTIFY"]}]}]"""
            )
        )
        BleSessionController.observationsJson =
            """[{"uuid":"2a19","kind":"read","hex":"50","length":1}]"""

        val snapshot = BleSessionController.snapshot(20)
        assertEquals("Test device", snapshot.getString("deviceName"))
        assertFalse(snapshot.has("deviceAddress"))
        assertFalse(snapshot.has("address"))
        assertEquals(
            "FAAR BLE Protocol Triage",
            snapshot.getJSONObject("protocolAnalysis").getString("analyzer")
        )
        assertEquals(1, snapshot.getJSONArray("observations").length())
    }

    @Test
    fun staleSessionCannotInvalidateNewerConnection() {
        BleSessionController.clear()
        val firstGeneration = BleSessionController.beginConnection(
            "First",
            "00:00:00:00:00:01"
        )

        val secondGeneration = BleSessionController.beginConnection(
            "Second",
            "00:00:00:00:00:02"
        )
        assertTrue(BleSessionController.updateConnectionState(secondGeneration, true))

        BleSessionController.endSession(firstGeneration)

        assertEquals(secondGeneration, BleSessionController.sessionGeneration())
        assertTrue(BleSessionController.connected)
        assertEquals("Second", BleSessionController.deviceName)
    }
}
