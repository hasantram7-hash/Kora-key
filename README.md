# Kora Keys — Offline Monochrome Android Keyboard

![Kora Keys Banner](play-store-assets/promo/promo-banner-1200x630.png)

**Kora Keys** is a privacy-first, offline-only system-wide Android keyboard (`InputMethodService`) built in Kotlin with zero Firebase, zero `INTERNET` permission, zero ads, zero analytics, and permissive-only open-source dependencies.

> **Google Play Readiness Notice**: This repository contains the complete Android Studio project, Play Store graphics & listing copy, compliance documentation, release signing configuration, and automated APK + AAB GitHub Actions workflows targeting **Android 16 (API 36)**. Builds, device tests, real screenshots, and Google Play review/publication must still be completed in GitHub Actions / Android Studio and your Google Play Console account.

---

## Repository Structure

| Path | Purpose |
| :--- | :--- |
| [`/android/`](android/) | Complete standalone Android Studio / Gradle project (`compileSdk 36`, `targetSdk 36`, `minSdk 26`, AGP `8.9.1`, Gradle `8.11.1`, Kotlin `2.0.21`) |
| [`/play-store-assets/`](play-store-assets/) | Play Store icon (`512×512`), feature graphic (`1024×500`), logo, promo banners, store metadata copy, and real-screenshot capture guides |
| [`/docs/`](docs/) | Play Store listing, Privacy Policy, Data Safety answers, Permissions Justification, Release Checklist, Testing Report, Signing/Upload Guide, and Architecture Map |
| [`/.github/workflows/`](.github/workflows/) | Automated CI workflows for privacy audit, unit tests, Android Lint, debug APK, release APK, signed/unsigned `.aab`, SHA-256 checksums, and GitHub Releases |
| `/src/` | Optional secondary web preview prototype (preserved) |

See [`docs/ARCHITECTURE_MAP.md`](docs/ARCHITECTURE_MAP.md) for how the logical layers (`app`, `ime`, `core`, `features`, `tests`) map cleanly to the single Gradle build root in `/android/`.

---

## Quick Links — Play Store Preparation Package

- **Store Listing Copy & Categories**: [`docs/PLAY_STORE_LISTING.md`](docs/PLAY_STORE_LISTING.md)
- **Privacy Policy**: [`docs/PRIVACY_POLICY.md`](docs/PRIVACY_POLICY.md)
- **Data Safety Declaration**: [`docs/DATA_SAFETY.md`](docs/DATA_SAFETY.md)
- **Permissions Justification**: [`docs/PERMISSIONS_JUSTIFICATION.md`](docs/PERMISSIONS_JUSTIFICATION.md)
- **Release Checklist (2026 API 36 + Closed Testing)**: [`docs/RELEASE_CHECKLIST.md`](docs/RELEASE_CHECKLIST.md)
- **Upload Keystore & Play Console Upload Guide**: [`docs/PLAY_APP_SIGNING_AND_UPLOAD.md`](docs/PLAY_APP_SIGNING_AND_UPLOAD.md)
- **Testing Report (Honest Status)**: [`docs/TESTING_REPORT.md`](docs/TESTING_REPORT.md)
- **Feature Status**: [`android/FEATURE_STATUS.md`](android/FEATURE_STATUS.md)

---

## Build APKs & App Bundle (`.aab`)

### Via GitHub Actions (Recommended)
1. Push to `main` (or run **Actions → Build & Release Kora Keys (APK + AAB) → Run workflow**).
2. Download artifacts from the finished run:
   - **`kora-keys-debug-apk`** (`app-debug.apk` for device testing)
   - **`kora-keys-release-apk`** (signed when GitHub Secrets are configured, otherwise unsigned)
   - **`kora-keys-release-aab`** (signed Google Play App Bundle `.aab` when secrets are configured, otherwise unsigned)
   - **`kora-keys-lint-report`** (Android Lint HTML/XML report)
   - **`kora-keys-checksums`** (`SHA256SUMS.txt`)
3. Push a version tag (`v1.0.0`) to publish APK/AAB assets automatically to a GitHub Release.

### Locally in Android Studio / CLI
```bash
cd android
gradle testDebugUnitTest lintDebug assembleDebug assembleRelease bundleRelease
```
To sign locally, export `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` — never commit keystores or passwords. See [`docs/PLAY_APP_SIGNING_AND_UPLOAD.md`](docs/PLAY_APP_SIGNING_AND_UPLOAD.md).

---

## Privacy Guarantees (Enforced by CI)
- Only `android.permission.VIBRATE` is declared in `AndroidManifest.xml`.
- Zero `INTERNET`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, `RECORD_AUDIO`, or `BIND_ACCESSIBILITY_SERVICE`.
- Zero Firebase, cloud databases, ads, or analytics SDKs.
- Password fields and Incognito mode disable suggestions, learning, autocorrect, and clipboard capture.
- Clipboard text encrypted at rest via Android Keystore AES-256-GCM; `allowBackup="false"`.
