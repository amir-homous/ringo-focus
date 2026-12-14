# Ringo Focus — Living roadmap

**2026-12-06** — public repo, early Android two-device smoke test. These are plans, not shipped features.

| Stage | Goal | Status |
| --- | --- | --- |
| 0.1 | One task; draggable expanded/compact Android overlay; manual finish; foreground notification | Built, smoke-tested on two Android devices |
| 0.2 | Open/timed sessions; 15/25/45/60-min presets; pause/resume/finish; gentle end-of-target suggestion; fix elapsed timer on minimize | Built; phone smoke test |
| 0.3 | Local focus history, optional outcome, finish summary notification, UI spacing refinements | Built and phone smoke-tested |
| 0.4 | Task-first Home, group sessions in Journey, task status separate from session outcome, safe-area UI and exact +10-minute target | Alpha code; build and device validation pending |
| 0.5 | Session history, feedback and usability research; stable release signing and simple public releases | Planned |
| 0.6 | Cross-device account/sync (Android + Linux desktop), opt-in only | Exploration |
| 0.7+ | Invite-based shared focus rooms, shared goal/timer and optional chat | Exploration |

## Prioritization
1. Reliable session controls, time and user safety.
2. Real-world **away-from-screen** scenarios (exercise, reading, chores).
3. Ringo's visual personality without distracting motion.
4. Social presence without surveillance; chat only after room model and moderation.
5. Cross-platform compatibility once the Android core is trustworthy.

## Ideas inbox
- User-adjustable focused vs idle prompts without monitoring third-party apps.
- A lightweight home screen widget or lock screen notification.
- Non-visual confirmation tone for offline workouts (optional).
- Shared focus streaks? Validate user value before adding gamification.

## Decisions log
- 2026-12-06: Android-first, Linux later, iOS not in the first scope.
- 2026-12-06: Ringo proposes choices when a timer ends; never forces session end.
- 2026-12-06: Focus includes offline activities; do not tie the product to active phone use.
- 2026-12-06: Shared focus and chat are future features, not part of MVP.
- 2026-12-06: Keep public repository, but clarify license before accepting contributed code.

## Updated sequence (2026-12-06)
- Next: voice/audio/haptics for **offline** focus, including exercise; all reminders opt-in.
- Then: approved Ringo art and motion, Android accessibility, stable APK signing and public Releases.
- Longer-term: user-controlled sync across devices and optional shared focus rooms/chat.
- v0.3 only persists explicitly finished sessions. Crash recovery and backup need separate work.

## Additional roadmap decisions (December 6, 2026)
- Introduce stable task IDs and task-specific summaries before implementing projects/subtasks. v0.4 groups legacy sessions by normalized title; identical task names can collide.
- Support Persian and English, proper RTL/LTR mirroring, and locally bundled open-licensed fonts (evaluate Vazirmatn for Persian and Inter for English; preserve OFL licenses). This is planned, not shipped in v0.4.
- A timed check-in should never interrupt a voice call by design; verify notification/overlay behavior on both Android 11 and 15 and investigate reported call disconnections without assuming causality.
- Preserve development screenshots, actual timestamps and technical milestones for a truthful personal case study of idea-to-working-prototype with AI assistance.
- Plan a consent-based small tester cohort and later public Release/Play Store promotion; don't treat raw GitHub Actions debug APK as an unrestricted general release.
- Improve history export/backups and stable release signing before asking testers with valuable local data to upgrade often.

