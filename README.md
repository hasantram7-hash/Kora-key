# Kora Keys

**Kora Keys** is an offline-first, privacy-hardened Android keyboard built around monochrome precision, zero Firebase, and zero `INTERNET` permission.

- **Primary Deliverable (`/android/`)**: Complete native Android Kotlin `InputMethodService` project (Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Room 2.6.1, DataStore 1.1.1, Android Keystore AES-256-GCM). Open `/android/` directly in Android Studio or build automatically via GitHub Actions.
- **CI APK Workflow (`.github/workflows/build-android-apk.yml`)**: Automatically audits privacy rules (zero `INTERNET`, zero Firebase), runs unit tests, builds debug & release APKs, uploads downloadable artifacts (`kora-keys-debug-apk`, `kora-keys-release-apk`), and attaches APKs to GitHub Releases on `v*` tags.
- **Optional Web Preview (`/src/`)**: Secondary browser-based Keyboard Studio prototype.

See [`android/README.md`](android/README.md) for full build, signing, APK download, and Android enablement instructions.
