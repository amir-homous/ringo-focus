package com.ringofocus.app

import android.animation.ValueAnimator
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.content.res.ColorStateList
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.view.*
import android.widget.*
import kotlin.math.max

class FocusOverlayService : Service() {
    companion object {
        const val ACTION_START = "com.ringofocus.app.START"
        const val ACTION_STOP = "com.ringofocus.app.STOP"
        const val ACTION_PAUSE = "com.ringofocus.app.PAUSE"
        const val ACTION_RESUME = "com.ringofocus.app.RESUME"
        const val EXTRA_TASK = "task"
        const val EXTRA_MINUTES = "minutes"
        const val EXTRA_CHECKIN_MINUTES = "checkin_minutes"
        const val EXTRA_VOICE_CUES = "voice_cues"
        private const val CHANNEL_ID = "focus_active"
        private const val NOTIFICATION_ID = 21

        data class LiveFocus(
            val task: String,
            val elapsedMs: Long,
            val targetMs: Long,
            val paused: Boolean,
            val waitingForCheckin: Boolean,
            val goalReached: Boolean
        )

        // In-process live state. Never persist as if it were a completed session.
        // Null when no service/session is alive (including after a process restart).
        private var activeInstance: FocusOverlayService? = null

        fun notifyAppVisibility(visible: Boolean) {
            activeInstance?.onAppVisibilityChanged(visible)
        }

        fun currentFocus(): LiveFocus? {
            val service = activeInstance ?: return null
            if (!service.hasActiveSession) return null
            return LiveFocus(
                service.task, service.elapsedMs(), service.targetMs,
                service.paused, service.showCheckin, service.targetPrompted
            )
        }
    }

