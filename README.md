# 🐱 Ringo Focus

### One thing. Right now. — فقط یک کار، همین حالا.

**Ringo Focus** is an Android-first, bilingual (Persian / English) **focus companion** built around a small, draggable Ringo card that stays with you while you work, study, read, exercise, or use other apps.

The goal is **not** to become another complicated task manager. Ringo gently helps you remember what you meant to focus on—and return when your attention drifts.

> **Alpha prototype — v0.5.0.** Active development; APK builds are for personal testing, not a Play Store or security-reviewed public release.
>
> فارسی: رینگو فوکس یک همراه تمرکز برای اندروید است. هدفش کمک به حفظ تمرکز و برگشتن به کار اصلی است، نه مدیریت پروژه‌های پیچیده. رابط فارسی هنوز در مرحله اصلاح RTL و خوانایی قرار دارد.

## ✨ What works today

| Area | Implemented behavior |
| --- | --- |
| **Floating Ringo** | Draggable overlay above other apps; expanded and compact card; focus title, elapsed time and optional goal |
| **Focus timer** | Open focus or preset 1 (test), 15, 25, 45, 60 minutes; Pause / Resume / Finish; paused time excluded |
| **Goal reached** | At the target, choose **+10 min**, Pause or Finish; timer never automatically ends your task |
| **Gentle check-ins** | Optional **Quiet** (off), **Gentle** (every 10 focused minutes), or **Supportive** (every 5); Yes / Drifted / Break / Not now, then Return. **v0.5:** optionally speaks a short check-in aloud. |
| **Ringo Companion preview** | Temporary emoji moods, a very subtle breathing loop, and reassuring messages—no audio or surveillance |
| **Active Home panel** | Current task, live elapsed/goal progress and Pause / Resume / Finish in the app itself |
| **Tasks & Journey** | Continue a saved task with another session; separate task completion from session outcome; compact session rows, expandable details |
| **Finish summary** | Focus time saved locally; early real-world task completion counts as a success even before the timer ends |
| **Manual backup** | JSON Export / Import through Android's system file picker; restore merges by session ID |
| **Languages** | فارسی / English switch; Home, overlay, check-ins, Journey and backup text translated, with iterative RTL improvements |

**Important distinctions:** **Finish** saves *a focus session*. **Task finished / Mark done** closes *the task*. **Continue** starts a *new session for the same task*. Reaching a timer target does not mark the task complete.

### 🧪 What has actually been tested?

This app has been exercised on an Android 15 Xiaomi device and also installed in early form on Android 11. Device screenshots and feedback have demonstrated floating controls, Pause/Resume/Finish, recurring check-ins, target-reached prompt, session grouping and a manual Export → reinstall → Import round trip.

**v0.4.14 auto-compact behavior has been confirmed on one real Android device; v0.4.15 typography changes await device testing.** A passing CI build proves compilation, not usability or security. See [testing notes](docs/TESTING.md).

## 📱 Install the latest alpha APK

