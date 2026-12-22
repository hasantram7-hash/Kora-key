# Release Signing & Google Play Console Upload Guide

Never commit `.jks`, `.keystore`, `.p12`, or `key.properties` files to GitHub. Kora Keys uses **Google Play App Signing** with an **upload keystore** kept strictly outside the repository.

---

## 1. Generate Your Upload Keystore (Run Locally Once)

Choose a safe folder **outside** your Git repo (e.g., `~/secure/`):

```bash
mkdir -p ~/secure
keytool -genkeypair -v \
  -keystore ~/secure/kora-keys-upload.jks \
  -alias kora_upload \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

- Save a **secure offline backup** of `kora-keys-upload.jks` and both passwords.
- Because you will enroll in **Google Play App Signing**, Google holds the final app signing key and this file serves as your **upload key** (which Google Play Support can reset if ever lost — still back it up carefully!).

---

## 2. Configure GitHub Secrets for Automated Signed AAB & APK Builds

1. Encode your keystore to single-line Base64:
   ```bash
   # Linux
   base64 -w 0 ~/secure/kora-keys-upload.jks > /tmp/kora-upload.b64
   # macOS
   base64 -i ~/secure/kora-keys-upload.jks | tr -d '\n' > /tmp/kora-upload.b64
   ```
2. Open your GitHub repository → **Settings → Secrets and variables → Actions → New repository secret**, and add these 4 secrets:
   - `KEYSTORE_BASE64`: exact contents of `/tmp/kora-upload.b64`
   - `KEYSTORE_PASSWORD`: your keystore password
   - `KEY_ALIAS`: `kora_upload` (or whatever alias you chose)
   - `KEY_PASSWORD`: your key password
3. Delete the temporary Base64 file:
   ```bash
   rm -f /tmp/kora-upload.b64
   ```

---

## 3. Build the Signed `.aab`

### Option A: GitHub Actions (Recommended)
1. Push a commit to `main` (or trigger **Actions → Build & Release Kora Keys (APK + AAB) → Run workflow**).
2. Optional: enter `version_name` (e.g. `1.0.0`) and `version_code` (e.g. `1`).
3. Download **`kora-keys-release-aab`** from the finished workflow run's **Artifacts** section and extract `app-release.aab`.
4. To publish a GitHub Release automatically, push a tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

### Option B: Local Command Line
```bash
export KEYSTORE_PATH="$HOME/secure/kora-keys-upload.jks"
export KEYSTORE_PASSWORD="YOUR_KEYSTORE_PASSWORD"
export KEY_ALIAS="kora_upload"
export KEY_PASSWORD="YOUR_KEY_PASSWORD"

cd android
gradle clean testDebugUnitTest lintDebug bundleRelease assembleRelease
```
Signed outputs:
- `android/app/build/outputs/bundle/release/app-release.aab`
- `android/app/build/outputs/apk/release/app-release.apk`

### Option C: Android Studio
1. Open `/android/` in Android Studio Meerkat (2024.3.1)+.
2. **Build → Generate Signed App Bundle / APK… → Android App Bundle**.
3. Select `~/secure/kora-keys-upload.jks`, enter alias/passwords, pick **`release`**, and finish.

---

## 4. Exact Steps to Upload the `.aab` to Google Play Console

1. Sign in to [Google Play Console](https://play.google.com/console) with your developer account ($25 one-time registration).
2. Click **Create app**:
   - **App name**: `Kora Keys`
   - **Default language**: English (United States)
   - **App or game**: App
   - **Free or paid**: Free
   - Accept Developer Program Policies & US export laws.
3. On the **Dashboard**, finish **Set up your app**:
   - Enter your public HTTPS **Privacy policy URL** (host `/docs/PRIVACY_POLICY.md`).
   - Complete **App access** (no login required), **Ads** (No), **Content rating**, **Target audience**, **News/COVID/Health/Financial/Government** declarations, and **Data safety** (using `/docs/DATA_SAFETY.md`).
   - Select Category: **Tools** and contact email: `hemnarayanram49@gmail.com`.
4. Open **Grow → Store presence → Main store listing**:
   - Paste copy from `/play-store-assets/metadata/short-description.txt` and `full-description.txt`.
   - Upload `/play-store-assets/icon/app-icon-512x512.png`.
   - Upload `/play-store-assets/feature-graphic/feature-graphic-1024x500.png`.
   - Upload **2–8 real phone screenshots** captured from your installed Kora Keys build.
5. Open **Test and release → Testing → Internal testing** → **Create new release**:
   - Accept **Google Play App Signing** (uses your upload key to verify future updates).
   - Upload your signed **`app-release.aab`**.
   - Paste release notes from `/play-store-assets/metadata/whats-new.txt`.
   - Click **Next → Save → Publish to Internal testing** and verify installation on your own phone.
6. Promote to **Closed testing**:
   - For personal accounts created on/after Nov 13, 2023, recruit **12+ testers** (15–20 recommended) and keep them opted in continuously for **14 consecutive days**.
7. Once testing passes (and 14 days complete if required), apply for **Production** access, promote the verified `.aab`, and roll out gradually (e.g. 10% → 50% → 100%).
8. Save the **upload certificate SHA-1/SHA-256** only for your records; never upload private keys anywhere.
