# Feature Status — Native Android Project (`/android/`)

| Feature | Status in `/android/` | Notes |
| :--- | :--- | :--- |
| System-wide `InputMethodService` | Source implemented | Declared in `AndroidManifest.xml` + `res/xml/method.xml` |
| Enable & select via Android Settings | Source implemented | Uses real `InputMethodManager` + `ACTION_INPUT_METHOD_SETTINGS` |
| QWERTY / Shift / Caps / Num / Sym / Numpad | Source implemented | `KeyboardLayouts.kt` + `KeyboardCanvasView.kt` |
| English, Hindi & Nepali layouts | Source implemented | Compact Devanagari layouts + `।` punctuation |
| Long-press alternate chars & backspace repeat | Source implemented | Native `Handler` timers in `KeyboardCanvasView` |
| Spacebar cursor scrubbing | Source implemented | Horizontal drag calls `InputConnection.setSelection()` |
| Action key adaptation (Send/Search/Go/Next/Done) | Source implemented | `EditorInfoPolicy.kt` |
| Password field & Incognito lockout | Source implemented | Disables learning, suggestions, and clipboard saving |
| Clipboard manager + pinning + encryption | Source implemented | Room 2.6.1 + `KeystoreCipher` (AES-256-GCM) |
| System clipboard listener | Source implemented | Skips Android 13+ `EXTRA_IS_SENSITIVE`, passwords, incognito |
| Screenshot share-to-clipboard (`ACTION_SEND`) | Source implemented | `ShareReceiverActivity.kt` copies into app-private storage |
| Image insert (`commitContent()`) + fallback | Source implemented | `ImageCommitHelper.kt` + scoped `FileProvider` |
| Themes & Photo Picker backgrounds | Source implemented | 7 presets, sliders, `PickVisualMedia`, local private copy |
| Text shortcuts & personal dictionary | Source implemented | Stored in Room, expanded on Space/punctuation |
| Offline suggestions & typo-1 correction | Source implemented | Compact starter wordlists (extend with SCOWL / Indic packs) |
| Sound & haptic feedback | Source implemented | Android `AudioManager` + `VibrationEffect` |
| Offline swipe/gesture typing | Not implemented | Reserved as future permissive-licensed engine |
| APK build & real-device test (WhatsApp/Chrome) | Not run here | Requires Android Studio / JDK 17 / Android SDK 35 |
