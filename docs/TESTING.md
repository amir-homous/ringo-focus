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

## v0.4 real-device observations (2026-12-06)
- Screenshots show Home with large New Focus action and two incomplete task cards, plus grouped Journey with task statuses and expandable saved sessions.
- Persian task names are rendered legibly inside otherwise English UI; full RTL UI and language choice are **not implemented**.
- One-minute goal reached; overlay offers +10 min / Pause / Finish. A resumed session shows 11:00 target after one-minute test.
- Saved session history shows 1m20s focused / 54s paused, then two sessions totaling 3m14s.
- Previous four-session / ~25-minute local history no longer appears after uninstalling v0.3 to install v0.4; data-loss prevention is a release blocker.
- **Google Play Protect warning:** screen displays "Harmful app blocked"; do not assume a false positive, and do not request that testers disable Play Protect. Investigate before promoting APK widely. See Issue #5.
- **Task model confusion:** ambiguous Completed vs session Done, title-based grouping and distinction between project/task/session. See Issue #6.
- Top/bottom safe-area layout appears improved, but many form factors require QA.
- No evidence that focus notifications caused a voice call to disconnect; controlled investigation is pending.

## v0.4.1 Continue interaction QA (not yet verified on a device)
- Source diagnosis: `showForm(task.title)` opens the form **above** the tapped task card and does not scroll to it, making Continue appear inert. Root cause is plausible based on source and screenshots; not yet confirmed on device.
- 0.4.1 now scrolls Home to the visible focus form when Continue or New Focus is pressed, even if the form was already expanded.
- The form heading distinguishes `FOCUS ON THIS TASK AGAIN` from `NEW FOCUS SESSION`.
- Regression: from bottom card with form collapsed, from expanded blank New Focus form, with typed draft, with keyboard visible, and in landscape/long Persian text.
- **No session persistence migration or stable APK signing in this patch**. Don't uninstall a copy with valued local history solely for this test.

## v0.4.2 backup verification (not yet device-tested)
- Compiles on GitHub Actions and produces a debug APK; this does not certify backup round-trip behavior.
- Before a valuable test, confirm that Android allows a **normal in-place installation** over the existing app. If signing mismatch / Play Protect blocks the install, stop; do not uninstall or bypass security warnings.
- In Journey, open Export / Import backup, save JSON using Android document picker. Check it exists in Files.
- On a **spare test installation with expendable data**, import the file and verify task titles, timestamps, pause duration, task-completed statuses and total time.
- Import the same backup twice and confirm there are no duplicate sessions.
- Create a session after import, then import again and confirm that the newer local session is preserved.
- Test invalid JSON, wrong format version, very large files, empty histories and cancellation of the document picker.
- Backups are plain JSON and contain personally entered focus tasks; never upload as an unredacted public issue attachment.
- The current export is a manual user action, not an automatic cloud backup. Active sessions are not included until Finish.
- Stable signing and Play Protect warning review remain pending. A debug APK with a different signature cannot update an old installation in place.

## v0.4.3 Companion check-in QA (planned device tests)
- Home focus form offers **Quiet (off by default), Gentle (10 minutes), Supportive (5 minutes)**. Each selection is remembered locally.
- With a 15-minute focus and Supportive enabled: at 5 focused minutes Ringo's overlay asks **Still with this focus?**; select Yes, Drifted, or Break. Drifted offers a nonjudgmental Return or Take a break.
- Paused time must not advance the focused-time check-in interval. Returning from a check-in schedules the next after one more full interval.
- With a 1-minute test, no 5/10 minute check-in should appear. Timer goal has priority and still offers +10 min, Pause, Finish.
- With Quiet selected, no check-ins appear in any session. No microphone, app usage tracking, external app inspection or telemetry.
- Minimize a prompted overlay, then expand it: unanswered timer-end or check-in choice should remain accessible.
- Test tapping Break, Resume and Finish; local session timings/history must remain correct.
- Observe notifications and any call interruptions without assuming causality; no chime/vibration added.
- This is compile-tested only until actual phone testing confirms behavior. The app text remains English; Persian localization is separately planned.