1. Open [**Android debug APK builds**](https://github.com/amir-homous/ringo-focus/actions/workflows/android-apk.yml).
2. Choose the **latest successful** `main` run for the version you want.
3. Download the `ringo-focus-debug-apk` artifact (GitHub sign-in may be necessary).
4. Extract the ZIP, then install `app-debug.apk` on your Android phone.
5. Give Ringo **Display over other apps** permission when Android asks. The app also uses a foreground-service notification while focusing.

**APK caveats:**
- GitHub Actions debug APKs may use **different signing certificates** between runs. Android may refuse an in-place update with a package-conflict error; don't assume that changing the version fixes it.
- Uninstalling an older build **deletes its local app data**. Export a JSON backup from Journey first if you need that history, and verify that the file really exists. Import after a clean install. Active unfinished sessions are not backed up.
- Some testers have seen a **Google Play Protect warning**. Stable release signing and security review are still pending. Do not disable Play Protect as a general workaround; alpha APKs are not approved public downloads.
- Backup files contain personally entered task titles and timestamps and are **unencrypted**.

[Backup and signing guidance](docs/BACKUP_AND_SIGNING.md) · [Device QA](docs/TESTING.md)

## 🚀 Try a focus session

1. In Home, select **فارسی** or **English**.
2. Enter **one thing** you want to focus on, or **Continue** an earlier task.
3. Choose Open Focus or a timer preset, then select **Quiet**, **Gentle**, or **Supportive** check-ins.
4. Start. Ringo stays in a draggable overlay while you use other apps or work away from the screen.
5. If asked *“Still with this focus?”*, respond freely. **Drifted** helps you return without guilt; **Not now** postpones the next check-in.
6. Pause as needed, or Finish when your actual goal is achieved—even if that happens sooner than planned.
7. Review your session in **Journey** and optionally mark the overall task complete.

### 🔊 New in v0.5.0 — opt-in voice reminders

When you put your phone aside, a floating check-in alone may not get your attention. In the focus start form, you can optionally enable **Speak check-ins aloud** (off by default), alongside **Gentle** or **Supportive** mode.

- At check-in time, Ringo speaks one short Persian or English reminder using Android Text-to-Speech. When a timed goal is reached, it can also say that you've reached the goal.
- Voice is skipped during calls, vibrate/silent mode, full DND silence, active media playback or media volume zero. This reduces—but cannot eliminate—the chance of unwanted interruption.
- **Quiet mode does not produce spoken cues**, even if the option was previously selected.
- No microphone permission or audio recording is required. Actual voice availability, offline synthesis and pronunciation depend on the Android TTS engine and installed language data.
- **Important:** timely check-ins with the screen locked or during battery-saving/Doze are *not yet verified*. A foreground service is used, but the prototype's timer checks may still be delayed by Android power management. Treat voice as a best-effort aid, not a guaranteed alarm.
- Phone tests of v0.5.0 are pending; this is **not** an always-listening voice assistant.

### Why the app can appear over other apps

Ringo uses Android's `SYSTEM_ALERT_WINDOW` permission plus a foreground service to show a persistent, user-initiated floating reminder. It does **not** require access to which other apps you're using, screen recording, microphone data or a cloud account.

**New in v0.4.15:** Shared Persian/English text styling across Home, Journey, Backup and the floating overlay. Text direction is script-aware, action buttons may wrap to two lines, and Home reads the installed app version automatically. The APK currently uses **Android system font fallback** rather than bundled Vazirmatn/Inter files; native font packaging remains on the roadmap.

**New in v0.4.14:** While one of Ringo's own screens is in the foreground, the redundant floating card automatically collapses; leaving the app restores the previous overlay preference. Time-up and check-in choices remain visible and can still be handled. You can manually expand the card.

## 🛠️ Build from source

Requirements: **JDK 17**, **Android SDK 35**, **Gradle 8.9**.

```bash
gradle :app:assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

A separate **manual signed-candidate** GitHub Actions workflow is prepared, but it does not produce signed releases until the owner securely configures private signing secrets. **Never commit or share the keystore/passwords.**

## 🧭 Roadmap

The product direction is **Ringo Companion + Cozy Ringo Universe**:

- **Near term:** refine RTL and typography (including properly licensed Persian font), accessibility, reliable live focus controls, context-aware overlay, and trustworthy focus/return feedback.
- **Companion identity:** replace placeholder emoji with approved Ringo art, expressive but low-distraction motion, thoughtful optional sound/haptics.
- **Cozy Universe:** small visual environment growing with genuine moments of focus and *returning* to focus—not forcing time for its own sake.
- **Longer term:** desktop/mobile continuity, optional widgets and wearable cues, private invite-only shared focus rooms with cooperative progress. All opt-in; no surveillance.
- **Before broader distribution:** stable APK release signing, verified in-place upgrades, backup/migration QA, Play Protect review and an explicit license decision.

**Not implemented:** AI attention detection, app-usage monitoring, synchronized multi-device accounts, group rooms/chat, real mascot art, full audio/voice companion, or a full project/subtask hierarchy.

See the [living roadmap](docs/ROADMAP.md).

## 📦 Distribution & public launch

A separate release-readiness track covers controlled early access, GitHub Releases, Bazaar, Myket and Google Play. Public distribution is blocked until security, stable signing, migration and store-policy checks pass. No store availability is claimed. See [distribution plan](docs/DISTRIBUTION.md) and [launch tracker #11](https://github.com/amir-homous/ringo-focus/issues/11).

## 📚 Project docs

- [Product principles and experiences](docs/PRODUCT.md)
- [Roadmap, priorities and decisions](docs/ROADMAP.md)
- [Real-device tests and regression checks](docs/TESTING.md)
- [Backup, signing and migration](docs/BACKUP_AND_SIGNING.md)
- [Contributor guide](CONTRIBUTING.md)
- [Issues & feedback](https://github.com/amir-homous/ringo-focus/issues)

## 🔒 Privacy, licensing & responsibility

- Current alpha: **on-device session history**, optional JSON backup, no required account or network synchronization.
- The task text can be visible above *any* app, so avoid entering confidential or sensitive details.
- A session is only saved after an explicit Finish; an interrupted service/process is not yet a reliable resumable session.
- This is a focus aid, **not** an ADHD diagnostic tool or medical treatment.
- Public repository **does not mean open-source licensed**: no license has yet been selected. Code reuse/redistribution rights have not been granted by public visibility alone. Ringo artwork and identity would need separate permissions.
- Feedback and reproducible bug reports are welcome through [GitHub Issues](https://github.com/amir-homous/ringo-focus/issues).

---

*Focus is returning.* · **تمرکز یعنی دوباره برگشتن.**
