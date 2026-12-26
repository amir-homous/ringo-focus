package com.ringofocus.app

import android.app.Activity
import android.content.Context
import android.text.InputType
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL
import java.util.concurrent.Executors

/** Debug pilot. Only sessions finished while enabled. No stored credentials. */
internal object LabPush {
    private val worker = Executors.newSingleThreadExecutor()
    @Volatile private var key = ""
    @Volatile private var state = "Disconnected"
    private fun queue(c: Context) = c.getSharedPreferences("lab_pending", Context.MODE_PRIVATE)

    fun enqueue(c: Context, record: JSONObject) {
        if (key.isEmpty()) return
        val context = c.applicationContext
        val data = record.toString()
        val id = record.getString("id")
        worker.execute {
            if (queue(context).edit().putString(id, data).commit()) send(context)
            else state = "Queue write failed"
        }
    }

    private fun send(c: Context) {
        val token = key
        if (token.isEmpty()) return
        state = "Sending"
        try {
            val prefs = queue(c)
            for ((id, raw) in prefs.all) {
                if (token != key) return
                val body = JSONObject().put("format", "ringo-focus-backup").put("schema", 1)
                    .put("sessions", JSONArray().put(JSONObject(raw as String)))
                    .toString().toByteArray(Charsets.UTF_8)
                val conn = URL("http://127.0.0.1:4891/api/ringo/v1/sessions")
                    .openConnection(Proxy.NO_PROXY) as HttpURLConnection
                try {
                    conn.instanceFollowRedirects = false
                    conn.connectTimeout = 4000
                    conn.readTimeout = 5000
                    conn.requestMethod = "POST"
                    conn.doOutput = true
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.setRequestProperty("Authorization", "Bearer $token")
                    conn.outputStream.use { it.write(body) }
                    val code = conn.responseCode
                    if (code != 200 && code != 201) {
                        state = "HTTP $code - retained"
                        return
                    }
                    val reply = conn.inputStream.bufferedReader().use { reader ->
                        val text = StringBuilder()
                        while (text.length < 2048) {
                            val ch = reader.read()
                            if (ch < 0) break
                            text.append(ch.toChar())
                        }
                        JSONObject(text.toString())
                    }
                    check(reply.getString("id") == id)
                    check(reply.getString("status") in listOf("created", "existing"))
                    check(prefs.edit().remove(id).commit())
                    c.getSharedPreferences("lab_meta", Context.MODE_PRIVATE).edit()
                        .putLong("last", System.currentTimeMillis()).apply()
                } finally { conn.disconnect() }
            }
            state = "Ready"
        } catch (_: Exception) { state = "Send failed - retry with Sync now" }
    }

    fun panel(a: Activity, root: LinearLayout) {
        val c = a.applicationContext
        val status = TextView(a).apply { setTextColor(android.graphics.Color.WHITE) }
        val field = EditText(a).apply {
            hint = "Temporary Windows Lab key"
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.LTGRAY)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            isSaveEnabled = false
        }
        fun refresh() {
            val last = c.getSharedPreferences("lab_meta", Context.MODE_PRIVATE).getLong("last", 0L)
            val stamp = if (last == 0L) "never" else java.text.DateFormat.getDateTimeInstance().format(java.util.Date(last))
            val mode = if (key.isEmpty()) "Disconnected" else state
            status.text = "HQ Lab · USB · $mode\nPending: ${queue(c).all.size} · Last ACK: $stamp\nNew finishes only. Test data only. Reconnect after app restart."
        }
        root.addView(status)
        root.addView(field)
        root.addView(Button(a).apply {
            text = "Enable / Sync now"
            setOnClickListener {
                val value = field.text.toString().trim()
                if (value.isNotEmpty() || key.isEmpty()) {
                    if (!value.matches(Regex("[0-9a-f]{32}"))) {
                        field.error = "Enter 32 lowercase hex characters"
                        return@setOnClickListener
                    }
                    key = value
                    field.text.clear()
                }
                state = "Ready"
                refresh()
                worker.execute { send(c); a.runOnUiThread { refresh() } }
            }
        })
        root.addView(Button(a).apply {
            text = "Disconnect · keep pending"
            setOnClickListener { key = ""; field.text.clear(); refresh() }
        })
        refresh()
    }
}
