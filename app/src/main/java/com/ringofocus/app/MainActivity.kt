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
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var taskInput: EditText
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(28), dp(24), dp(28), dp(24))
            setBackgroundColor(Color.rgb(21, 18, 31))
        }
        root.addView(label("R  ·  RINGO FOCUS", 16f, 0xFFB79AF8.toInt()))
        root.addView(label("One thing. Right now.", 28f, Color.WHITE).apply { setPadding(0, dp(24), 0, dp(9)); setTypeface(null, Typeface.BOLD) })
        root.addView(label("What are you focusing on?", 15f, 0xFFC2BDD0.toInt()).apply { setPadding(0,0,0,dp(18)) })
        taskInput = EditText(this).apply {
            setSingleLine(false); maxLines = 2; hint = "Finish the logo animation"
            setTextColor(Color.WHITE); setHintTextColor(0xFF918AA2.toInt())
            setPadding(dp(17), dp(14), dp(17), dp(14))
            background = rounded(0xFF312B40.toInt(), 18f)
        }
        root.addView(taskInput, LinearLayout.LayoutParams(-1, -2))
        val start = Button(this).apply {
            text = "Start focus  ▶"; isAllCaps = false; textSize = 17f
            setTextColor(Color.WHITE); background = rounded(0xFF8055E9.toInt(), 20f)
            setOnClickListener { startFocus() }
        }
        root.addView(start, LinearLayout.LayoutParams(-1, dp(60)).apply { topMargin = dp(22) })
        val hint = label("A small draggable card stays above other apps. Tap the cat to expand or collapse it.", 13f, 0xFFA9A1B9.toInt())
        hint.setPadding(0, dp(26), 0, 0)
        root.addView(hint)
        root.addView(label("Prototype 0.1 • Cat graphic is a temporary placeholder", 11f, 0xFF80768F.toInt()).apply { setPadding(0,dp(20),0,0) })
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 12)
        }
    }
    private fun startFocus() {
        val task = taskInput.text.toString().trim()
        if (task.isBlank()) { taskInput.error = "Enter one task"; return }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Allow display over other apps, then press Start again", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val action = Intent(this, FocusOverlayService::class.java).apply { putExtra(FocusOverlayService.EXTRA_TASK, task) }
        try { if (Build.VERSION.SDK_INT >= 26) startForegroundService(action) else startService(action) }
        catch (e: Exception) { Toast.makeText(this,"Cannot start overlay: ${e.message}",Toast.LENGTH_LONG).show(); return }
        moveTaskToBack(true)
    }
    private fun label(s: String, size: Float, color: Int) = TextView(this).apply { text=s; textSize=size; setTextColor(color) }
    private fun rounded(color: Int, radius: Float) = GradientDrawable().apply { setColor(color); cornerRadius=dp(radius.toInt()).toFloat() }
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
}
