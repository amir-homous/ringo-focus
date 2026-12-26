package com.ringofocus.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Backup import/export uses Android's system file picker; no storage permission needed. */
class BackupActivity : Activity() {
    private val createRequest = 801
    private val openRequest = 802
    private fun l(english: String) = RingoLanguage.tr(this, english)
    private fun fa() = RingoLanguage.isPersian(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(0xFF15121F.toInt())
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(root)
        setContentView(scroll)
        UiInsets.apply(scroll, dp(22), dp(14), dp(22), dp(24))

        root.addView(text("🐱 RINGO FOCUS", 13f, 0xFFB79AF8.toInt(), true))
        root.addView(text("Back up your focus", 25f, Color.WHITE, true).apply {
            setPadding(0, dp(15), 0, dp(9))
        })
        root.addView(text(
            "Save your sessions and task statuses as a JSON file on your device. Keep a copy somewhere you trust before uninstalling any version.",
            15f, 0xFFCEC2DE.toInt(), false
        ))
        root.addView(text("Backups contain your focus titles and timestamps. Do not share them publicly.",
            13f, 0xFFFFC67B.toInt(), false).apply { setPadding(0, dp(16), 0, 0) })

        root.addView(button("Export backup  ↗", 0xFF8055E9.toInt()) { export() },
            LinearLayout.LayoutParams(-1, dp(55)).apply { topMargin = dp(24) })
        root.addView(button("Import backup  ↙", 0xFF514268.toInt()) { import() },
            LinearLayout.LayoutParams(-1, dp(55)).apply { topMargin = dp(12) })
        root.addView(text(
            "Import adds missing sessions by their IDs, keeps local copies, and does not erase existing data. It cannot restore information already deleted without a backup.",
            13f, 0xFFBEB2D2.toInt(), false
        ).apply { setPadding(0, dp(20), 0, 0) })
        if (packageName == "com.ringofocus.app.lab.online") LabPush.panel(this, root)
        root.addView(button("←  Back to Journey", 0xFF352C43.toInt()) { finish() },
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(25) })
    }

    private fun snapshot(): ByteArray {
        val raw = BackupCodec.export(this)
        BackupCodec.validate(raw)
        return raw.toByteArray(Charsets.UTF_8)
    }

    private fun export() {
        try {
            snapshot()
        } catch (_: Exception) {
            message(if (fa()) "داده‌ها معتبر نیستند یا بیش از حد بزرگ‌اند. خروجی ساخته نشد."
                else "Invalid or oversized local data. No document created.")
            return
        }
        val name = "ringo-focus-backup-" +
            SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(Date()) + ".json"
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, name)
        }
        startActivityForResult(intent, createRequest)
    }

    private fun import() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivityForResult(intent, openRequest)
    }

    @Deprecated("Legacy result API for Android 8+ prototype")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (requestCode) {
            createRequest -> {
                val persian = fa()
                val resolver = contentResolver
                Thread {
                    var closed = false
                    val result = try {
                        val bytes = snapshot()
                        val output = resolver.openOutputStream(uri, "wt") ?: error("No stream")
                        output.use { it.write(bytes) }
                        closed = true
                        val input = resolver.openInputStream(uri) ?: error("No read access")
                        input.use {
                            val buffer = ByteArray(8192)
                            var offset = 0
                            while (offset < bytes.size) {
                                val n = it.read(buffer, 0, minOf(buffer.size, bytes.size - offset))
                                check(n > 0)
                                for (i in 0 until n) check(buffer[i] == bytes[offset + i])
                                offset += n
                            }
                            check(it.read() == -1)
                        }
                        if (persian) "پشتیبان ذخیره و بررسی شد. اندازه به بایت: ${bytes.size}"
                        else "Backup saved and verified (${bytes.size} bytes)."
                    } catch (_: Exception) {
                        if (closed) {
                            if (persian) "فایل قابل تأیید نیست. به این نسخه تکیه نکن. دوباره در Downloads ذخیره کن."
                            else "Cannot verify file. Do not rely on it. Retry in local Downloads."
                        } else {
                            if (persian) "خروجی کامل نشد. ممکن است فایل خالی باشد. دوباره در Downloads ذخیره کن."
                            else "Export incomplete. File may be empty. Retry in local Downloads."
                        }
                    }
                    runOnUiThread { if (!isFinishing && !isDestroyed) message(result) }
                }.start()
            }
            openRequest -> {
                try {
                    val stream = contentResolver.openInputStream(uri) ?: error(l("Cannot read selected file"))
                    val output = ByteArrayOutputStream()
                    stream.use { input ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            require(output.size() + count <= BackupCodec.MAX_BYTES) { l("Backup file is too large") }
                            output.write(buffer, 0, count)
                        }
                    }
                    val preview = BackupCodec.validate(output.toString("UTF-8"))
                    AlertDialog.Builder(this)
                        .setTitle(if (fa()) "بازیابی ${preview.count} جلسه ذخیره‌شده؟" else "Restore ${preview.count} saved sessions?")
                        .setMessage(l("New sessions will be added to this device. Existing sessions and task statuses will remain. Import won\'t delete anything."))
                        .setNegativeButton(l("Cancel"), null)
                        .setPositiveButton(l("Import")) { _, _ ->
                            try {
                                val added = BackupCodec.restore(this, preview)
                                message(if (fa()) "$added جلسه جدید بازیابی شد. تاریخچه قبلی محفوظ موند." else "Imported $added new sessions. Your existing history is preserved.")
                            } catch (e: Exception) {
                                message(if (fa()) "خطا در بازیابی: ${e.message}" else "Import failed: ${e.message}")
                            }
                        }.show()
                } catch (e: Exception) {
                    message(if (fa()) "فایل بازیابی نشد: ${e.message}" else "Could not import: ${e.message}")
                }
            }
        }
    }

    private fun message(text: String) {
        AlertDialog.Builder(this).setMessage(text).setPositiveButton(l("OK"), null).show()
    }

    private fun text(s: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = l(s)
            textSize = size
            setTextColor(color)
            RingoTypography.apply(this, this@BackupActivity, bold)
        }

    private fun button(label: String, color: Int, onClick: () -> Unit): TextView =
        text(label, 15f, Color.WHITE, true).apply {
            RingoTypography.apply(this, this@BackupActivity, true, button = true)
            setPadding(dp(9), 0, dp(9), 0)
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = dp(14).toFloat()
            }
            setOnClickListener { onClick() }
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
