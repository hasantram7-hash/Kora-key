# Kora Keys — Testing & QA Checklist

> **Honest verification status**: None of the device/emulator checks below have been executed in this container because no JDK, Gradle, Android SDK, `adb`, or Android emulator is installed here. Run these tests after building `app-debug.apk` via GitHub Actions or Android Studio.

---

## 1. Automated Checks Configured

- **Static Privacy Check (CI)**: `.github/workflows/build-android-apk.yml` fails the build if `android.permission.INTERNET` or `android.permission.READ_MEDIA_IMAGES` appears in `AndroidManifest.xml`.
- **Unit Tests (`gradle testDebugUnitTest`)**:
  - `EditorInfoPolicyTest.kt` — password/sensitive lockout, incognito, email, URI, numeric, multiline, IME action labels.
  - `ClipboardCategoryAndSuggestionTest.kt` — URL/email/address/snippet classification, offline prefix/bigram/edit-distance-1 suggestions.
  - `KeyboardLayoutsTest.kt` — English/Hindi/Nepali row builders, number row toggle, email/URL rows, numpad.

---

## 2. System-Wide IME Enablement & Lifecycle

- [ ] Install `app-debug.apk` on Android device (min API 26, target API 35).
- [ ] Open Kora Keys companion app → **Setup** tab → tap **Enable Kora Keys**.
- [ ] Enable Kora Keys in **Settings → Languages & input → On-screen keyboard**.
- [ ] Return to Setup tab → verify Step 1 turns active (`Enabled in Languages & input`).
- [ ] Tap **Choose Input Method** → select **Kora Keys** → verify Step 2 turns active.
- [ ] Force-stop and reopen the app; confirm Kora Keys remains enabled and re-appears cleanly.
- [ ] Rotate device between **Portrait** and **Landscape** while keyboard is open; confirm height adapts cleanly without clipping rows or overlapping the input box.
- [ ] Switch between dark/light system modes and split-screen apps.

---

## 3. Real App Compatibility Matrix

- [ ] **WhatsApp** (chat composer): typing English/Hindi/Nepali, emojis, Send action key, pasting text clip, inserting screenshot via `commitContent()` or share fallback.
- [ ] **Chrome** (address bar & web forms): URL mode shows `/` and `.com`, `Go` action key, search bar shows `Search` action key, autocorrect suppressed in URL bar.
- [ ] **System Search / Play Store / Messages**: `Search` / `Send` / `Next` / `Done` labels match the editor action.
- [ ] **Email field** (Gmail / web login): shows `@` and `.com` row; auto-cap and autocorrect disabled.
- [ ] **Numeric / Phone / PIN field**: switches directly to numeric keypad.
- [ ] **Password field** (`textPassword`, `textWebPassword`, `numberPassword`, `textVisiblePassword`):
  - Shows `"Password field · Learning and clipboard off"`.
  - No suggestions, no autocorrect, no auto-cap, no personal dictionary prompt.
  - Copying text while focused in a password field does **not** appear in Clipboard vault.

---

## 4. Typing Precision & Keyboard Features

- [ ] Rapid two-thumb typing (`ACTION_POINTER_DOWN` rollover): verify zero dropped characters.
- [ ] Shift single-tap (one char uppercase), double-tap (Caps Lock `⇪`), tap again (off).
- [ ] Long-press key with alternate hint (e.g., `a`, `e`, `n`, `o`): popup renders cleanly above key and commits selected char.
- [ ] Long-press Backspace: deletes smoothly repeatedly without freezing.
- [ ] Spacebar horizontal drag: moves cursor accurately left/right across text.
- [ ] Globe key cycles English → Hindi (Devanagari + `।`) → Nepali (Devanagari + `।`).
- [ ] Autocorrect-on-Space corrects a 1-edit typo (`teh` → `the `), shows `↺ Undo autocorrect` chip, and tapping Undo restores the original word.
- [ ] Typing an unknown word shows `+ Add "<word>" to local dictionary`; tapping adds it to Room and immediately recognizes it.
- [ ] Shortcuts (`;;sig` + Space/punctuation) expand immediately, and stay disabled in password fields.
- [ ] Number row toggle adds/removes top `1–0` row immediately.
- [ ] Modes: `Standard`, `One-hand left`, `One-hand right`, `Floating`, `Split`, `Compact`; tapping gutter/outside frame returns to `Standard`.

---

## 5. Clipboard Vault & Privacy

- [ ] Copy plain text in another app → appears in Clipboard vault and inline keyboard drawer.
- [ ] Android 13+ sensitive clip (`EXTRA_IS_SENSITIVE`) is ignored.
- [ ] Pin/unpin clip; run **Clear** history → pinned clips stay, unpinned clips & their image files are deleted.
- [ ] Create folder, filter by folder/Pinned/Images, search by keyword, rename/edit text clip, move clip to another folder, delete folder (keeps clips).
- [ ] Import screenshot via Photo Picker and share screenshot via Android Share sheet (`ACTION_SEND`).
- [ ] Verify real thumbnail appears in Clipboard vault; tap thumbnail to open full preview modal.
- [ ] Tap image clip in keyboard drawer inside WhatsApp/Telegram (`commitContent()`), and in a text-only app (triggers Android share fallback).
- [ ] Test **Auto-expire** (`1 hour`, `24 hours`, `7 days`, `Manual`) and **History limit** (`20`, `60`, `100`, `200`).
- [ ] Test **Delete all local data** → clears Room tables, images, backgrounds, Keystore key, and DataStore settings.

---

## 6. Themes, Personalization & Sound/Haptics

- [ ] Switch between all 7 monochrome/accent presets and confirm live IME updates immediately.
- [ ] Override board, key, and accent colors using swatches; tap **Reset** to restore preset defaults.
- [ ] Pick a personal photo via Android Photo Picker; verify **Zoom**, **Brightness**, **Blur**, and **Background dim** sliders visibly update the live IME.
- [ ] Adjust keyboard height, label size, corner radius, horizontal/vertical key gaps, and key opacity.
- [ ] Verify sound profiles (`Soft`, `Mechanical`, `Gentle bubble`, `System tick`, `Silent`), volume slider, and haptic intensity slider.

---

## 7. Multi-Version & Offline Privacy Audit

- [ ] Test on at least **Android 8–10 (API 26–29)**, **Android 11–12 (API 30–32)**, and **Android 13–15 (API 33–35)**.
- [ ] Verify Android **Settings → Apps → Kora Keys → Permissions** shows no Internet, no Gallery/Storage, no Accessibility, no Contacts permissions.
- [ ] Verify Airplane Mode: all typing, suggestions, themes, photo backgrounds, clipboard, shortcuts, and dictionary features function identically offline.
