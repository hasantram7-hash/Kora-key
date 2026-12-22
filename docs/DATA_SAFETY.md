# Google Play Console — Data Safety Declaration Guide

Use this sheet when completing **App Content → Data safety** in Google Play Console for **Kora Keys (`app.korakeys`, v1.0.0)**.

---

## Core Definition Check
Under Google Play's Data Safety policy:
- **"Collected"** means transmitting data **off the user's device**.
- **"Shared"** means transferring data to a third party (off-device or on-device third party SDK).
- Data processed **exclusively on-device** and never transmitted off the device is **not** classified as collected.

Because `app/src/main/AndroidManifest.xml` declares **no `android.permission.INTERNET` permission** and includes **zero cloud, analytics, ad, or Firebase SDKs**, Kora Keys cannot transmit data off the device.

---

## Play Console Form Answers

| Question | Answer | Evidence / Rationale |
| :--- | :--- | :--- |
| Does your app collect or share any of the required user data types? | **No** | Zero `INTERNET` permission; CI blocks `INTERNET`, Firebase, and ad SDKs. All processing (typing, clipboard, dictionary, photo backgrounds) happens strictly on-device. |
| Is all of the user data collected by your app encrypted in transit? | **N/A** (No data collected) | No network requests exist. Local clipboard text is encrypted *at rest* with Android Keystore AES-256-GCM by default. |
| Do you provide a way for users to request that their data be deleted? | **Yes — in-app local deletion** (No server account exists) | Users can delete individual clips/words/shortcuts, clear history, tap **Settings → Delete all local data** (wipes Room DB, files, DataStore, and Keystore key), or uninstall the app. |
| Does your app require account creation? | **No** | Completely account-free and offline. |
| Independent security review (MASA)? | **Not claimed / No** | Do not claim third-party security certification unless an independent audit is completed. |

---

## Honest Reviewer Note (Paste into Play Console Review Notes if asked)

> Kora Keys is an offline-only Android `InputMethodService` keyboard. It does not request `android.permission.INTERNET`, `READ_MEDIA_IMAGES`, `RECORD_AUDIO`, or Accessibility permissions, and contains no Firebase, ads, or analytics SDKs. When active, Android passes text input events to the keyboard solely to render keystrokes, local suggestions, and optional autocorrect on-device. Password fields and Incognito mode disable suggestions, learning, autocorrect, and clipboard capture. All user settings, shortcuts, dictionary words, imported images, and encrypted clipboard items are stored strictly inside app-private storage (`allowBackup="false"`) and can be wiped with one tap in Settings → Delete all local data.

---

## When You Must Update Data Safety
Update this form **before** releasing any future update that adds:
- `INTERNET` permission (e.g. downloadable dictionaries, online sync, crash reporting).
- Cloud backup or analytics.
- Online voice recognition or third-party AI APIs.
