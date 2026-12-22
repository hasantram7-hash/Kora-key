# Kora Keys — Build & Release Signing Instructions

> **Environment note**: This repository's native Android project lives in `/android/`. The build workflow runs in GitHub Actions (`.github/workflows/build-android-apk.yml`) or locally inside Android Studio / a machine with JDK 17 and Android SDK 35.

---

## 1. Prerequisites

- **JDK 17** (Temurin / JetBrains Runtime / Android Studio bundled JDK)
- **Android Studio** (Ladybug 2024.2+ recommended) with:
  - **Android SDK Platform 35**
  - **Android SDK Build-Tools 35.0.0**
- **Gradle 8.9** (bundled by Android Studio, or installed via SDKMAN / Homebrew)

> Note on Gradle wrapper: `gradle/wrapper/gradle-wrapper.properties` is included and pinned to Gradle `8.9`. Because binary JAR files cannot be generated in a Node-only environment, the binary `gradle-wrapper.jar`, `gradlew`, and `gradlew.bat` files should be generated once on a machine with Gradle installed:
>
> ```bash
> cd android
> gradle wrapper --gradle-version 8.9
> ```
>
> GitHub Actions already works without `gradlew` because `.github/workflows/build-android-apk.yml` uses `gradle/actions/setup-gradle@v4` with `gradle-version: '8.9'`.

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
gradle testDebugUnitTest assembleDebug
```
Or after generating the wrapper:
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```

Install on a connected phone or emulator:
```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

---

## 3. Generate a Release Keystore (Never Commit It)

**Never commit `*.jks`, `*.keystore`, `*.p12`, or `key.properties` to Git.** They are already blocked in both root `/.gitignore` and `/android/.gitignore`.

Generate a new signing keystore outside your repository directory:
```bash
keytool -genkeypair -v \
  -keystore ~/secure/kora-keys-release.jks \
  -alias kora_keys \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

Keep a secure offline backup of this keystore and its passwords. If you lose it, you cannot publish updates signed with the same identity.

---

## 4. Build a Signed Release APK Locally

`android/app/build.gradle.kts` reads signing credentials strictly from environment variables (never hardcoded files):

```bash
export KEYSTORE_PATH="$HOME/secure/kora-keys-release.jks"
export KEYSTORE_PASSWORD="YOUR_KEYSTORE_PASSWORD"
export KEY_ALIAS="kora_keys"
export KEY_PASSWORD="YOUR_KEY_PASSWORD"

cd android
gradle assembleRelease
```

Output path:
- Signed: `android/app/build/outputs/apk/release/app-release.apk`
- If no signing env vars are provided, Gradle outputs an **unsigned** APK: `android/app/build/outputs/apk/release/app-release-unsigned.apk`.

---

## 5. Automated APK Builds & Releases via GitHub Actions

Workflow file: `/.github/workflows/build-android-apk.yml`

### What the workflow does automatically
1. Checks `AndroidManifest.xml` to verify zero `INTERNET` and zero `READ_MEDIA_IMAGES` permissions exist.
2. Runs unit tests (`gradle testDebugUnitTest`).
3. Builds `app-debug.apk` (`gradle assembleDebug`) and uploads it as artifact **`kora-keys-debug-apk`**.
4. Builds `app-release.apk` (signed if GitHub Secrets are set, otherwise unsigned) and uploads it as artifact **`kora-keys-release-apk`**.
5. When you push a version tag (`v1.0.0`), attaches the APKs to a **GitHub Release**.

### Optional: Configure Signed Release Secrets on GitHub
Encode your keystore to Base64 without line breaks:
```bash
base64 -w 0 ~/secure/kora-keys-release.jks > keystore.b64.txt
```
Copy the contents into **GitHub Repo → Settings → Secrets and variables → Actions → New repository secret**:
- `KEYSTORE_BASE64`: contents of `keystore.b64.txt` (delete the local temp file afterward)
- `KEYSTORE_PASSWORD`: keystore password
- `KEY_ALIAS`: key alias (e.g. `kora_keys`)
- `KEY_PASSWORD`: key password

### How to download the built APK
1. Open your repository on GitHub → **Actions** tab.
2. Click the latest successful **Build Android APK** workflow run.
3. Under **Artifacts**, download **`kora-keys-debug-apk`** (extract the `.zip` to get `app-debug.apk`).
4. Transfer `app-debug.apk` to your Android device and tap to install (allow **Install unknown apps** when prompted).
5. Open **Kora Keys** → tap **Enable Kora Keys** → toggle on in **Settings → System → Languages & input → On-screen keyboard** → tap **Choose Input Method** → select **Kora Keys**.
