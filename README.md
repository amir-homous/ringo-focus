# Ringo Focus — Android prototype v0.1

**Status:** Source uploaded to GitHub. Debug APK build and on-device testing are pending.

## Features
- One task at a time
- Start a floating overlay after granting **Display over other apps**
- Drag overlay, tap cat placeholder to collapse/expand, end via X or notification
- Elapsed focus minutes
- Foreground service with persistent notification

## Build APK on GitHub (phone-friendly)
1. Open the **Actions** tab of this repository.
2. Select **Android debug APK**.
3. Choose **Run workflow** (branch: main), or look for the run triggered by the push.
4. When a run succeeds, open it and download artifact **ringo-focus-debug-apk**.
5. Extract its ZIP and install **app-debug.apk** on Android.
6. Open Ringo Focus, type a task, press Start, grant overlay access, return and press Start again.

**Prototype only:** Uses a development signing key. On supported Android versions, installing from a browser/file manager may require explicit one-time consent.

## Technical notes
- Kotlin + Android Views, API 26+, target SDK 35.
- SYSTEM_ALERT_WINDOW and TYPE_APPLICATION_OVERLAY; foreground-service specialUse.
- Floating views cannot appear above every protected/system screen.
- Battery management and OEM behavior may interrupt long-running overlays.
- No usage access, accessibility service, AI, cloud sync, or data collection in v0.1.
- The cat emoji is a temporary placeholder and **not** the final Ringo character.
- GitHub Actions build and Android device behavior require validation before treating this as working software.
