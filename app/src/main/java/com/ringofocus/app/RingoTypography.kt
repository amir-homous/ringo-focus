package com.ringofocus.app

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.TextView
import java.util.Locale

/**
 * Consistent system-font typography for the bilingual alpha.
 *
 * Uses Android's own Persian-script fallback (not a bundled Vazirmatn font yet).
 * A separately licensed, bundled typeface can later replace this without
 * changing session data or localization keys.
 */
object RingoTypography {
    private val fa = Locale("fa", "IR")
    private val en = Locale.ENGLISH

    fun apply(view: TextView, context: Context, bold: Boolean, button: Boolean = false) {
        val persian = RingoLanguage.isPersian(context)
        val locale = if (persian) fa else en
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) view.textLocale = locale
        view.typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        view.includeFontPadding = true
        view.textDirection = if (persian) View.TEXT_DIRECTION_FIRST_STRONG_RTL
            else View.TEXT_DIRECTION_FIRST_STRONG_LTR
        view.gravity = if (button) Gravity.CENTER else
            (if (persian) Gravity.RIGHT else Gravity.LEFT) or Gravity.CENTER_VERTICAL
        view.ellipsize = if (button) TextUtils.TruncateAt.END else null
        if (button) {
            view.maxLines = 2
            view.isAllCaps = false
        }
    }
}
