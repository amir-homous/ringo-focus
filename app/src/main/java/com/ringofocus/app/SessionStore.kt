package com.ringofocus.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Device-local session journal, deliberately no account, network or tracking SDK. */
object SessionStore {
    private const val PREFS = "ringo_sessions_v1"
    private const val KEY = "sessions"

    fun all(context: Context): List<JSONObject> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { array.optJSONObject(it) }.asReversed()
        } catch (_: Exception) { emptyList() }
    }

    fun forBackup(context: Context): List<JSONObject> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        return (0 until array.length()).map { array.getJSONObject(it) }.asReversed()
    }

    private fun write(context: Context, items: List<JSONObject>) {
        val array = JSONArray()
        items.asReversed().forEach { array.put(it) }
        // commit synchronously so Finish survives process death immediately afterwards.
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).commit()
    }

    fun add(context: Context, task: String, startedAt: Long, endedAt: Long, focusMs: Long, targetMinutes: Int,
        checkinsConfirmed: Int = 0, distractionsNoticed: Int = 0, returnsToFocus: Int = 0): String {
        val id = UUID.randomUUID().toString()
        val record = JSONObject().apply {
            put("id", id)
            put("task", task)
            put("startedAt", startedAt)
            put("endedAt", endedAt)
            put("focusedMs", focusMs.coerceAtLeast(0L))
            put("breakMs", (endedAt - startedAt - focusMs).coerceAtLeast(0L))
            put("targetMinutes", targetMinutes)
            put("result", "unrated")
            put("checkinsConfirmed", checkinsConfirmed.coerceAtLeast(0))
            put("distractionsNoticed", distractionsNoticed.coerceAtLeast(0))
            put("returnsToFocus", returnsToFocus.coerceAtLeast(0))
        }
        write(context, listOf(record) + all(context).take(499))
        if (context.packageName == "com.ringofocus.app.lab.online") LabPush.enqueue(context, record)
        return id
    }

    /**
     * Merge validated backup sessions by stable session ID without deleting current records.
     * Keep the same 500-session retention limit as normal inserts.
     * Returns number of newly imported sessions.
     */
    fun merge(context: Context, incoming: List<JSONObject>): Int {
        val existing = all(context)
        val seen = existing.map { it.optString("id") }.toMutableSet()
        val additions = incoming.filter { record ->
            val id = record.optString("id")
            id.isNotBlank() && seen.add(id)
        }
        val ordered = (existing + additions)
            .sortedByDescending { it.optLong("endedAt", 0L) }
            .take(500)
        write(context, ordered)
        return additions.size
    }

    fun setResult(context: Context, id: String, result: String) {
        if (result !in listOf("completed", "progress", "stopped")) return
        val items = all(context)
        items.find { it.optString("id") == id }?.put("result", result)
        write(context, items)
    }

    fun delete(context: Context, id: String) = write(context, all(context).filterNot { it.optString("id") == id })

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).commit()
    }
}
