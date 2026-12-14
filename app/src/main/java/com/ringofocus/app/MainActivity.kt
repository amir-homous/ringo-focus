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
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var taskInput: EditText
    private lateinit var durationSpinner: Spinner
    private lateinit var checkinSpinner: Spinner
    private lateinit var voiceCheckBox: CheckBox
    private lateinit var focusForm: LinearLayout
    private lateinit var formTitle: TextView
    private lateinit var homeScroll: ScrollView
    private var requestedTask: String? = null
    private val uiHandler = Handler(Looper.getMainLooper())
    private var activePanel: LinearLayout? = null
    private var activeInfo: TextView? = null
    private var activeProgress: ProgressBar? = null
    private var activeControl: TextView? = null
    private val liveTick = object : Runnable {
        override fun run() {
            updateActiveFocus()
            uiHandler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedTask = intent?.getStringExtra("suggested_task")
    }

    override fun onResume() {
        super.onResume()
        renderHome()
        uiHandler.removeCallbacks(liveTick)
        uiHandler.post(liveTick)
    }

    override fun onPause() {
        uiHandler.removeCallbacks(liveTick)
        super.onPause()
    }

    private fun renderHome() {
        val tasks = TaskCatalog.list(this)
        val activeTasks = tasks.filterNot { it.completed }
        val screen = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(0xFF15121F.toInt())
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 0)
        }
        homeScroll = screen
        screen.addView(root)
        setContentView(screen)
        UiInsets.apply(screen, dp(22), dp(12), dp(22), dp(18))

        val languageRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        languageRow.addView(text("🐱  RINGO FOCUS", 14f, 0xFFB79AF8.toInt(), true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val chooseLanguage = control(
            if (RingoLanguage.isPersian(this)) "English" else "فارسی",
            0xFF514268.toInt()
        ) {
            RingoLanguage.setPersian(this, !RingoLanguage.isPersian(this))
            renderHome()
        }
        languageRow.addView(chooseLanguage, LinearLayout.LayoutParams(dp(96), dp(44)))
        root.addView(languageRow)
        root.addView(text("One thing. Right now.", 27f, Color.WHITE, true).apply {
            setPadding(0, dp(14), 0, dp(5))
        })
        root.addView(text("Pick up where you left off, or begin something new.", 14f, 0xFFC9BED8.toInt(), false))

        // One active session, visible above the New Focus form. Live values are
        // read directly from the service, not mistaken for completed history.
        activePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(0xFF2C253C.toInt(), 16)
            visibility = View.GONE
        }
        activePanel?.addView(text("●  RINGO IS WITH YOU", 12f, 0xFF98E9B8.toInt(), true))
        activeInfo = text("", 15f, Color.WHITE, true).apply {
            setPadding(0, dp(9), 0, dp(9))
        }
        activePanel?.addView(activeInfo)
        activeProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            isIndeterminate = false
            progressTintList = android.content.res.ColorStateList.valueOf(0xFFAD92F5.toInt())
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(0xFF4A3E5A.toInt())
        }
        activePanel?.addView(activeProgress, LinearLayout.LayoutParams(-1, dp(5)).apply {
            bottomMargin = dp(12)
        })
        val liveButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        activeControl = control("Ⅱ Pause", 0xFF6550A0.toInt()) {
            val current = FocusOverlayService.currentFocus() ?: return@control
            startService(Intent(this, FocusOverlayService::class.java).apply {
                action = if (current.paused) FocusOverlayService.ACTION_RESUME else FocusOverlayService.ACTION_PAUSE
            })
            uiHandler.postDelayed({ updateActiveFocus() }, 100L)
        }
        liveButtons.addView(activeControl, LinearLayout.LayoutParams(0, dp(48), 1f))
        liveButtons.addView(control("✓ Finish", 0xFF514268.toInt()) {
            if (FocusOverlayService.currentFocus() != null) {
                startService(Intent(this, FocusOverlayService::class.java).apply {
                    action = FocusOverlayService.ACTION_STOP
                })
                uiHandler.postDelayed({ updateActiveFocus() }, 100L)
            }
        }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(10) })
        activePanel?.addView(liveButtons)
        root.addView(activePanel, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(18); bottomMargin = dp(9)
        })
        updateActiveFocus()

        val newFocus = control("+  New Focus", 0xFF8055E9.toInt()) { showForm("") }
        root.addView(newFocus, LinearLayout.LayoutParams(-1, dp(56)).apply {
            topMargin = dp(20); bottomMargin = dp(12)
        })

        focusForm = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = rounded(0xFF2C253C.toInt(), 18)
        }
        formTitle = text("NEW FOCUS SESSION", 12f, 0xFFC7B6E9.toInt(), true)
        focusForm.addView(formTitle)
        taskInput = EditText(this).apply {
            setSingleLine(false)
            maxLines = 3
            hint = RingoLanguage.tr(this@MainActivity, "Work, workout, reading, anything...")
            RingoTypography.apply(this, this@MainActivity, false)
            minHeight = dp(50)
            setTextColor(Color.WHITE)
            setHintTextColor(0xFFA9A0B7.toInt())
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(0xFF423651.toInt(), 12)
        }
        focusForm.addView(taskInput, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        focusForm.addView(text("DURATION", 12f, 0xFFC7B6E9.toInt(), true).apply {
            setPadding(0, dp(14), 0, dp(7))
        })
        val durations = arrayOf(
            "Open focus · no deadline", "15 minutes", "25 minutes",
            "45 minutes", "60 minutes", "1 minute · quick timer test"
        ).map { RingoLanguage.tr(this, it) }.toTypedArray()
        durationSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, durations)
            setSelection(getPreferences(MODE_PRIVATE).getInt("last_duration_selection", 0).coerceIn(0, 5))
            background = rounded(0xFF423651.toInt(), 12)
            setPadding(dp(12), dp(7), dp(8), dp(7))
        }
        focusForm.addView(durationSpinner, LinearLayout.LayoutParams(-1, dp(54)))
        focusForm.addView(text("RINGO CHECK-INS", 12f, 0xFFC7B6E9.toInt(), true).apply {
            setPadding(0, dp(14), 0, dp(7))
        })
        val checkins = arrayOf(
            "Quiet · no check-ins",
            "Gentle · every 10 focused minutes",
            "Supportive · every 5 focused minutes"
        ).map { RingoLanguage.tr(this, it) }.toTypedArray()
        checkinSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, checkins)
            setSelection(getPreferences(MODE_PRIVATE).getInt("last_checkin_selection", 0).coerceIn(0, 2))
            background = rounded(0xFF423651.toInt(), 12)
            setPadding(dp(12), dp(7), dp(8), dp(7))
        }
        focusForm.addView(checkinSpinner, LinearLayout.LayoutParams(-1, dp(54)))
        focusForm.addView(text("Optional, on-screen only. Ringo gently asks if you're still with your focus.", 12f,
            0xFFB8ADCA.toInt(), false).apply { setPadding(0, dp(7), 0, 0) })
        voiceCheckBox = CheckBox(this).apply {
            text = RingoLanguage.tr(this@MainActivity, "Speak check-ins aloud (optional)")
            textSize = 14f
            setTextColor(0xFFE0D4F4.toInt())
            RingoTypography.apply(this, this@MainActivity, false)
            isChecked = getPreferences(MODE_PRIVATE).getBoolean("voice_cues_enabled", false)
        }
        focusForm.addView(voiceCheckBox, LinearLayout.LayoutParams(-1, dp(54)).apply {
            topMargin = dp(12)
        })
        focusForm.addView(text(
            "Uses Android voice. Silent by default; won't speak during calls, silent mode or media playback.",
            12f, 0xFFB8ADCA.toInt(), false
        ).apply { setPadding(0, dp(1), 0, dp(7)) })
        focusForm.addView(control("▶  Start Focus", 0xFF8055E9.toInt()) { startFocus() },
            LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(16) })
        root.addView(focusForm, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(20) })

        val initialTask = requestedTask ?: if (tasks.isEmpty()) {
            getPreferences(MODE_PRIVATE).getString("last_task", "").orEmpty()
        } else null
        focusForm.visibility = if (initialTask != null) View.VISIBLE else View.GONE
        if (initialTask != null) {
            taskInput.setText(initialTask)
            formTitle.text = RingoLanguage.tr(this, if (initialTask.isBlank()) "NEW FOCUS SESSION" else "FOCUS ON THIS TASK AGAIN")
        }
        requestedTask = null

        root.addView(text("CONTINUE WHERE YOU LEFT OFF", 12f, 0xFFB79AF8.toInt(), true).apply {
            setPadding(0, dp(8), 0, dp(12))
        })
        if (activeTasks.isEmpty()) {
            root.addView(text("No unfinished tasks yet. Start one above.", 14f, 0xFFC1B6D0.toInt(), false).apply {
                setPadding(0, 0, 0, dp(16))
            })
        } else {
            activeTasks.take(8).forEach { task ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(15), dp(15), dp(15), dp(15))
                    background = rounded(0xFF2C253C.toInt(), 16)
                }
                card.addView(text(task.title, 16f, Color.WHITE, true).apply { maxLines = 3 })
                card.addView(text(
                    if (RingoLanguage.isPersian(this)) "${RingoLanguage.digits(task.sessions.size.toString())} جلسه تمرکز · ${RingoLanguage.duration(this, task.focusedMs)}" else "${task.sessions.size} focus ${if (task.sessions.size == 1) "session" else "sessions"} · ${TaskCatalog.duration(task.focusedMs)}",
                    12f, 0xFFC4B7D4.toInt(), false
                ).apply { setPadding(0, dp(6), 0, dp(12)) })
                val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                actions.addView(control("▶ Continue", 0xFF6550A0.toInt()) { showForm(task.title) },
                    LinearLayout.LayoutParams(0, dp(48), 1f))
                actions.addView(control("✓ Mark done", 0xFF4A3E5A.toInt()) {
                    TaskCatalog.setCompleted(this, task.key, true)
                    renderHome()
                }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(10) })
                card.addView(actions)
                root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
            }
        }

        root.addView(control("Journey · History & completed tasks", 0xFF423552.toInt()) {
            startActivity(Intent(this, HistoryActivity::class.java))
        }, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(9) })
        val version = packageManager.getPackageInfo(packageName, 0).versionName ?: "alpha"
        val footer = if (RingoLanguage.isPersian(this)) "نسخه آزمایشی ${RingoLanguage.digits(version)} · رینگو کنارته"
            else "Prototype $version · Ringo is with you"
        root.addView(text(footer, 11f, 0xFF9286A5.toInt(), false).apply {
            setPadding(0, dp(18), 0, dp(8))
        })

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 12)
        }
    }

    private fun updateActiveFocus() {
        val current = FocusOverlayService.currentFocus()
        activePanel?.visibility = if (current == null) View.GONE else View.VISIBLE
        if (current == null) return
        val seconds = current.elapsedMs / 1000
        val elapsed = "%02d:%02d".format(seconds / 60, seconds % 60)
        val timing = if (current.targetMs > 0) {
            val planned = current.targetMs / 1000
            val target = "%02d:%02d".format(planned / 60, planned % 60)
            RingoLanguage.clock(this, elapsed, target)
        } else RingoLanguage.clock(this, elapsed) + " · ${RingoLanguage.tr(this, "Open focus")}"
        val state = when {
            current.paused -> "Paused"
            current.goalReached -> "Goal reached"
            current.waitingForCheckin -> "Checking in"
            else -> "In focus"
        }
        activeInfo?.text = "${current.task}\n${RingoLanguage.tr(this, state)} · $timing"
        activeControl?.text = RingoLanguage.tr(this, if (current.paused) "▶ Resume" else "Ⅱ Pause")
        activeProgress?.visibility = if (current.targetMs > 0) View.VISIBLE else View.GONE
        activeProgress?.progress = if (current.targetMs > 0) {
            (current.elapsedMs.coerceAtMost(current.targetMs) * 1000L / current.targetMs)
                .toInt().coerceIn(0, 1000)
        } else 0
    }

    private fun showForm(task: String) {
        focusForm.visibility = View.VISIBLE
        formTitle.text = RingoLanguage.tr(this, if (task.isBlank()) "NEW FOCUS SESSION" else "FOCUS ON THIS TASK AGAIN")
        taskInput.setText(task)
        // The form is above the task cards. Without scrolling, tapping Continue looks broken.
        // Scroll to the form on both fresh and previously expanded Home states.
        homeScroll.post {
            val location = IntArray(2)
            focusForm.getLocationOnScreen(location)
            val scrollLocation = IntArray(2)
            homeScroll.getLocationOnScreen(scrollLocation)
            val delta = location[1] - scrollLocation[1]
            homeScroll.smoothScrollBy(0, delta - dp(12))
        }
    }

    private fun startFocus() {
        if (FocusOverlayService.currentFocus() != null) {
            Toast.makeText(this, RingoLanguage.tr(this, "Finish the current focus before starting another."), Toast.LENGTH_LONG).show()
            return
        }
        val task = taskInput.text.toString().trim()
        if (task.isBlank()) { taskInput.error = RingoLanguage.tr(this, "Enter one task"); return }
        getPreferences(MODE_PRIVATE).edit()
            .putString("last_task", task)
            .putInt("last_duration_selection", durationSpinner.selectedItemPosition)
            .putInt("last_checkin_selection", checkinSpinner.selectedItemPosition)
            .putBoolean("voice_cues_enabled", voiceCheckBox.isChecked)
            .apply()
        if (!Settings.canDrawOverlays(this)) {
            requestedTask = task
            Toast.makeText(this, RingoLanguage.tr(this, "Allow display over other apps for Ringo Focus, then tap Start again"), Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val minutes = intArrayOf(0, 15, 25, 45, 60, 1)[durationSpinner.selectedItemPosition.coerceIn(0, 5)]
        val start = Intent(this, FocusOverlayService::class.java).apply {
            action = FocusOverlayService.ACTION_START
            putExtra(FocusOverlayService.EXTRA_TASK, task)
            putExtra(FocusOverlayService.EXTRA_MINUTES, minutes)
            putExtra(FocusOverlayService.EXTRA_CHECKIN_MINUTES, intArrayOf(0, 10, 5)[checkinSpinner.selectedItemPosition.coerceIn(0, 2)])
            putExtra(FocusOverlayService.EXTRA_VOICE_CUES, voiceCheckBox.isChecked)
        }
        try { startForegroundService(start) } catch (e: Exception) {
            Toast.makeText(this, "Cannot start: ${e.message}", Toast.LENGTH_LONG).show()
            return
        }
        moveTaskToBack(true)
    }

    private fun text(s: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = RingoLanguage.tr(this@MainActivity, s); textSize = size; setTextColor(color)
            RingoTypography.apply(this, this@MainActivity, bold)
        }

    private fun control(s: String, color: Int, action: () -> Unit): TextView =
        text(s, 14f, Color.WHITE, true).apply {
            RingoTypography.apply(this, this@MainActivity, true, button = true)
            setPadding(dp(12), 0, dp(12), 0)
            background = rounded(color, 13)
            setOnClickListener { action() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