## v0.4.4 companion experience: planned device verification
- In Gentle or Supportive mode, when a check-in appears, choose **Not now · ask me later**: card returns to focus, next check-in is scheduled after a fresh focused-time interval; no penalty.
- Choose **Yes** on a check-in and finish a session: Journey should show `1 on track`.
- Choose **Drifted**, then **Return**: Journey should show `1 noticed · 1 returns`.
- Choose **Drifted**, then **Take a break**: pause, resume, finish; no false return counted.
- Confirm check-ins only count the user's explicit response, not inferred attention or monitored apps; no check-in should add a new notification or audio.
- Confirm timer-end prompt has priority over pending check-ins and paused time does not advance focused-time check-in interval.
- With Quiet mode and older saved sessions, extra check-in summary text should stay hidden.
- Verify with overlay compact/expand and delayed responses; active focus session should be finished before uninstalling any test APK.

## v0.4.3 real-device result (2026-12-06)
- On Android 15 Xiaomi, with a 15-minute focus and Supportive Mode, screenshot at **05:05 / 15:00** shows overlay "Still with this focus?" and Yes / Drifted / Break.
- User tapped **Drifted** and after a few seconds selected **Return**. The focus session continued without interruption; completion and history not yet evaluated in this report.
- This supports check-in scheduling and successful return navigation for a single device trial. It does **not** prove that attention was objectively detected.

## v0.4.5 overlay companion states to verify (source implemented, awaiting device tests)
- Timed sessions: subtle lavender progress line under focus timer, fills smoothly according to focused elapsed time, stops on Pause, adjusts after +10-minute extension.
- Open Focus: progress line omitted because there is no duration target.
- Check-in state label shows GENTLE CHECK-IN, then READY TO RETURN after Drifted, then BACK ON TRACK for about eight *focused* seconds after Return.
- Expiration: GOAL REACHED and +10/Pause/Finish take precedence over any check-in.
- Minimized overlay: full controls/progress hidden; the restored expanded overlay should preserve active choice and current progress.
- Check accessibility and legibility at different system font sizes, RTL titles, Android 11 and 15; no distracting animation, no additional notification sound.

## v0.4.6 provisional companion moods (pending device verification)
- Focus idle/active: plain cat emoji, no additional text after previous transient feedback has expired.
- Pause: sleeping emoji and "Ringo is resting with you."
- Resume: active expression and regular status; time remains unchanged while paused.
- Drifted: reassuring no-judgment microcopy. Return: a happy cat and a brief "Nice return" message for about eight focused seconds.
- Timer reached: celebratory expression and short confirmation, while +10/Pause/Finish remain available.
- Compact mode: companion face updates; returning to expanded mode restores the current state.
- All cat faces are **temporary emoji placeholders**. Final Ringo character artwork is not yet implemented and requires approved assets; emoji appearance varies by Android device.
- No audio, haptic feedback or automatic app monitoring was added. Check overlay height/touch behavior around system bars and long Persian task titles on device.

## 2026-12-06 real-device check: early successful finish, imported history, debug signature conflict
- User installed latest debug prototype only after an Android **"App not installed as package conflicts with an existing package"** error. User elected to uninstall an earlier debug build, then reimport a previously exported JSON backup. Import and displayed history worked on device.
- Screenshot shows **5 finished sessions, 27m 28s focused** with card states, plus an active 15-minute session with lavender progress bar.
- One session was "Komak be mohsen" (helping a friend) with **11m 7s focused**, task marked completed. User reports the real-world task was fully achieved well before its planned 15-minute focus interval. All check-in buttons worked as expected in the tested session; the 15-minute deadline prompt was not reached, so **remains untested in this session**.
- Design conclusion: finishing early and reaching the underlying task objective must count as success, independent of filling the timer. Do not infer success solely from the timer, and do not call a session failure because its planned duration was not reached.
- The package conflict most likely relates to inconsistent debug signing, but the screenshot alone does not establish a definitive cause; stable signing / Play Protect remain deferred by user's explicit prototype workflow preference.
- v0.4.7 Journey now distinguishes "Finished before timer" from "Timer goal reached" and lets the user explicitly rate goal achievement. **This UI is source-implemented, not yet phone tested.**
- QA: finish 11 of 15 minutes → summary says early with 4m remaining and offers goal outcome; finish after timer → says reached target; open focus (no target) → no timed status; marking session goal achieved must remain separate from task Completed/Reopen action.

