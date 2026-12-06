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
import android.widget.*
import org.json.JSONObject
import java.util.Date

class HistoryActivity : Activity() {
    private lateinit var root: LinearLayout
    private var highlightedId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        highlightedId = intent.getStringExtra("session_id").orEmpty()
        render()
    }

    private fun render() {
        val scroll = ScrollView(this).apply { isFillViewport = true; setBackgroundColor(0xFF15121F.toInt()) }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
        }
        scroll.addView(root)
        setContentView(scroll)

        root.addView(label("🐱  RINGO JOURNEY", 14f, 0xFFB89BFF.toInt(), true))
        root.addView(label("Your focus sessions", 26f, Color.WHITE, true).apply {
            setPadding(0, dp(12), 0, dp(14))
        })
        val entries = SessionStore.all(this)
        val total = entries.sumOf { it.optLong("focusedMs", 0L) }
        root.addView(label("${entries.size} ${if (entries.size == 1) "session" else "sessions"}  ·  ${minutes(total)} focused", 15f, 0xFFD4C8E6.toInt(), false))

        val back = action("←  New focus", 0xFF8055E9.toInt()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        root.addView(back, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18); bottomMargin = dp(17) })
        if (entries.isEmpty()) {
            root.addView(label("No finished sessions yet. Ringo will save them here when you choose Finish.", 15f, 0xFFCBC2DC.toInt(), false))
            return
        }

        entries.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(15), dp(14), dp(15), dp(14))
                background = rounded(0xFF2C253C.toInt(), 18)
            }
            if (item.optString("id") == highlightedId) {
                card.addView(label("✓ SESSION SAVED", 11f, 0xFF9DE1B3.toInt(), true))
            }
            card.addView(label(item.optString("task"), 17f, Color.WHITE, true))
            val date = DateFormat.format("MMM d · HH:mm", Date(item.optLong("endedAt"))).toString()
            card.addView(label("${minutes(item.optLong("focusedMs"))} focused  ·  ${minutes(item.optLong("breakMs"))} paused  ·  $date", 12f, 0xFFBEAFD0.toInt(), false).apply {
                setPadding(0, dp(8), 0, dp(9))
            })
            val outcomes = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val result = item.optString("result", "unrated")
            val resultText = when(result) {
                "completed" -> "✓ Completed"
                "progress" -> "↗ Made progress"
                "stopped" -> "○ Stopped for now"
                else -> "How did this session go? (optional)"
            }
            outcomes.addView(label(resultText, 13f, 0xFFAFECB9.toInt(), false))
            val choices = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val ids = listOf("completed" to "✓ Done", "progress" to "↗ Progress", "stopped" to "○ Stopped")
            ids.forEachIndexed { index, pair ->
                choices.addView(action(pair.second, if (result == pair.first) 0xFF478567.toInt() else 0xFF504363.toInt()) {
                    SessionStore.setResult(this, item.optString("id"), pair.first)
                    render()
                }, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    if (index > 0) leftMargin = dp(8)
                })
            }
            outcomes.addView(choices, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
            card.addView(outcomes)

            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.addView(action("↻ Focus again", 0xFF614593.toInt()) {
                startActivity(Intent(this, MainActivity::class.java).apply {
                    putExtra("suggested_task", item.optString("task"))
                })
                finish()
            }, LinearLayout.LayoutParams(0, dp(48), 1f))
            row.addView(action("Delete", 0xFF473A4E.toInt()) {
                AlertDialog.Builder(this).setTitle("Delete this session?")
                    .setMessage("This removes the local record from this device.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete") { _, _ ->
                        SessionStore.delete(this, item.optString("id"))
                        render()
                    }.show()
            }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(10) })
            card.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
            root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
        }

        root.addView(action("Delete all history", 0xFF473A4E.toInt()) {
            AlertDialog.Builder(this).setTitle("Delete all focus history?")
                .setMessage("This is permanent and only affects the history stored on this device.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete all") { _, _ ->
                    SessionStore.clear(this)
                    render()
                }.show()
        }, LinearLayout.LayoutParams(-1, dp(48)))
    }

    private fun minutes(ms: Long): String {
        val seconds = ms.coerceAtLeast(0L) / 1_000L
        return when {
            seconds < 60 -> "${seconds}s"
            seconds < 3_600 -> "${seconds / 60}m ${seconds % 60}s"
            else -> "${seconds / 3_600}h ${(seconds % 3_600) / 60}m"
        }
    }
    private fun label(s: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = s; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    private fun action(s: String, color: Int, block: () -> Unit): TextView =
        label(s, 13f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(5), 0, dp(5), 0)
            background = rounded(color, 12)
            setOnClickListener { block() }
        }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
