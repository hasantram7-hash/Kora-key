# Kora Keys — Testing Report (Honest Status)

**Report Date**: December 21, 2026  
**Target Build**: `app.korakeys` `1.0.0` (`versionCode = 1`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`)

> **Transparency Statement**: This report was prepared in a Linux Node.js workspace that has **no JDK, Gradle, Kotlin compiler, Android SDK, `adb`, or Android emulator**. Checks that were actually executed here are separated strictly from checks that remain **NOT EXECUTED** until run in GitHub Actions or Android Studio on real devices.

---

## 1. Checks Actually Executed in This Environment

| Check | Result | Scope |
| :--- | :--- | :--- |
| XML well-formedness & resource reference audit | **PASS** (last run — re-verify in final audit) | All XML files under `/android/` |
| `AndroidManifest.xml` permission audit | **PASS** | Only `android.permission.VIBRATE` declared; only `.ime.KoraInputMethodService` bound via `BIND_INPUT_METHOD`; zero `INTERNET`, `READ_MEDIA_IMAGES`, `RECORD_AUDIO`, or `BIND_ACCESSIBILITY_SERVICE` |
| Cloud / Firebase / Ad SDK grep audit | **PASS** | Zero Firebase, GMS, Play Ads, or analytics SDK references |
| Secret / Keystore scan | **PASS** | Zero `.jks`/`.keystore`/API keys/private keys in repository |
| Kotlin syntax brace/paren/bracket balance (string-aware) | **PASS** | All 20 `.kt` files under `/android/` |
| Play Store PNG dimension verification (ImageMagick `identify`) | **PASS** | `app-icon-512x512.png` (`512×512`, `218 KB`), `feature-graphic-1024x500.png` (`1024×500`, `465 KB`), logo & promo banners |
| Short description character length | **PASS** | 79 / 80 characters |

---

## 2. Automated Android CI Checks (Configured, **NOT YET EXECUTED** Here)

Trigger via GitHub Actions (`/.github/workflows/build-android-apk.yml`):

| Check | Command | Status |
| :--- | :--- | :--- |
| Privacy & dependency audit | Manifest + Gradle grep | Ready — not executed in CI yet |
| JVM unit tests (`EditorInfoPolicyTest`, `ClipboardCategoryAndSuggestionTest`, `KeyboardLayoutsTest`) | `gradle testDebugUnitTest` | Ready — not executed yet |
| Android Lint | `gradle lintDebug` | Ready — not executed yet |
| Debug APK build | `gradle assembleDebug` | Ready — not executed yet |
| Release APK build (R8 minified) | `gradle assembleRelease` | Ready — not executed yet |
| Release App Bundle (`.aab`, R8 minified) | `gradle bundleRelease` | Ready — not executed yet |
| Upload signature verification | `jarsigner -verify` | Runs automatically when GitHub signing secrets are set |

---

## 3. Manual Real-Device Verification Matrix (**NOT EXECUTED**)

Record Pass/Fail after installing `app-debug.apk` and the minified release build (via Play Internal Testing):

| Scenario | Debug APK | Release AAB | Device / Android Version | Notes |
| :--- | :--- | :--- | :--- | :--- |
| Enable & select Kora Keys in Settings | Pending | Pending | | |
| WhatsApp chat (En/Hi/Ne, Send, emoji, `commitContent()`) | Pending | Pending | | |
| Chrome URL bar & search bar (`Go`/`Search`, `/` `.com`, no autocorrect) | Pending | Pending | | |
| Email, numeric, PIN, multiline fields | Pending | Pending | | |
| Password fields (no suggestions, no learning, no clipboard capture) | Pending | Pending | | |
| Android 13+ `EXTRA_IS_SENSITIVE` clipboard skip | Pending | Pending | | |
| Portrait ↔ Landscape rotation resize | Pending | Pending | | |
| Rapid two-thumb typing (rollover multi-touch) | Pending | Pending | | |
| Autocorrect-on-Space + Undo chip | Pending | Pending | | |
| Spacebar cursor scrubbing + long-press alternates + backspace repeat | Pending | Pending | | |
| Clipboard folders, search, edit/rename, pin/unpin, expiry, history limit | Pending | Pending | | |
| Screenshot import (`PickVisualMedia` & `ACTION_SEND`) + preview modal | Pending | Pending | | |
| Photo background picker + zoom/brightness/blur/dim | Pending | Pending | | |
| Custom colors + height/radius/gap/opacity sliders | Pending | Pending | | |
| Modes: Standard, One-hand L/R, Floating, Split, Compact | Pending | Pending | | |
| Airplane Mode (100% offline verification) | Pending | Pending | | |
| Settings → Delete all local data | Pending | Pending | | |
| Android 8–10 (API 26–29) compatibility | Pending | Pending | | |
| Android 11–13 (API 30–33) compatibility | Pending | Pending | | |
| Android 14–16 (API 34–36) compatibility | Pending | Pending | | |