## Real-device user observations — December 6, 2026, 04:04–04:23 (screenshots)
- Android installer showed **"App not installed as package conflicts with an existing package"** when attempting to layer another debug APK over the installed one. This is compatible with signing-certificate mismatch, but was not proven by a signature comparison.
- User elected to uninstall an earlier app build, install a fresh build, and import the latest JSON backup; **Export/Import was reported working**. This does not yet establish integrity across all backup cases.
- User completed a real-world task **"Komak be mohsen"** (helping a friend) in **11m 07s focused**, shorter than the planned 15 minutes. They selected Finish because the real task was completed; this is a successful task outcome, not a failed timer. A separate screenshot shows the task marked completed in Journey.
- A separate 15-minute focus titled "Working and Upgrade RF" appeared with normal overlay timer and violet progress indicator at ~03:03–03:18; Pause/Finish buttons were visible and user reported controls working.
- Journey screenshot showed **5 saved sessions / 27m 28s focused** and task cards, plus working Backup/Import entry point.
- The user did not observe the 15-minute goal prompt in that particular early-finished session. Do not mark the timer-end behavior broken based on this test; user finished before expiration.
- Product implication: distinguish a *planned duration* from a *task completion*. Recognize successful early finish; avoid suggesting a user must fill their timer to achieve their goal.

## December 6, 2026 follow-up — check-ins and visual focus
- User provided real screenshot of a Supportive 15-minute focus: check-in at **05:10 / 15:00**, showing companion hint, violet progress bar, Yes/Drifted/Break and Snooze.
- Second screenshot shows another check-in at **10:55 / 15:00** while user was working in ChatGPT, demonstrating the check-in repeats after interaction (actual response timing influences the interval).
- User asks for **calm looping motion** conveying concentration, and for **live current-task progress on the main Ringo Focus screen** rather than a static task list while a focus is active.

## v0.4.9 QA: live Home and subtle breathing
- Start a 15m Supportive session, leave and reopen Ringo Home: the active session panel must show task title, increasing elapsed/target, bar, pause/resume and finish. Opening Home must not create another session.
- Pause from Home, verify timer and progress bar freeze both on Home and floating card; Resume resumes the *same* focus.
- Finish from Home or overlay, confirm the active panel disappears and Journey has only one finished session.
- While a session is active, attempt Start Focus from New Focus: reject replacement to prevent losing unsaved session.
- Start Open Focus: hide target progress bar; show increasing elapsed and Open focus label.
- Overlay cat's breathing scale cycles subtly while actively focusing; stops on Pause, Check-in and Goal reached, and honors Android animator disabled/reduced motion setting.
- Check keyboard overlap, narrow screen, long Persian titles, repeated Home/background transitions and Android 11/15.
- In-process live status resets after process death or service destruction; it does not pretend a non-persisted session is still running.
- No new third-party app monitoring permission or microphone is used.

## v0.4.9 real Android smoke test (2026-12-06 ~04:47–04:49)
- User installed 0.4.9 and provided overlay screenshots at 00:30 / 01:00 and paused at 00:47 / 01:00, showing expected Pause→Resume controls and resting companion message.
- Journey screenshot shows one task, "install and test RF 0.4.9", with three focus sessions totaling 2m 37s, preserved as one grouped task rather than duplicated task cards.
- User tested session result options and Home screen; no active Home dashboard screenshot yet, so do not mark it device-verified.
- Three expanded sessions make the Journey card very tall and difficult to scan, prompting compact, independently expandable session details.

