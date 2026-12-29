package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject

/** Deterministic, privacy-bounded local analysis for BlueShark MIT evidence bundles. */
object BlueSharkEvidenceAnalyzer {
    private val MAC_ADDRESS_REGEX = Regex("""(?i)\b(?:[0-9a-f]{2}:){5}[0-9a-f]{2}\b""")
    fun summarize(json: String): String? {
        return try {
        val root = JSONObject(json)
        if (root.optInt("schemaVersion", -1) != 1) return null
        val session = root.optJSONObject("session") ?: return null
        val device = session.optJSONObject("device") ?: JSONObject()
        val gatt = session.optJSONObject("gatt") ?: JSONObject()
        val connection = session.optJSONObject("connection") ?: JSONObject()
        val advertisements = session.optJSONArray("advertisements") ?: JSONArray()
        val services = gatt.optJSONArray("services") ?: JSONArray()
        val events = session.optJSONArray("events") ?: JSONArray()
        val markers = session.optJSONArray("markers") ?: JSONArray()
        val commands = session.optJSONArray("commands") ?: JSONArray()
        val notifications = session.optJSONArray("notifications") ?: JSONArray()
        val protocol = session.optJSONObject("protocol") ?: JSONObject()
        val environment = session.optJSONObject("environment") ?: JSONObject()
        val probes = session.optJSONArray("probes") ?: JSONArray()
        val commandMap = session.optJSONArray("commandMap") ?: JSONArray()
        val ciphers = session.optJSONArray("ciphers") ?: JSONArray()
        val family = session.optJSONObject("family") ?: JSONObject()
        val out = StringBuilder()
        fun line(label: String, value: Any?) { if (value != null && value.toString().isNotBlank()) out.append(label).append(value).append('\n') }
        fun bounded(value: String, max: Int = 120) = value.replace(Regex("[\\r\\n\\t]"), " ").take(max)
        fun byteSourceSummary(source: JSONObject?, depth: Int = 0): String {
            if (source == null || depth > 4) return "none"
            return when (source.optString("type")) {
                "constant" -> "constant(${(source.optString("hex").length / 2)} bytes)"
                "frame" -> "frame(offset=${source.optInt("offset", -1)},length=${source.optInt("length", -1)})"
                "macReversed" -> "device-address-reversed"
                "mac" -> "device-address"
                "counter" -> "counter(width=${source.optInt("width", 4)},littleEndian=${source.opt("littleEndian") ?: "scheme-default"})"
                "slice" -> "slice(offset=${source.optInt("offset", 0)},length=${source.optInt("length", -1)},source=${byteSourceSummary(source.optJSONObject("source"), depth + 1)})"
                "composite" -> {
                    val parts = source.optJSONArray("parts") ?: JSONArray()
                    "composite(" + (0 until minOf(parts.length(), 4)).joinToString("+") { byteSourceSummary(parts.optJSONObject(it), depth + 1) } + ")"
                }
                else -> "unknown-source"
            }
        }
        out.append("BlueShark BLE Evidence Bundle · schema v1\n")
        out.append("本机确定性提取；事实与假设分开。未包含密钥、MAC 地址、原始 peer 地址或设备凭据。\n")
        line("会话：", bounded(session.optString("name", "unnamed")))
        line("设备：", bounded(device.optString("name", "unknown")) + " · " + bounded(device.optString("manufacturer", "?"), 60) + "/" + bounded(device.optString("model", "?"), 60) + " · firmware=" + bounded(device.optString("firmware", "?"), 60))
        if (family.length() > 0) {
            val evidence = family.optJSONArray("evidence") ?: JSONArray()
            line("设备族匹配：", "${bounded(family.optString("name", "?"), 80)} · ${family.optString("confidence", "?")} · codec=${family.optString("codecId", "?")} · evidence=${(0 until minOf(evidence.length(), 3)).joinToString { bounded(evidence.optString(it), 80) }}")
        }
        line("广告：", "samples=${advertisements.length()}, advertised UUIDs=${device.optJSONArray("advertisedServiceUuids")?.length() ?: 0}")
        val advertisedUuids = device.optJSONArray("advertisedServiceUuids") ?: JSONArray()
        line("广播服务 UUID：", (0 until minOf(advertisedUuids.length(), 40)).joinToString { advertisedUuids.optString(it) })
        val manufacturerData = device.optJSONObject("manufacturerData") ?: JSONObject()
        val manufacturerKeys = manufacturerData.keys()
        var manufacturerCount = 0
        while (manufacturerKeys.hasNext() && manufacturerCount < 8) {
            val key = manufacturerKeys.next()
            line("制造商数据[$key]：", manufacturerData.optString(key).take(96))
            manufacturerCount++
        }
        val serviceData = device.optJSONObject("serviceData") ?: JSONObject()
        val serviceDataKeys = serviceData.keys()
        var serviceDataCount = 0
        while (serviceDataKeys.hasNext() && serviceDataCount < 8) {
            val key = serviceDataKeys.next()
            line("广播 Service Data[$key]：", serviceData.optString(key).take(96))
            serviceDataCount++
        }
        if (advertisements.length() > 0) {
            for (sampleIndex in 0 until minOf(advertisements.length(), 5)) {
                val sample = advertisements.optJSONObject(sampleIndex) ?: continue
                out.append("- ADV rssi=").append(sample.optInt("rssi", 0)).append(" txPower=").append(sample.optInt("txPower", 0))
                    .append(" bytes=").append(sample.optString("bytesHex", "").take(96)).append(10.toChar())
            }
            val rssis = (0 until minOf(advertisements.length(), 500)).mapNotNull { advertisements.optJSONObject(it)?.optInt("rssi") }
            if (rssis.isNotEmpty()) line("RSSI(min/avg/max)：", "${rssis.minOrNull()}/${rssis.average().toInt()}/${rssis.maxOrNull()} dBm")
            val connectable = (0 until minOf(advertisements.length(), 500)).mapNotNull { i -> advertisements.optJSONObject(i)?.let { if (it.has("connectable") && !it.isNull("connectable")) it.optBoolean("connectable") else null } }.distinct()
            line("可连接标记：", connectable.joinToString())
        }
        val uuidSet = linkedSetOf<String>()
        var characteristicCount = 0
        var descriptorCount = 0
        val properties = sortedMapOf<String, Int>()
        val gattRows = ArrayList<String>()
        for (i in 0 until minOf(services.length(), 250)) {
            val service = services.optJSONObject(i) ?: continue
            service.optString("uuid", "").takeIf { it.isNotBlank() }?.let { uuidSet.add(it) }
            val chars = service.optJSONArray("characteristics") ?: continue
            characteristicCount += chars.length()
            for (j in 0 until minOf(chars.length(), 500)) {
                val ch = chars.optJSONObject(j) ?: continue
                ch.optString("uuid", "").takeIf { it.isNotBlank() }?.let { uuidSet.add(it) }
                val props = ch.optJSONArray("properties") ?: JSONArray()
                for (k in 0 until minOf(props.length(), 20)) { val p = props.optString(k); properties[p] = (properties[p] ?: 0) + 1 }
                descriptorCount += ch.optJSONArray("descriptors")?.length() ?: 0
                val descriptorUuids = ch.optJSONArray("descriptors") ?: JSONArray()
                gattRows.add("service=${service.optString("uuid")} char=${ch.optString("uuid")} props=${(0 until minOf(props.length(), 12)).joinToString { props.optString(it) }} descriptors=${descriptorUuids.length()}")
            }
        }
        line("GATT：", "services=${services.length()}, characteristics=$characteristicCount, descriptors=$descriptorCount")
        line("GATT 特征映射（最多 60）：", gattRows.take(60).joinToString(" | "))
        line("特征属性计数：", properties)
        line("UUID 清单（最多 200）：", uuidSet.take(200).joinToString(", "))
        val reconnectSamples = connection.optJSONArray("reconnectSamplesMs") ?: JSONArray()
        val connectAttempts = connection.optJSONArray("connectAttempts") ?: JSONArray()
        val successfulConnects = (0 until minOf(connectAttempts.length(), 200)).count { connectAttempts.optJSONObject(it)?.optBoolean("success", false) == true }
        val failedConnects = (0 until minOf(connectAttempts.length(), 200)).count { connectAttempts.optJSONObject(it)?.optBoolean("success", false) == false }
        val reconnectValues = (0 until minOf(reconnectSamples.length(), 100)).mapNotNull { reconnectSamples.optLong(it).takeIf { value -> value >= 0 } }
        line("重连耗时样本(min/avg/max)：", if (reconnectValues.isEmpty()) "?" else "${reconnectValues.minOrNull()}/${reconnectValues.average().toInt()}/${reconnectValues.maxOrNull()} ms")
        line("连接尝试：", "success=$successfulConnects failed=$failedConnects")
        line("连接事实：", listOf("MTU=${connection.optInt("negotiatedMtu", -1).takeIf { it > 0 } ?: "?"}", "pairing=${connection.opt("pairingRequired") ?: "?"}", "idleDisconnectMs=${connection.optLong("idleDisconnectMs", -1).takeIf { it >= 0 } ?: "?"}", "minInterCommandMs=${connection.optLong("minInterCommandMs", -1).takeIf { it >= 0 } ?: "?"}", "maxObservedResponseMs=${connection.optLong("maxObservedResponseMs", -1).takeIf { it >= 0 } ?: "?"}", "preferredWriteType=${connection.optString("preferredWriteType", "?")}", "writeWithoutResponseVerified=${connection.optBoolean("writeWithoutResponseVerified", false)}", "txPhy=${connection.opt("txPhy") ?: "?"}", "rxPhy=${connection.opt("rxPhy") ?: "?"}").joinToString("; "))
        val eventCounts = sortedMapOf<String, Int>()
        val sourceCounts = sortedMapOf<String, Int>()
        val directionCounts = sortedMapOf<String, Int>()
        val characteristicCounts = sortedMapOf<String, Int>()
        for (i in 0 until minOf(events.length(), 10_000)) {
            val event = events.optJSONObject(i) ?: continue
            fun count(map: MutableMap<String, Int>, key: String) { map[key] = (map[key] ?: 0) + 1 }
            count(eventCounts, event.optString("operation", "OTHER"))
            count(sourceCounts, event.optString("source", "UNKNOWN"))
            count(directionCounts, event.optString("direction", "UNKNOWN"))
            event.optString("characteristicUuid", "").takeIf { it.isNotBlank() }?.let { count(characteristicCounts, it) }
        }
        line("事件：", "${events.length()} · operation=$eventCounts · source=$sourceCounts · direction=$directionCounts")
        line("事件特征 UUID：", characteristicCounts.entries.sortedByDescending { it.value }.take(30).joinToString { "${it.key}=${it.value}" })
        val eventStart = (events.length() - 30).coerceAtLeast(0)
        val recentObservations = JSONArray()
        line("最近事件样本：", "${events.length() - eventStart}/${events.length()}（最多 30 条，地址已剔除）")
        for (i in eventStart until events.length()) {
            val event = events.optJSONObject(i) ?: continue
            out.append("- t=").append(event.optLong("timestampEpochMicros", 0)).append("µs ")
                .append(event.optString("direction", "?")).append(" / ").append(event.optString("source", "?")).append(" / ")
                .append(event.optString("operation", "?")).append(" · ").append(event.optString("characteristicUuid", "?"))
                .append(" handle=").append(event.optInt("attributeHandle", -1)).append(" payload=").append(event.optString("payloadHex", "").take(192))
                .append(" marker=").append(event.optString("markerId", "")).append(10.toChar())
            recentObservations.put(JSONObject()
                .put("uuid", event.optString("characteristicUuid", ""))
                .put("hex", event.optString("payloadHex", "").take(384))
                .put("kind", event.optString("operation", "event")))
        }
        val localDecoded = BleProtocolAnalyzer.analyze("[]", recentObservations.toString()).optJSONArray("observations") ?: JSONArray()
        for (i in 0 until localDecoded.length()) {
            val sample = localDecoded.optJSONObject(i) ?: continue
            val decoded = sample.optJSONObject("decoded") ?: continue
            out.append("- 本机标准解码 ").append(sample.optString("uuid")).append(": ").append(decoded.toString().take(240)).append(10.toChar())
        }
        line("标记：", markers.length())
        for (i in 0 until minOf(markers.length(), 60)) {
            val marker = markers.optJSONObject(i) ?: continue
            val control = marker.optJSONObject("control")
            val controlLabel = control?.let { " · control=${bounded(it.optString("text", it.optString("contentDescription", "")), 60)} viewId=${bounded(it.optString("viewId", ""), 80)} range=${it.opt("rangeValue") ?: "?"}" }.orEmpty()
            out.append("- ").append(bounded(marker.optString("label", "marker"), 80)).append(" @ ").append(marker.optLong("timestampEpochMicros", 0)).append("µs source=").append(marker.optString("source", "MANUAL")).append(controlLabel).append('\n')
        }
        val stages = sortedMapOf<String, Int>()
        val tested = ArrayList<JSONObject>()
        for (i in 0 until minOf(commands.length(), 500)) {
            val command = commands.optJSONObject(i) ?: continue
            val stage = command.optString("stage", "OBSERVED")
            stages[stage] = (stages[stage] ?: 0) + 1
            if (stage == "DEVICE_TESTED" && !command.optBoolean("synthetic", false)) tested.add(command)
        }
        line("命令证据阶段：", stages)
        line("已实机验证且非合成命令：", tested.size)
        tested.take(30).forEach { command ->
            out.append("- ").append(bounded(command.optString("name", "unnamed"), 70))
                .append(" | ").append(command.optString("serviceUuid", "?" )).append(" / ").append(command.optString("characteristicUuid", "?"))
                .append(" | payload=").append(command.optString("payloadHex", "").take(128))
                .append(" | write=").append(command.optString("writeType", "?"))
                .append(" | replay=").append(command.optInt("successfulReplayCount", 0)).append("/").append(command.optInt("observedCount", 0))
            val response = command.optJSONObject("response")
            if (response != null) out.append(" | response=").append(response.optString("characteristicUuid", "?"))
                .append(" prefix=").append(response.optString("payloadPrefixHex", "?"))
                .append(" timeoutMs=").append(response.optLong("timeoutMs", 0))
            out.append('\n')
            val params = command.optJSONArray("parameters") ?: JSONArray()
            for (j in 0 until minOf(params.length(), 8)) {
                val p = params.optJSONObject(j) ?: continue
                out.append("  parameter hypothesis: ").append(bounded(p.optString("name", "?"), 50)).append(" offset=").append(p.optInt("byteOffset", -1))
                    .append(" length=").append(p.optInt("byteLength", 1)).append(" encoding=").append(bounded(p.optString("encoding", "?"), 50)).append(" values=").append(p.optJSONObject("observedValues")?.toString()?.take(180) ?: "{}").append('\n')
            }
        }
        line("通知规格：", notifications.length())
        for (i in 0 until minOf(notifications.length(), 40)) {
            val n = notifications.optJSONObject(i) ?: continue
            val samples = n.optJSONArray("samplesHex") ?: JSONArray()
            out.append("- ").append(n.optString("characteristicUuid", "?" )).append(" indication=").append(n.optBoolean("indication", false))
                .append(" samples=").append(samples.length()).append(" hypotheses=").append(n.optJSONArray("decodingHypotheses")?.length() ?: 0).append(10.toChar())
            for (j in 0 until minOf(samples.length(), 5)) out.append("  notify sample: ").append(samples.optString(j).take(128)).append(10.toChar())
            val hypotheses = n.optJSONArray("decodingHypotheses") ?: JSONArray()
            for (j in 0 until minOf(hypotheses.length(), 8)) {
                val hypothesis = hypotheses.optJSONObject(j) ?: continue
                out.append("  decode hypothesis: ").append(bounded(hypothesis.optString("name", "?"), 50))
                    .append(" offset=").append(hypothesis.optInt("byteOffset", -1))
                    .append(" length=").append(hypothesis.optInt("byteLength", 1))
                    .append(" encoding=").append(bounded(hypothesis.optString("encoding", "?"), 50))
                    .append(" values=").append(hypothesis.optJSONObject("observedValues")?.toString()?.take(160) ?: "{}").append(10.toChar())
            }
        }
        line("密码方案数量（密钥材料已剔除）：", ciphers.length())
        for (cipherIndex in 0 until minOf(ciphers.length(), 20)) {
            val cipher = ciphers.optJSONObject(cipherIndex) ?: continue
            val range = cipher.optJSONObject("ciphertextRange") ?: JSONObject()
            val match = cipher.optJSONObject("match") ?: JSONObject()
            out.append("- cipher ").append(bounded(cipher.optString("name", "unnamed"), 60))
                .append(" enabled=").append(cipher.optBoolean("enabled", true))
                .append(" primitive=").append(cipher.optString("primitive", "?"))
                .append(" derivation=").append(cipher.optString("keyDerivation", "?"))
                .append(" nonce=").append(byteSourceSummary(cipher.optJSONObject("nonce")))
                .append(" aad=").append(byteSourceSummary(cipher.optJSONObject("aad")))
                .append(" tag=").append(byteSourceSummary(cipher.optJSONObject("tag")))
                .append(" tagLength=").append(cipher.opt("tagLength") ?: "?")
                .append(" counterLE=").append(cipher.optBoolean("counterLittleEndian", true))
                .append(" ciphertextRange=").append(range.optInt("offset", 0)).append("+").append(range.optInt("length", -1)).append(" dropEnd=").append(range.optInt("dropFromEnd", 0))
                .append(" padded=").append(cipher.optBoolean("padded", false)).append(" byteOrder=").append(cipher.optString("byteOrder", "?"))
                .append(" match=").append(match.optString("characteristicUuid", "?")).append("/").append(match.optString("direction", "?"))
                .append(" prefix=").append(match.optString("payloadPrefixHex", "").take(32)).append(10.toChar())
        }
        line("协议假设（未经验证）：", listOf("header=${protocol.optString("headerHex", "?")}", "lengthOffset=${protocol.opt("lengthByteOffset") ?: "?"}", "sequenceOffset=${protocol.opt("sequenceByteOffset") ?: "?"}", "checksum=${bounded(protocol.optString("checksumHypothesis", "?"), 80)}", "framing=${bounded(protocol.optString("framingNotes", ""), 180)}", "encryptionNotes=${bounded(protocol.optString("encryptionNotes", ""), 120)}").joinToString("; "))
        line("捕获环境：", "Android ${environment.optString("androidRelease", "?")} (SDK ${environment.optInt("androidSdk", -1)}), device=${bounded(environment.optString("deviceModel", "?"), 60)}, HCI snoop=${environment.optString("hciSnoopMode", "?")}; vendor package/fingerprint omitted")
        val verdicts = sortedMapOf<String, Int>()
        for (i in 0 until minOf(probes.length(), 500)) { val p = probes.optJSONObject(i) ?: continue; val verdict = p.optString("verdict", "UNKNOWN"); verdicts[verdict] = (verdicts[verdict] ?: 0) + 1 }
        line("主动探测记录（结果计数，不重放）：", verdicts)
        val mapped = sortedMapOf<String, Int>()
        for (i in 0 until minOf(commandMap.length(), 500)) { val m = commandMap.optJSONObject(i) ?: continue; val stage = m.optString("stage", "OBSERVED"); mapped[stage] = (mapped[stage] ?: 0) + 1 }
        line("映射命令阶段：", mapped)
        out.append("安全边界：OBSERVED/HYPOTHESIS、主动探测候选与未知协议均不可执行。仅DEVICE_TESTED且非合成记录可作为人工审查线索；仍须用户授权、响应关联和后置状态校验。禁止自动重放未知写入。\n")
        MAC_ADDRESS_REGEX.replace(out.toString(), "[peer-address]").take(16_000)
        } catch (_: Exception) { null }
    }
}
