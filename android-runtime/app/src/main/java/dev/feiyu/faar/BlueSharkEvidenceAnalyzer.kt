package dev.feiyu.faar

import org.json.JSONObject

/** Deterministic local summarizer for BlueShark MIT evidence bundles; excludes cipher key material. */
object BlueSharkEvidenceAnalyzer {
    fun summarize(json: String): String? = try {
        val root = JSONObject(json)
        if (root.optInt("schemaVersion", -1) != 1) return null
        val session = root.optJSONObject("session") ?: return null
        val device = session.optJSONObject("device") ?: JSONObject()
        val gatt = session.optJSONObject("gatt") ?: JSONObject()
        val services = gatt.optJSONArray("services")
        val events = session.optJSONArray("events")
        val markers = session.optJSONArray("markers")
        val commands = session.optJSONArray("commands")
        val notifications = session.optJSONArray("notifications")
        val out = StringBuilder()
        out.append("BlueShark BLE Evidence Bundle (schema v1)\n")
        out.append("Local deterministic extraction; unknown semantics remain unknown. No cipher keys included.\n")
        out.append("Session: ").append(session.optString("name", "unnamed").take(120)).append("\n")
        out.append("Device: ").append(device.optString("name", "unknown").take(120))
        out.append("; manufacturer/model: ").append(device.optString("manufacturer", "?").take(80))
            .append(" / ").append(device.optString("model", "?").take(80)).append("\n")
        val uuidSet = linkedSetOf<String>()
        var characteristicCount = 0
        if (services != null) for (i in 0 until minOf(services.length(), 250)) {
            val service = services.optJSONObject(i) ?: continue
            val serviceUuid = service.optString("uuid", "")
            if (serviceUuid.isNotBlank()) uuidSet.add(serviceUuid)
            val chars = service.optJSONArray("characteristics") ?: continue
            characteristicCount += chars.length()
            for (j in 0 until minOf(chars.length(), 500)) {
                val uuid = chars.optJSONObject(j)?.optString("uuid", "") ?: ""
                if (uuid.isNotBlank()) uuidSet.add(uuid)
            }
        }
        out.append("GATT services: ").append(services?.length() ?: 0).append("; characteristics: ").append(characteristicCount).append("\n")
        out.append("UUID inventory (max 200): ").append(uuidSet.take(200).joinToString(", ")).append("\n")
        val operationCounts = sortedMapOf<String, Int>()
        val sourceCounts = sortedMapOf<String, Int>()
        val directionCounts = sortedMapOf<String, Int>()
        if (events != null) for (i in 0 until minOf(events.length(), 10_000)) {
            val event = events.optJSONObject(i) ?: continue
            fun count(map: MutableMap<String, Int>, key: String) { map[key] = (map[key] ?: 0) + 1 }
            count(operationCounts, event.optString("operation", "OTHER"))
            count(sourceCounts, event.optString("source", "UNKNOWN"))
            count(directionCounts, event.optString("direction", "UNKNOWN"))
        }
        out.append("Events: ").append(events?.length() ?: 0).append("\nOperations: ").append(operationCounts).append("\nSources: ").append(sourceCounts).append("\nDirections: ").append(directionCounts).append("\n")
        out.append("Markers: ").append(markers?.length() ?: 0).append("\n")
        if (markers != null) for (i in 0 until minOf(markers.length(), 80)) {
            val marker = markers.optJSONObject(i) ?: continue
            out.append("- ").append(marker.optString("label", "marker").take(100))
                .append(" @ ").append(marker.optLong("timestampEpochMicros", 0)).append("µs")
                .append(" source=").append(marker.optString("source", "MANUAL")).append("\n")
        }
        val stages = sortedMapOf<String, Int>()
        val commandNames = ArrayList<String>()
        if (commands != null) for (i in 0 until minOf(commands.length(), 500)) {
            val command = commands.optJSONObject(i) ?: continue
            val stage = command.optString("stage", "OBSERVED")
            stages[stage] = (stages[stage] ?: 0) + 1
            if (stage == "DEVICE_TESTED" && !command.optBoolean("synthetic", false)) {
                commandNames.add(command.optString("name", "unnamed").take(80) + " | " +
                    command.optString("serviceUuid", "?") + " / " + command.optString("characteristicUuid", "?") +
                    " | payload=" + command.optString("payloadHex", "").take(160) + " | write=" + command.optString("writeType", "?"))
            }
        }
        out.append("Command stages: ").append(stages).append("\nDevice-tested non-synthetic command candidates: ").append(commandNames.size).append("\n")
        commandNames.take(40).forEach { out.append("- ").append(it).append("\n") }
        out.append("Notification specs: ").append(notifications?.length() ?: 0).append("\n")
        out.append("Safety: observed/hypothesis commands are not actionable; only device-tested evidence may be considered, and no command should be replayed without user authorization and postcondition checks.\n")
        out.toString().take(16_000)
    } catch (_: Exception) { null }
}
