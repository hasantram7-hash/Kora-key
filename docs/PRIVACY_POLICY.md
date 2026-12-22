# Privacy Policy — Kora Keys

**Effective Date**: December 21, 2026  
**Developer Contact**: `hemnarayanram49@gmail.com`  
**Application**: Kora Keys (`app.korakeys`)

> **Hosting note for Google Play submission**: Google Play requires this Privacy Policy to be published at a publicly accessible, non-geofenced HTTPS URL (not a PDF or private GitHub repo) and linked in both the Play Console **App Content → Privacy Policy** screen and inside the store listing.

---

## 1. Core Summary

Kora Keys is a **local-only, offline-first Android keyboard (`InputMethodService`)**.

- **No network permission**: Kora Keys does **not** request `android.permission.INTERNET`. The application cannot send typed text, clipboard contents, dictionary words, photos, or analytics over the internet.
- **No accounts, ads, or third-party tracking**: Kora Keys uses no Firebase, no cloud database, no advertising SDKs, no crash-reporting SDKs, and no telemetry.
- **No cloud backup**: `android:allowBackup="false"` and `res/xml/data_extraction_rules.xml` disable Android cloud backup and device-to-device transfer of app-private data.

---

## 2. What an Android Keyboard Can Technically Access

Because Android input methods operate system-wide, whenever you actively select Kora Keys and tap an input field in another app, Android provides that field's `InputConnection` and `EditorInfo` to Kora Keys. This lets the keyboard:
- Insert and delete characters where your cursor sits.
- Read short text context immediately before the cursor (up to 64 characters) to offer local word suggestions, next-word bigrams, autocorrect on Space, shortcut expansion, and auto-capitalization.
- Detect field type flags (such as password, email, URL, numeric, multiline, and `IME_FLAG_NO_PERSONALIZED_LEARNING`) to adapt the keyboard layout and safety rules.
- Receive system clipboard change events (`ClipboardManager.OnPrimaryClipChangedListener`) while the keyboard service is running so you can optionally manage copied text in the local Clipboard vault.

**Important**: Kora Keys never transmits any of this text or metadata off your device.

---

## 3. Password Fields & Incognito Mode

When the focused app marks an input field as sensitive (`TYPE_TEXT_VARIATION_PASSWORD`, `TYPE_TEXT_VARIATION_VISIBLE_PASSWORD`, `TYPE_TEXT_VARIATION_WEB_PASSWORD`, `TYPE_NUMBER_VARIATION_PASSWORD`) or when you enable **Incognito mode**:
- Word suggestions, autocorrect, auto-capitalization, and text shortcut expansion are disabled.
- Adding words to the local personal dictionary is disabled.
- Clipboard change capture is disabled.
- Android 13+ clips marked `ClipDescription.EXTRA_IS_SENSITIVE` are always ignored by the clipboard listener.

When a field sets `EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING`, adding new words to the local dictionary is disabled.

---

## 4. Data Stored Locally on Your Device

All user-created data stays strictly inside Kora Keys' app-private Android storage (`context.filesDir`, Room database `kora_keys_local.db`, and DataStore `kora_settings`):

1. **Preferences** (DataStore): selected theme, custom colors, keyboard layout/mode, language, height/spacing/opacity sliders, sound/haptic settings, incognito toggle, autocorrect toggle, clipboard expiry/limit, and photo background settings.
2. **Clipboard Vault** (Room):
   - Text clips you copy (outside password/incognito/sensitive states) or add manually. When **Encrypt clipboard with Keystore** is enabled (default), text payloads are encrypted using an AES-256-GCM key generated inside the Android Keystore (`KeystoreCipher.kt`).
   - Images/screenshots you explicitly select through the **Android Photo Picker** or share into Kora Keys via the Android Share sheet (`ACTION_SEND`). Files are copied into app-private `clipboard_images/` storage.
   - Titles, optional folders, pinned status, and expiration timestamps.
3. **Personal Dictionary & Text Shortcuts** (Room): custom words and shortcut triggers/expansions you explicitly add.
4. **Personal Photo Background**: a single copied image file in app-private `backgrounds/` storage if you choose a background via the Android Photo Picker. Replacing or removing the photo deletes the previous file.

---

## 5. Photo & Image Access

- Kora Keys does **not** request `READ_MEDIA_IMAGES` or `READ_EXTERNAL_STORAGE`.
- Photos for keyboard backgrounds and clipboard image imports are selected strictly through the system **Android Photo Picker** (`PickVisualMedia`) or explicit user sharing (`ACTION_SEND`).
- When you insert a saved image clip into another app (via `InputConnectionCompat.commitContent()` or the Share sheet fallback), Kora Keys grants temporary, read-only URI permission solely for that single file via a scoped `FileProvider` (`clipboard_images/`).

---

## 6. Voice Features

Kora Keys **v1.0.0 does not include voice typing or microphone access** and does **not** request `RECORD_AUDIO`. If optional voice typing is ever added in a future release, this policy and the Data Safety declaration will be updated first.

---

## 7. Data Deletion & User Control

You control all local data directly inside Kora Keys:
- Delete individual clipboard clips, folders, shortcuts, or personal dictionary words at any time.
- Clear unpinned clipboard history while preserving pinned entries.
- Set automatic expiry for unpinned clips (`1 hour`, `24 hours`, `7 days`, or `Manual`) and a history count limit (`20`, `60`, `100`, or `200`).
- Remove your photo background at any time.
- Tap **Settings → Delete all local data** to wipe the Room database, copied images, background photo, Android Keystore encryption key, and DataStore preferences.
- Uninstalling Kora Keys deletes all app-private data permanently.

---

## 8. Children's Privacy

Kora Keys does not collect personal data from anyone, including children under 13, because it has no network access or data-collection infrastructure.

---

## 9. Changes & Contact

If future versions introduce any new capability (such as optional permissions or dictionary downloads), this policy will be revised before publishing the update.

Questions or privacy reports: **`hemnarayanram49@gmail.com`**
