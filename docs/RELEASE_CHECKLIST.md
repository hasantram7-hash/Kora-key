# Google Play Store Release Checklist (Kora Keys v1.0.0)

Status reflects the state of the repository as of **December 21, 2026**. Complete every unchecked item before clicking **Send for review** in Google Play Console.

---

## 1. Technical Build & Target API Compliance
- [x] `compileSdk = 36` and `targetSdk = 36` (Android 16 — **mandatory for new Google Play apps since August 31, 2026**).
- [x] `minSdk = 26` (Android 8.0+).
- [x] `versionCode = 1`, `versionName = "1.0.0"` configured (supports CI override via `VERSION_CODE` / `VERSION_NAME`).
- [x] Release build enables R8 code shrinking (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`).
- [x] ProGuard rules configured for Room entities, DataStore, IME services, and stripping `Log.v/d/i` calls.
- [x] AAB splits enabled (`language`, `density`, `abi`).
- [x] AGP upgraded to `8.9.1` and Gradle distribution pinned to `8.11.1`.
- [x] `allowBackup="false"` + `data_extraction_rules.xml` configured.
- [ ] Run GitHub Actions or local `gradle testDebugUnitTest lintDebug assembleDebug assembleRelease bundleRelease` and confirm **0 errors**.
- [ ] Inspect `kora-keys-lint-report` artifact and fix any release-blocking lint errors.
- [ ] Verify **16 KB page-size compatibility** in Play Console **Bundle Explorer / Pre-launch Report** (Kora Keys contains no custom native `.so` code, so verify transitive deps only).
- [ ] Test the minified **release APK/AAB** (not just debug!) to ensure R8 did not strip Room/DataStore/IME classes.

## 2. Signing & Security
- [x] Zero keystores (`*.jks`, `*.keystore`, `*.p12`, `key.properties`) committed to Git; blocked in `.gitignore`.
- [x] Signing config loads strictly from environment variables / GitHub Secrets.
- [x] CI workflow deletes decoded temporary keystore file (`if: always()`).
- [ ] Generate upload keystore locally (`keytool`) and back it up securely offline.
- [ ] Add `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` to GitHub Repository Secrets.
- [ ] Confirm `kora-keys-release-aab` is signed (`jarsigner -verify` passes in GitHub Actions summary).
- [ ] Enroll in **Google Play App Signing** when creating the app in Play Console.

## 3. Store Listing & Assets
- [x] App Icon `512 × 512` PNG ready (`/play-store-assets/icon/app-icon-512x512.png`).
- [x] Feature Graphic `1024 × 500` PNG ready (`/play-store-assets/feature-graphic/feature-graphic-1024x500.png`).
- [x] Logo & Promo banners ready (`/play-store-assets/logo/`, `/play-store-assets/promo/`).
- [x] Short description (79/80 chars), Full description, What's New, Category recommendation ready.
- [ ] Capture **2–8 real phone screenshots** from the compiled app and upload to Play Console (do NOT use mockups).
- [ ] Optional: capture **7" and 10" tablet screenshots** from a real tablet or Tablet AVD.

## 4. App Content & Policy Declarations (Play Console)
- [ ] **Privacy Policy**: Publish `/docs/PRIVACY_POLICY.md` at a live, public HTTPS URL and enter it in Play Console.
- [ ] **Data Safety**: Complete form using `/docs/DATA_SAFETY.md` (**No data collected, No data shared**).
- [ ] **Ads**: Declare **No, my app does not contain ads**.
- [ ] **App Access**: Declare **All functionality is available without special access** (no login required).
- [ ] **Content Rating (IARC)**: Complete questionnaire (expect Everyone / PEGI 3).
- [ ] **Target Audience**: Select appropriate adult/general age groups (avoid claiming "Designed for Families" unless you complete Families Policy review).
- [ ] **News / Financial / Health / Government Apps**: Declare **No** for all.
- [ ] **Sensitive Permissions**: No restricted-permission declaration needed (`VIBRATE` only).

## 5. Closed Testing Gate (Personal Developer Accounts)
- [ ] **New personal Play Developer accounts** (created on or after Nov 13, 2023) must run a **Closed testing** track with **at least 12 testers opted in continuously for 14 consecutive days** before unlocking Production access. *(Recruit 15–20 testers as a buffer so one opt-out does not reset the 14-day clock. Organization accounts are exempt.)*
- [ ] Upload your signed `.aab` to **Internal testing** first, then promote to **Closed testing**.
- [ ] Verify real-app tests in `/docs/TESTING_REPORT.md` (WhatsApp, Chrome, password fields, orientation changes, API 26–36).
- [ ] After 14 continuous days, apply for Production access in Play Console and submit honest feedback/testing answers.
- [ ] Use a **staged rollout** (e.g. 10% → 50% → 100%) on your first public release.

> **Important**: Preparing this package does **not** automatically publish Kora Keys or guarantee Google Play approval. Final review, approval, and publication happen solely inside your Google Play Console account.