## v0.4.10 compact Journey QA (not yet phone tested)
- Expand a task containing 3+ sessions. Each session should initially show sequence, date, focused time, result label, and **View details**; full action row and optional check-in details stay hidden.
- Tap View details, edit result, then verify the same item remains open and scroll does not jump back to the top.
- Tap Hide details, verify details collapse. Highlighted session opened from finish notification should be expanded automatically.
- Expand/collapse task groups after scrolling and check that viewport is preserved without skipping the selected task.
- Delete a session from its expanded panel, verify session counts and total focus update without duplicate items.
- Verify old imported records, long Persian task titles, Android 11 and 15, and Home navigation.

## v0.4.11 bilingual preview (code only until device QA)
- Home now has an explicit language toggle **فارسی / English**. Selection is stored on the device and shared with the overlay service.
- Core Home form, timer presets, check-in modes, active session status, overlay controls, check-in prompts and session notifications are translated in Persian mode; English remains available.
- Task titles and previously saved records are never translated, renamed or migrated when changing language.
- This is a **first bilingual preview**, not full Persian localization: Journey, backup screen, historical outcome labels, RTL layout mirroring, font selection and all accessibility copy still require follow-up.
- On device: switch to Persian, start a 1-minute test, pause/resume, check goal reached, inspect notification and overlay, finish; switch back to English; verify the active session and records stay intact.
- Test long mixed-script task titles and right-to-left input; verify buttons do not overlap at increased accessibility font size.
- Changing language during an active focus may require re-rendering the floating overlay (e.g. pause/resume) for all strings to refresh. This is a known alpha limitation.

## v0.4.12 Persian Journey and Backup localization (device tests pending)
- In **فارسی** mode: Journey header, task groups, session compact rows, expanded outcome buttons, post-Finish summary and deletion warnings are localized.
- Backup export/import page and its confirmations are localized; import still merges by session ID; no data format change.
- App language toggle remains in Home. Stored task titles and JSON backup contents remain unchanged.
- Text direction for Journey/Backup labels follows the selected locale; mixed Persian/Latin task titles remain readable.
- Test: in Persian, finish early, tap session summary notification, mark task complete, reopen it, expand session details, export, import same backup, confirm no duplicates and switch back to English.
- **Known remaining tasks:** proper resource-string system, more comprehensive RTL layout mirroring, Persian locale fonts, digit conventions, some technical error strings, and accessibility verification. Do not call this fully localized yet.

## 2026-12-06 Persian device screenshots / RTL test observations
- User tested the bilingual Persian interface, overlay countdown/goal prompt, compact mode, active Home dashboard and translated Journey.
- Mixed English task names are preserved (e.g. "Upgrade & Test RF 0.4.13"); task titles are user content, never translated automatically.
- Persian Home showed a confusing mixed-direction elapsed/target readout (for example target 11:00 appearing visually before elapsed 02:03), motivating explicit LTR isolation for clock ranges.
- Journey displayed raw Latin short durations such as "52m 49s" amid Persian text, motivating human-readable Persian duration formatting.
- A floating overlay obscures app content when placed over Ringo Home/Journey, as it does over other apps. This is a separate visual UX consideration, not a proven bug; consider context-aware auto-collapse after user opt-in.
- The user reported continuing to test v0.4.12. This screenshot alone does not certify all features.

## v0.4.13 RTL readability smoke tests (device validation pending)
- In Persian and English, compare a live timed 1-minute focus on Home and overlay: the logical text must be **elapsed / target** (e.g. 00:25 / 01:00), with no visually reversed order.
- Compact floating overlay must retain correct ordering, including when dragged between apps and on mixed-script screens.
- At goal reached, still show actual elapsed followed by the translated goal label.
- In Journey, aggregate time, task total, session time, pause duration, and remaining time should be readable in Persian words in Persian mode; English mode must remain unchanged.
- Verify changing language does not alter saved timestamps, titles, session totals, or JSON backup.
- Check wide/large fonts, long bilingual task titles, notification wording and Arabic/Persian script shapers on Android 11 and 15.

