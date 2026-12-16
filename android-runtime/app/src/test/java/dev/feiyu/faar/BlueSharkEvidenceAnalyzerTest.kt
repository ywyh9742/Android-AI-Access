package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlueSharkEvidenceAnalyzerTest {
    @Test
    fun summarizesGattEventsAndOnlyDeviceTestedCommands() {
        val json = """
            {
              "schemaVersion":1,
              "session":{
                "name":"lab session",
                "device":{"name":"BLE gadget","manufacturer":"Demo","model":"X1","address":"AA:BB"},
                "advertisements":[{"timestampEpochMs":1,"rssi":-58,"connectable":true,"bytesHex":"AABB"}],
                "gatt":{"services":[{"uuid":"180F","characteristics":[{"uuid":"2A19","properties":["READ","NOTIFY"]}]}]},
                "connection":{"negotiatedMtu":247,"pairingRequired":false,"idleDisconnectMs":5000,"minInterCommandMs":40,"maxObservedResponseMs":350,"writeWithoutResponseVerified":true},
                "events":[{"operation":"WRITE_REQUEST","source":"HCI_SNOOP","direction":"PHONE_TO_DEVICE","timestampEpochMicros":10,"characteristicUuid":"2A19","payloadHex":"010203","peerAddress":"AA:BB"},{"operation":"NOTIFICATION","source":"LIVE_GATT","direction":"DEVICE_TO_PHONE"}],
                "markers":[{"label":"power","timestampEpochMicros":100,"source":"MANUAL"}],
                "commands":[
                  {"name":"observed","stage":"OBSERVED","payloadHex":"AB"},
                  {"name":"tested","stage":"DEVICE_TESTED","synthetic":false,"serviceUuid":"180F","characteristicUuid":"2A19","payloadHex":"0102","writeType":"WITH_RESPONSE"},
                  {"name":"synthetic","stage":"DEVICE_TESTED","synthetic":true,"payloadHex":"FF"}
                ],
                "notifications":[],
                "ciphers":[{"keyHex":"DEADBEEF"}]
              }
            }
        """.trimIndent()
        val result = BlueSharkEvidenceAnalyzer.summarize(json)
        assertNotNull(result)
        assertTrue(result!!.contains("GATT：services=1, characteristics=1"))
        assertTrue(result.contains("MTU=247"))
        assertTrue(result.contains("RSSI(min/avg/max)：-58/-58/-58 dBm"))
        assertTrue(result.contains("NOTIFY=1"))
        assertTrue(result.contains("WRITE_REQUEST=1"))
        assertTrue(result.contains("payload=010203"))
        assertTrue(result.contains("本机标准解码"))
        assertTrue(result.contains("tested | 180F / 2A19 | payload=0102"))
        assertFalse(result.contains("observed |"))
        assertFalse(result.contains("synthetic |"))
        assertFalse(result.contains("DEADBEEF"))
        assertFalse(result.contains("AA:BB"))
    }

    @Test
    fun rejectsUnknownSchemaAndMalformedJson() {
        assertNull(BlueSharkEvidenceAnalyzer.summarize("""{"schemaVersion":2,"session":{}}"""))
        assertNull(BlueSharkEvidenceAnalyzer.summarize("not-json"))
    }
}