    private lateinit var window: WindowManager
    private var overlay: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null
    private var durationLabel: TextView? = null
    private var statusLabel: TextView? = null
    private var companionFace: TextView? = null
    private var breathingAnimator: ValueAnimator? = null
    private var companionHint: TextView? = null
    private var focusProgress: ProgressBar? = null
    private var backOnTrackUntilMs = 0L
    private var task = ""
    private var startedAtWall = 0L
    private var hasActiveSession = false
    private var targetMs = 0L
    private var usedMs = 0L
    private var activeFrom = 0L
    private var paused = false
    private var compact = false
    private var appVisible = false
    private var expandInsideApp = false
    private var targetPrompted = false
    private var showChoice = false
    private var showCheckin = false
    private var checkinReturnMode = false
    private var checkinIntervalMs = 0L
    private var voiceCuesEnabled = false
    private var ringoVoice: RingoVoice? = null
    private var nextCheckinAtMs = Long.MAX_VALUE
    private var checkinsConfirmed = 0
    private var distractionsNoticed = 0
    private var returnsToFocus = 0
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            if (!paused && !targetPrompted && targetMs > 0L && elapsedMs() >= targetMs) {
                targetPrompted = true
                showChoice = true
                compact = false
                showCheckin = false
                checkinReturnMode = false
                renderOverlay()
                updateNotification()
                if (voiceCuesEnabled) ringoVoice?.speakGoalReached()
            } else if (!paused && !targetPrompted && !showChoice && !showCheckin &&
                checkinIntervalMs > 0L && elapsedMs() >= nextCheckinAtMs) {
                showCheckin = true
                checkinReturnMode = false
                compact = false
                renderOverlay()
                if (voiceCuesEnabled) ringoVoice?.speakCheckin()
                // A spoken reminder is optional; no extra notification or vibration.
            }
            updateLabels()
            handler.postDelayed(this, 1_000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        window = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createChannel()
    }
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { finishSession(); return START_NOT_STICKY }
            ACTION_PAUSE -> { pauseSession(); return START_NOT_STICKY }
            ACTION_RESUME -> { resumeSession(); return START_NOT_STICKY }
            ACTION_START -> {
                val newTask = intent?.getStringExtra(EXTRA_TASK)?.trim().orEmpty()
                if (newTask.isEmpty()) { stopSelf(); return START_NOT_STICKY }
                task = newTask
                startedAtWall = System.currentTimeMillis()
                hasActiveSession = true
                activeInstance = this
                targetMs = (intent?.getIntExtra(EXTRA_MINUTES, 0) ?: 0).coerceAtLeast(0) * 60_000L
                checkinIntervalMs = (intent?.getIntExtra(EXTRA_CHECKIN_MINUTES, 0) ?: 0)
                    .coerceIn(0, 60) * 60_000L
                nextCheckinAtMs = if (checkinIntervalMs > 0L) checkinIntervalMs else Long.MAX_VALUE
                ringoVoice?.shutdown()
                voiceCuesEnabled = intent?.getBooleanExtra(EXTRA_VOICE_CUES, false) == true && checkinIntervalMs > 0L
                ringoVoice = if (voiceCuesEnabled) RingoVoice(this).also { it.initialize() } else null
                usedMs = 0L
                activeFrom = SystemClock.elapsedRealtime()
                paused = false
                targetPrompted = false
                showChoice = false
                showCheckin = false
                checkinReturnMode = false
                checkinsConfirmed = 0
                distractionsNoticed = 0
                returnsToFocus = 0
                backOnTrackUntilMs = 0L
                compact = false
                appVisible = RingoApp.insideApp
                expandInsideApp = false
                beginForeground()
                renderOverlay()
                handler.removeCallbacks(ticker)
                handler.post(ticker)
            }
        }
        return START_NOT_STICKY
    }

    private fun onAppVisibilityChanged(visible: Boolean) {
        if (visible == appVisible) return
        appVisible = visible
        expandInsideApp = false
        if (hasActiveSession) renderOverlay()
    }

    private fun elapsedMs(): Long {
        return usedMs + if (paused) 0L else max(0L, SystemClock.elapsedRealtime() - activeFrom)
    }

    private fun pauseSession() {
        if (paused) return
        ringoVoice?.stop()
        usedMs = elapsedMs()
        paused = true
        showChoice = false
        clearCheckin()
        renderOverlay()
        updateNotification()
    }

    private fun resumeSession() {
        if (!paused) return
        paused = false
        activeFrom = SystemClock.elapsedRealtime()
        showChoice = false
        renderOverlay()
        updateNotification()
    }

    private fun clearCheckin() {
        showCheckin = false
        checkinReturnMode = false
        nextCheckinAtMs = if (checkinIntervalMs > 0L) elapsedMs() + checkinIntervalMs
            else Long.MAX_VALUE
    }

    private fun answerCheckin(onTrack: Boolean) {
        ringoVoice?.stop()
        if (onTrack) {
            if (checkinReturnMode) {
                returnsToFocus++
                backOnTrackUntilMs = elapsedMs() + 8_000L
            } else checkinsConfirmed++
            clearCheckin()
        } else {
            distractionsNoticed++
            checkinReturnMode = true
        }
        renderOverlay()
    }

    private fun snoozeCheckin() {
        ringoVoice?.stop()
        // Explicit postponement: no additional sounds, notifications or penalties.
        clearCheckin()
        renderOverlay()
    }

    private fun extendTenMinutes() {
        targetMs += 10 * 60_000L
        targetPrompted = false
        showChoice = false
        clearCheckin()
        if (paused) { paused = false; activeFrom = SystemClock.elapsedRealtime() }
        renderOverlay()
        updateNotification()
    }

    private fun l(english: String): String = RingoLanguage.tr(this, english)

    private fun timeString(ms: Long): String {
        val total = ms / 1_000
        return "%02d:%02d".format(total / 60, total % 60)
    }

    /** Temporary emoji expressions until approved Ringo mascot artwork is available. */
    private fun companionExpression(elapsed: Long): Pair<String, String> = when {
        paused -> "😴" to "Ringo is resting with you."
        targetPrompted -> "😸" to "You reached your goal."
        showCheckin && checkinReturnMode -> "🐱" to "We can return whenever you're ready."
        showCheckin -> "🐱" to "A gentle moment to check in."
        backOnTrackUntilMs > elapsed -> "😺" to "Nice return. One thing at a time."
        else -> "🐱" to ""
    }

    private fun updateLabels() {
        val elapsed = elapsedMs()
        val (face, hint) = companionExpression(elapsed)
        companionFace?.text = face
        companionFace?.contentDescription = when {
            paused -> "Ringo is resting"
            targetPrompted -> "Ringo celebrates your goal"
            showCheckin -> "Ringo checks in gently"
            backOnTrackUntilMs > elapsed -> "Ringo welcomes you back"
            else -> "Ringo is focusing with you"
        }
        companionHint?.text = l(hint)
        companionHint?.visibility = if (hint.isEmpty()) View.GONE else View.VISIBLE
        durationLabel?.text = when {
            targetMs == 0L -> RingoLanguage.clock(this, timeString(elapsed))
            elapsed < targetMs -> RingoLanguage.clock(this, timeString(elapsed), timeString(targetMs))
            else -> RingoLanguage.clock(this, timeString(elapsed)) + " · ${l("goal reached")}"
        }
        // Timed sessions receive quiet, visual-only progress feedback.
        // On extending a session, progress reflects the new target.
        focusProgress?.progress = if (targetMs > 0L) {
            ((elapsed.coerceAtMost(targetMs) * 1000L) / targetMs).toInt().coerceIn(0, 1000)
        } else 0
        val status = when {
            paused -> "●  PAUSED"
            targetPrompted -> "●  GOAL REACHED"
            showCheckin && checkinReturnMode -> "●  READY TO RETURN"
            showCheckin -> "●  GENTLE CHECK-IN"
            backOnTrackUntilMs > elapsed -> "●  BACK ON TRACK"
            else -> "●  IN FOCUS"
        }
        statusLabel?.text = l(status)
        statusLabel?.setTextColor(when {
            paused -> 0xFFFFC67B.toInt()
            showCheckin -> 0xFFCEB6FF.toInt()
            else -> 0xFF98E9B8.toInt()
        })
    }

    private fun renderOverlay() {
        // App screens already show active focus controls. Collapse the overlay
        // inside Ringo unless the user expands it or an important prompt is due.
        // Never lose a check-in or timer-end choice to auto-compact behavior.
        val collapsed = compact || (appVisible && !expandInsideApp &&
            !showChoice && !showCheckin && !targetPrompted)
        val oldParams = params
        removeOverlay()
        val p = WindowManager.LayoutParams(
            if (collapsed) dp(148) else dp(310),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = oldParams?.x ?: dp(20)
            y = oldParams?.y ?: dp(130)
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(0xF0272138.toInt(), 22)
            elevation = dp(10).toFloat()
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        val cat = text("🐱", 28f, Color.WHITE).apply {
            gravity = Gravity.CENTER
            contentDescription = l(if (collapsed) "Expand focus card" else "Minimize focus card")
            setOnClickListener {
                if (collapsed) {
                    compact = false
                    expandInsideApp = true
                } else {
                    compact = true
                    expandInsideApp = false
                }
                // Do not lose timer-end choices or check-ins when minimizing the card.
                renderOverlay()
            }
        }
        companionFace = cat
        // A nearly imperceptible four-second breathing loop, only while actively focusing.
        // Android's animation accessibility setting is respected; no sound or vibration.
        if (!paused && !showChoice && !showCheckin && !targetPrompted &&
            ValueAnimator.areAnimatorsEnabled()) {
            breathingAnimator = ValueAnimator.ofFloat(1f, 1.045f, 1f).apply {
                duration = 4400L
                repeatCount = ValueAnimator.INFINITE
                addUpdateListener { animation ->
                    val scale = animation.animatedValue as Float
                    cat.scaleX = scale
                    cat.scaleY = scale
                }
                start()
            }
        }
        header.addView(cat, LinearLayout.LayoutParams(dp(54), dp(49)))
        if (collapsed) {
            durationLabel = text("", 12f, 0xFFE0D4F4.toInt()).apply { gravity = Gravity.CENTER_VERTICAL }
            header.addView(durationLabel)
            box.addView(header)
        } else {
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            statusLabel = text("", 10f, 0xFF98E9B8.toInt()).apply { setTypeface(null, Typeface.BOLD) }
            info.addView(statusLabel)
            info.addView(text(task, 14f, Color.WHITE).apply { setTypeface(null, Typeface.BOLD); maxLines = 2 })
            durationLabel = text("", 12f, 0xFFCFC5DD.toInt())
            info.addView(durationLabel)
            header.addView(info, LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = dp(10) })
            header.addView(text("×", 24f, 0xFFC8BDD7.toInt()).apply {
                gravity = Gravity.CENTER
                contentDescription = l("Finish focus")
                setOnClickListener { finishSession() }
            }, LinearLayout.LayoutParams(dp(48), dp(48)))
            box.addView(header)
            companionHint = text("", 11f, 0xFFD8C9EC.toInt()).apply {
                setPadding(dp(6), dp(3), dp(6), dp(1))
                visibility = View.GONE
            }
            box.addView(companionHint)
            if (targetMs > 0L) {
                focusProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                    isIndeterminate = false
                    max = 1000
                    progressTintList = ColorStateList.valueOf(0xFFAD92F5.toInt())
                    progressBackgroundTintList = ColorStateList.valueOf(0xFF4A3E5A.toInt())
                    contentDescription = l("Time focused toward this session's goal")
                }
                box.addView(focusProgress, LinearLayout.LayoutParams(-1, dp(4)).apply {
                    leftMargin = dp(54); rightMargin = dp(48); topMargin = dp(7)
                    bottomMargin = dp(4)
                })
            }

            if (showChoice) {
                box.addView(text(l("Time's up! Want to keep going?"), 13f, Color.WHITE).apply {
                    setPadding(dp(6), dp(8), 0, dp(7))
                })
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                row.addView(chip(l("+10 min")) { extendTenMinutes() }, LinearLayout.LayoutParams(0, dp(48), 1f))
                row.addView(chip(l("Pause")) { pauseSession() }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
                row.addView(chip(l("Finish")) { finishSession() }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
                box.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
            } else if (showCheckin && !paused) {
                box.addView(text(
                    l(if (checkinReturnMode) "That's okay. Want to return to this focus?"
                    else "Still with this focus?"), 13f, Color.WHITE
                ).apply { setPadding(dp(6), dp(8), 0, dp(7)) })
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                if (checkinReturnMode) {
                    row.addView(chip(l("↪ Return")) { answerCheckin(true) },
                        LinearLayout.LayoutParams(0, dp(48), 1f))
                    row.addView(chip(l("Take a break")) { pauseSession() },
                        LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
                } else {
                    row.addView(chip(l("✓ Yes")) { answerCheckin(true) },
                        LinearLayout.LayoutParams(0, dp(48), 1f))
                    row.addView(chip(l("Drifted")) { answerCheckin(false) },
                        LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
                    row.addView(chip(l("Break")) { pauseSession() },
                        LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
                }
                box.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
                box.addView(chip(l("Not now · ask me later")) { snoozeCheckin() },
                    LinearLayout.LayoutParams(-1, dp(40)).apply { topMargin = dp(8) })
            } else {
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                row.addView(chip(l(if (paused) "▶ Resume" else "Ⅱ Pause")) {
                    if (paused) resumeSession() else pauseSession()
                }, LinearLayout.LayoutParams(0, dp(48), 1f))
                row.addView(chip(l("✓ Finish")) { finishSession() }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(10) })
                box.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
            }
        }
        // Drag on the card's empty/background area; buttons handle their own taps.
        box.setOnTouchListener(dragListener(p))
        window.addView(box, p)
        overlay = box
        params = p
        updateLabels()
    }

    private fun dragListener(p: WindowManager.LayoutParams): View.OnTouchListener {
        var downX = 0f
        var downY = 0f
        var baseX = 0
        var baseY = 0
        return View.OnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    baseX = p.x; baseY = p.y; true
                }
                MotionEvent.ACTION_MOVE -> {
                    p.x = baseX + (event.rawX - downX).toInt()
                    p.y = baseY + (event.rawY - downY).toInt()
                    overlay?.let { window.updateViewLayout(it, p) }
                    true
                }
                MotionEvent.ACTION_UP -> true
                else -> false
            }
        }
    }

    private fun chip(s: String, onTap: () -> Unit): TextView = text(s, 12f, Color.WHITE).apply {
        RingoTypography.apply(this, this@FocusOverlayService, false, button = true)
        setPadding(dp(3), dp(2), dp(3), dp(2))
        background = rounded(0xFF514268.toInt(), 11)
        setOnClickListener { onTap() }
    }

    private fun removeOverlay() {
        breathingAnimator?.cancel()
        breathingAnimator = null
        overlay?.let { runCatching { window.removeView(it) } }
        overlay = null; durationLabel = null; statusLabel = null
        focusProgress = null; companionFace = null; companionHint = null
    }

    private fun finishSession() {
        ringoVoice?.shutdown()
        ringoVoice = null
        if (!hasActiveSession) { stopSelf(); return }
        hasActiveSession = false
        activeInstance = null
        val focusedMs = elapsedMs()
        val finishedAt = System.currentTimeMillis()
        val id = SessionStore.add(this, task, startedAtWall, finishedAt, focusedMs,
            (targetMs / 60_000L).toInt(), checkinsConfirmed, distractionsNoticed, returnsToFocus)
        handler.removeCallbacks(ticker)
        removeOverlay()
        stopForeground(STOP_FOREGROUND_REMOVE)
        val open = Intent(this, HistoryActivity::class.java).apply {
            putExtra("session_id", id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(this, 7, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(this, "focus_summary")
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentTitle(l("Focus session saved"))
            .setContentText(if (RingoLanguage.isPersian(this)) "برای خلاصه جلسه بزن: $task" else "Tap for your summary: $task")
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(22, notification)
        stopSelf()
    }

    private fun createChannel() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Focus sessions", NotificationManager.IMPORTANCE_LOW))
        manager.createNotificationChannel(NotificationChannel("focus_summary", "Finished sessions", NotificationManager.IMPORTANCE_DEFAULT))
    }

    private fun pendingAction(action: String, code: Int): PendingIntent {
        val intent = Intent(this, FocusOverlayService::class.java).apply { this.action = action }
        return PendingIntent.getService(this, code, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun notification(): Notification {
        val launch = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentTitle(l(if (paused) "Ringo Focus · Paused" else "Ringo Focus · Active"))
            .setContentText(task)
            .setContentIntent(launch)
            .addAction(Notification.Action.Builder(null, l(if (paused) "Resume" else "Pause"), pendingAction(if (paused) ACTION_RESUME else ACTION_PAUSE, 1)).build())
            .addAction(Notification.Action.Builder(null, l("Finish"), pendingAction(ACTION_STOP, 2)).build())
            .setOngoing(true)
            .build()
    }
    private fun beginForeground() {
        if (Build.VERSION.SDK_INT >= 34) startForeground(NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(NOTIFICATION_ID, notification())
    }
    private fun updateNotification() {
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIFICATION_ID, notification())
    }

    override fun onDestroy() {
        ringoVoice?.shutdown()
        ringoVoice = null
        if (activeInstance === this) activeInstance = null
        handler.removeCallbacks(ticker)
        removeOverlay()
        super.onDestroy()
    }
    private fun text(s: String, size: Float, color: Int) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        RingoTypography.apply(this, this@FocusOverlayService, false)
    }
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), 0xFF695285.toInt())
    }
}