## Release blockers from live v0.4 testing
1. **Play Protect harmful-app block** (#5): investigate classification/security first. No broad APK promotion until resolved.
2. **Data-safe upgrades** (#3): stable signing, verified in-place upgrade, export/backup path for existing focus history.
3. **Task IDs and understandable status semantics** (#6): task versus focus session, continuation as a new session on the same task, legacy migration.
4. **Accessibility/localization**: Persian/English with true RTL and licensed fonts, as a distinct milestone; approved Ringo art later.
5. **Session restart / call interruption QA** (#4): avoid implying notifications caused call disconnects without tests.

## Product principle clarified
Projects are optional future containers. The core MVP has Tasks and Focus Sessions only, with distinct identities and lifecycle states. Finish ends a session; Mark task complete closes a task. Pause resumes the **same** session, while Continue starts a **new** session for the same task.

## Focus-first development decision (2026-12-06)
- User prioritizes developing core focus companion and experimentation over projects/subtasks.
- Current quick-iteration policy: **defer Play Protect investigation and migration of current locally saved data**, while keeping both issues tracked for before external beta/public release. Tester may manually reinstall with explicit acceptance of data loss; do not claim a debug APK is safe/public-ready.
- v0.4.3 adds **opt-in** Quiet (off by default), Gentle (10 focused minutes), and Supportive (5 focused minutes) check-ins on the overlay; "Drifted" opens a nonjudgmental return-or-break choice; no monitoring of foreground apps.
- Next: actual device trials for check-in timing, distraction recovery, timer-end priority, Persian RTL and future companion visuals. Ringo Companion + Cozy Universe remains the selected narrative. Shared cooperative focus rooms remain an idea, not current scope (#9).
- Signing key setup with Ubuntu computer is scheduled as a user reminder; do not block Android alpha experimentation on it.

## Early completion principle (2026-12-06 device feedback)
- User planned 15 minutes for "Komak be mohsen" but actually finished the real task in 11m 07s, selected Finish and marked the task complete. This is a **successful** task outcome; do not score it as a failure because timer remained.
- Session `Finish` means stop timing and save actual focus time. Task status is a separate voluntary decision. Do not silently auto-complete a task solely on timer expiry or session Finish.
- v0.4.8 introduces a focused post-session summary (opened from the saved-session notification) with `Task finished` versus `Keep task open`, and an explicit early-success message.
- Underlying grouping still uses normalized task title and will eventually need stable task IDs; don't build a broad project/subtask hierarchy now.
- Device test confirmed manual JSON backup restore after an uninstall/reinstall, but debug-signature conflicts continue; defer release-security work until the planned computer session without losing tracking of those blockers.

## Distribution & Public Launch (2026-12-07)

Parallel release-readiness track: [distribution plan](DISTRIBUTION.md) · [tracker #11](https://github.com/amir-homous/ringo-focus/issues/11). Private signed candidate → controlled early access → eligible GitHub/Bazaar/Myket channels → Google Play testing and approval → wider promotion. Resolve Play Protect (#5), signing/migration (#3), permission/policy audit and privacy/listing QA before external beta. Existing feature milestones remain unchanged; store gates are independent of version numbering. No public release yet.

## v0.5.0 — Focus return with optional spoken cues (2026-12-14)

**User need:** after several days of real use, the user often sets the phone aside. Visual check-ins alone may go unnoticed. Prioritize a practical, low-distraction voice cue over new task hierarchy, complicated gamification, or fancy mascot animation.

**Implemented in alpha source:**
- A user-controlled **Speak check-ins aloud** toggle in the session start form. Default **off**; stored locally for the next session. Requires Gentle (10 focused minutes) or Supportive (5 focused minutes); Quiet remains silent.
- On a check-in, one brief localized Android text-to-speech prompt; at the timer target, one localized goal message. No repeated beeping or nagging, and no forced session finish.
- Skip voice when Android is in a call/communication mode, ringer Silent/Vibrate, DND total silence, media playback, or media volume zero; follow current Persian/English selection.
- Uses the device's configured TTS engine; Persian voice availability and whether synthesis requires network depend on Android voice packs. No microphone, speech recognition, third-party recording API, or app-monitoring permission added.
- Do not claim precise timing while Android is asleep: the existing 1-second in-process Handler loop may be delayed by Doze/power restrictions. Reliability of off-screen check-ins needs Android 11/15 device tests.

**v0.5.x next priorities after voice smoke test:**
1. **Check-in reliability while the display is off**, with explicit battery-conscious approach and no alarm abuse; verify actual timing first.
2. **Focus Anchor (optional next step)**: one concrete next action, shown on Drifted → Return to help regain direction, without adding projects/subtasks.
3. **Customizable check-in cadence and delivery** (visual, voice, quiet), optional replay on request, and respecting calls/other audio sessions.
4. **Ringo-specific audio identity** and lightweight voice packs after validating accessibility, permissions, user feedback and sound quality.
5. Quality/accessibility, licensed fonts, stable signing and security blockers before public beta.
