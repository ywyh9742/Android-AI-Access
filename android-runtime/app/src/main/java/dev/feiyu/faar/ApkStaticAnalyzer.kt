package dev.feiyu.faar

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

/** Read-only, bounded DEX string-pool triage. It never loads or executes APK code. */
object ApkStaticAnalyzer {
    private const val MAX_APK_BYTES = 32 * 1024 * 1024
    private const val MAX_ARCHIVE_UNCOMPRESSED_BYTES = 64 * 1024 * 1024
    private const val MAX_DEX_BYTES = 8 * 1024 * 1024
    private const val MAX_TOTAL_DEX_BYTES = 16 * 1024 * 1024
    private const val MAX_DEX_FILES = 8
    private const val MAX_STRINGS = 150_000
    private const val MAX_STRING_BYTES = 2048
    private const val MAX_SKIPPED_STRING_BYTES = 64 * 1024
    private val uuidRegex = Regex("(?i)\\b[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\b")
    private val bleRegex = Regex("(?i)(bluetooth|bluetoothgatt|bluetoothdevice|bluetoothadapter|bluetoothlescanner|connectgatt|discoverServices|readCharacteristic|writeCharacteristic|setCharacteristicNotification|onCharacteristicChanged|requestMtu|setPreferredPhy|manufacturerData|serviceData|gatt|\\bble\\b)")

    fun summarize(apk: ByteArray): String? {
        return try {
        require(apk.size in 1..MAX_APK_BYTES)
        val symbols = linkedSetOf<String>()
        val uuids = linkedSetOf<String>()
        var dexCount = 0
        var totalDexBytes = 0
        var totalUncompressed = 0L
        var totalStringCount = 0
        ZipInputStream(ByteArrayInputStream(apk)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val isDex = Regex("classes(\\d*)\\.dex").matches(entry.name)
                val entryLimit = if (isDex) MAX_DEX_BYTES else MAX_ARCHIVE_UNCOMPRESSED_BYTES
                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(8192)
                var entryBytes = 0
                while (true) {
                    val read = zip.read(chunk)
                    if (read < 0) break
                    entryBytes += read
                    totalUncompressed += read
                    require(totalUncompressed <= MAX_ARCHIVE_UNCOMPRESSED_BYTES)
                    require(entryBytes <= entryLimit)
                    if (isDex) buffer.write(chunk, 0, read)
                }
                zip.closeEntry()
                if (isDex) {
                    dexCount++
                    require(dexCount <= MAX_DEX_FILES)
                    totalDexBytes += entryBytes
                    require(totalDexBytes <= MAX_TOTAL_DEX_BYTES)
                    val parsed = parseDex(buffer.toByteArray())
                    totalStringCount += parsed.first
                    parsed.second.forEach { value ->
                        if (value.length <= MAX_STRING_BYTES && bleRegex.containsMatchIn(value)) symbols.add(value)
                        uuidRegex.findAll(value).forEach { match -> uuids.add(match.value.lowercase()) }
                    }
                }
            }
        }
        if (dexCount == 0) return null
        val out = StringBuilder()
        out.append("Android APK static triage · DEX string pools only\n")
        out.append("Read-only: no classes loaded, no code executed, no network access. This is not full Java decompilation.\n")
        out.append("DEX files: ").append(dexCount).append("; total DEX bytes: ").append(totalDexBytes)
            .append("; string items inspected: ").append(totalStringCount).append("\n")
        out.append("BLE-related symbols: ").append(symbols.size).append("; UUID constants: ").append(uuids.size).append("\n")
        out.append("UUID constants (max 100):\n")
        uuids.take(100).forEach { out.append("- ").append(it).append('\n') }
        out.append("Relevant symbols (max 100):\n")
        symbols.take(100).forEach { out.append("- ").append(it.take(180)).append('\n') }
        if (symbols.isEmpty() && uuids.isEmpty()) out.append("No recognizable BLE symbols or 128-bit UUID literals found. The app may be obfuscated, use native code, or build UUIDs dynamically.\n")
        out.append("Next: correlate these static hints with BlueShark HCI/GATT capture and user markers. String presence is not proof that a function is reachable or a command is valid.\n")
        out.toString().take(12_000)
        } catch (_: Exception) { null }
    }

    private fun parseDex(bytes: ByteArray): Pair<Int, Set<String>> {
        require(bytes.size >= 112 && bytes[0] == 'd'.code.toByte() && bytes[1] == 'e'.code.toByte() &&
            bytes[2] == 'x'.code.toByte() && bytes[3] == '\n'.code.toByte() && bytes[7] == 0.toByte())
        require(readU32(bytes, 36) == 112L && readU32(bytes, 40) == 0x12345678L)
        val count = readU32(bytes, 56).toInt()
        val idsOffset = readU32(bytes, 60).toInt()
        require(count in 0..MAX_STRINGS && idsOffset >= 112 && idsOffset.toLong() + count.toLong() * 4L <= bytes.size)
        val selected = linkedSetOf<String>()
        for (index in 0 until count) {
            val dataOffset = readU32(bytes, idsOffset + index * 4).toInt()
            require(dataOffset in 112 until bytes.size)
            var cursor = dataOffset
            var shift = 0
            var utf16Length = 0
            var terminated = false
            for (part in 0 until 5) {
                require(cursor < bytes.size)
                val value = bytes[cursor++].toInt() and 0xff
                utf16Length = utf16Length or ((value and 0x7f) shl shift)
                if ((value and 0x80) == 0) { terminated = true; break }
                shift += 7
            }
            require(terminated && utf16Length in 0..MAX_SKIPPED_STRING_BYTES)
            val start = cursor
            while (cursor < bytes.size && bytes[cursor].toInt() != 0 && cursor - start <= MAX_SKIPPED_STRING_BYTES) cursor++
            require(cursor < bytes.size && cursor - start <= MAX_SKIPPED_STRING_BYTES)
            if (cursor - start <= MAX_STRING_BYTES) {
                val value = String(bytes, start, cursor - start, Charsets.UTF_8)
                if (value.isNotBlank() && (bleRegex.containsMatchIn(value) || uuidRegex.containsMatchIn(value))) selected.add(value)
            }
        }
        return count to selected
    }

    private fun readU32(bytes: ByteArray, offset: Int): Long {
        require(offset >= 0 && offset.toLong() + 4L <= bytes.size)
        return (bytes[offset].toLong() and 0xff) or
            ((bytes[offset + 1].toLong() and 0xff) shl 8) or
            ((bytes[offset + 2].toLong() and 0xff) shl 16) or
            ((bytes[offset + 3].toLong() and 0xff) shl 24)
    }
}
