package dev.feiyu.faar

import android.content.Context
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Semaphore
import java.util.concurrent.atomic.AtomicBoolean

class BridgeServer private constructor(private val context: Context) {
    companion object {
        const val PORT = 18766
        private const val MAX_LINE_BYTES = 8192
        private const val MAX_CLIENTS = 4

        @Volatile private var instance: BridgeServer? = null

        @Synchronized
        fun start(context: Context) {
            val app = context.applicationContext
            val masterEnabled = app.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
                .getBoolean("runtime_master_enabled", false)
            if (!masterEnabled) {
                stop()
                return
            }
            if (instance?.running?.get() == true) return
            val server = BridgeServer(app)
            try {
                // Validate the encrypted pairing credential before opening a
                // listener that would otherwise accept clients but reject every request.
                PairingStore.token(app)
                if (server.voiceAllowed()) {
                    try { VoiceOutputEngine.initialize(app) }
                    catch (error: Exception) {
                        // Optional TTS must never prevent the command/video bridge from starting.
                        AuditLog.record(app, "语音引擎", "初始化失败", error.javaClass.simpleName)
                    }
                }
                server.startInternal()
                instance = server
            } catch (error: Exception) {
                instance = null
                throw error
            }
        }

        @Synchronized
        fun stop() {
            instance?.stopInternal()
            instance = null
            // TTS is shared with local AI tools; stopping the paired bridge must not tear down the app-owned engine.
        }

        fun isRunning() = instance?.running?.get() == true
    }

    private val running = AtomicBoolean(false)
    private val clientSlots = Semaphore(MAX_CLIENTS)
    private val clientSockets = ConcurrentHashMap.newKeySet<Socket>()
    @Volatile private var server: ServerSocket? = null

