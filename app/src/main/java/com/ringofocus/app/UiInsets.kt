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
            val l = bars?.left ?: legacyLeft(insets)
            val t = bars?.top ?: legacyTop(insets)
            val r = bars?.right ?: legacyRight(insets)
            val b = bars?.bottom ?: legacyBottom(insets)
            v.setPadding(left + l, top + t, right + r, bottom + b)
            insets
        }
        view.requestApplyInsets()
    }
    @Suppress("DEPRECATION") private fun legacyLeft(i: WindowInsets) = i.systemWindowInsetLeft
    @Suppress("DEPRECATION") private fun legacyTop(i: WindowInsets) = i.systemWindowInsetTop
    @Suppress("DEPRECATION") private fun legacyRight(i: WindowInsets) = i.systemWindowInsetRight
    @Suppress("DEPRECATION") private fun legacyBottom(i: WindowInsets) = i.systemWindowInsetBottom
}
