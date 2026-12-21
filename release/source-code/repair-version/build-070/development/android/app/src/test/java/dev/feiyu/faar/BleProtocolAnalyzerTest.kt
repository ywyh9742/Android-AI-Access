package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BleProtocolAnalyzerTest {
    @Test
    fun recognizesStandardServicesAndCharacteristicsWithoutTreatingThemAsProof() {
        val services = """[
          {"uuid":"0000180f-0000-1000-8000-00805f9b34fb","characteristics":[
            {"uuid":"00002a19-0000-1000-8000-00805f9b34fb","properties":["READ","NOTIFY"]}
          ]},
          {"uuid":"12345678-1234-5678-1234-56789abcdef0","characteristics":[]}
        ]"""
        val result = BleProtocolAnalyzer.analyze(services, "[]")
        assertEquals(2, result.getInt("serviceCount"))
        assertEquals(1, result.getInt("knownStandardServiceCount"))
        assertEquals(1, result.getInt("unknownServiceCount"))
        val battery = result.getJSONArray("services").getJSONObject(0)
        assertEquals("Battery", battery.getString("name"))
        val level = battery.getJSONArray("characteristics").getJSONObject(0)
        assertEquals("Battery Level", level.getString("name"))
        assertTrue(level.getBoolean("readable"))
        assertTrue(level.getBoolean("notifiable"))
        assertFalse(level.getBoolean("writable"))
    }

    @Test
    fun parsesPassiveChimeraBleJsonLinesAndIgnoresActiveSecurityEvents() {
        val jsonl = """
            {"ev":"device","idx":0,"name":"Test sensor"}
            {"ev":"svc","uuid":"0x180F"}
            {"ev":"chr","svc":"0x180F","uuid":"0x2A19","props":"R--N--"}
            {"ev":"read","uuid":"0x2A19","value":"64"}
            {"ev":"notify","uuid":"0x2A19","bytes":"63"}
            {"ev":"write","uuid":"0x2A19","value":"00"}
            {"ev":"mitm_start"}
        """.trimIndent()
        val result = BleProtocolAnalyzer.analyzeChimeraJsonLines(jsonl)
        assertEquals("ChimeraBLE JSONL", result.getString("sourceFormat"))
        assertEquals(1, result.getInt("serviceCount"))
        assertEquals(1, result.getInt("characteristicCount"))
        assertTrue(result.getBoolean("ignoredActiveEvents"))
        val characteristic = result.getJSONArray("services").getJSONObject(0)
            .getJSONArray("characteristics").getJSONObject(0)
        assertTrue(characteristic.getBoolean("readable"))
        assertTrue(characteristic.getBoolean("notifiable"))
        assertFalse(characteristic.getBoolean("writable"))
        assertEquals(2, result.getJSONArray("observations").length())
        assertEquals(100, result.getJSONArray("observations").getJSONObject(0).getJSONObject("decoded").getInt("value"))
    }

    @Test
    fun decodesCommonStandardGattValuesLocally() {
        val observations = """[
          {"uuid":"2A19","hex":"4B","kind":"read"},
          {"uuid":"2A6E","hex":"2709","kind":"read"},
          {"uuid":"2A6F","hex":"B211","kind":"notify"},
          {"uuid":"2A37","hex":"10 48 01 00","kind":"notify"},
          {"uuid":"2A38","hex":"02","kind":"read"}
        ]"""
        val result = BleProtocolAnalyzer.analyze("[]", observations).getJSONArray("observations")
        assertEquals(75, result.getJSONObject(0).getJSONObject("decoded").getInt("value"))
        assertEquals(23.43, result.getJSONObject(1).getJSONObject("decoded").getDouble("value"), 0.001)
        assertEquals(45.30, result.getJSONObject(2).getJSONObject("decoded").getDouble("value"), 0.001)
        val heart = result.getJSONObject(3).getJSONObject("decoded")
        assertEquals(72, heart.getInt("bpm"))
        assertEquals(0.9765625, heart.getJSONArray("rrIntervalsMs").getDouble(0), 0.0001)
        assertEquals("Wrist", result.getJSONObject(4).getJSONObject("decoded").getString("label"))
    }

    @Test
    fun leavesUnknownCharacteristicsAsRawEvidenceAndMarksTruncatedValues() {
        val observations = """[
          {"uuid":"12345678-1234-5678-1234-56789abcdef0","hex":"010203"},
          {"uuid":"2A6E","hex":"01"}
        ]"""
        val result = BleProtocolAnalyzer.analyze("[]", observations).getJSONArray("observations")
        assertFalse(result.getJSONObject(0).has("decoded"))
        assertEquals("truncated", result.getJSONObject(1).getJSONObject("decoded").getString("kind"))
    }
    @Test
    fun rejectsOversizedChimeraExport() {
        val oversized = " ".repeat(256 * 1024 + 1)
        try {
            BleProtocolAnalyzer.analyzeChimeraJsonLines(oversized)
            throw AssertionError("Expected oversized export to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("256 KiB"))
        }
    }
}
