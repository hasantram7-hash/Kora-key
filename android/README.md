# Kora Keys — Native Android Keyboard (Kotlin + InputMethodService)

This folder (`/android/`) is the complete, standalone, offline-first Android Studio project for **Kora Keys**, a real system-wide Android keyboard built with Kotlin, `InputMethodService`, a native `Canvas` keyboard surface, Room, DataStore Preferences, Android Keystore AES-256-GCM encryption, and Jetpack Compose companion screens.

## Download the APK via GitHub Actions (No Local Setup)
1. Push this repository to GitHub (the workflow at `/.github/workflows/build-android-apk.yml` triggers automatically on push to `main`/`master` or via **Actions → Run workflow**).
2. Open your repository on GitHub and click the **Actions** tab.
3. Select the latest **Build Kora Keys Android APK** run.
4. Under **Artifacts**, download:
   - **`kora-keys-debug-apk`** (`app-debug.apk` — installable immediately for testing)
   - **`kora-keys-release-apk`** (`app-release-unsigned.apk`, or signed `app-release.apk` if signing secrets are configured)
5. Unzip the downloaded artifact and install the `.apk` on your Android device (enable *Install unknown apps* if prompted).
6. For GitHub Releases, push a tag such as `v1.0.0`—the workflow attaches both APKs to the Release automatically.

## Optional Signed Release APK Secrets (GitHub)
Never commit `.jks` or `.keystore` files. To produce a signed release APK in CI, add these four **Repository Secrets** in GitHub (**Settings → Secrets and variables → Actions**):
- `KEYSTORE_BASE64` — base64-encoded contents of your `.jks` keystore (`base64 -w0 release.jks`)
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

## Build & Install Locally in Android Studio
1. Open the `/android/` directory directly in **Android Studio** (JDK 17 + Android SDK Platform 35).
2. Allow Gradle sync (`Gradle 8.9`, `AGP 8.7.3`, `Kotlin 2.0.21`, `KSP 2.0.21-1.0.28`, `Room 2.6.1`, `DataStore 1.1.1`).
3. Run unit tests:
   ```bash
   gradle testDebugUnitTest
   ```
4. Build debug APK:
   ```bash
   gradle assembleDebug
   ```
   Output: `app/build/outputs/apk/debug/app-debug.apk`
5. Build release APK (set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` env vars to sign):
   ```bash
   gradle assembleRelease
   ```
6. Install via ADB:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## Enable & Select on Android
1. Open **Kora Keys**.
2. Tap **Enable Kora Keys** (**Settings → System → Languages & input → On-screen keyboard**).
3. Tap **Choose Input Method** and select **Kora Keys** as the default keyboard.
4. Test typing inside WhatsApp, Chrome, Messages, Search fields, and password fields.

## Privacy Guarantees
- Zero Firebase (no Auth, Firestore, Storage, Analytics, Crashlytics).
- Zero `android.permission.INTERNET` permission in `AndroidManifest.xml`.
- Zero `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` (uses Android Photo Picker).
- Zero Accessibility Services or screen recording.
- `android:allowBackup="false"` + `res/xml/data_extraction_rules.xml`.
- Password fields and Incognito mode disable learning, suggestions, and clipboard capture.

## Documentation
- [BUILD_INSTRUCTIONS.md](./BUILD_INSTRUCTIONS.md) — Android Studio setup, generating `gradlew`, debug APK, and release signing with `keytool` / GitHub Secrets.
- [TESTING.md](./TESTING.md) — Real-app QA checklist (WhatsApp, Chrome, password fields, rotation, API 26–35).
- [FEATURE_STATUS.md](./FEATURE_STATUS.md) — Honest status of completed, optional, and unexecuted features.
- [PRIVACY_AND_SECURITY.md](./PRIVACY_AND_SECURITY.md) — Security invariants and Keystore details.
- [THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md) — Permissive dependency licenses.

## Verification Status
This source project was prepared in a Linux web container without a JDK, Gradle, or Android SDK installed. Unit tests and APK compilation are configured to execute automatically in GitHub Actions or locally in Android Studio.
