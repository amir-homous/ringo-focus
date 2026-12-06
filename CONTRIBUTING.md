# Contributing to Ringo Focus

Thanks for taking an interest in this small Android-first experiment.

## Current status
The repo is publicly readable and contains a working proof-of-concept. Public visibility alone **does not grant a license** to reuse or redistribute the code; a license decision is pending. Until then, please open issues and discuss contributions first.

## How to help
- Test the APK on different Android versions; share device, OS, steps and expected/actual result.
- Report issues with reproducible steps and screenshots without private user information.
- Suggest accessibility, non-visual focus and distraction-free UX improvements.
- For code changes: open a focused issue first, avoid unrelated refactors, and explain how you tested.

## Guidelines
- Never collect screen content, foreground app lists, microphone audio or location without explicit informed consent.
- Avoid shaming, streak pressure, manipulative urgency and constantly blinking prompts.
- Keep Android permission requests minimal; provide an explanation before asking.
- Use only original or appropriately licensed character, font, sound and image assets.
- Do not include secrets, signing keys, tokens, personal information or copyrighted art in commits.

## Build
Use the GitHub Actions workflow `Android debug APK` or Gradle with Android SDK 35 and JDK 17. First-time builds require downloading dependencies.
