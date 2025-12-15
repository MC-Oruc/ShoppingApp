# Releasing APKs (GitHub Releases)

This repo can publish APKs to **GitHub Releases** automatically via GitHub Actions.

## How it works

- The workflow file: `.github/workflows/release-apk.yml`
- Trigger: push a tag like `v1.0.0`
- Build task: `assembleRelease` (via the repo script)
- Output: uploads the generated APK (and a `.sha256` checksum) to the created GitHub Release.

## Important: updates require consistent signing

Android requires APKs to be signed.

If you want users to install updates **over** a previous version (without uninstalling), every release must be signed with the **same signing key**.

- ✅ Same key every time → users can update normally
- ❌ Different key → Android blocks the update and may require uninstall/reinstall

Even if you don’t plan to publish to Play Store, a stable signing key is still required for smooth updates.

## Recommended: GitHub Secrets (for consistent signing)

Add these in **Repo → Settings → Secrets and variables → Actions → New repository secret**:

- `ANDROID_KEYSTORE_BASE64` — the keystore file (JKS) encoded as base64
- `ANDROID_KEYSTORE_PASSWORD` — keystore password
- `ANDROID_KEY_ALIAS` — key alias
- `ANDROID_KEY_PASSWORD` — key password

> Note: The build uses these via environment variables (`ANDROID_KEYSTORE_PATH`, etc.).
> If they are missing, builds may still succeed, but **updates across releases are not guaranteed**.

## Step-by-step (Windows)

### 1) Create a keystore (one-time)

You can create a signing key with the JDK tool `keytool`.

- Pick a safe folder *outside* the repository (recommended).
- Choose strong passwords.

Example:

- Keystore file: `C:\keys\shoppingapp-release.jks`
- Alias: `shoppingapp`

### 2) Base64-encode the keystore

GitHub Secrets store text, so we store the keystore as base64.

PowerShell example:

- Read bytes → base64 string

### 3) Add GitHub Secrets

Create these repository secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

### 4) Publish a release

Push a version tag to trigger the workflow:

- `v1.0.0`, `v1.0.1`, ...

The workflow will:

- build `Release`
- create a GitHub Release
- upload the APK + `.sha256`

## Keep it safe

- Do not commit the keystore to the repo.
- Back up the keystore and passwords. If you lose them, you cannot publish updatable APKs for the same app signature.
