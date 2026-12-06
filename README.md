# 🐱 Ringo Focus

**One thing. Right now.**

An experimental Android-first focus companion. A small, draggable Ringo card reminds you what you chose to do—inside apps or while working on an offline goal like reading, exercising, or studying.

**Current version:** 0.3.1 prototype (build and on-device timer test pending). v0.3 was smoke-tested on a phone: expanded card, Finish, saved history and outcome selection.

## Current focus controls (v0.2+)
- Open focus (no deadline) or optional 15, 25, 45, 60 minute target.
- Expanded/compact floating reminder card.
- Pause, resume and finish from the card or notification.
- Active elapsed time excludes pauses and remains accurate when the card changes size.
- When a chosen duration ends, Ringo *suggests* +10 minutes, Pause or Finish; it never ends the session without your choice.
- Goal text remains on expanded card; compact mode shows the timer.

## New in v0.3 (smoke-tested on device)
- Each explicit **Finish** saves the task, start/end timestamps, focus duration excluding pauses, pause duration, target minutes and optional result to **device-local history**.
- A discreet notification lets you open the session summary rather than interrupting the current screen.
- **History & progress** on the home screen shows previous sessions, lets users rate outcome (Done / Progress / Stopped), continue a task, delete a record or delete all history.
- Updated floating card spacing and larger touch areas.

**Important:** unfinished sessions interrupted by a process kill are not yet restored; persistence applies when Finish is explicitly chosen. No cloud backup.

**Not yet implemented:** AI attention detection; audio/voice/haptic reminders; shared rooms and chat; sync between devices; real Ringo character artwork; release signing.

## v0.3.1 QA refinements
- History now shows seconds for short sessions instead of misleading `0m`.
- Optional `1 minute · quick timer test` preset verifies the timer-end prompt without waiting 15 minutes.
- This patch has **not** been validated on-device yet. Finish your current running session before considering an update.

## Install an APK from GitHub Actions
1. Open [Android debug APK workflow](https://github.com/amir-homous/ringo-focus/actions/workflows/android-apk.yml).
2. Open the **latest successful** build from `main`.
3. Download artifact `ringo-focus-debug-apk` (GitHub may require sign-in).
4. Extract ZIP and install `app-debug.apk` on your Android device.
5. Give **Display over other apps** permission only to Ringo Focus. Tap Start again after returning from settings.

**Important:** each CI run may use a different debug signing key. If installing a new debug version over an older debug APK says 'App not installed', uninstall the older debug app first; this may clear app data. Do **not** disable Play Protect broadly.

## Build locally
Android SDK 35, JDK 17, Gradle 8.9.
```bash
gradle :app:assembleDebug
```

## Documents
- [Product principles and experiences](docs/PRODUCT.md)
- [Roadmap and decisions](docs/ROADMAP.md)
- [Device testing protocol](docs/TESTING.md)
- [Contributor guide](CONTRIBUTING.md)

## Privacy and permissions
No account or network required. No collected foreground-app activity, screen recording, audio or cloud history in the current prototype. Android overlay permission is needed to show the floating card. A foreground-service notification remains while a session is active.

## Public repository & license
This repository is public to enable inspection and feedback. **No open-source license has been selected yet**, so public visibility does not grant rights to redistribute or adapt code. Please file issues or request permission before derivative distribution. Ringo's character identity/art assets must be licensed separately.

## Safety and limitations
This is a user-tested prototype, not a medical treatment or an ADHD diagnostic product. Overlays may be unavailable on protected system screens; OEM battery optimization may disrupt persistence. Avoid storing sensitive information in the focus text when showing it over other apps.
