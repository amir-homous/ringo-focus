package com.ringofocus.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Portable, user-initiated offline backup. Includes personally entered task titles.
 * No cloud upload or automatic sharing.
 */
object BackupCodec {
    const val SCHEMA = 1
    const val MAX_BYTES = 2 * 1024 * 1024

    data class Preview(val records: List<JSONObject>, val taskStates: Map<String, Boolean>) {
        val count: Int get() = records.size
    }

    fun export(context: Context): String {
        val sessions = JSONArray()
        SessionStore.forBackup(context).forEach { sessions.put(it) }
        val taskStates = JSONObject()
        val prefs = context.getSharedPreferences("ringo_task_states_v1", Context.MODE_PRIVATE)
        prefs.all.forEach { (key, value) ->
            if (key.startsWith("done_") && value is Boolean) taskStates.put(key, value)
        }
        return JSONObject().apply {
            put("format", "ringo-focus-backup")
            put("schema", SCHEMA)
            put("exportedAt", System.currentTimeMillis())
            put("sessions", sessions)
            put("taskStates", taskStates)
        }.toString(2)
    }

    fun validate(raw: String): Preview {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "Backup file is too large" }
        val root = JSONObject(raw)
        require(root.optString("format") == "ringo-focus-backup" && root.optInt("schema") == SCHEMA) {
            "Not a supported Ringo Focus backup"
        }
        val array = root.optJSONArray("sessions") ?: error("Missing sessions array")
        require(array.length() <= 500) { "Too many sessions in backup" }
        val ids = HashSet<String>()
        val records = mutableListOf<JSONObject>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: error("Invalid session at entry ${i + 1}")
            val id = item.optString("id")
            val title = item.optString("task")
            require(id.length in 1..128 && title.isNotBlank() && title.length <= 2048) {
                "Invalid task or session ID"
            }
            require(ids.add(id)) { "Duplicate session ID in backup" }
            val start = item.optLong("startedAt", -1)
            val end = item.optLong("endedAt", -1)
            val focus = item.optLong("focusedMs", -1)
            val pause = item.optLong("breakMs", -1)
            val target = item.optInt("targetMinutes", -1)
            require(start > 0 && end >= start && focus >= 0 && pause >= 0 && target >= 0) {
                "Invalid session durations or dates"
            }
            require(focus <= (end - start) + 60_000L && pause <= (end - start) + 60_000L) {
                "Invalid session timing"
            }
            require(item.optString("result", "unrated") in listOf("unrated", "completed", "progress", "stopped")) {
                "Invalid session outcome"
            }
            records.add(JSONObject(item.toString()))
        }

        val stateObj = root.optJSONObject("taskStates") ?: JSONObject()
        require(stateObj.length() <= 500) { "Too many task states" }
        val states = mutableMapOf<String, Boolean>()
        val keys = stateObj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            require(key.startsWith("done_") && key.length <= 2048) { "Invalid task state key" }
            require(stateObj.opt(key) is Boolean) { "Invalid task state value" }
            states[key] = stateObj.getBoolean(key)
        }
        return Preview(records, states)
    }

    fun restore(context: Context, preview: Preview): Int {
        val added = SessionStore.merge(context, preview.records)
        val prefs = context.getSharedPreferences("ringo_task_states_v1", Context.MODE_PRIVATE)
        val edits = prefs.edit()
        // Existing local task status wins; never silently overwrite it.
        preview.taskStates.forEach { (key, value) ->
            if (!prefs.contains(key)) edits.putBoolean(key, value)
        }
        check(edits.commit()) { "Could not save task states" }
        return added
    }
}
