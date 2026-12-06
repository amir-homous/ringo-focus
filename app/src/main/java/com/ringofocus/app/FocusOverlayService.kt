package com.ringofocus.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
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
import kotlin.math.abs

class FocusOverlayService : Service() {
    companion object { const val EXTRA_TASK = "task"; const val CHANNEL_ID = "focus"; const val NOTIFICATION_ID = 21 }
    private lateinit var window: WindowManager
    private var overlay: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null
    private var task = ""
    private var startAt = 0L
    private var compact = false
    private val handler = Handler(Looper.getMainLooper())
    private var durationLabel: TextView? = null
    private val ticker = object : Runnable {
        override fun run() {
            val elapsed = (SystemClock.elapsedRealtime() - startAt) / 60_000
            durationLabel?.text = "${elapsed} min"
            handler.postDelayed(this, 15_000)
        }
    }
    override fun onCreate() { super.onCreate(); window = getSystemService(Context.WINDOW_SERVICE) as WindowManager }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val newTask = intent?.getStringExtra(EXTRA_TASK)?.takeIf { it.isNotBlank() }
        if (newTask != null) {
            task = newTask; startAt = SystemClock.elapsedRealtime()
            if (overlay != null) removeOverlay()
            try { showOverlay() } catch (e: Exception) { stopSelf(); return START_NOT_STICKY }
        }
        createNotificationChannel()
        val stopIntent = Intent(this, FocusOverlayService::class.java).apply { action = "STOP" }
        if (intent?.action == "STOP") { stopSelf(); return START_NOT_STICKY }
        val launch = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stop = PendingIntent.getService(this, 1, stopIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentTitle("Ringo Focus • Active")
            .setContentText(task)
            .setContentIntent(launch)
            .addAction(Notification.Action.Builder(null, "End focus", stop).build())
            .setOngoing(true).build()
        try {
            if (Build.VERSION.SDK_INT >= 34) startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            else startForeground(NOTIFICATION_ID, notification)
        } catch (e: Exception) { stopSelf(); return START_NOT_STICKY }
        handler.removeCallbacks(ticker); handler.post(ticker)
        return START_NOT_STICKY
    }
    private fun showOverlay() {
        compact = false
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(0xEE272138.toInt(), 24, 0xFF695285.toInt())
            elevation = dp(10).toFloat()
        }
        val titleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val cat = TextView(this).apply {
            text = "🐱"; textSize = 30f; gravity = Gravity.CENTER; setOnClickListener { toggleCompact() }
        }
        titleRow.addView(cat, LinearLayout.LayoutParams(dp(54), dp(54)))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(text("●  IN FOCUS", 10f, 0xFF98E9B8.toInt()).apply { setTypeface(null,Typeface.BOLD) })
        texts.addView(text(task, 15f, Color.WHITE).apply { maxLines=2; setTypeface(null, Typeface.BOLD) })
        durationLabel = text("0 min", 12f, 0xFFC8BDD7.toInt())
        texts.addView(durationLabel)
        titleRow.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        val end = TextView(this).apply {
            text = "✕"; textSize = 22f; gravity = Gravity.CENTER; setTextColor(0xFFC8BDD7.toInt()); contentDescription="End focus"; setOnClickListener { stopSelf() }
        }
        titleRow.addView(end, LinearLayout.LayoutParams(dp(36), dp(50)))
        box.addView(titleRow)
        box.addView(text("Drag to move  •  Tap cat to minimize", 10f, 0xFF988AA8.toInt()).apply { gravity=Gravity.CENTER; setPadding(0,dp(5),0,0) })
        val p = WindowManager.LayoutParams(dp(310), -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; x = dp(20); y = dp(130) }
        box.setOnTouchListener(dragListener(p))
        window.addView(box, p)
        overlay = box; params = p
    }
    private fun toggleCompact() {
        val old = overlay ?: return
        val p = params ?: return
        window.removeView(old)
        compact = !compact
        val box = LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; orientation=LinearLayout.HORIZONTAL; background=rounded(0xEE272138.toInt(),30,0xFF695285.toInt()); elevation=dp(10).toFloat() }
        val cat = text("🐱", 26f, Color.WHITE).apply { gravity=Gravity.CENTER; setOnClickListener { toggleCompact() } }
        box.addView(cat,LinearLayout.LayoutParams(dp(54),dp(54)))
        if (!compact) {
            overlay=null; showOverlay(); return
        }
        durationLabel = text("0 min", 12f, 0xFFC8BDD7.toInt()).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(0,0,dp(15),0) }
        box.addView(durationLabel)
        p.width = dp(120); p.height = dp(54)
        box.setOnTouchListener(dragListener(p))
        window.addView(box,p); overlay=box
    }
    private fun dragListener(p: WindowManager.LayoutParams): View.OnTouchListener {
        var downX=0f; var downY=0f; var baseX=0; var baseY=0
        return View.OnTouchListener { _, event ->
            when(event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { downX=event.rawX; downY=event.rawY; baseX=p.x; baseY=p.y; true }
                MotionEvent.ACTION_MOVE -> { p.x=baseX+(event.rawX-downX).toInt(); p.y=baseY+(event.rawY-downY).toInt(); overlay?.let { window.updateViewLayout(it,p) }; true }
                MotionEvent.ACTION_UP -> {
                    abs(event.rawX-downX)>8 || abs(event.rawY-downY)>8
                }
                else -> false
            }
        }
    }
    private fun removeOverlay() { overlay?.let { runCatching { window.removeView(it) } }; overlay=null; durationLabel=null }
    override fun onDestroy() { handler.removeCallbacks(ticker); removeOverlay(); super.onDestroy() }
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL_ID, "Active focus sessions", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }
    private fun text(s: String, size: Float, color: Int) = TextView(this).apply { text=s; textSize=size; setTextColor(color) }
    private fun dp(n: Int) = (n*resources.displayMetrics.density).toInt()
    private fun rounded(color: Int, radius: Int, stroke: Int): GradientDrawable = GradientDrawable().apply { setColor(color); cornerRadius=dp(radius).toFloat(); setStroke(dp(1),stroke) }
}