## v0.4.14 intelligent in-app overlay regression (not yet phone tested)
- During an active 1-minute or 15-minute focus, navigate from another app back to Ringo Home: the redundant overlay should **auto-compact** while the live Home panel remains visible. It should not delete or restart the current session.
- Navigate Home → Journey → Backup → Journey while the session is active: compact status should remain stable; activity transitions should not create repeated full-size flashes.
- Leave Ringo for another app: the overlay should return to its prior manual size preference. Dragging, compacting and expanding should still work.
- Tap the Ringo emoji while inside the app to manually **expand** the card; tap again to minimize. Manual expansion should survive normal internal screens until leaving the app.
- If the goal prompt (+10 / Pause / Finish) or check-in (Yes / Drifted / Break / Not now) is active, it should **remain expanded even inside Ringo**, so actionable choices are never hidden by auto-compact.
- Pause/resume and end a session from either floating overlay or Home; ensure only one session is saved to Journey.
- Verify with Android 11 and 15, landscape, long mixed Persian/English title, large font, reduced animation and drag positions.
- No new Android permission added. App visibility is tracked only for Ringo's own Activities, not other apps; nothing about foreground app names or external screen content is collected.

## v0.4.14 real device confirmation (2026-12-06)
- User confirmed **Smart Overlay auto-compacted successfully** when opening Ringo screens during the real-device test.
- No new crashes or focus-loss were reported in this feedback; this does not certify every scenario (check-in/goal prompts while inside the app are still separate regression cases).

## v0.4.15 bilingual typography / spacing QA (source built; device testing pending)
- Shared Android system typeface fallback, explicit fa-IR / English text locale and first-strong script direction across Home, Journey, Backup and floating overlay.
- Persian labels align with text direction while action buttons stay centered; buttons can use up to 2 lines to avoid clipping long translated check-in choices.
- The Home footer reads the actual Android app version dynamically rather than showing a stale hardcoded prototype version.
- On both language settings, check Home task titles, spinner text, current-focus panel, Persian Journey details and Backup dialogs. Verify that long bilingual focus titles, accessibility larger font and narrow screen widths remain legible.
- Check 3-button check-in prompt: especially Persian “حواسم پرت شد”, and “۱۰+ دقیقه” on the goal prompt at larger font scales.
- Font clarification: **v0.4.15 uses Android system font fallback. Vazirmatn/Inter files have NOT been bundled**. A distinct font-license and packaging milestone remains open.
- No changes to timer persistence, session IDs, JSON backup structure or Play Protect/signing logic in this patch.

## v0.5.0 spoken return-to-focus smoke tests (device validation pending)
- In Home, confirm a new **Speak check-ins aloud (optional)** checkbox, default unchecked, persists across sessions and language switching. Quiet mode must never speak.
- English, Supportive, 1-minute test: at timer goal, *one* short English voice cue should sound in normal sound mode if an English TTS voice is installed, while goal choices remain visible and interactive.
- Persian, Supportive, 1-minute test: confirm Persian text remains correct. Persian speech depends on available Android TTS language pack; if unsupported, check-in must remain visual without crash.
- To test actual check-in, use Supportive with a 10+ minute session: at roughly 5 active focused minutes (not during Pause), a single short voice reminder should play; answering Yes, Drifted, Not now, or Break must not repeat voice unnecessarily.
- Repeat with screen locked and phone away; note actual elapsed time and battery settings. Doze may defer the existing Handler ticker and is **not guaranteed**. Record any lateness without claiming a passing timed test.
- Repeat during active telephone/VoIP call, vibrate/silent, full DND silence, media playback, and zero media volume: voice should be skipped. Capture unusual audio/notification behavior; earlier unconfirmed call disconnection reports remain open.
- Stop/finish early and confirm no further speech. Check if headset, Bluetooth output or TTS pack availability affect delivery.
- No microphone permission, speech recognition, third-party analytics, screen reading or external app monitoring has been introduced.
