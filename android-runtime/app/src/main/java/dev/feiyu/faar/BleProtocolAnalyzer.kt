package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Local, read-only BLE protocol triage. Accepts FAAR GATT snapshots and the
 * passive JSON-line event format emitted by ChimeraBLE. It never executes
 * writes, cloning, spoofing, or MITM actions.
 */
object BleProtocolAnalyzer {
    private const val MAX_INPUT_CHARS = 256 * 1024
    private const val MAX_LINES = 512
    private const val MAX_SERVICES = 64
    private const val MAX_CHARACTERISTICS = 128
    private const val MAX_OBSERVATIONS = 80

    private val services = mapOf(
        "1800" to "Generic Access",
        "1801" to "Generic Attribute",
        "180A" to "Device Information",
        "180D" to "Heart Rate",
        "180F" to "Battery",
        "1812" to "Human Interface Device",
        "1814" to "Running Speed and Cadence",
        "1816" to "Cycling Speed and Cadence",
        "181A" to "Environmental Sensing",
        "1826" to "Fitness Machine"
    )
    private val characteristics = mapOf(
        "2A00" to "Device Name",
        "2A01" to "Appearance",
        "2A04" to "Peripheral Preferred Connection Parameters",
        "2A19" to "Battery Level",
        "2A23" to "System ID",
        "2A24" to "Model Number",
        "2A25" to "Serial Number",
        "2A26" to "Firmware Revision",
        "2A27" to "Hardware Revision",
        "2A28" to "Software Revision",
        "2A29" to "Manufacturer Name",
        "2A37" to "Heart Rate Measurement",
        "2A38" to "Body Sensor Location",
        "2A4B" to "HID Report Map",
        "2A4D" to "HID Report",
        "2A4E" to "HID Protocol Mode",
        "2A5B" to "CSC Measurement",
        "2A53" to "RSC Measurement",
        "2A6E" to "Temperature",
        "2A6F" to "Humidity"
    )

    fun analyze(servicesJson: String, observationsJson: String): JSONObject {
        val inputServices = safeArray(servicesJson)
        val inputObservations = safeArray(observationsJson)
        val normalizedServices = JSONArray()
        val hints = linkedSetOf<String>()
        var characteristicCount = 0
        var knownCount = 0
        var customCount = 0

        for (index in 0 until minOf(inputServices.length(), MAX_SERVICES)) {
            val service = inputServices.optJSONObject(index) ?: continue
            val uuid = normalizeUuid(service.optString("uuid"))
            val short = shortUuid(uuid)
            val serviceName = services[short]
            if (serviceName != null) {
                knownCount++
                hints += serviceName
            } else if (uuid.isNotBlank()) {
                customCount++
            }
            val outputChars = JSONArray()
            val chars = service.optJSONArray("characteristics") ?: JSONArray()
            for (ci in 0 until chars.length()) {
                if (characteristicCount >= MAX_CHARACTERISTICS) break
                val ch = chars.optJSONObject(ci) ?: continue
                val chUuid = normalizeUuid(ch.optString("uuid"))
                val chShort = shortUuid(chUuid)
                val name = characteristics[chShort]
                val properties = normalizeProperties(ch.opt("properties"))
                outputChars.put(JSONObject()
                    .put("uuid", chUuid)
                    .put("name", name ?: "Unknown characteristic")
                    .put("standard", name != null)
                    .put("properties", properties)
                    .put("readable", properties.contains("READ") || properties.contains("R"))
                    .put("notifiable", properties.contains("NOTIFY") || properties.contains("N"))
                    .put("indicatable", properties.contains("INDICATE") || properties.contains("I"))
                    .put("writable", properties.contains("WRITE") || properties.contains("WRITE_NO_RESPONSE") || properties.contains("W") || properties.contains("w")))
                characteristicCount++
            }
            normalizedServices.put(JSONObject()
                .put("uuid", uuid)
                .put("name", serviceName ?: "Unknown service")
                .put("standard", serviceName != null)
                .put("characteristics", outputChars))
        }

        val recent = JSONArray()
        for (index in maxOf(0, inputObservations.length() - MAX_OBSERVATIONS) until inputObservations.length()) {
            val item = inputObservations.optJSONObject(index) ?: continue
            val uuid = normalizeUuid(item.optString("uuid"))
            recent.put(JSONObject()
                .put("uuid", uuid)
                .put("name", characteristics[shortUuid(uuid)] ?: "Unknown characteristic")
                .put("kind", item.optString("kind", "observation").take(16))
                .put("hex", item.optString("hex").take(384))
                .put("length", item.optInt("length", 0).coerceIn(0, 4096))
                .put("truncated", item.optBoolean("truncated")))
        }

        val profileHints = JSONArray()
        if ("Human Interface Device" in hints) profileHints.put("HID peripheral; inspect Report Map before interpreting input reports.")
        if ("Battery" in hints) profileHints.put("Battery service detected; Battery Level is normally a percentage.")
        if ("Heart Rate" in hints) profileHints.put("Heart Rate service detected; decode measurement flags before reading the value.")
        if ("Device Information" in hints) profileHints.put("Device Information service detected; manufacturer/model/firmware fields may identify the device.")
        if (customCount > 0) profileHints.put("$customCount custom or unrecognized service UUID(s); require protocol evidence before assigning meaning.")

        return JSONObject()
            .put("analyzer", "FAAR BLE Protocol Triage")
            .put("version", 1)
            .put("mode", "read_only")
            .put("services", normalizedServices)
            .put("observations", recent)
            .put("serviceCount", normalizedServices.length())
            .put("characteristicCount", characteristicCount)
            .put("knownStandardServiceCount", knownCount)
            .put("unknownServiceCount", customCount)
            .put("profileHints", profileHints)
            .put("limitations", JSONArray()
                .put("UUID recognition is a heuristic, not proof of device semantics.")
                .put("No characteristic writes, pairing bypass, cloning, spoofing, or MITM is performed.")
                .put("Unknown proprietary protocols require captured evidence and human verification."))
    }

