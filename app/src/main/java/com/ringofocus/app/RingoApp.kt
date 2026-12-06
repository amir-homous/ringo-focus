package com.ringofocus.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/**
 * Tracks whether one of Ringo's own screens is in the foreground.
 * Delaying the background transition avoids flashing the full overlay
 * while navigating Home -> Journey -> Backup.
 */
class RingoApp : Application(), Application.ActivityLifecycleCallbacks {
    companion object {
        @Volatile var insideApp: Boolean = false
            private set
    }

    private val handler = Handler(Looper.getMainLooper())
    private var resumedScreens = 0
    private val leaveAction = Runnable {
        if (resumedScreens == 0) {
            insideApp = false
            updateOverlay(false)
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
    }

    private fun updateOverlay(inside: Boolean) {
        // The app and service share the same process. Avoid starting a service
        // from the background just to update one already visible overlay.
        FocusOverlayService.notifyAppVisibility(inside)
    }

    override fun onActivityResumed(activity: Activity) {
        handler.removeCallbacks(leaveAction)
        resumedScreens++
        if (!insideApp) {
            insideApp = true
            updateOverlay(true)
        }
    }

    override fun onActivityPaused(activity: Activity) {
        resumedScreens = (resumedScreens - 1).coerceAtLeast(0)
        if (resumedScreens == 0) handler.postDelayed(leaveAction, 350L)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
