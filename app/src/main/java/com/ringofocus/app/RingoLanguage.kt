package com.ringofocus.app

import android.content.Context
import android.view.View
import android.widget.TextView

/**
 * Alpha localization bridge. Language is an app-level preference so it can be
 * changed independently of the phone's language and shared by overlay service.
 * Persisted focus task titles are never translated or modified.
 */
object RingoLanguage {
    private const val PREFS = "ringo_language_v1"
    private const val KEY = "language"

    fun isPersian(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "en") == "fa"

    fun setPersian(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, if (enabled) "fa" else "en").apply()
    }

    fun tr(context: Context, english: String): String {
        if (!isPersian(context)) return english
        return translations[english] ?: english
    }

    fun direction(view: TextView, context: Context) {
        if (isPersian(context)) {
            view.textDirection = View.TEXT_DIRECTION_FIRST_STRONG_RTL
        } else {
            view.textDirection = View.TEXT_DIRECTION_FIRST_STRONG_LTR
        }
    }

    private val translations = mapOf(
        "One thing. Right now." to "فقط یک کار. همین حالا.",
        "Pick up where you left off, or begin something new." to "همون کار رو ادامه بده یا یک تمرکز جدید شروع کن.",
        "●  RINGO IS WITH YOU" to "●  رینگو کنارته",
        "Ⅱ Pause" to "Ⅱ مکث",
        "▶ Resume" to "▶ ادامه",
        "✓ Finish" to "✓ پایان",
        "✓ Finish focus" to "✓ پایان تمرکز",
        "+  New Focus" to "+  تمرکز جدید",
        "NEW FOCUS SESSION" to "جلسه تمرکز جدید",
        "FOCUS ON THIS TASK AGAIN" to "ادامه تمرکز روی همین کار",
        "Work, workout, reading, anything..." to "کار، ورزش، مطالعه یا هر چیزی...",
        "DURATION" to "مدت تمرکز",
        "Open focus · no deadline" to "تمرکز آزاد · بدون محدودیت زمانی",
        "15 minutes" to "۱۵ دقیقه",
        "25 minutes" to "۲۵ دقیقه",
        "45 minutes" to "۴۵ دقیقه",
        "60 minutes" to "۶۰ دقیقه",
        "1 minute · quick timer test" to "۱ دقیقه · تست سریع",
        "RINGO CHECK-INS" to "سرزدن‌های رینگو",
        "Quiet · no check-ins" to "آرام · بدون سرزدن",
        "Gentle · every 10 focused minutes" to "ملایم · هر ۱۰ دقیقه تمرکز",
        "Supportive · every 5 focused minutes" to "همراه · هر ۵ دقیقه تمرکز",
        "Optional, on-screen only. Ringo gently asks if you're still with your focus." to
            "اختیاری و فقط روی صفحه. رینگو گاهی آرام می‌پرسه هنوز تمرکز داری یا نه.",
        "▶  Start Focus" to "▶  شروع تمرکز",
        "CONTINUE WHERE YOU LEFT OFF" to "ادامه کارهای ناتمام",
        "No unfinished tasks yet. Start one above." to "هنوز کار ناتمامی نداری. از بالا شروع کن.",
        "▶ Continue" to "▶ ادامه تمرکز",
        "✓ Mark done" to "✓ انجام شد",
        "Journey · History & completed tasks" to "مسیر من · تاریخچه و کارهای انجام‌شده",
        "Prototype 0.4.11 · Persian / English preview" to "نسخه آزمایشی ۰.۴.۱۱ · فارسی و انگلیسی",
        "Paused" to "در مکث",
        "Goal reached" to "به زمان هدف رسیدی",
        "Checking in" to "رینگو سر زده",
        "In focus" to "در حال تمرکز",
        "Open focus" to "تمرکز آزاد",
        "focused" to "تمرکز",
        "Finish the current focus before starting another." to
            "قبل از شروع تمرکز جدید، جلسه فعلی رو تموم کن.",
        "Enter one task" to "یک کار بنویس",
        "Allow display over other apps for Ringo Focus, then tap Start again" to
            "اجازه نمایش روی برنامه‌های دیگه رو به رینگو بده، بعد دوباره شروع رو بزن.",
        "Ringo is resting with you." to "رینگو هم باهات استراحت می‌کنه.",
        "You reached your goal." to "به زمان هدفت رسیدی!",
        "We can return whenever you're ready." to "هر وقت آماده بودی برمی‌گردیم.",
        "A gentle moment to check in." to "یه لحظه برای بررسی تمرکزت.",
        "Nice return. One thing at a time." to "خوش برگشتی. فقط یک کار.",
        "Ringo is resting" to "رینگو در حال استراحته",
        "Ringo celebrates your goal" to "رینگو رسیدن به هدفت رو جشن می‌گیره",
        "Ringo checks in gently" to "رینگو آروم بهت سر می‌زنه",
        "Ringo welcomes you back" to "رینگو بهت خوشامد می‌گه",
        "Ringo is focusing with you" to "رینگو همراه تو تمرکز می‌کنه",
        "●  PAUSED" to "●  مکث",
        "●  GOAL REACHED" to "●  زمان هدف رسید",
        "●  READY TO RETURN" to "●  آماده بازگشت",
        "●  GENTLE CHECK-IN" to "●  سرزدن رینگو",
        "●  BACK ON TRACK" to "●  برگشتی به تمرکز",
        "●  IN FOCUS" to "●  در حال تمرکز",
        "goal reached" to "زمان هدف رسید",
        "Expand focus card" to "بازکردن کارت تمرکز",
        "Minimize focus card" to "کوچک‌کردن کارت تمرکز",
        "Finish focus" to "پایان تمرکز",
        "Time focused toward this session's goal" to "پیشرفت زمان تمرکز",
        "Time's up! Want to keep going?" to "زمانت رسید! می‌خوای ادامه بدی؟",
        "+10 min" to "۱۰+ دقیقه",
        "Pause" to "مکث",
        "Finish" to "پایان",
        "That's okay. Want to return to this focus?" to
            "اشکالی نداره. می‌خوای به همین کار برگردی؟",
        "Still with this focus?" to "هنوز روی همین کاری؟",
        "↪ Return" to "↪ برگشت",
        "Take a break" to "یه استراحت",
        "✓ Yes" to "✓ آره",
        "Drifted" to "حواسم پرت شد",
        "Break" to "استراحت",
        "Not now · ask me later" to "الان نه · بعداً بپرس",
        "Focus session saved" to "جلسه تمرکز ذخیره شد",
        "Ringo Focus · Paused" to "رینگو فوکس · مکث",
        "Ringo Focus · Active" to "رینگو فوکس · در حال تمرکز",
        "Resume" to "ادامه",
        "Focus sessions" to "جلسه‌های تمرکز",
        "Finished sessions" to "جلسه‌های پایان‌یافته"
    )
}
