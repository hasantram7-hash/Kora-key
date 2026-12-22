# Repository Structure & Architecture Map

To keep **Android Studio import** and **Gradle builds** single-source-of-truth and 100% reliable (with zero duplicated source files), the buildable Gradle root stays in **`/android/`**, while Play Store materials, compliance documentation, and CI live cleanly at the repository root.

---

## Top-Level Layout

```
.
├── .github/workflows/
│   ├── build-android-apk.yml   # Full CI: Privacy audit, tests, Lint, Debug APK, Release APK, Release AAB, GitHub Release
│   └── android-ci-lint.yml     # Fast PR checks: Privacy audit, unit tests, Android Lint
├── android/                    # Complete standalone Android Studio / Gradle project (API 36, AGP 8.9.1, Gradle 8.11.1)
│   ├── app/
│   │   ├── build.gradle.kts    # Production release config, R8, AAB splits, lint, env-var signing
│   │   ├── proguard-rules.pro  # Room, DataStore, IME keep rules & release log stripping
│   │   └── src/
│   │       ├── main/java/app/korakeys/
│   │       ├── main/res/
│   │       └── test/java/app/korakeys/
│   ├── gradle/
│   │   ├── libs.versions.toml
│   │   └── wrapper/gradle-wrapper.properties
│   └── build.gradle.kts / settings.gradle.kts / gradle.properties
├── docs/                       # Play Store compliance, privacy policy, data safety, signing & QA docs
│   ├── ARCHITECTURE_MAP.md
│   ├── DATA_SAFETY.md
│   ├── PERMISSIONS_JUSTIFICATION.md
│   ├── PLAY_APP_SIGNING_AND_UPLOAD.md
│   ├── PLAY_STORE_LISTING.md
│   ├── PRIVACY_POLICY.md
│   ├── RELEASE_CHECKLIST.md
│   └── TESTING_REPORT.md
├── play-store-assets/          # Ready-to-upload Play Store graphics & copy
│   ├── icon/app-icon-512x512.png
│   ├── feature-graphic/feature-graphic-1024x500.png
│   ├── logo/kora-keys-logo-512x512.png
│   ├── promo/promo-banner-1024x500.png & 1200x630.png
│   ├── metadata/               # Copy-paste short/full description, What's New, category
│   └── screenshots/            # Real-device screenshot folders + capture guides (no mockups)
├── src/                        # Secondary optional web studio prototype (preserved)
└── README.md
```

---

## Logical Layer Mapping Inside `/android/`

| Logical Layer | Exact Path in `/android/` | Key Files |
| :--- | :--- | :--- |
| **`app`** (Application shell, Compose UI, Share sheet) | `android/app/src/main/java/app/korakeys/app/` & `KoraApplication.kt` | `KoraApplication.kt`, `MainActivity.kt`, `ShareReceiverActivity.kt` |
| **`ime`** (`InputMethodService`, policy, canvas keyboard) | `android/app/src/main/java/app/korakeys/ime/` & `ui/` | `KoraInputMethodService.kt`, `EditorInfoPolicy.kt`, `KeyboardCanvasView.kt` |
| **`core`** (Layouts, models, security, sound, settings) | `android/app/src/main/java/app/korakeys/{engine,security,sound,settings}/` | `KeyboardLayouts.kt`, `KeyboardModels.kt`, `KeystoreCipher.kt`, `KeyFeedbackManager.kt`, `KoraSettingsStore.kt` |
| **`features`** (Clipboard, suggestions, themes, swipe API) | `android/app/src/main/java/app/korakeys/{clipboard,suggestions,themes,swipe}/` | `ClipboardDatabase.kt`, `ClipboardRepository.kt`, `ImageCommitHelper.kt`, `OfflineSuggestionEngine.kt`, `KeyboardTheme.kt`, `GestureDecoder.kt` |
| **`tests`** (JVM unit tests) | `android/app/src/test/java/app/korakeys/` | `EditorInfoPolicyTest.kt`, `ClipboardCategoryAndSuggestionTest.kt`, `KeyboardLayoutsTest.kt` |
