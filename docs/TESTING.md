# Android test protocol

## Known testing
- v0.1 was built by GitHub Actions and installed on a primary Android phone.
- Screenshots showed overlay above home screen, Instagram and ChatGPT; compact/expanded states were visible.
- A second phone (Redmi Note 9 Pro, Android 11, MIUI 12.5.5) eventually installed and ran the app after an initial **App not installed** attempt. The exact cause of that failed attempt was not established.
- v0.1 cat is an emoji placeholder, not the approved Ringo art.
- Do not infer the overlay will work across every app, device or protected screen.

## v0.3 field observations (2026-12-06)
- Screenshots show three finished sessions in local History and successful outcome changes (Done, Progress).
- Original History displayed `0m` for very short sessions because duration was rounded down to whole minutes; display precision fixed in 0.3.1.
- Floating card expanded, action button spacing and pause state were observed on a real phone.
- The 15-minute end-of-target suggestion has **not yet been verified on device**; 0.3.1 includes an explicit one-minute QA preset.
- Never uninstall an active focus session to upgrade; finish the session first and assess signing/data-loss risk.

## Checklist for every build
1. Download APK only from this project's Actions or official Releases.
2. Fresh install; grant only required permissions.
3. Start an Open Focus session; move between two apps; check readable goal and timer.
4. Collapse and expand 5 times; verify elapsed time does not reset.
5. Drag card to different screen locations and make sure controls are tappable.
6. Pause and resume; verify active time excludes paused time.
7. Start a timed 1-minute test (use a short debug duration if available); verify Ringo suggests extend, pause or finish.
8. Check notification and ending behavior.
9. Lock/unlock screen and verify Android/MIUI behavior.
10. Test offline; reboot and battery restrictions; note any interruption.
11. End session; verify overlay and foreground notification are gone.
12. Install test on Android 11 and 15 if possible.

## Feedback template
- Device / OS:
- App version:
- Focus type (onscreen/offscreen), Open/Timed:
- Steps taken:
- Expected result:
- Actual result:
- Screenshot / log (redact personal content):
- Severity / friction:

## APK installation caveat
GitHub Actions debug APKs may be signed with **different debug keys** between runs. If an update says 'App not installed', uninstall the older debug build (which may remove local app data) and install the new one. Do not rely on debug signing for production updates. Public testers should use official release assets once stable signing exists.
