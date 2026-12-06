package com.ringofocus.app

import android.os.Build
import android.view.View
import android.view.WindowInsets

/** Apply safe-area padding on edge-to-edge Android and older devices. */
object UiInsets {
    fun apply(view: View, left: Int, top: Int, right: Int, bottom: Int) {
        view.setPadding(left, top, right, bottom)
        view.setOnApplyWindowInsetsListener { v, insets ->
            val bars = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                insets.getInsets(WindowInsets.Type.systemBars())
            } else null
            val l = bars?.left ?: @Suppress("DEPRECATION") insets.systemWindowInsetLeft
            val t = bars?.top ?: @Suppress("DEPRECATION") insets.systemWindowInsetTop
            val r = bars?.right ?: @Suppress("DEPRECATION") insets.systemWindowInsetRight
            val b = bars?.bottom ?: @Suppress("DEPRECATION") insets.systemWindowInsetBottom
            v.setPadding(left + l, top + t, right + r, bottom + b)
            insets
        }
        view.requestApplyInsets()
    }
}
