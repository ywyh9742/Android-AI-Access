package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ApkStaticAnalyzerTest {
    @Test fun extractsBleSymbolsAndUuidWithoutExposingUnrelatedStrings() {
        val dex = syntheticDex(listOf("Landroid/bluetooth/BluetoothGatt;", "connectGatt", "writeCharacteristic",
            "0000180f-0000-1000-8000-00805f9b34fb", "PRIVATE_TOKEN_DO_NOT_EXPORT"))
        val report = ApkStaticAnalyzer.summarize(zipDex(dex))
        assertNotNull(report)
        assertTrue(report!!.contains("BluetoothGatt"))
        assertTrue(report.contains("connectGatt"))
        assertTrue(report.contains("0000180f-0000-1000-8000-00805f9b34fb"))
        assertFalse(report.contains("PRIVATE_TOKEN_DO_NOT_EXPORT"))
        assertTrue(report.contains("no classes loaded"))
    }

    @Test fun rejectsInvalidArchivesAndDexTables() {
        assertNull(ApkStaticAnalyzer.summarize(ByteArray(64)))
        assertNull(ApkStaticAnalyzer.summarize(zipDex(ByteArray(128))))
    }

    private fun zipDex(dex: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip -> zip.putNextEntry(ZipEntry("classes.dex")); zip.write(dex); zip.closeEntry() }
        return out.toByteArray()
    }

    private fun syntheticDex(strings: List<String>): ByteArray {
        val idsOffset = 112
        val dataOffset = idsOffset + strings.size * 4
        val data = ByteArrayOutputStream()
        val offsets = mutableListOf<Int>()
        strings.forEach { value ->
            offsets += dataOffset + data.size()
            var length = value.length
            while (length >= 0x80) { data.write((length and 0x7f) or 0x80); length = length ushr 7 }
            data.write(length)
            data.write(value.toByteArray(Charsets.UTF_8))
            data.write(0)
        }
        val fileSize = dataOffset + data.size()
        val bytes = ByteArray(fileSize)
        byteArrayOf('d'.code.toByte(), 'e'.code.toByte(), 'x'.code.toByte(), '\n'.code.toByte(), '0'.code.toByte(), '3'.code.toByte(), '9'.code.toByte(), 0).copyInto(bytes)
        fun put32(offset: Int, value: Int) { for (i in 0..3) bytes[offset + i] = (value ushr (8 * i)).toByte() }
        put32(32, fileSize); put32(36, 112); put32(40, 0x12345678)
        put32(56, strings.size); put32(60, idsOffset); put32(104, data.size()); put32(108, dataOffset)
        offsets.forEachIndexed { i, offset -> put32(idsOffset + i * 4, offset) }
        data.toByteArray().copyInto(bytes, dataOffset)
        return bytes
    }
}
