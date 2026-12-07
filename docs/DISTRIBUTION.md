# Distribution & public launch

2026-12-07 — planning only. Tracker: [#11](https://github.com/amir-homous/ringo-focus/issues/11). Current repository baseline is Android alpha v0.4.15, versionCode 20, applicationId com.ringofocus.app, minSdk 26, target/compileSdk 35. No store approval or public release is claimed.

## Release sequence

| Gate | Channel | Exit criteria |
| --- | --- | --- |
| A | Private signed candidate | Security warning investigated and resolved; stable signing strategy and device QA |
| B | Controlled early access | Opt-in testers, verified upgrades/restore, critical bugs resolved |
| C | GitHub Releases / Bazaar / Myket | Store eligibility and requirements verified; signed artifacts, privacy URL, listing and support |
| D | Google Play | Verified developer account, required testing, policy declarations, production approval |
| E | Wider launch | Store links, feedback loop, launch creative and accurate case study |

These gates are independent of existing feature version numbers. Galaxy Store may be evaluated later; iOS needs a separate implementation and is not in first scope. Proposed initial positioning: free, no ads, no mandatory account.

## Technical checklist

- [ ] Resolve Play Protect harmful-app warning (#5); review exact warning and dependencies; document outcome. Do not bypass protection.
- [ ] Decide permanent signing strategy before first public release: Android updates require matching application ID and app-signing certificate. Coordinate Play App Signing and any independently distributed APKs before enrollment; distinguish upload key from app signing key. Never commit or share private key material.
- [ ] Use existing manual signed-candidate workflow after owner configures secrets; extend to signed AAB and verify APK/AAB, checksum, signing fingerprint and monotonic versionCode. No automatic publishing.
- [ ] Test migration from debug builds via export/import; release-key mismatch prevents ordinary in-place upgrade. Test release-to-release upgrade with saved history.
- [ ] Verify current target API requirement before submission; current SDK 35 may need upgrading.
- [ ] Review manifest permissions SYSTEM_ALERT_WINDOW, FOREGROUND_SERVICE, FOREGROUND_SERVICE_SPECIAL_USE and POST_NOTIFICATIONS. Document user-initiated floating reminder, persistent notification, stop controls, denied-permission behavior and specialUse rationale; prepare Play declaration and demonstration video if required.
- [ ] QA Android 11/15 and current supported OS versions: lock screen, background, battery restrictions, calls, pause/resume, process restart, permission revocation, backup and RTL.
- [ ] Audit dependencies, storage and data flows; publish accurate privacy policy at a stable public URL and complete applicable store disclosures. Local task titles/timestamps and unencrypted user exports require clear explanation. Re-audit when introducing sync or analytics.
- [ ] Decide source/art/font licensing and verify launcher icon, accessible bilingual UI and support contact.

## Store preparation

| Channel | Owner / team actions |
| --- | --- |
| GitHub | Signed versioned release APK, checksum, release notes, installation and upgrade guidance |
| Bazaar | Verify account eligibility, identity, fee, accepted package formats and overlay policy; Persian listing and screenshots |
| Myket | Same checks independently; Persian listing and screenshots |
| Google Play | Verify country/account eligibility and identity, fee, current personal-account test cohort/duration, target API, Play App Signing, AAB, Data safety, foreground service declarations, content rating and production access |

Official starting points (requirements and fees must be rechecked before registration/submission):
- https://play.google.com/console
- https://support.google.com/googleplay/android-developer/
- https://developers.google.com/android/play-protect/warning-dev-guidance
- https://developers.cafebazaar.ir/
- https://developer.myket.ir/

No account creation, payment, submission or collection of tester personal data is part of this document. The owner must use truthful identity and eligible account details.

## Listing and launch assets

- [ ] Final launcher icon and brand art; Persian/English short and full descriptions.
- [ ] Real device screenshots: Home, floating reminder, check-in, Journey, backup; no private task text.
- [ ] Feature graphic and short product demo; avoid unsupported claims about health, AI or cross-device sync.
- [ ] Public landing page, privacy policy and support links.
- [ ] Consent-based tester invitation and feedback template (device, Android version, build, steps, expected/actual behavior; redact personal data).
- [ ] Preserve real development milestones/screenshots for the personal AI collaboration case study; verify timeline and claims.
- [ ] After approval, measure installs, feedback, critical defects and repeat use where measurable without covert tracking.

## Ownership and scope

Continue normal companion/RTL work in parallel. Release gates cannot be waived for broad promotion. Owner handles account verification, signing secrets, license and final publication decisions. No claim that signing alone clears Play Protect or guarantees store acceptance.