    /**
     * Imports passive ChimeraBLE JSON-line exports. Active/security events are
     * deliberately ignored; only discovery, GATT metadata, read and notify
     * observations are retained for local analysis and later AI review.
     */
    fun analyzeChimeraJsonLines(input: String): JSONObject {
        require(input.length <= MAX_INPUT_CHARS) { "BLE export exceeds 256 KiB." }
        val serviceMap = LinkedHashMap<String, JSONObject>()
        val observations = JSONArray()
        var linesSeen = 0
        input.lineSequence().forEach { line ->
            if (line.isBlank()) return@forEach
            linesSeen++
            require(linesSeen <= MAX_LINES) { "BLE export exceeds 512 event lines." }
            val event = try { JSONObject(line) } catch (_: Exception) { return@forEach }
            when (event.optString("ev")) {
                "svc" -> {
                    val uuid = normalizeUuid(event.optString("uuid"))
                    if (uuid.isNotBlank() && serviceMap.size < MAX_SERVICES) {
                        serviceMap.putIfAbsent(uuid, JSONObject()
                            .put("uuid", uuid)
                            .put("characteristics", JSONArray()))
                    }
                }
                "chr" -> {
                    val serviceUuid = normalizeUuid(event.optString("svc"))
                    val characteristicUuid = normalizeUuid(event.optString("uuid"))
                    if (serviceUuid.isBlank() || characteristicUuid.isBlank()) return@forEach
                    if (!serviceMap.containsKey(serviceUuid) && serviceMap.size < MAX_SERVICES) {
                        serviceMap[serviceUuid] = JSONObject().put("uuid", serviceUuid).put("characteristics", JSONArray())
                    }
                    val service = serviceMap[serviceUuid] ?: return@forEach
                    val chars = service.getJSONArray("characteristics")
                    if (chars.length() < MAX_CHARACTERISTICS) {
                        val props = event.optString("props")
                        chars.put(JSONObject().put("uuid", characteristicUuid).put("properties", props))
                    }
                }
                "read", "notify" -> {
                    if (observations.length() < MAX_OBSERVATIONS) {
                        val uuid = normalizeUuid(event.optString("uuid"))
                        observations.put(JSONObject()
                            .put("uuid", uuid)
                            .put("kind", event.optString("ev"))
                            .put("hex", event.optString("value", event.optString("bytes")).take(384))
                            .put("length", event.optString("value", event.optString("bytes")).split(' ').count { it.isNotBlank() }.coerceAtMost(4096))
                            .put("truncated", false))
                    }
                }
            }
        }
        return analyze(JSONArray(serviceMap.values).toString(), observations.toString())
            .put("sourceFormat", "ChimeraBLE JSONL")
            .put("sourceEventLines", linesSeen)
            .put("ignoredActiveEvents", true)
    }

    private fun safeArray(value: String): JSONArray = try {
        JSONArray(value.take(MAX_INPUT_CHARS))
    } catch (_: Exception) { JSONArray() }

    private fun normalizeUuid(value: String): String {
        val raw = value.trim().removePrefix("uuid:").removePrefix("UUID:").removePrefix("0x").removePrefix("0X")
        if (raw.isBlank()) return ""
        return raw.lowercase(Locale.ROOT)
    }

    private fun shortUuid(value: String): String {
        val compact = value.replace("-", "").uppercase(Locale.ROOT)
        return when {
            compact.length == 4 -> compact
            compact.length == 32 && compact.endsWith("00001000800000805F9B34FB") -> compact.substring(4, 8)
            else -> ""
        }
    }

    private fun normalizeProperties(value: Any?): Set<String> {
        val values = when (value) {
            is JSONArray -> (0 until value.length()).mapNotNull { value.optString(it).takeIf(String::isNotBlank) }
            is String -> {
                val compact = value.trim()
                if (compact.length == 6 && compact.any { it in "RWwNIB" }) {
                    buildList {
                        if (compact[0] == 'R') add("READ")
                        if (compact[1] == 'W') add("WRITE")
                        if (compact[2] == 'w') add("WRITE_NO_RESPONSE")
                        if (compact[3] == 'N') add("NOTIFY")
                        if (compact[4] == 'I') add("INDICATE")
                        if (compact[5] == 'B') add("BROADCAST")
                    }
                } else compact.split(',', '|', ' ').filter(String::isNotBlank)
            }
            else -> emptyList()
        }
        return values.map { it.uppercase(Locale.ROOT) }.toSet()
    }
}
