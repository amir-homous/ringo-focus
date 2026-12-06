package com.ringofocus.app

import android.content.Context
import org.json.JSONObject
import java.util.Locale

/** Lightweight task projection over completed sessions; older session records remain unchanged. */
object TaskCatalog {
    data class Task(
        val key: String,
        val title: String,
        val sessions: List<JSONObject>,
        val focusedMs: Long,
        val completed: Boolean
    )

    fun key(title: String): String =
        title.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

    fun list(context: Context): List<Task> {
        val records = SessionStore.all(context)
        return records.groupBy { key(it.optString("task")) }
            .filterKeys { it.isNotBlank() }
            .map { (key, sessions) ->
                Task(
                    key = key,
                    title = sessions.first().optString("task"),
                    sessions = sessions,
                    focusedMs = sessions.sumOf { it.optLong("focusedMs", 0L) },
                    completed = isCompleted(context, key)
                )
            }
            .sortedByDescending { it.sessions.firstOrNull()?.optLong("endedAt") ?: 0L }
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences("ringo_task_states_v1", Context.MODE_PRIVATE)

    fun isCompleted(context: Context, key: String): Boolean =
        prefs(context).getBoolean("done_" + key, false)

    fun setCompleted(context: Context, key: String, completed: Boolean) {
        prefs(context).edit().putBoolean("done_" + key, completed).apply()
    }

    fun duration(ms: Long): String {
        val seconds = ms.coerceAtLeast(0L) / 1_000L
        return when {
            seconds < 60 -> "${seconds}s"
            seconds < 3_600 -> "${seconds / 60}m ${seconds % 60}s"
            else -> "${seconds / 3_600}h ${(seconds % 3_600) / 60}m"
        }
    }
}
