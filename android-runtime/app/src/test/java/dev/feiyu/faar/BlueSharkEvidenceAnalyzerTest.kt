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
                "device":{"name":"BLE gadget","manufacturer":"Demo","model":"X1","address":"AA:BB:CC:DD:EE:FF","advertisedServiceUuids":["180F"],"manufacturerData":{"76":"0102"},"serviceData":{"180F":"A1"}},
                "advertisements":[{"timestampEpochMs":1,"rssi":-58,"connectable":true,"bytesHex":"AABB"}],
                "gatt":{"services":[{"uuid":"180F","characteristics":[{"uuid":"2A19","properties":["READ","NOTIFY"]}]}]},
                "connection":{"negotiatedMtu":247,"pairingRequired":false,"idleDisconnectMs":5000,"minInterCommandMs":40,"maxObservedResponseMs":350,"writeWithoutResponseVerified":true,"preferredWriteType":"WITH_RESPONSE","txPhy":1,"rxPhy":1,"reconnectSamplesMs":[100,200],"connectAttempts":[{"success":true},{"success":false}]},
                "events":[{"operation":"WRITE_REQUEST","source":"HCI_SNOOP","direction":"PHONE_TO_DEVICE","timestampEpochMicros":10,"characteristicUuid":"2A19","payloadHex":"010203","peerAddress":"AA:BB"},{"operation":"NOTIFICATION","source":"LIVE_GATT","direction":"DEVICE_TO_PHONE"}],
                "markers":[{"label":"power","timestampEpochMicros":100,"source":"MANUAL"}],
                "commands":[
                  {"name":"observed","stage":"OBSERVED","payloadHex":"AB"},
                  {"name":"tested","stage":"DEVICE_TESTED","synthetic":false,"serviceUuid":"180F","characteristicUuid":"2A19","payloadHex":"0102","writeType":"WITH_RESPONSE"},
                  {"name":"synthetic","stage":"DEVICE_TESTED","synthetic":true,"payloadHex":"FF"}
                ],
                "notifications":[{"characteristicUuid":"2A19","indication":false,"samplesHex":["0102"],"decodingHypotheses":[{"name":"battery","byteOffset":0,"byteLength":1,"encoding":"u8","observedValues":{"on":"64"}}]}],
                "family":{"name":"Demo family","confidence":"0.9","codecId":"demo","evidence":["observed peer AA:BB:CC:DD:EE:FF"]},"ciphers":[{"name":"encrypted frame","enabled":true,"primitive":"AES_CCM","keyHex":"DEADBEEF","keySaltHex":"AABB","keyConstantHex":"CCDD","keyDerivation":"RAW","nonce":{"type":"frame","offset":1,"length":4},"aad":{"type":"constant","hex":"1122"},"tagLength":4,"tag":{"type":"frame","offset":-4,"length":4},"ciphertextRange":{"offset":5,"length":-1,"dropFromEnd":4},"counterLittleEndian":true,"padded":false,"byteOrder":"NATURAL","match":{"characteristicUuid":"2A19","direction":"DEVICE_TO_PHONE","payloadPrefixHex":"A1B2"}}]
              }
            }
        """.trimIndent()
        val result = BlueSharkEvidenceAnalyzer.summarize(json)
        assertNotNull(result)
        assertTrue(result!!.contains("GATT：services=1, characteristics=1"))
        assertTrue(result.contains("MTU=247"))
        assertTrue(result.contains("RSSI(min/avg/max)：-58/-58/-58 dBm"))
        assertTrue(result.contains("NOTIFICATION=1"))
        assertTrue(result.contains("GATT 特征映射"))
        assertTrue(result.contains("制造商数据[76]"))
        assertTrue(result.contains("preferredWriteType=WITH_RESPONSE"))
        assertTrue(result.contains("重连耗时样本"))
        assertTrue(result.contains("decode hypothesis: battery"))
        assertTrue(result.contains("primitive=AES_CCM"))
        assertTrue(result.contains("nonce=frame(offset=1,length=4)"))
        assertTrue(result.contains("aad=constant(2 bytes)"))
        assertTrue(result.contains("WRITE_REQUEST=1"))
        assertTrue(result.contains("payload=010203"))
        assertTrue(result.contains("本机标准解码"))
        assertTrue(result.contains("tested | 180F / 2A19 | payload=0102"))
        assertFalse(result.contains("observed |"))
        assertFalse(result.contains("synthetic |"))
        assertFalse(result.contains("DEADBEEF"))
        assertFalse(result.contains("AABB"))
        assertFalse(result.contains("CCDD"))
        assertFalse(result.contains("1122"))
        assertFalse(result.contains("AA:BB"))
        assertTrue(result.contains("[peer-address]"))
    }

    @Test
    fun rejectsUnknownSchemaAndMalformedJson() {
        assertNull(BlueSharkEvidenceAnalyzer.summarize("""{"schemaVersion":2,"session":{}}"""))
        assertNull(BlueSharkEvidenceAnalyzer.summarize("not-json"))
    }
}
