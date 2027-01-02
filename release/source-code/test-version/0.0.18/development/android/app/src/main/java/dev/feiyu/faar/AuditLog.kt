package dev.feiyu.faar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Local, bounded activity trail. Prompts, speech text, coordinates and credentials are never stored. */
object AuditLog {
    private const val PREFS = "faar_activity_log"
    private const val KEY_EVENTS = "events"
    private const val MAX_EVENTS = 100

    @Synchronized
    fun record(context: Context, actor: String, action: String, result: String, detail: String = "", durable: Boolean = false): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = try { JSONArray(prefs.getString(KEY_EVENTS, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        val next = JSONArray()
        val start = (old.length() - MAX_EVENTS + 1).coerceAtLeast(0)
        for (i in start until old.length()) next.put(old.optJSONObject(i) ?: JSONObject())
        next.put(JSONObject()
            .put("time", System.currentTimeMillis())
            .put("actor", actor.take(60))
            .put("action", action.take(60))
            .put("result", result.take(40))
            .put("detail", detail.take(120)))
        val editor = prefs.edit().putString(KEY_EVENTS, next.toString())
        val saved = if (durable) editor.commit() else { editor.apply(); true }
        if (saved) {
            val level = when {
                result.contains("FAIL", true) || result.contains("ERROR", true) -> "ERROR"
                result.contains("WARN", true) || result.contains("BLOCK", true) || result.contains("UNKNOWN", true) -> "WARN"
                else -> "INFO"
            }
            DeviceDiagnostics.record(context, level, actor, listOf(action, result, detail).filter { it.isNotBlank() }.joinToString(" · "))
        }
        return saved
    }

    fun read(context: Context): JSONArray {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return try { JSONArray(prefs.getString(KEY_EVENTS, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
    }

    /**
     * A control operation recorded as IN_FLIGHT before dispatch may have reached
     * Android before the process died. Convert only unresolved plan markers to
     * UNKNOWN_OUTCOME; never replay them automatically.
     */
    @Synchronized
    fun reconcileInFlight(context: Context) {
        val latest = linkedMapOf<String, String>()
        val events = read(context)
        for (index in 0 until events.length()) {
            val event = events.optJSONObject(index) ?: continue
            if (event.optString("actor") != "本机 AI") continue
            val action = event.optString("action")
            if (action.startsWith("plan:")) latest[action] = event.optString("result")
        }
        latest.filterValues { it == "IN_FLIGHT" }.keys.forEach { action ->
            record(
                context, "本机 AI", action, "UNKNOWN_OUTCOME",
                "上次进程中断；操作可能已执行，需先核实状态，禁止自动重放。",
                durable = true
            )
        }
    }

    fun clear(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_EVENTS).apply()
    }
}
