# Feature Status — Native Android Project (`/android/`)

> **Status definitions**:
> - **Source implemented**: Full Kotlin/XML/Compose implementation written in `/android/`.
> - **Optional / Pending**: Intentionally deferred or requires external permissive data packs.
> - **Not executed here**: Requires JDK 17 + Android SDK 35 (via GitHub Actions or Android Studio) or a physical Android device.

| Feature | Status | Notes |
| :--- | :--- | :--- |
| System-wide `InputMethodService` | Source implemented | `KoraInputMethodService.kt` + `AndroidManifest.xml` + `res/xml/method.xml` |
| Enable & select via Android Settings | Source implemented | Live `InputMethodManager` checks + `ACTION_INPUT_METHOD_SETTINGS` |
| Portrait & landscape adaptation | Source implemented | `onConfigurationChanged` + landscape height cap in `KeyboardCanvasView.kt` |
| Fast multi-touch rollover typing | Source implemented | `ACTION_POINTER_DOWN` flushes pending key before activating next thumb |
| QWERTY / Shift / Caps / Num / Sym / Numpad | Source implemented | `KeyboardLayouts.kt` + `KeyboardCanvasView.kt` |
| English, Hindi & Nepali layouts | Source implemented | Devanagari layouts + `।` danda punctuation + language subtypes |
| Number row toggle | Source implemented | Toolbar button + Settings switch, persisted in DataStore |
| Long-press alternate chars & backspace repeat | Source implemented | Native `Handler` timers in `KeyboardCanvasView.kt` |
| Spacebar cursor scrubbing | Source implemented | Horizontal drag calls `InputConnection.setSelection()` |
| Action key adaptation (Send/Search/Go/Next/Done) | Source implemented | `EditorInfoPolicy.kt` |
| Password / Email / URL / Numeric modes | Source implemented | Auto-cap, suggestions, autocorrect, and clipboard capture gated per field |
| Incognito mode & Android 13+ sensitive clip guard | Source implemented | `Build.VERSION_CODES.TIRAMISU` guard for `EXTRA_IS_SENSITIVE` |
| Offline suggestions, bigram & autocorrect-on-Space | Source implemented | `OfflineSuggestionEngine.kt` + undo chip + local wordlists |
| Add unknown word to local dictionary | Source implemented | Strip chip (`+ Add "<word>"`), disabled in password/incognito |
| Personal dictionary CRUD | Source implemented | Add, list, and delete words in Room (`MainActivity.kt`) |
| Text shortcuts expansion | Source implemented | Stored in Room, expanded on Space or punctuation (off in passwords) |
| Clipboard vault + Keystore AES-256-GCM encryption | Source implemented | `KeystoreCipher.kt` + Room 2.6.1 |
| Clipboard pin/unpin, folders & search | Source implemented | Create/delete folders, filter chips (`All`/`Pinned`/`Images`/folder), search |
| Clipboard edit/rename & move to folder | Source implemented | Edit dialog calls `ClipboardRepository.updateClip()` |
| Screenshot import (`PickVisualMedia` & `ACTION_SEND`) | Source implemented | `MainActivity.kt` + `ShareReceiverActivity.kt` |
| Real image thumbnails & preview modal | Source implemented | Downsampled `BitmapFactory.decodeFile` + Compose `Image` + `Dialog` |
| Image insertion (`commitContent()`) + share fallback | Source implemented | `ImageCommitHelper.kt` + scoped `FileProvider` |
| Automatic clipboard cleanup & history limits | Source implemented | Expiry (`1h`/`24h`/`7d`/`Manual`) + unpinned count limit (`20`/`60`/`100`/`200`) |
| 7 monochrome/accent themes + custom color swatches | Source implemented | Board, key, and accent overrides + reset in `MainActivity.kt` |
| Personal photo background (zoom/brightness/blur/dim) | Source implemented | Android Photo Picker + API-independent bilinear blur in `KeyboardCanvasView.kt` |
| Key size, label size, radius, gap & height controls | Source implemented | Live sliders wired through `KoraSettingsStore.setGeometry()` |
| Modes: Standard, One-hand L/R, Floating, Split, Compact | Source implemented | Floating rounded frame + gutter/outside tap returns to Standard |
| Sound profiles, volume & haptic intensity | Source implemented | `Soft`, `Mechanical`, `Gentle bubble`, `System tick`, `Silent` + sliders |
| Delete all local data wipe | Source implemented | Clears Room DB, images, backgrounds, Keystore key, and DataStore |
| Emoji drawer | Source implemented (basic) | 32-emoji quick drawer in `KeyboardCanvasView.kt`; full categorized Unicode picker planned |
| Offline swipe/gesture typing | Architecture only | `swipe/GestureDecoder.kt` interface ready for future permissive-licensed engine |
| Expanded offline dictionaries | Starter bundled | Compact En/Hi/Ne starter lists; ready to swap in audited SCOWL/Indic packs |
| APK build (`gradle assembleDebug` / `assembleRelease`) | Not executed here | GitHub Actions workflow ready in `/.github/workflows/build-android-apk.yml` |
| Real-device test (WhatsApp, Chrome, API 26–35) | Not executed here | Checklist documented in `/android/TESTING.md` |
| Gradle wrapper binary (`gradlew` / `.jar`) | Pending local gen | `gradle-wrapper.properties` included; run `gradle wrapper --gradle-version 8.9` locally (CI uses `setup-gradle@v4`) |
