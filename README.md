# 🐱 Ringo Focus

**One thing. Right now.**

An experimental Android-first focus companion. A small, draggable Ringo card reminds you what you chose to do—inside apps or while working on an offline goal like reading, exercising, or studying.

**Current version:** 0.2.0 prototype (build and phone validation pending). Earlier v0.1 was built and smoke-tested on two Android devices.

## What v0.2 adds
- Open focus (no deadline) or optional 15, 25, 45, 60 minute target.
- Expanded/compact floating reminder card.
- Pause, resume and finish from the card or notification.
- Active elapsed time excludes pauses and remains accurate when the card changes size.
- When a chosen duration ends, Ringo *suggests* +10 minutes, Pause or Finish; it never ends the session without your choice.
- Goal text remains on expanded card; compact mode shows the timer.

**Not yet implemented:** AI attention detection; audio/voice/haptic reminders; shared rooms and chat; sync between devices; real Ringo character artwork; release signing.

## Install an APK from GitHub Actions
1. Open [Android debug APK workflow](https://github.com/amir-homous/ringo-focus/actions/workflows/android-apk.yml).
2. Open the **latest successful** build from `main`.
3. Download artifact `ringo-focus-debug-apk` (GitHub may require sign-in).
4. Extract ZIP and install `app-debug.apk` on your Android device.
5. Give **Display over other apps** permission only to Ringo Focus. Tap Start again after returning from settings.

**Important:** each CI run may use a different debug signing key. If installing v0.2 over v0.1 says 'App not installed', uninstall the older debug app first; this may clear app data. Do **not** disable Play Protect broadly.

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
