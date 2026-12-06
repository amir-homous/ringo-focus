package com.ringofocus.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.format.DateFormat
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.util.Date

class HistoryActivity : Activity() {
    private lateinit var root: LinearLayout
    private var highlightedId = ""
    private var openTaskKey: String? = null
    private var openSessionId: String? = null
    private var currentScroll: ScrollView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        highlightedId = intent?.getStringExtra("session_id").orEmpty()
        if (highlightedId.isNotBlank()) {
            val recent = SessionStore.all(this).find { it.optString("id") == highlightedId }
            openTaskKey = recent?.optString("task")?.let { TaskCatalog.key(it) }
            openSessionId = highlightedId
        }
        render()
    }

    override fun onResume() { super.onResume(); render() }

    private fun l(english: String) = RingoLanguage.tr(this, english)
    private fun fa() = RingoLanguage.isPersian(this)

    private fun render() {
        val previousScroll = currentScroll?.scrollY ?: 0
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(0xFF15121F.toInt())
        }
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(root)
        currentScroll = scroll
        setContentView(scroll)
        scroll.post { scroll.scrollTo(0, previousScroll) }
        UiInsets.apply(scroll, dp(22), dp(12), dp(22), dp(20))

        root.addView(label("🐱  RINGO JOURNEY", 14f, 0xFFB89BFF.toInt(), true))
        root.addView(label("Your focus journey", 26f, Color.WHITE, true).apply {
            setPadding(0, dp(12), 0, dp(12))
        })
        val entries = SessionStore.all(this)
        val total = entries.sumOf { it.optLong("focusedMs", 0L) }
        root.addView(label(
            if (fa()) "${entries.size} جلسه · ${TaskCatalog.duration(total)} تمرکز" else
                "${entries.size} ${if (entries.size == 1) "session" else "sessions"} · ${TaskCatalog.duration(total)} focused",
            14f, 0xFFD4C8E6.toInt(), false
        ))

        val fresh = entries.firstOrNull { it.optString("id") == highlightedId }
        if (fresh != null) {
            val currentKey = TaskCatalog.key(fresh.optString("task"))
            val finishedTask = TaskCatalog.isCompleted(this, currentKey)
            val actual = fresh.optLong("focusedMs", 0L)
            val planned = fresh.optInt("targetMinutes", 0)
            val early = planned > 0 && actual < planned * 60_000L
            val summary = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(15), dp(15), dp(15), dp(15))
                background = rounded(0xFF2C253C.toInt(), 16)
            }
            summary.addView(label("✓ SESSION SAVED", 12f, 0xFF9DE1B3.toInt(), true))
            summary.addView(label(fresh.optString("task"), 17f, Color.WHITE, true).apply {
                setPadding(0, dp(7), 0, dp(7))
            })
            summary.addView(label(
                if (fa()) "${TaskCatalog.duration(actual)} تمرکز · " +
                    if (planned > 0) "برنامه ${planned} دقیقه‌ای" else "تمرکز آزاد"
                else TaskCatalog.duration(actual) + " focused" +
                    if (planned > 0) " · $planned-minute plan" else " · Open focus",
                13f, 0xFFE0D2EE.toInt(), false
            ))
            summary.addView(label(
                if (early) "Finished before the timer? Completing the task early counts."
                else "Your focus time is saved. How did the task go?",
                13f, 0xFFB7DCC8.toInt(), false
            ).apply { setPadding(0, dp(9), 0, dp(12)) })
            val summaryActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            summaryActions.addView(action(
                if (finishedTask) "✓ Task complete" else "✓ Task finished",
                if (finishedTask) 0xFF478567.toInt() else 0xFF6550A0.toInt()
            ) {
                TaskCatalog.setCompleted(this, currentKey, true)
                SessionStore.setResult(this, highlightedId, "completed")
                render()
            }, LinearLayout.LayoutParams(0, dp(52), 1f))
            summaryActions.addView(action(
                if (finishedTask) "↺ Reopen task" else "↗ Keep task open",
                0xFF514268.toInt()
            ) {
                TaskCatalog.setCompleted(this, currentKey, false)
                if (fresh.optString("result") == "unrated") {
                    SessionStore.setResult(this, highlightedId, "progress")
                }
                render()
            }, LinearLayout.LayoutParams(0, dp(52), 1f).apply { leftMargin = dp(8) })
            summary.addView(summaryActions)
            root.addView(summary, LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(18); bottomMargin = dp(7)
            })
        }

        root.addView(action("← Home & New Focus", 0xFF8055E9.toInt()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18); bottomMargin = dp(18) })

        root.addView(action("↗ Export / Import backup", 0xFF514268.toInt()) {
            startActivity(Intent(this, BackupActivity::class.java))
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(18) })

        val tasks = TaskCatalog.list(this)
        if (tasks.isEmpty()) {
            root.addView(label("No finished sessions yet. Ringo will save them when you finish a focus session.", 15f, 0xFFCBC2DC.toInt(), false))
            return
        }

        root.addView(label("TASKS & THEIR SESSIONS", 12f, 0xFFB89BFF.toInt(), true).apply {
            setPadding(0, dp(3), 0, dp(12))
        })

        tasks.forEach { task ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(15), dp(15), dp(15), dp(15))
                background = rounded(0xFF2C253C.toInt(), 18)
            }
            card.addView(label(task.title, 17f, Color.WHITE, true))
            card.addView(label(
                "${l(if (task.completed) "✓ Completed task" else "○ In progress")} · " +
                    if (fa()) "${task.sessions.size} جلسه · ${TaskCatalog.duration(task.focusedMs)} تمرکز"
                    else "${task.sessions.size} sessions · ${TaskCatalog.duration(task.focusedMs)} focused",
                12f, if (task.completed) 0xFF93D4B4.toInt() else 0xFFBEB1D5.toInt(), false
            ).apply { setPadding(0, dp(7), 0, dp(12)) })

            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(action(if (task.completed) "↺ Reopen task" else "✓ Complete task",
                0xFF514268.toInt()) {
                TaskCatalog.setCompleted(this, task.key, !task.completed)
                render()
            }, LinearLayout.LayoutParams(0, dp(48), 1f))
            actions.addView(action(if (openTaskKey == task.key) "Hide sessions" else "View sessions",
                0xFF6550A0.toInt()) {
                openTaskKey = if (openTaskKey == task.key) null else task.key
                render()
            }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(9) })
            card.addView(actions)

            if (openTaskKey == task.key) {
                val sectionTitle = label("FOCUS SESSIONS", 11f, 0xFFBDA9E9.toInt(), true)
                card.addView(sectionTitle, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(17); bottomMargin = dp(8) })
                task.sessions.forEachIndexed { index, record -> renderSession(card, record, index + 1) }
            }
            root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
        }

        root.addView(action("Delete all history", 0xFF473A4E.toInt()) {
            AlertDialog.Builder(this).setTitle(l("Delete all focus history?"))
                .setMessage(l("Permanently remove every saved session from this device?"))
                .setNegativeButton(l("Cancel"), null)
                .setPositiveButton(l("Delete all")) { _, _ ->
                    SessionStore.clear(this)
                    openTaskKey = null
                    openSessionId = null
                    highlightedId = ""
                    render()
                }.show()
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(6) })
    }

    private fun renderSession(parent: LinearLayout, item: JSONObject, sequence: Int) {
        val pane = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(0xFF392E4A.toInt(), 14)
        }
        val sessionId = item.optString("id")
        val isOpen = openSessionId == sessionId
        if (sessionId == highlightedId) {
            pane.addView(label("✓ THIS SESSION WAS SAVED", 11f, 0xFF9DE1B3.toInt(), true).apply {
                setPadding(0, 0, 0, dp(7))
            })
        }
        val date = DateFormat.format("MMM d · HH:mm", Date(item.optLong("endedAt"))).toString()
        val focusedMs = item.optLong("focusedMs", 0L)
        val result = item.optString("result", "unrated")
        val status = when (result) {
            "completed" -> "✓ Goal done"
            "progress" -> "↗ Progress"
            "stopped" -> "○ Stopped"
            else -> "○ Not rated"
        }
        pane.addView(label(
            if (fa()) "جلسه $sequence · $date" else "SESSION $sequence · $date",
            11f, 0xFFBDA9E9.toInt(), true
        ))
        pane.addView(label(
            "${TaskCatalog.duration(focusedMs)} ${l("focused")} · ${l(status)}",
            13f, 0xFFE0D2EE.toInt(), false
        ).apply { setPadding(0, dp(7), 0, dp(9)) })
        pane.addView(action(if (isOpen) "Hide details" else "View details", 0xFF514268.toInt()) {
            openSessionId = if (isOpen) null else sessionId
            render()
        }, LinearLayout.LayoutParams(-1, dp(40)))
        if (!isOpen) {
            parent.addView(pane, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
            return
        }
        pane.addView(label(
            "${TaskCatalog.duration(item.optLong("breakMs"))} ${l("paused")} · $date",
            12f, 0xFFBEB1D5.toInt(), false
        ).apply { setPadding(0, dp(9), 0, 0) })
        val answered = item.optInt("checkinsConfirmed", 0)
        val drifted = item.optInt("distractionsNoticed", 0)
        val returned = item.optInt("returnsToFocus", 0)
        if (answered + drifted + returned > 0) {
            pane.addView(label(
                if (fa()) "سرزدن‌های رینگو · $answered روی کار · $drifted حواس‌پرتی · $returned بازگشت"
                else "Ringo check-ins · $answered on track · $drifted noticed · $returned returns",
                12f, 0xFFB79AF8.toInt(), false
            ).apply { setPadding(0, dp(8), 0, 0) })
        }

        val targetMinutes = item.optInt("targetMinutes", 0)
        if (targetMinutes > 0) {
            val targetMs = targetMinutes.toLong() * 60_000L
            val early = focusedMs < targetMs
            val timing = if (fa()) {
                if (early) "پایان قبل از تایمر · ${TaskCatalog.duration(targetMs - focusedMs)} باقی‌مانده"
                else "زمان هدف رسید · ${TaskCatalog.duration(focusedMs)} تمرکز"
            } else if (early) "Finished before timer · ${TaskCatalog.duration(targetMs - focusedMs)} remaining"
                else "Timer goal reached · ${TaskCatalog.duration(focusedMs)} focused"
            pane.addView(label(timing, 12f,
                if (early) 0xFFEACD93.toInt() else 0xFF9DE1B3.toInt(), false
            ).apply { setPadding(0, dp(9), 0, 0) })
            if (early) {
                pane.addView(label("Finished your task early? That counts. The timer is a guide.",
                    12f, 0xFFCFC5DD.toInt(), false
                ).apply { setPadding(0, dp(5), 0, 0) })
            }
        }
        val outcome = when (result) {
            "completed" -> "✓ Session goal achieved"
            "progress" -> "↗ Made progress"
            "stopped" -> "○ Stopped for now"
            else -> "Did you reach your focus goal? (optional)"
        }
        pane.addView(label(outcome, 13f, 0xFFABDBBC.toInt(), false).apply {
            setPadding(0, dp(10), 0, dp(8))
        })
        val outcomes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("completed" to "✓ Goal done", "progress" to "↗ Progress", "stopped" to "○ Stopped")
            .forEachIndexed { index, pair ->
                outcomes.addView(action(pair.second,
                    if (result == pair.first) 0xFF478567.toInt() else 0xFF504363.toInt()) {
                    SessionStore.setResult(this, item.optString("id"), pair.first)
                    render()
                }, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    if (index > 0) leftMargin = dp(7)
                })
            }
        pane.addView(outcomes)
        pane.addView(label("Session outcome is separate from task completion.", 11f,
            0xFFB7A9C9.toInt(), false).apply { setPadding(0, dp(8), 0, 0) })

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(action("▶ Focus again", 0xFF6550A0.toInt()) {
            startActivity(Intent(this, MainActivity::class.java).apply {
                putExtra("suggested_task", item.optString("task"))
            })
            finish()
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        row.addView(action("Delete session", 0xFF473A4E.toInt()) {
            AlertDialog.Builder(this).setTitle(l("Delete this session?"))
                .setNegativeButton("Cancel", null)
                .setPositiveButton(l("Delete")) { _, _ ->
                    SessionStore.delete(this, item.optString("id"))
                    render()
                }.show()
        }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
        pane.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        parent.addView(pane, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun label(s: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = l(s)
            RingoLanguage.direction(this, this@HistoryActivity)
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun action(s: String, color: Int, onTap: () -> Unit): TextView =
        label(s, 12f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(5), 0, dp(5), 0)
            background = rounded(color, 12)
            setOnClickListener { onTap() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
