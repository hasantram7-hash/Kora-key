# Kora Keys — Build & Release Signing Instructions

> **Environment note**: This repository's native Android project lives in `/android/`. The build workflow runs in GitHub Actions (`.github/workflows/build-android-apk.yml`) or locally inside Android Studio / a machine with JDK 17 and Android SDK 35.

---

## 1. Prerequisites

- **JDK 17** (Temurin / JetBrains Runtime / Android Studio bundled JDK)
- **Android Studio** (Meerkat 2024.3.1+ recommended for API 36 support) with:
  - **Android SDK Platform 36** (Android 16 — mandatory for new Google Play submissions since Aug 31, 2026)
  - **Android SDK Build-Tools 36.0.0**
- **Gradle 8.11.1** (bundled by Android Studio, or installed via SDKMAN / Homebrew)

> Note on Gradle wrapper: `gradle/wrapper/gradle-wrapper.properties` is included and pinned to Gradle `8.11.1` (matching AGP `8.9.1`). Because binary JAR files cannot be generated in a Node-only environment, the binary `gradle-wrapper.jar`, `gradlew`, and `gradlew.bat` files should be generated once on a machine with Gradle installed:
>
> ```bash
> cd android
> gradle wrapper --gradle-version 8.11.1
> ```
>
> GitHub Actions already works without `gradlew` because `.github/workflows/build-android-apk.yml` uses `gradle/actions/setup-gradle@v4` with `gradle-version: '8.11.1'`.

---

## 2. Build a Debug APK

### Option A: Android Studio (Recommended)
1. Open Android Studio → **File → Open…** → select the `android/` folder.
2. Wait for **Gradle Sync** to complete.
3. Choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Output path:
   ```
   android/app/build/outputs/apk/debug/app-debug.apk
   ```

### Option B: Command Line
```bash
cd android
gradle testDebugUnitTest lintDebug assembleDebug
```
Or after generating the wrapper:
```bash
cd android
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Install on a connected phone or emulator:
```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

---

## 3. Generate an Upload Keystore (Never Commit It)

**Never commit `*.jks`, `*.keystore`, `*.p12`, or `key.properties` to Git.** They are already blocked in both root `/.gitignore` and `/android/.gitignore`.

Generate a new upload keystore outside your repository directory:
```bash
keytool -genkeypair -v \
  -keystore ~/secure/kora-keys-upload.jks \
  -alias kora_upload \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

Keep a secure offline backup of this keystore and its passwords.

---

## 4. Build a Signed Release APK & App Bundle (`.aab`) Locally

`android/app/build.gradle.kts` reads signing credentials strictly from environment variables (never hardcoded files):

```bash
export KEYSTORE_PATH="$HOME/secure/kora-keys-upload.jks"
export KEYSTORE_PASSWORD="YOUR_KEYSTORE_PASSWORD"
export KEY_ALIAS="kora_upload"
export KEY_PASSWORD="YOUR_KEY_PASSWORD"

cd android
gradle assembleRelease bundleRelease
```

Output paths:
- Release APK: `android/app/build/outputs/apk/release/app-release.apk` (or `-unsigned.apk` if env vars omitted)
- Play Store AAB: `android/app/build/outputs/bundle/release/app-release.aab`

---

## 5. Automated Builds & Google Play Console Upload

Workflow files:
- `/.github/workflows/build-android-apk.yml` — Privacy check, unit tests, Android Lint, Debug APK, Release APK, Release AAB, SHA-256 checksums, GitHub Release on `v*` tags.
- `/.github/workflows/android-ci-lint.yml` — Fast PR checks (privacy + unit tests + Lint).

For complete GitHub Secrets setup, Google Play App Signing enrollment, and step-by-step `.aab` upload instructions, see [`../docs/PLAY_APP_SIGNING_AND_UPLOAD.md`](../docs/PLAY_APP_SIGNING_AND_UPLOAD.md).
