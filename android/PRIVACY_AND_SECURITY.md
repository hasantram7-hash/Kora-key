# Privacy & Security Notes — Kora Keys (`/android/`)

- **Zero network permission**: `AndroidManifest.xml` intentionally omits `android.permission.INTERNET`.
- **Zero Firebase / ads / telemetry**: No Google Services plugin or analytics SDK is configured.
- **No hidden monitoring**: No Accessibility Service, no screen recording, and no `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE`. Screenshots enter the vault explicitly via Android Share (`ACTION_SEND`) or Photo Picker (`PickVisualMedia`).
- **Encryption at rest**: `KeystoreCipher` stores an AES-256-GCM key inside `AndroidKeyStore`, separated from Room rows.
- **Scoped content URIs**: `FileProvider` sets `android:exported="false"` and exposes only `files/clipboard_images/`.
- **Sensitive fields**: Password input types (`TYPE_TEXT_VARIATION_PASSWORD`, `VISIBLE_PASSWORD`, `WEB_PASSWORD`, `TYPE_NUMBER_VARIATION_PASSWORD`), Android 13+ `EXTRA_IS_SENSITIVE` clipboard clips, `IME_FLAG_NO_PERSONALIZED_LEARNING`, and Incognito mode disable learning, suggestions, and clipboard history capture.
- **Backup protection**: `android:allowBackup="false"` and `res/xml/data_extraction_rules.xml` exclude databases, clipboard images, and photo backgrounds from cloud backups.
