package com.ringofocus.app

import android.app.Activity
import android.app.job.*
import android.content.ComponentName
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.text.InputType
import android.util.Base64
import android.widget.*
import java.net.URL
import java.security.KeyStore
import java.util.concurrent.Executors
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.net.ssl.HttpsURLConnection
import org.json.JSONObject

class OnlineSendJob : JobService() {
    @Volatile private var current: JobParameters? = null
    override fun onStartJob(params: JobParameters): Boolean {
        current = params
        LabPush.worker.execute {
            val retry = LabPush.send(applicationContext) { current === params }
            if (current === params) jobFinished(params, retry)
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean {
        if (current === params) current = null
        return true
    }
}

internal object LabPush {
    val worker = Executors.newSingleThreadExecutor()
    private const val ALIAS = "ringo.online.lab.1"
    private const val JOB = 153
    private fun prefs(c: Context) = c.getSharedPreferences(ALIAS, Context.MODE_PRIVATE)
    private fun queue(c: Context) = c.getSharedPreferences("rf.pending.1", Context.MODE_PRIVATE)
    private fun scheduler(c: Context) = c.getSystemService(JobScheduler::class.java)!!
    private fun schedule(c: Context) {
        try {
            val job = JobInfo.Builder(JOB, ComponentName(c, OnlineSendJob::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .setBackoffCriteria(30000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL).build()
            check(scheduler(c).schedule(job) == JobScheduler.RESULT_SUCCESS)
        } catch (_: Exception) {
            prefs(c).edit().putString("status", "Queue saved · tap Sync now").apply()
        }
    }

    private fun secret(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance("AES", "AndroidKeyStore")
        gen.init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        return gen.generateKey()
    }

    private fun seal(token: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secret())
        val iv = cipher.iv
        require(iv.size == 12)
        return Base64.encodeToString(iv + cipher.doFinal(token.toByteArray()), Base64.NO_WRAP)
    }

    private fun open(box: String): String {
        val bytes = Base64.decode(box, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secret(), GCMParameterSpec(128, bytes.copyOfRange(0,12)))
        return String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8)
    }

    fun enqueue(c: Context, record: JSONObject) {
        val ctx = c.applicationContext
        if (!prefs(ctx).getBoolean("enabled",false)) return
        if (!queue(ctx).edit().putString(record.getString("id"),record.toString()).commit()) {
            prefs(ctx).edit().putString("status","Queue write failed").apply()
            return
        }
        schedule(ctx)
        worker.execute { send(ctx) }
    }

    fun send(c: Context, active: () -> Boolean = { true }): Boolean {
        val p = prefs(c)
        val q = queue(c)
        if (!p.getBoolean("enabled",false) || !active()) return false
        val box = p.getString("box",null) ?: return false
        val token = try { open(box) } catch (_: Exception) {
            p.edit().putString("status","Key unavailable").apply()
            return false
        }
        var blocked = false
        try {
            for ((id, value) in q.all) {
                if (!active() || !p.getBoolean("enabled",false) || p.getString("box",null) != box) return false
                val body = JSONObject().put("schema",1).put("session",JSONObject(value as String))
                    .toString().toByteArray(Charsets.UTF_8)
                val conn = URL("https://sync.homous.ir/v1/sessions").openConnection() as HttpsURLConnection
                try {
                    conn.instanceFollowRedirects = false
                    conn.connectTimeout = 8000
                    conn.readTimeout = 8000
                    conn.requestMethod = "POST"
                    conn.doOutput = true
                    conn.setFixedLengthStreamingMode(body.size)
                    conn.setRequestProperty("Content-Type","application/json")
                    conn.setRequestProperty("Authorization","Bearer $token")
                    conn.outputStream.use { it.write(body) }
                    val code = conn.responseCode
                    if (code != 200 && code != 201) {
                        p.edit().putString("status","HTTP $code · retained").apply()
                        if (code == 408 || code == 429 || code >= 500) return true
                        if (code == 401 || code == 403) return false
                        blocked = true
                        continue
                    }
                    val reply = conn.inputStream.bufferedReader().use { reader ->
                        val text = StringBuilder()
                        while (text.length < 2048) {
                            val ch = reader.read()
                            if (ch < 0) break
                            text.append(ch.toChar())
                        }
                        check(text.length < 2048)
                        JSONObject(text.toString())
                    }
                    check(reply.getString("id")==id && reply.getString("status") in listOf("created","existing"))
                    check(q.edit().remove(id).commit())
                    p.edit().putLong("last", System.currentTimeMillis()).apply()
                } finally { conn.disconnect() }
            }
            if (!blocked) p.edit().putString("status","Enabled").apply()
            return false
        } catch (_: Exception) {
            p.edit().putString("status","Send failed · pending").apply()
            return true
        }
    }

    fun panel(a: Activity, root: LinearLayout) {
        val c = a.applicationContext
        val p = prefs(c)
        val status = TextView(a).apply { setTextColor(android.graphics.Color.WHITE) }
        val field = EditText(a).apply {
            hint = "Private device key"
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.LTGRAY)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            isSaveEnabled = false
            importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO
        }
        fun refresh() {
            val last = p.getLong("last",0L)
            val stamp = if (last == 0L) "never" else java.text.DateFormat.getDateTimeInstance().format(java.util.Date(last))
            val mode = if (p.getBoolean("enabled",false)) p.getString("status","Enabled") else "Paused"
            status.text = "Ringo Online Lab · $mode\nPending: ${queue(c).all.size} · Last ACK: $stamp\nEnable to send new completed sessions, titles and times to sync.homous.ir. Test data only. No history upload."
        }
        root.addView(status)
        root.addView(field)
        root.addView(Button(a).apply {
            text = "Enable / Sync now"
            setOnClickListener {
                val value = field.text.toString().trim()
                if (value.isNotEmpty() || !p.contains("box")) {
                    if (!value.matches(Regex("rf1_[A-Za-z0-9_-]{43}"))) {
                        field.error = "Enter device key"
                        return@setOnClickListener
                    }
                    try {
                        if (queue(c).all.isNotEmpty() && open(p.getString("box","")!!) != value) {
                            field.error = "Pending sessions belong to the previous key"
                            return@setOnClickListener
                        }
                        check(p.edit().putString("box",seal(value)).commit())
                    } catch (_: Exception) {
                        field.error = "Cannot save key"
                        return@setOnClickListener
                    }
                    field.text.clear()
                }
                p.edit().putBoolean("enabled",true).putString("status","Enabled").apply()
                refresh()
                schedule(c)
                worker.execute { send(c); a.runOnUiThread { refresh() } }
            }
        })
        root.addView(Button(a).apply {
            text = "Pause · keep key and pending"
            setOnClickListener {
                p.edit().putBoolean("enabled",false).apply()
                scheduler(c).cancel(JOB)
                field.text.clear()
                refresh()
            }
        })
        refresh()
    }
}
