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

    /** Keep an entire elapsed/target clock run in LTR order inside Persian prose. */
    fun clock(context: Context, elapsed: String, target: String? = null): String {
        val content = if (target == null) elapsed else "$elapsed / $target"
        // Unicode LRI/PDI prevent a mixed RTL TextView from reversing clock order.
        return if (isPersian(context)) "\u2066$content\u2069" else content
    }

    /** Short localized time for task cards/history; does not change stored milliseconds. */
    fun duration(context: Context, milliseconds: Long): String {
        if (!isPersian(context)) return TaskCatalog.duration(milliseconds)
        val wholeSeconds = (milliseconds.coerceAtLeast(0L) / 1000L)
        val hours = wholeSeconds / 3600
        val minutes = (wholeSeconds % 3600) / 60
        val seconds = wholeSeconds % 60
        return when {
            hours > 0L -> "${digits(hours.toString())} ساعت و ${digits(minutes.toString())} دقیقه"
            minutes > 0L -> "${digits(minutes.toString())} دقیقه و ${digits(seconds.toString())} ثانیه"
            else -> "${digits(seconds.toString())} ثانیه"
        }
    }

    fun digits(input: String): String = buildString(input.length) {
        input.forEach { ch ->
            append(if (ch in '0'..'9') ('۰'.code + ch.code - '0'.code).toChar() else ch)
        }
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
        "🐱  RINGO JOURNEY" to "🐱  مسیر رینگو",
        "Your focus journey" to "مسیر تمرکز تو",
        "✓ SESSION SAVED" to "✓ جلسه ذخیره شد",
        "Finished before the timer? Completing the task early counts." to "زودتر از تایمر تموم کردی؟ به نتیجه رسیدن مهم‌تره.",
        "Your focus time is saved. How did the task go?" to "زمان تمرکز ذخیره شد. کارت چطور پیش رفت؟",
        "✓ Task complete" to "✓ کار انجام شد",
        "✓ Task finished" to "✓ کار رو تموم کردم",
        "↺ Reopen task" to "↺ بازکردن دوباره کار",
        "↗ Keep task open" to "↗ کار رو باز نگه دار",
        "← Home & New Focus" to "← خانه و تمرکز جدید",
        "↗ Export / Import backup" to "↗ خروجی و بازیابی اطلاعات",
        "No finished sessions yet. Ringo will save them when you finish a focus session." to "هنوز جلسه‌ای ذخیره نشده. وقتی یک تمرکز رو پایان بدی، رینگو اون رو ثبت می‌کنه.",
        "TASKS & THEIR SESSIONS" to "کارها و جلسه‌های تمرکز",
        "✓ Completed task" to "✓ کار انجام شده",
        "○ In progress" to "○ در حال انجام",
        "✓ Complete task" to "✓ تکمیل کار",
        "Hide sessions" to "بستن جلسه‌ها",
        "View sessions" to "دیدن جلسه‌ها",
        "FOCUS SESSIONS" to "جلسه‌های تمرکز",
        "Delete all history" to "حذف تمام تاریخچه",
        "Delete all focus history?" to "همه تاریخچه پاک بشه؟",
        "Permanently remove every saved session from this device?" to "تمام جلسه‌های ذخیره‌شده روی این دستگاه برای همیشه پاک می‌شن.",
        "Cancel" to "انصراف",
        "Delete all" to "حذف همه",
        "Delete" to "حذف",
        "✓ THIS SESSION WAS SAVED" to "✓ این جلسه ذخیره شد",
        "✓ Goal done" to "✓ به هدف رسیدم",
        "↗ Progress" to "↗ پیشرفت کردم",
        "○ Stopped" to "○ متوقف شد",
        "○ Not rated" to "○ بدون نتیجه",
        "Hide details" to "بستن جزئیات",
        "View details" to "دیدن جزئیات",
        "Finished your task early? That counts. The timer is a guide." to "اگه کارت زودتر تموم شد، عالیه! تایمر فقط راهنماست.",
        "✓ Session goal achieved" to "✓ هدف جلسه انجام شد",
        "↗ Made progress" to "↗ پیشرفت داشتی",
        "○ Stopped for now" to "○ فعلاً متوقف شد",
        "Did you reach your focus goal? (optional)" to "به هدفت رسیدی؟ (اختیاری)",
        "Session outcome is separate from task completion." to "نتیجه این جلسه با تمام‌شدن خود کار فرق داره.",
        "▶ Focus again" to "▶ تمرکز دوباره",
        "Delete session" to "حذف جلسه",
        "Delete this session?" to "این جلسه پاک بشه؟",
        "Back up your focus" to "پشتیبان‌گیری از تمرکز",
        "Save your sessions and task statuses as a JSON file on your device. Keep a copy somewhere you trust before uninstalling any version." to "جلسه‌ها و وضعیت کارهات رو در یک فایل JSON روی دستگاه ذخیره کن. قبل از حذف برنامه، یک نسخه مطمئن نگه دار.",
        "Backups contain your focus titles and timestamps. Do not share them publicly." to "فایل پشتیبان عنوان کارها و زمان‌ها رو داره؛ عمومی منتشرش نکن.",
        "Export backup  ↗" to "↗ ذخیره فایل پشتیبان",
        "Import backup  ↙" to "↙ بازیابی فایل پشتیبان",
        "Import adds missing sessions by their IDs, keeps local copies, and does not erase existing data. It cannot restore information already deleted without a backup." to "بازیابی، جلسه‌های جدید رو بدون پاک‌کردن موارد موجود اضافه می‌کنه. اطلاعاتی که بدون بکاپ حذف شده قابل بازگردانی نیست.",
        "←  Back to Journey" to "←  بازگشت به مسیر رینگو",
        "Backup exceeds size limit" to "اندازه فایل پشتیبان بیش از حد مجازه",
        "Cannot open destination" to "امکان بازکردن محل ذخیره وجود نداره",
        "Backup saved. Keep it somewhere secure." to "بکاپ ذخیره شد. در جای امن نگهش دار.",
        "Backup file is too large" to "فایل پشتیبان بیش از حد بزرگه",
        "Cannot read selected file" to "امکان خواندن فایل انتخابی وجود نداره",
        "New sessions will be added to this device. Existing sessions and task statuses will remain. Import won't delete anything." to "جلسه‌های جدید اضافه می‌شن و جلسه‌ها و وضعیت کارهای موجود دست‌نخورده می‌مونن.",
        "Import" to "بازیابی",
        "OK" to "باشه",
        "Ringo check-ins" to "سرزدن‌های رینگو",
        "focused" to "تمرکز",
        "paused" to "مکث",
        "Session" to "جلسه",
        "Speak check-ins aloud (optional)" to "یادآوری صوتی رینگو (اختیاری)",
        "Uses Android voice. Silent by default; won't speak during calls, silent mode or media playback." to
            "از صدای اندروید استفاده می‌کند. به‌صورت پیش‌فرض خاموش است؛ هنگام تماس، بی‌صدا یا پخش موسیقی صحبت نمی‌کند.",
        "Optional visual check-ins. Voice can be enabled above." to
            "سرزدن‌های تصویری اختیاری‌اند. صدا را می‌توان از گزینه بالا روشن کرد.",
        "Finished sessions" to "جلسه‌های پایان‌یافته"
    )
}
