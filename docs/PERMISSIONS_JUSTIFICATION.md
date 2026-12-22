# Android Permissions & Capabilities Justification

Kora Keys (`app.korakeys`) follows strict **least-privilege** design.

---

## 1. Declared Permissions in `AndroidManifest.xml`

| Permission | Protection Level | Purpose & Justification |
| :--- | :--- | :--- |
| `android.permission.VIBRATE` | Normal (auto-granted) | Provides optional tactile haptic feedback on key presses via Android `Vibrator` / `VibrationEffect`. Users can disable it or adjust intensity in Settings. |

---

## 2. Declared System Components & Bindings

| Component | System Permission / Intent | Purpose & Justification |
| :--- | :--- | :--- |
| `.ime.KoraInputMethodService` | `android.permission.BIND_INPUT_METHOD` | Required by Android OS so users can enable Kora Keys in **Settings → Languages & input → On-screen keyboard** and use it system-wide. |
| `.app.ShareReceiverActivity` | `android.intent.action.SEND` (`image/*`) | Allows users to explicitly share a screenshot from Android's share sheet into Kora Keys' local Clipboard vault without granting gallery permission. |
| `androidx.core.content.FileProvider` | `android:exported="false"`, `grantUriPermissions="true"` | Grants temporary, single-file read-only access to the target chat/messaging app when inserting an image clip via `commitContent()`. Scoped exclusively to `filesDir/clipboard_images/` (`res/xml/file_paths.xml`). |

---

## 3. Sensitive Permissions Explicitly NOT Requested

| Permission | Status | Alternative Used |
| :--- | :--- | :--- |
| `android.permission.INTERNET` | **Not requested** | Entire app is offline-only; enforced by CI privacy check. |
| `android.permission.ACCESS_NETWORK_STATE` | **Not requested** | Not needed offline. |
| `android.permission.READ_MEDIA_IMAGES` | **Not requested** | Uses system **Android Photo Picker** (`PickVisualMedia`) for keyboard backgrounds and image imports. |
| `android.permission.READ_EXTERNAL_STORAGE` | **Not requested** | Uses Android Photo Picker + app-private `filesDir`. |
| `android.permission.WRITE_EXTERNAL_STORAGE` | **Not requested** | All files saved inside app-private storage. |
| `android.permission.RECORD_AUDIO` | **Not requested** | Voice typing is not implemented in v1.0.0. |
| `android.permission.BIND_ACCESSIBILITY_SERVICE` | **Not requested** | Never uses Accessibility APIs; strictly uses `InputMethodService`. |
| `android.permission.READ_CONTACTS` | **Not requested** | No contact name harvesting or upload. |
| `android.permission.ACCESS_FINE_LOCATION` / `COARSE` | **Not requested** | No location tracking. |
| `android.permission.POST_NOTIFICATIONS` | **Not requested** | No push notifications or background marketing. |

---

## 4. Play Console "Sensitive Permissions" Declarations
Because Kora Keys declares **none** of the restricted Play Console permissions (SMS, Call Log, All Files Access / `MANAGE_EXTERNAL_STORAGE`, Accessibility, Foreground Service media/location, Photo & Video broad access), **no restricted-permission declaration form** is required for v1.0.0.

> **Google Play Policy Note on `InputMethodService`**: Even though `BIND_INPUT_METHOD` is not a runtime permission, Google Play reviews keyboards carefully for deceptive behavior, hidden data collection, misleading claims, and user-facing privacy disclosures. Keep `PRIVACY_POLICY.md` accurate and ensure the Play Store reviewer can test typing immediately without a login screen.
