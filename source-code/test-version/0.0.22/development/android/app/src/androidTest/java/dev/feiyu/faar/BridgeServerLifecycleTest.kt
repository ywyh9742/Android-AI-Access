package dev.feiyu.faar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.net.Socket

@RunWith(AndroidJUnit4::class)
class BridgeServerLifecycleTest {
    @Test
    fun commandBridgeAuthenticatesClientsAndStopsCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val keys = listOf("runtime_master_enabled", "high_privilege_mode", "allow_paired_voice")
        val existed = keys.associateWith { prefs.contains(it) }
        val oldValues = keys.associateWith { prefs.getBoolean(it, false) }

        try {
            prefs.edit()
                .putBoolean("runtime_master_enabled", true)
                .putBoolean("high_privilege_mode", false)
                .putBoolean("allow_paired_voice", false)
                .commit()
            BridgeServer.start(context)
            assertTrue("Bridge should start", BridgeServer.isRunning())

            Socket("127.0.0.1", BridgeServer.PORT).use { socket ->
                socket.soTimeout = 3_000
                val writer = socket.getOutputStream().bufferedWriter(Charsets.UTF_8)
                val reader = socket.getInputStream().bufferedReader(Charsets.UTF_8)
                writer.write(JSONObject().put("token", "invalid-token").put("action", "status").toString())
                writer.newLine()
                writer.flush()
                val denied = JSONObject(reader.readLine())
                assertFalse(denied.optBoolean("ok"))
                assertEquals("unauthorized", denied.optString("error"))
            }

            val token = PairingStore.token(context)
            val activeSocket = Socket("127.0.0.1", BridgeServer.PORT)
            try {
                activeSocket.soTimeout = 3_000
                val writer = activeSocket.getOutputStream().bufferedWriter(Charsets.UTF_8)
                val reader = activeSocket.getInputStream().bufferedReader(Charsets.UTF_8)
                writer.write(JSONObject().put("token", token).put("action", "status").put("requestId", 42).toString())
                writer.newLine()
                writer.flush()
                val accepted = JSONObject(reader.readLine())
                assertTrue(accepted.optBoolean("ok"))
                assertEquals(42, accepted.optInt("requestId"))
                assertTrue(accepted.optBoolean("commandBridge"))
                assertFalse("The command bridge can run without a projection session",
                    accepted.optBoolean("video"))
                assertTrue("Status must distinguish Android's enabled accessibility component",
                    accepted.has("accessibilityEnabledInSettings"))
                assertTrue("Status must report live accessibility binding",
                    accepted.has("accessibilityConnected"))
                assertTrue("Status must expose the latest projection stop reason",
                    accepted.has("projectionLastStopReason"))
                assertTrue("Status must expose the latest projection error detail",
                    accepted.has("projectionLastError"))

                // Leave the authenticated connection open: an explicit runtime-owner stop
                // must close both the listener and already accepted client sockets.
                BridgeServer.stop()
                assertNull("Active command clients must be disconnected on stop", reader.readLine())
            } finally {
                try { activeSocket.close() } catch (_: Exception) { }
            }
            assertFalse("Bridge must stop when its runtime owner explicitly stops it", BridgeServer.isRunning())
        } finally {
            BridgeServer.stop()
            val editor = prefs.edit()
            keys.forEach { key ->
                if (existed[key] == true) editor.putBoolean(key, oldValues[key] == true)
                else editor.remove(key)
            }
            editor.commit()
        }
    }
}