    private fun startInternal() {
        if (!running.compareAndSet(false, true)) return
        val listener = try {
            ServerSocket().apply {
                reuseAddress = true
                bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT), MAX_CLIENTS)
            }
        } catch (error: Exception) {
            running.set(false)
            throw error
        }
        server = listener
        try {
            Thread({
                try {
                    while (running.get()) {
                        val socket = listener.accept()
                        if (!clientSlots.tryAcquire()) {
                            try { socket.close() } catch (_: Exception) { }
                            continue
                        }
                        clientSockets.add(socket)
                        try {
                            Thread({
                                try { handle(socket) }
                                finally {
                                    clientSockets.remove(socket)
                                    clientSlots.release()
                                }
                            }, "FAAR-Command-Client").start()
                        } catch (error: Exception) {
                            clientSockets.remove(socket)
                            clientSlots.release()
                            try { socket.close() } catch (_: Exception) { }
                        }
                    }
                } catch (_: Exception) {
                    if (running.get()) running.set(false)
                } finally {
                    running.set(false)
                    if (server === listener) server = null
                    try { listener.close() } catch (_: Exception) { }
                    clientSockets.toList().forEach { client ->
                        try { client.close() } catch (_: Exception) { }
                    }
                }
            }, "FAAR-Command-Bridge").start()
        } catch (error: Exception) {
            running.set(false)
            if (server === listener) server = null
            try { listener.close() } catch (_: Exception) { }
            throw error
        }
    }

    private fun readBoundedLine(socket: Socket): String? {
        val input = socket.getInputStream()
        val bytes = ByteArrayOutputStream()
        val deadlineNanos = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5)
        while (running.get()) {
            val remainingNanos = deadlineNanos - System.nanoTime()
            if (remainingNanos <= 0L) throw SocketTimeoutException("request_timeout")
            socket.soTimeout = maxOf(1, (remainingNanos / 1_000_000L).coerceAtMost(5000L).toInt())
            val next = input.read()
            if (next < 0) return if (bytes.size() == 0) null else bytes.toString(Charsets.UTF_8.name())
            if (next == 10) return bytes.toString(Charsets.UTF_8.name()).removeSuffix("\r")
            if (bytes.size() >= MAX_LINE_BYTES) throw IllegalArgumentException("request_too_large")
            bytes.write(next)
        }
        return null
    }

    private fun handle(socket: Socket) {
        socket.use { client ->
            try {
                client.soTimeout = 5000
                client.keepAlive = true
                val writer = client.getOutputStream().bufferedWriter(Charsets.UTF_8)
                while (running.get()) {
                    val line = try { readBoundedLine(client) }
                    catch (e: IllegalArgumentException) {
                        writer.write(JSONObject().put("ok", false).put("error", "request_too_large").toString())
                        writer.newLine()
                        writer.flush()
                        break
                    } catch (_: Exception) { null } ?: break

                    val request = try { JSONObject(line) }
                    catch (_: Exception) { JSONObject() }
                    val response = try { process(request) }
                    catch (t: Exception) {
                        JSONObject().put("ok", false).put("error", t.message ?: "invalid_request")
                    }
                    val action = request.optString("action")
                    val sendResponse: (JSONObject) -> Unit = { outgoing ->
                        if (action !in setOf("status", "voiceStatus") && outgoing.optString("error") != "unauthorized") {
                            try {
                                AuditLog.record(context, "配对 Agent", action, if (outgoing.optBoolean("ok")) "已接受" else "未完成",
                                    outgoing.optString("error").ifBlank { outgoing.optString("message") })
                            } catch (_: Exception) { }
                        }
                        outgoing.put("requestId", request.optInt("requestId", 0))
                        writer.write(outgoing.toString())
                        writer.newLine()
                        writer.flush()
                    }
                    if (action == "bluetoothSnapshot") {
                        // Keep consent locked through the actual socket write. If the
                        // user revoked export after snapshot creation, discard the payload.
                        synchronized(PairedAutomationPolicy) {
                            val outgoing = if (bluetoothExportAllowed()) response else
                                JSONObject().put("ok", false).put("error", "bluetooth_export_consent_required")
                            sendResponse(outgoing)
                        }
                    } else {
                        sendResponse(response)
                    }
                }
            } catch (_: Exception) { }
        }
    }

    private fun process(request: JSONObject): JSONObject {
        if (!masterEnabled()) {
            return JSONObject().put("ok", false).put("error", "runtime_master_disabled")
        }
        val supplied = request.optString("token")
        val expected = PairingStore.token(context)
        if (!MessageDigest.isEqual(supplied.toByteArray(), expected.toByteArray())) {
            return JSONObject().put("ok", false).put("error", "unauthorized")
        }

        return when (request.optString("action")) {
            "status" -> JSONObject().put("ok", true)
                .put("video", ProjectionService.isRunning)
                .put("frameSnapshot", ProjectionService.frameSnapshotAvailable)
                .put("commandBridge", isRunning())
                .put("accessibility", FaarAccessibilityService.isConnected())
                .put("accessibilityEnabledInSettings", FaarAccessibilityService.isEnabledInSystemSettings(context))
                .put("accessibilityConnected", FaarAccessibilityService.isConnected())
                .put("projectionLastStopReason", (ProjectionService.lastStopReason
                    ?: context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
                        .getString("projection_last_stop_reason", null)).orEmpty())
                .put("projectionLastError", (ProjectionService.lastStartupError
                    ?: context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
                        .getString("projection_last_error", null)).orEmpty())
                .put("automationAllowed", automationAllowed())
                .put("automationConsentEnabled", automationConsentEnabled())
                .put("automationBlockReason", automationBlockReason().orEmpty())
                .put("videoPort", 18765)
                .put("commandPort", PORT)
                .put("masterEnabled", masterEnabled())
                .put("voiceAllowed", voiceAllowed())
                .put("voiceReady", VoiceOutputEngine.isReady())
            "speak" -> synchronized(PairedAutomationPolicy) {
                if (!voiceAllowed()) {
                    JSONObject().put("ok", false).put("error", "voice_consent_required")
                } else {
                    val text = request.optString("text").trim()
                    if (text.isEmpty() || text.length > 2000) JSONObject().put("ok", false).put("error", "invalid_text")
                    else {
                        // Serialize the final consent check and queue operation with
                        // settings revocation so speech cannot start after revocation.
                        if (!VoiceOutputEngine.isReady()) VoiceOutputEngine.initialize(context)
                        if (!voiceAllowed()) JSONObject().put("ok", false).put("error", "voice_consent_required")
                        else if (!VoiceOutputEngine.speak(text)) JSONObject().put("ok", false)
                            .put("error", if (VoiceOutputEngine.error() == null) "voice_engine_initializing" else "voice_engine_not_ready")
                            .put("message", VoiceOutputEngine.error() ?: "Android TTS is initializing; retry shortly.")
                        else JSONObject().put("ok", true).put("action", "speak").put("queued", true)
                    }
                }
            }
            "stopSpeech" -> synchronized(PairedAutomationPolicy) {
                if (!voiceAllowed()) JSONObject().put("ok", false).put("error", "voice_consent_required")
                else JSONObject().put("ok", VoiceOutputEngine.stop()).put("action", "stopSpeech")
            }
            "voiceStatus" -> synchronized(PairedAutomationPolicy) {
                val allowed = voiceAllowed()
                if (allowed && !VoiceOutputEngine.isReady()) VoiceOutputEngine.initialize(context)
                JSONObject().put("ok", true).put("allowed", allowed)
                    .put("ready", VoiceOutputEngine.isReady()).put("error", VoiceOutputEngine.error())
            }
            "bluetoothSnapshot" -> synchronized(PairedAutomationPolicy) {
                if (!bluetoothExportAllowed()) {
                    JSONObject().put("ok", false).put("error", "bluetooth_export_consent_required")
                        .put("message", "Enable FAAR high-privilege mode and explicitly allow paired-agent Bluetooth observation export in FAAR > Settings.")
                } else {
                    val snapshot = BleSessionController.snapshot(20)
                    JSONObject().put("ok", true).put("action", "bluetoothSnapshot")
                        .put("snapshot", snapshot)
                        .put("readOnly", true)
                }
            }
            "tap" -> {
                automationBlockReason()?.let { reason ->
                    return JSONObject().put("ok", false).put("error", reason)
                        .put("message", automationBlockMessage(reason))
                }
                val x = request.optDouble("x", Double.NaN).toFloat()
                val y = request.optDouble("y", Double.NaN).toFloat()
                if (!x.isFinite() || !y.isFinite() || x < 0 || y < 0) {
                    JSONObject().put("ok", false).put("error", "invalid_coordinates")
                } else {
                    gestureResponse("tap", FaarAccessibilityService.performTapOutcome(x, y))
                }
            }
            "swipe" -> {
                if (!automationAllowed()) {
                    return JSONObject().put("ok", false).put("error", "user_consent_required")
                        .put("message", "Enable paired-client automation in FAAR device settings first.")
                }
                val x1 = request.optDouble("x1", Double.NaN).toFloat()
                val y1 = request.optDouble("y1", Double.NaN).toFloat()
                val x2 = request.optDouble("x2", Double.NaN).toFloat()
                val y2 = request.optDouble("y2", Double.NaN).toFloat()
                val duration = GestureRequestPolicy.durationMs(request.opt("durationMs"), request.has("durationMs"))
                when {
                    listOf(x1, y1, x2, y2).any { !it.isFinite() || it < 0 } ->
                        JSONObject().put("ok", false).put("error", "invalid_coordinates")
                    duration == null ->
                        JSONObject().put("ok", false).put("error", "invalid_duration")
                            .put("message", "durationMs must be an integer from 80 to 2000.")
                    else -> gestureResponse("swipe", FaarAccessibilityService.performSwipeOutcome(x1, y1, x2, y2, duration))
                }
            }
            else -> JSONObject().put("ok", false).put("error", "unsupported_action")
        }
    }

    private fun gestureResponse(action: String, outcome: GestureDispatchOutcome): JSONObject = when (outcome) {
        GestureDispatchOutcome.COMPLETED -> JSONObject().put("ok", true).put("action", action)
            .put("outcome", "completed")
        GestureDispatchOutcome.NOT_DISPATCHED -> JSONObject().put("ok", false).put("action", action)
            .put("error", "gesture_not_dispatched").put("outcome", "not_dispatched").put("retrySafe", true)
        GestureDispatchOutcome.UNKNOWN -> JSONObject().put("ok", false).put("action", action)
            .put("error", "gesture_outcome_unknown")
            .put("message", "Android may have partially or fully applied the gesture. Reconcile the screen before retrying.")
            .put("outcome", "unknown").put("retrySafe", false)
    }

    private fun masterEnabled(): Boolean =
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)

    private fun voiceAllowed(): Boolean = masterEnabled() && highPrivilegeEnabled() &&
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getBoolean("allow_paired_voice", false)

    private fun bluetoothExportAllowed(): Boolean {
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return masterEnabled() && highPrivilegeEnabled() &&
            prefs.getBoolean("allow_paired_ble_export", false)
    }

    private fun automationConsentEnabled(): Boolean =
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getBoolean("allow_paired_automation", false)

    private fun automationBlockReason(): String? {
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return PairedAutomationPolicy.blockReason(
            runtimeMasterEnabled = masterEnabled(),
            highPrivilegeEnabled = highPrivilegeEnabled(),
            consentEnabled = prefs.getBoolean("allow_paired_automation", false),
            accessibilityServiceEnabled = FaarAccessibilityService.isConnected(),
            accessibilityGesturesAvailable = FaarAccessibilityService.canPerformGestures()
        )
    }

    private fun automationAllowed(): Boolean = automationBlockReason() == null

    private fun automationBlockMessage(reason: String): String = when (reason) {
        "runtime_master_disabled" -> "Enable the FAAR runtime master switch first."
        "high_privilege_mode_required" -> "Unlock FAAR high-privilege mode first."
        "accessibility_not_enabled" -> "Enable FAAR AccessibilityService in Android Settings first."
        "accessibility_gestures_unavailable" -> "The active AccessibilityService does not expose gesture dispatch."
        else -> "Enable paired-client touch authorization in FAAR settings first."
    }

    private fun highPrivilegeEnabled(): Boolean =
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getBoolean("high_privilege_mode", false)

    private fun stopInternal() {
        running.set(false)
        try { server?.close() } catch (_: Exception) { }
        server = null
        clientSockets.toList().forEach { client ->
            try { client.close() } catch (_: Exception) { }
        }
        clientSockets.clear()
    }
}
