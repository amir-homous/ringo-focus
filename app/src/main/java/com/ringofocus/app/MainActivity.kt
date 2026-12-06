package com.ringofocus.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var taskInput: EditText
    private lateinit var durationSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(26), dp(24), dp(26), dp(24))
            setBackgroundColor(0xFF15121F.toInt())
        }
        root.addView(label("🐱  RINGO FOCUS", 16f, 0xFFB79AF8.toInt()))
        root.addView(label("One thing. Right now.", 27f, Color.WHITE).apply {
            setPadding(0, dp(22), 0, dp(8)); setTypeface(null, Typeface.BOLD)
        })
        root.addView(label("What are you focusing on?", 15f, 0xFFC2BDD0.toInt()).apply { setPadding(0, 0, 0, dp(15)) })
        taskInput = EditText(this).apply {
            setSingleLine(false); maxLines = 2
            hint = "Work, workout, reading, anything..."
            setTextColor(Color.WHITE); setHintTextColor(0xFF918AA2.toInt())
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(0xFF312B40.toInt(), 18)
            setText(intent?.getStringExtra("suggested_task") ?: getPreferences(MODE_PRIVATE).getString("last_task", ""))
        }
        root.addView(taskInput, LinearLayout.LayoutParams(-1, -2))

        root.addView(label("FOCUS DURATION", 12f, 0xFFB79AF8.toInt()).apply { setPadding(0, dp(24), 0, dp(10)) })
        val durations = arrayOf("Open focus · no deadline", "15 minutes", "25 minutes", "45 minutes", "60 minutes", "1 minute · quick timer test")
        durationSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, durations)
            setSelection(getPreferences(MODE_PRIVATE).getInt("last_duration_selection", 0))
            background = rounded(0xFF312B40.toInt(), 14)
            setPadding(dp(12), dp(7), dp(6), dp(7))
        }
        root.addView(durationSpinner, LinearLayout.LayoutParams(-1, dp(52)))

        val start = Button(this).apply {
            text = "Start focus  ▶"; isAllCaps = false; textSize = 17f
            setTextColor(Color.WHITE); background = rounded(0xFF8055E9.toInt(), 20)
            setOnClickListener { startFocus() }
        }
        root.addView(start, LinearLayout.LayoutParams(-1, dp(60)).apply { topMargin = dp(24) })
        val history = Button(this).apply {
            text = "History & progress  ↗"; isAllCaps = false; textSize = 15f
            setTextColor(Color.WHITE); background = rounded(0xFF423552.toInt(), 16)
            setOnClickListener { startActivity(Intent(this@MainActivity, HistoryActivity::class.java)) }
        }
        root.addView(history, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(12) })
        root.addView(label("Ringo stays visible above other apps. For offline activities, keep the phone nearby; audio reminders are planned for a later version.", 13f, 0xFFA9A1B9.toInt()).apply { setPadding(0, dp(23), 0, 0) })
        root.addView(label("Prototype 0.3.1 · Device-only history and timer testing", 11f, 0xFF80768F.toInt()).apply { setPadding(0, dp(15), 0, 0) })
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 12)
        }
    }

    private fun startFocus() {
        val task = taskInput.text.toString().trim()
        if (task.isBlank()) { taskInput.error = "Enter one task"; return }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Enable display over other apps for Ringo Focus, then tap Start again", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val minutes = intArrayOf(0, 15, 25, 45, 60, 1)[durationSpinner.selectedItemPosition.coerceIn(0, 5)]
        getPreferences(MODE_PRIVATE).edit().putString("last_task", task).putInt("last_duration_selection", durationSpinner.selectedItemPosition).apply()
        val intent = Intent(this, FocusOverlayService::class.java).apply {
            action = FocusOverlayService.ACTION_START
            putExtra(FocusOverlayService.EXTRA_TASK, task)
            putExtra(FocusOverlayService.EXTRA_MINUTES, minutes)
        }
        try { startForegroundService(intent) }
        catch (e: Exception) { Toast.makeText(this, "Cannot start: ${e.message}", Toast.LENGTH_LONG).show(); return }
        moveTaskToBack(true)
    }

    private fun label(s: String, size: Float, color: Int) = TextView(this).apply { text = s; textSize = size; setTextColor(color) }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
}
