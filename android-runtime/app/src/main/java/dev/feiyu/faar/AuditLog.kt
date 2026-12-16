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
    fun record(context: Context, actor: String, action: String, result: String, detail: String = "") {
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
        prefs.edit().putString(KEY_EVENTS, next.toString()).apply()
    }

    fun read(context: Context): JSONArray {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return try { JSONArray(prefs.getString(KEY_EVENTS, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
    }

    fun clear(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_EVENTS).apply()
    }
}
