package dev.feiyu.faar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        val hadMasterValue = prefs.contains("runtime_master_enabled")
        val oldMasterValue = prefs.getBoolean("runtime_master_enabled", false)

        try {
            prefs.edit().putBoolean("runtime_master_enabled", true).commit()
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
            Socket("127.0.0.1", BridgeServer.PORT).use { socket ->
                socket.soTimeout = 3_000
                val writer = socket.getOutputStream().bufferedWriter(Charsets.UTF_8)
                val reader = socket.getInputStream().bufferedReader(Charsets.UTF_8)
                writer.write(JSONObject().put("token", token).put("action", "status").put("requestId", 42).toString())
                writer.newLine()
                writer.flush()
                val accepted = JSONObject(reader.readLine())
                assertTrue(accepted.optBoolean("ok"))
                assertEquals(42, accepted.optInt("requestId"))
                assertTrue(accepted.optBoolean("commandBridge"))
            }

            BridgeServer.stop()
            assertFalse("Bridge must stop with its owning capture session", BridgeServer.isRunning())
        } finally {
            BridgeServer.stop()
            val editor = prefs.edit()
            if (hadMasterValue) editor.putBoolean("runtime_master_enabled", oldMasterValue)
            else editor.remove("runtime_master_enabled")
            editor.commit()
        }
    }
}
