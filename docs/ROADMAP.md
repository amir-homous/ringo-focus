# Ringo Focus — Living roadmap

**2026-12-06** — public repo, early Android two-device smoke test. These are plans, not shipped features.

| Stage | Goal | Status |
| --- | --- | --- |
| 0.1 | One task; draggable expanded/compact Android overlay; manual finish; foreground notification | Built, smoke-tested on two Android devices |
| 0.2 | Open/timed sessions; 15/25/45/60-min presets; pause/resume/finish; gentle end-of-target suggestion; fix elapsed timer on minimize | Built; phone smoke test |
| 0.3 | Session history, optional outcome, finish summary notification, UI spacing fixes, continue a task | Build/device validation pending |
| 0.4 | Ringo's approved art assets and motion; draggable persistence; optional opacity & card size; RTL and accessibility pass | Planned |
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
