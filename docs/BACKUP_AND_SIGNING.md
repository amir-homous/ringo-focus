# Ringo Focus — Backup, upgrades and signing

## Release status (2026-12-06)

v0.4.2 adds **Export / Import backup** in Journey via Android's system document picker. It is not a public release or a Play Protect clearance.

### Export / restore
1. Open **Journey → Export / Import backup → Export backup**.
2. Choose a safe private location for the JSON file. Focus titles and timestamps are personal information; don't upload it to a public issue or repo.
3. Confirm the file exists using the device Files app, and preferably keep a second copy off the phone.
4. To restore after a fresh install: **Journey → Export / Import backup → Import backup** and select that same JSON file. Review the session count and confirm.
5. The import merges by session ID; repeated imports don't create duplicate session IDs, and current records are not deleted. Existing task-status choices take precedence over backup statuses.

**Important migration catch:** the installed v0.4.0/0.4.1 versions **do not contain Export backup**. Installing v0.4.2 over them must succeed as an in-place update *before* the button can protect their existing history. If Android refuses an in-place update with **App not installed**, do **not** uninstall the older app merely to get the backup feature: that will delete its local history. There is currently no tested recovery method for data from an uninstalled older build with `allowBackup=false`.

### Limitations
- Backups are plain, user-readable JSON, **not encrypted**. Sharing the backup shares your focus text/timestamps.
- The beta retains up to 500 sessions; imports are capped at 500.
- Backup export does not capture an active unfinished session. Finish it first.
- It doesn't include layout preferences or custom assets; it includes session records and task completion flags.
- Validate a round trip on a spare device before relying on backups for valued data.
- No Google Drive/cloud server sync, analytics tracking or account is used.

## APK signing

Current GitHub Actions uses `assembleDebug` on ephemeral GitHub-hosted runners. Debug signing keys can differ between runs. Android requires **matching package name AND signing certificate** to install an APK as an update. Increasing `versionCode` alone does not solve a certificate mismatch.

Next distribution milestone:
1. Generate a dedicated release keystore *outside* the public repository, store offline with a recovery copy and strong passwords.
2. Configure CI with encrypted GitHub Actions secrets or a controlled release machine. Never commit keystore, passwords, private keys or base64-encoded keystore to the repo.
3. Publish signed, versioned APK via GitHub Releases (after security review), record checksum and signing certificate fingerprint.
4. Validate in-place update from release vA to release vB on Android 11 and 15, with saved local history.
5. Inspect and resolve Play Protect warning before broad release; a release signature alone does not guarantee Play Protect approval.

**Signing caveat:** a new stable *release* key will not match debug builds that people already installed. An in-place debug→release upgrade cannot preserve the old app data by default. A successful export/import must be used where possible.

## Signed-candidate CI setup (prepared, not activated)

The public repo now contains `.github/workflows/android-signed-candidate.yml` and an opt-in Gradle signing config. The workflow is **manual only**, restricted to `main`, and does **not** create a GitHub Release or publish an APK publicly. It requires the user to provision a stable private key. No signing key has been generated or stored by the assistant.

### One-time: generate and protect your private release key

On a trusted local machine with JDK installed:

```bash
mkdir -p "$HOME/.local/share/ringo-focus-signing"
chmod 700 "$HOME/.local/share/ringo-focus-signing"
keytool -genkeypair -v \
  -keystore "$HOME/.local/share/ringo-focus-signing/ringo-release.jks" \
  -alias ringo-release \
  -keyalg RSA -keysize 3072 -validity 10000 \
  -storetype PKCS12
```

Set a strong **private** password when prompted. Keep a second securely encrypted offline copy of the `.jks` and password information. Do not send the key or passwords in chats, screenshots, issue comments, command outputs or commits. If the key is lost, updating sideloaded releases signed with it can become impossible.

### One-time: configure Actions Secrets

Go to **GitHub repository → Settings → Secrets and variables → Actions → New repository secret** and set:

| Secret | Value |
|---|---|
| `RINGO_KEYSTORE_BASE64` | Base64-encoded contents of the private `.jks` file (single line) |
| `RINGO_STORE_PASSWORD` | Store password selected during creation |
| `RINGO_KEY_ALIAS` | `ringo-release` |
| `RINGO_KEY_PASSWORD` | Alias/key password (often the same for PKCS12) |

On Linux, obtain base64 locally using `base64 -w 0 "$HOME/.local/share/ringo-focus-signing/ringo-release.jks"` and copy it **directly** into the GitHub secret input. Do not print it into publicly visible terminal logs, issue comments, or screenshots. GitHub secrets are encrypted at rest but CI jobs using those secrets can access signing material; restrict repository write/workflow access and review future workflow changes.

### Build a candidate

From the repository **Actions** tab, choose **Signed Android candidate (manual, not public release) → Run workflow → main**. CI verifies the signing signature, prints the public certificate fingerprint and SHA-256, then stores an authenticated **7-day artifact** named `ringo-focus-signed-candidate`.

This is a **candidate, not approval**. First run needs your secrets; no successful signed run has been verified yet. Keep GitHub Actions artifact access controlled and don't promote it while Play Protect warning #5 is unresolved.

### Upgrade caveat

The same package ID (`com.ringofocus.app`) with a **different signing certificate** cannot upgrade the currently installed ephemeral-debug-key build in place. Start using stable release signing only after existing important history is backed up and a migration approach has been device-tested. Old v0.4 installations without export cannot be made magically recoverable by CI configuration.

### Play Protect

Per Google's [developer warning guidance](https://developers.google.com/android/play-protect/warning-dev-guidance), review the precise warning category and audit the app before appealing an incorrect classification. Stable signatures may improve update continuity, **but do not guarantee** that a harmful-app warning disappears. Do not instruct users to disable Play Protect.

