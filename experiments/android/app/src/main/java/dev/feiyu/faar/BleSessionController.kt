package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject

/** Process-scoped, privacy-filtered BLE session state shared by the explorer and capability bus. */
object BleSessionController {
    @Volatile var deviceName: String = ""
    @Volatile var deviceAddress: String = ""
    @Volatile var servicesJson: String = "[]"
    @Volatile var observationsJson: String = "[]"
    @Volatile var connected: Boolean = false
        private set
    @Volatile private var generation: Long = 0L
        private set

    @Synchronized
    fun sessionGeneration(): Long = generation

    @Synchronized
    fun beginConnection(name: String, address: String) {
        deviceName = name
        deviceAddress = address
        generation++
        servicesJson = "[]"
        observationsJson = "[]"
        connected = false
    }

    @Synchronized
    fun updateConnectionState(value: Boolean) { connected = value }

    /** Generation-checked callback update; stale GATT callbacks cannot revive a closed session. */
    @Synchronized
    fun updateConnectionState(expectedGeneration: Long, value: Boolean): Boolean {
        if (generation != expectedGeneration) return false
        connected = value
        return true
    }

    /** Generation-checked service publication for asynchronous Bluetooth callbacks. */
    @Synchronized
    fun setServices(expectedGeneration: Long, name: String, address: String, services: String): Boolean {
        if (generation != expectedGeneration) return false
        deviceName = name
        deviceAddress = address
        servicesJson = services
        connected = true
        return true
    }

    /** Append an observation only while it belongs to the active GATT generation. */
    @Synchronized
    fun appendObservation(expectedGeneration: Long, entry: JSONObject): Boolean {
        if (generation != expectedGeneration || !connected) return false
        val list = JSONArray(observationsJson)
        list.put(entry)
        val bounded = JSONArray()
        for (index in maxOf(0, list.length() - 80) until list.length()) {
            bounded.put(list.getJSONObject(index))
        }
        observationsJson = bounded.toString()
        return true
    }

    /** Invalidates callbacks from a closed Activity while retaining the last user-collected snapshot. */
    @Synchronized
    fun endSession(expectedGeneration: Long) {
        if (generation != expectedGeneration) return
        connected = false
        generation++
    }

    @Synchronized
    fun clear() {
        deviceName = ""
        deviceAddress = ""
        servicesJson = "[]"
        observationsJson = "[]"
        connected = false
        generation++
    }

    @Synchronized
    fun setServices(name: String, address: String, services: String) {
        deviceName = name
        deviceAddress = address
        servicesJson = services
        connected = true
    }

    // Keep the raw Bluetooth address local; only user-collected protocol data
    // and a display name are included in the AI context.
    @Synchronized
    fun snapshot(maxObservations: Int = 80): JSONObject {
        val allObservations = JSONArray(observationsJson)
        val limit = maxObservations.coerceIn(0, 80)
        val selected = JSONArray()
        for (index in maxOf(0, allObservations.length() - limit) until allObservations.length()) {
            selected.put(allObservations.getJSONObject(index))
        }
        return JSONObject()
            .put("connectionState", if (connected) "CONNECTED" else "DISCONNECTED")
            .put("deviceName", deviceName)
            .put("services", JSONArray(servicesJson))
            .put("observationCount", allObservations.length())
            .put("observationsTruncated", allObservations.length() > limit)
            .put("observations", selected)
            .put("protocolAnalysis", BleProtocolAnalyzer.analyze(servicesJson, selected.toString()))
    }
}
