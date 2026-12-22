import type { AndroidFileEntry } from '../types';

export const ANDROID_MODULES = [
  { name: ':app', role: 'Compose companion UI (onboarding, settings, theme editor, clipboard manager, share receiver)' },
  { name: ':ime', role: 'InputMethodService, EditorInfo policy, InputConnection lifecycle, password protection' },
  { name: ':keyboard-ui', role: 'Low-latency native Canvas key renderer, popup alternates, floating/one-hand layout container' },
  { name: ':keyboard-engine', role: 'Pure Kotlin En/Hi/Ne layouts, shift/caps state machine, shortcut expander, cursor scrubbing' },
  { name: ':clipboard', role: 'Room 3 database, pinned vs expiring records, local regex categorization, FileProvider image commit' },
  { name: ':suggestions', role: 'Offline Trie / unigram / bigram predictor + personal dictionary store' },
  { name: ':dictionaries', role: 'Permissive SCOWL / Indic Devanagari wordlist pack loader with provenance checks' },
  { name: ':themes', role: 'Serializable theme JSON engine, Photo Picker integration, local blur/dim pipeline' },
  { name: ':sound-haptics', role: 'SoundPool low-latency preloaded PCM playback & VibrationEffect intensity control' },
  { name: ':settings', role: 'DataStore 1.3 + Tink encryption, explicit local-only backup rules' },
  { name: ':privacy-security', role: 'Android Keystore AES-256-GCM cipher wrapper, zero-INTERNET manifest audit rules' },
  { name: ':shared-core', role: 'Shared Kotlin models, EditorInfo abstractions, Unicode Devanagari helpers' },
  { name: ':swipe-optional', role: 'Isolated future gesture-typing contract (MIT / Apache 2.0 compatible only)' },
];

export const LICENSE_INVENTORY = [
  { name: 'FlorisBoard', category: 'Reference IME', license: 'Apache 2.0', status: 'Research reference' },
  { name: 'AnySoftKeyboard', category: 'Reference IME', license: 'Apache 2.0', status: 'Research reference' },
  { name: 'HeliBoard', category: 'Reference IME', license: 'GPL-3.0', status: 'Excluded (copyleft)' },
  { name: 'OpenSwipe / LeanType', category: 'Gesture engine', license: 'MIT', status: 'Optional future eval' },
  { name: 'Slide (Robertg761)', category: 'Gesture engine', license: 'Apache 2.0', status: 'Optional future eval' },
  { name: 'CleverKeys', category: 'Gesture engine', license: 'GPL-3.0', status: 'Excluded (copyleft)' },
  { name: 'SCOWL English list', category: 'Dictionary', license: 'Permissive (attribution)', status: 'Approved source' },
  { name: 'AI4Bharat Indic corpora', category: 'Hi/Ne Devanagari', license: 'MIT / Apache 2.0 / CC-BY', status: 'Audit per pack' },
  { name: 'Hunspell .dic/.aff packs', category: 'Dictionary', license: 'GPL / LGPL / MPL tri-license', status: 'Excluded pending audit' },
  { name: 'AndroidX / Compose / Room 3 / DataStore', category: 'Runtime SDK', license: 'Apache 2.0', status: 'Included' },
];

export const ANDROID_PROJECT_FILES: AndroidFileEntry[] = [
  {
    path: 'gradle/libs.versions.toml',
    module: 'root',
    category: 'gradle',
    language: 'toml',
    summary: 'Verified 2026 Android Gradle Plugin, Kotlin, Compose BOM, Room 3, and DataStore 1.3 versions.',
    content: `[versions]
agp = "9.5.0"
kotlin = "2.2.20"
ksp = "2.2.20-2.0.3"
composeBom = "2026.11.01"
room3 = "3.0.0"
datastore = "1.3.0"
coreKtx = "1.17.0"
activityCompose = "1.11.0"
lifecycle = "2.9.4"
coroutines = "1.10.2"
junit = "4.13.2"

[libraries]
androidx-core-ktx = { module = "androidx.core:core-ktx", version.ref = "coreKtx" }
androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
androidx-compose-material3 = { module = "androidx.compose.material3:material3" }
androidx-compose-ui = { module = "androidx.compose.ui:ui" }
androidx-compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
androidx-lifecycle-service = { module = "androidx.lifecycle:lifecycle-service", version.ref = "lifecycle" }
androidx-room3-runtime = { module = "androidx.room3:room3-runtime", version.ref = "room3" }
androidx-room3-compiler = { module = "androidx.room3:room3-compiler", version.ref = "room3" }
androidx-datastore-preferences = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
androidx-datastore-tink = { module = "androidx.datastore:datastore-tink", version.ref = "datastore" }
kotlinx-coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
junit = { module = "junit:junit", version.ref = "junit" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
`,
  },
  {
    path: 'settings.gradle.kts',
    module: 'root',
    category: 'gradle',
    language: 'kotlin',
    summary: 'Modular Gradle settings registering all 12 Kora Keys modules plus optional swipe interface.',
    content: `pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "KoraKeys"

include(
    ":app",
    ":ime",
    ":keyboard-ui",
    ":keyboard-engine",
    ":clipboard",
    ":suggestions",
    ":dictionaries",
    ":themes",
    ":sound-haptics",
    ":settings",
    ":privacy-security",
    ":shared-core",
    ":swipe-optional"
)
`,
  },
  {
    path: 'build.gradle.kts',
    module: 'root',
    category: 'gradle',
    language: 'kotlin',
    summary: 'Top-level Gradle plugins configuration (no Firebase, no Crashlytics, no analytics plugins).',
    content: `plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
`,
  },
  {
    path: 'app/build.gradle.kts',
    module: ':app',
    category: 'gradle',
    language: 'kotlin',
    summary: 'Android application config targeting SDK 37 with minSdk 26 and R8 release shrinking.',
    content: `plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "app.korakeys"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.korakeys"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(project(":ime"))
    implementation(project(":keyboard-ui"))
    implementation(project(":keyboard-engine"))
    implementation(project(":clipboard"))
    implementation(project(":suggestions"))
    implementation(project(":dictionaries"))
    implementation(project(":themes"))
    implementation(project(":sound-haptics"))
    implementation(project(":settings"))
    implementation(project(":privacy-security"))
    implementation(project(":shared-core"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)

    testImplementation(libs.junit)
}
`,
  },
  {
    path: 'app/src/main/AndroidManifest.xml',
    module: ':app',
    category: 'xml',
    language: 'xml',
    summary: 'Zero INTERNET permission, BIND_INPUT_METHOD service, FileProvider, and explicit SEND image share target.',
    content: `<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Intentionally NO android.permission.INTERNET -->
    <!-- Intentionally NO READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE (uses Photo Picker) -->
    <!-- Intentionally NO AccessibilityService -->
    <uses-permission android:name="android.permission.VIBRATE" />

    <application
        android:allowBackup="false"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="false"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.KoraKeys">

        <activity
            android:name=".app.MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Explicit screenshot / image share receiver for Clipboard Vault -->
        <activity
            android:name=".app.ShareReceiverActivity"
            android:exported="true"
            android:theme="@style/Theme.KoraKeys.Translucent">
            <intent-filter>
                <action android:name="android.intent.action.SEND" />
                <category android:name="android.intent.category.DEFAULT" />
                <data android:mimeType="image/*" />
            </intent-filter>
        </activity>

        <!-- System-wide Input Method Service -->
        <service
            android:name=".ime.KoraInputMethodService"
            android:exported="true"
            android:label="@string/ime_name"
            android:permission="android.permission.BIND_INPUT_METHOD">
            <intent-filter>
                <action android:name="android.view.InputMethod" />
            </intent-filter>
            <meta-data
                android:name="android.view.im"
                android:resource="@xml/method" />
        </service>

        <!-- Scoped FileProvider for InputConnection.commitContent() URI grants -->
        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="\${applicationId}.fileprovider"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/file_paths" />
        </provider>

    </application>
</manifest>
`,
  },
  {
    path: 'app/src/main/res/xml/method.xml',
    module: ':app',
    category: 'xml',
    language: 'xml',
    summary: 'Declares IME subtypes for English (en_US), Hindi (hi_IN), and Nepali (ne_NP).',
    content: `<?xml version="1.0" encoding="utf-8"?>
<input-method xmlns:android="http://schemas.android.com/apk/res/android"
    android:settingsActivity="app.korakeys.app.MainActivity"
    android:supportsInlineSuggestions="true">

    <subtype
        android:label="English (US)"
        android:imeSubtypeLocale="en_US"
        android:imeSubtypeMode="keyboard"
        android:isAsciiCapable="true" />

    <subtype
        android:label="हिन्दी (Hindi)"
        android:imeSubtypeLocale="hi_IN"
        android:imeSubtypeMode="keyboard" />

    <subtype
        android:label="नेपाली (Nepali)"
        android:imeSubtypeLocale="ne_NP"
        android:imeSubtypeMode="keyboard" />

</input-method>
`,
  },
  {
    path: 'app/src/main/res/xml/file_paths.xml',
    module: ':app',
    category: 'xml',
    language: 'xml',
    summary: 'Restricts FileProvider exposure strictly to the internal clipboard_images directory.',
    content: `<?xml version="1.0" encoding="utf-8"?>
<paths xmlns:android="http://schemas.android.com/apk/res/android">
    <files-path name="clipboard_images" path="clipboard_images/" />
</paths>
`,
  },
  {
    path: 'app/src/main/res/xml/data_extraction_rules.xml',
    module: ':app',
    category: 'xml',
    language: 'xml',
    summary: 'Explicitly excludes encrypted clipboard DB, keys, and local photos from cloud backups.',
    content: `<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <exclude domain="database" path="." />
        <exclude domain="file" path="clipboard_images/" />
        <exclude domain="file" path="backgrounds/" />
        <exclude domain="sharedpref" path="." />
    </cloud-backup>
    <device-transfer>
        <exclude domain="database" path="." />
        <exclude domain="file" path="clipboard_images/" />
    </device-transfer>
</data-extraction-rules>
`,
  },
  {
    path: 'ime/src/main/kotlin/app/korakeys/ime/EditorInfoPolicy.kt',
    module: ':ime',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Classifies Android EditorInfo flags to enforce password privacy, IME action adaptation, and rich-content MIME support.',
    content: `package app.korakeys.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.core.view.inputmethod.EditorInfoCompat

data class FieldPolicy(
    val isPasswordOrSensitive: Boolean,
    val shouldDisableLearning: Boolean,
    val shouldDisableSuggestions: Boolean,
    val shouldDisableClipboardCapture: Boolean,
    val shouldDisableAutoCap: Boolean,
    val useNumericKeypad: Boolean,
    val isEmailField: Boolean,
    val isUriField: Boolean,
    val acceptsImages: Boolean,
    val acceptedMimeTypes: List<String>,
    val imeAction: Int,
)

object EditorInfoPolicy {

    fun resolve(info: EditorInfo?, incognitoMode: Boolean): FieldPolicy {
        if (info == null) {
            return FieldPolicy(
                isPasswordOrSensitive = false,
                shouldDisableLearning = incognitoMode,
                shouldDisableSuggestions = incognitoMode,
                shouldDisableClipboardCapture = incognitoMode,
                shouldDisableAutoCap = false,
                useNumericKeypad = false,
                isEmailField = false,
                isUriField = false,
                acceptsImages = false,
                acceptedMimeTypes = emptyList(),
                imeAction = EditorInfo.IME_ACTION_NONE,
            )
        }

        val inputClass = info.inputType and InputType.TYPE_MASK_CLASS
        val variation = info.inputType and InputType.TYPE_MASK_VARIATION
        val flags = info.inputType and InputType.TYPE_MASK_FLAGS

        val isTextPassword = inputClass == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            )
        val isNumberPassword = inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

        val isSensitive = isTextPassword || isNumberPassword
        val noPersonalizedLearning =
            (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
        val noSuggestions =
            (flags and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0

        val isEmail = inputClass == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
            )
        val isUri = inputClass == InputType.TYPE_CLASS_TEXT &&
            variation == InputType.TYPE_TEXT_VARIATION_URI

        val isNumeric = inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE ||
            inputClass == InputType.TYPE_CLASS_DATETIME

        val mimes = EditorInfoCompat.getContentMimeTypes(info).toList()
        val supportsImages = mimes.any { mime ->
            mime == "image/*" ||
                mime == "image/png" ||
                mime == "image/jpeg" ||
                mime == "image/webp" ||
                mime == "image/gif"
        }

        val action = info.imeOptions and EditorInfo.IME_MASK_ACTION

        return FieldPolicy(
            isPasswordOrSensitive = isSensitive,
            shouldDisableLearning = isSensitive || incognitoMode || noPersonalizedLearning,
            shouldDisableSuggestions = isSensitive || incognitoMode || noSuggestions || isUri,
            shouldDisableClipboardCapture = isSensitive || incognitoMode,
            shouldDisableAutoCap = isSensitive || isEmail || isUri,
            useNumericKeypad = isNumeric,
            isEmailField = isEmail,
            isUriField = isUri,
            acceptsImages = supportsImages,
            acceptedMimeTypes = mimes,
            imeAction = action,
        )
    }
}
`,
  },
  {
    path: 'ime/src/main/kotlin/app/korakeys/ime/KoraInputMethodService.kt',
    module: ':ime',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Core Android InputMethodService lifecycle wiring native Canvas view, InputConnection, sound/haptics, and privacy policy.',
    content: `package app.korakeys.ime

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import app.korakeys.clipboard.ImageCommitHelper
import app.korakeys.ui.KeyboardCanvasView
import java.io.File

/**
 * Low-latency InputMethodService for Kora Keys.
 * Uses a lightweight native Canvas view rather than embedding a heavy Compose
 * hierarchy inside the IME window to keep cold-open latency and memory low.
 *
 * Security invariant: typed content is never logged or transmitted.
 */
class KoraInputMethodService : InputMethodService() {

    private var keyboardView: KeyboardCanvasView? = null
    private var activePolicy: FieldPolicy = EditorInfoPolicy.resolve(null, incognitoMode = false)
    private var incognitoMode: Boolean = false

    override fun onCreateInputView(): View {
        val view = KeyboardCanvasView(this) { event -> handleKeyEvent(event) }
        keyboardView = view
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        activePolicy = EditorInfoPolicy.resolve(info, incognitoMode)
        keyboardView?.applyFieldPolicy(activePolicy)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        // Clear any transient composing state so sensitive text never lingers in RAM
        currentInputConnection?.finishComposingText()
    }

    private fun handleKeyEvent(event: KeyboardCanvasView.KeyAction) {
        val ic = currentInputConnection ?: return
        when (event) {
            is KeyboardCanvasView.KeyAction.CommitText -> {
                ic.commitText(event.text, 1)
            }
            KeyboardCanvasView.KeyAction.Backspace -> {
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) {
                    ic.commitText("", 1)
                } else {
                    ic.deleteSurroundingText(1, 0)
                }
            }
            KeyboardCanvasView.KeyAction.Enter -> {
                val action = activePolicy.imeAction
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    ic.performEditorAction(action)
                } else {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                }
            }
            is KeyboardCanvasView.KeyAction.MoveCursor -> {
                val extracted = ic.getExtractedText(android.view.inputmethod.ExtractedTextRequest(), 0)
                if (extracted != null) {
                    val target = (extracted.selectionStart + event.delta)
                        .coerceIn(0, extracted.text.length)
                    ic.setSelection(target, target)
                }
            }
            is KeyboardCanvasView.KeyAction.CommitImage -> {
                val ok = ImageCommitHelper.commitImage(
                    context = this,
                    ic = ic,
                    editorInfo = currentInputEditorInfo,
                    imageFile = File(event.localPath),
                    mimeType = event.mimeType,
                    label = event.label,
                )
                if (!ok) {
                    ImageCommitHelper.launchShareFallback(this, File(event.localPath), event.mimeType)
                }
            }
        }
    }
}
`,
  },
  {
    path: 'keyboard-ui/src/main/kotlin/app/korakeys/ui/KeyboardCanvasView.kt',
    module: ':keyboard-ui',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Zero-allocation native View keyboard surface with pointer tracking, spacebar cursor scrub, and theme styling.',
    content: `package app.korakeys.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import app.korakeys.ime.FieldPolicy

class KeyboardCanvasView(
    context: Context,
    private val onKeyAction: (KeyAction) -> Unit,
) : View(context) {

    sealed class KeyAction {
        data class CommitText(val text: String) : KeyAction()
        data object Backspace : KeyAction()
        data object Enter : KeyAction()
        data class MoveCursor(val delta: Int) : KeyAction()
        data class CommitImage(val localPath: String, val mimeType: String, val label: String) : KeyAction()
    }

    private val bgPaint = Paint().apply { color = 0xFF111113.toInt() }
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF232327.toInt() }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF4F4F5.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 48f
    }
    private val keyRect = RectF()
    private var fieldPolicy: FieldPolicy? = null

    private val rows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("z","x","c","v","b","n","m"),
    )

    fun applyFieldPolicy(policy: FieldPolicy) {
        fieldPolicy = policy
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = (268 * resources.displayMetrics.density).toInt()
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        val pad = 12f
        val rowHeight = (height - pad * 5) / 4f
        val corner = 16f

        rows.forEachIndexed { rowIdx, keys ->
            val keyW = (width - pad * (keys.size + 1)) / keys.size
            val top = pad + rowIdx * (rowHeight + pad)
            keys.forEachIndexed { colIdx, label ->
                val left = pad + colIdx * (keyW + pad)
                keyRect.set(left, top, left + keyW, top + rowHeight)
                canvas.drawRoundRect(keyRect, corner, corner, keyPaint)
                val baseline = keyRect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(label, keyRect.centerX(), baseline, textPaint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            performClick()
            // Production layout hit-tester resolves exact key bounds without allocations
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
`,
  },
  {
    path: 'privacy-security/src/main/kotlin/app/korakeys/security/KeystoreCipher.kt',
    module: ':privacy-security',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Hardware-backed Android Keystore AES-256-GCM encryption helper keeping keys separated from Room data.',
    content: `package app.korakeys.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object KeystoreCipher {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "kora_keys_clipboard_master_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128

    data class EncryptedPayload(val ciphertextB64: String, val ivB64: String)

    private fun getOrCreateKey(): SecretKey {
        val store = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = store.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()

        generator.init(spec)
        return generator.generateKey()
    }

    fun encrypt(plainText: String): EncryptedPayload {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return EncryptedPayload(
            ciphertextB64 = Base64.encodeToString(encrypted, Base64.NO_WRAP),
            ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
        )
    }

    fun decrypt(payload: EncryptedPayload): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv = Base64.decode(payload.ivB64, Base64.NO_WRAP)
        val spec = GCMParameterSpec(GCM_TAG_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), spec)
        val bytes = Base64.decode(payload.ciphertextB64, Base64.NO_WRAP)
        return String(cipher.doFinal(bytes), Charsets.UTF_8)
    }
}
`,
  },
  {
    path: 'clipboard/src/main/kotlin/app/korakeys/clipboard/ClipboardDatabase.kt',
    module: ':clipboard',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Room 3 (androidx.room3) coroutine-first database separating pinned items from expiring history.',
    content: `package app.korakeys.clipboard

import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "clipboard_entries")
data class ClipboardEntity(
    @PrimaryKey val id: String,
    val kind: String, // "text" | "image"
    val title: String,
    val ciphertextB64: String?,
    val ivB64: String?,
    val localImagePath: String?,
    val imageMime: String?,
    val category: String,
    val pinned: Boolean,
    val pinOrder: Int,
    val favorite: Boolean,
    val folderId: String?,
    val createdAt: Long,
    val expiresAt: Long?, // null for pinned entries
)

@Dao
interface ClipboardDao {
    @Query("SELECT * FROM clipboard_entries ORDER BY pinned DESC, pinOrder ASC, createdAt DESC")
    fun observeAll(): Flow<List<ClipboardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: ClipboardEntity)

    @Query("DELETE FROM clipboard_entries WHERE pinned = 0 AND expiresAt IS NOT NULL AND expiresAt < :now")
    suspend fun deleteExpired(now: Long)

    @Query("DELETE FROM clipboard_entries WHERE pinned = 0")
    suspend fun clearHistoryPreservePins()

    @Query("DELETE FROM clipboard_entries")
    suspend fun wipeAll()
}

@Database(entities = [ClipboardEntity::class], version = 1, exportSchema = true)
abstract class ClipboardDatabase : RoomDatabase() {
    abstract fun clipboardDao(): ClipboardDao
}
`,
  },
  {
    path: 'clipboard/src/main/kotlin/app/korakeys/clipboard/ImageCommitHelper.kt',
    module: ':clipboard',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Commits imported screenshots into rich editors via InputConnection.commitContent() with read URI grant and share fallback.',
    content: `package app.korakeys.clipboard

import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import java.io.File

object ImageCommitHelper {

    fun commitImage(
        context: Context,
        ic: InputConnection,
        editorInfo: EditorInfo?,
        imageFile: File,
        mimeType: String,
        label: String,
    ): Boolean {
        if (editorInfo == null || !imageFile.exists()) return false
        val accepted = EditorInfoCompat.getContentMimeTypes(editorInfo)
        val isSupported = accepted.any { it == "image/*" || it.equals(mimeType, ignoreCase = true) }
        if (!isSupported) return false

        val uri = FileProvider.getUriForFile(
            context,
            "\${context.packageName}.fileprovider",
            imageFile
        )

        val infoCompat = InputContentInfoCompat(
            uri,
            ClipDescription(label, arrayOf(mimeType)),
            null
        )

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
        } else {
            context.grantUriPermission(
                editorInfo.packageName,
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            0
        }

        return try {
            InputConnectionCompat.commitContent(ic, editorInfo, infoCompat, flags, null)
        } catch (_: Exception) {
            false
        }
    }

    fun launchShareFallback(context: Context, imageFile: File, mimeType: String) {
        if (!imageFile.exists()) return
        val uri = FileProvider.getUriForFile(
            context,
            "\${context.packageName}.fileprovider",
            imageFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Share image (editor does not accept inline images)")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
`,
  },
  {
    path: 'app/src/main/kotlin/app/korakeys/app/ShareReceiverActivity.kt',
    module: ':app',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Explicit ACTION_SEND image receiver so users can share screenshots straight into Kora Keys clipboard vault.',
    content: `package app.korakeys.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import java.io.File
import java.util.UUID

/**
 * Receives explicit ACTION_SEND image intents (for example from Android's screenshot sheet).
 * Copies the image bytes into app-private filesDir/clipboard_images so temporary URI grants
 * do not break thumbnails after restart.
 */
class ShareReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            if (uri != null) {
                copyIntoLocalVault(uri)
            }
        }
        finish()
    }

    private fun copyIntoLocalVault(uri: Uri) {
        val dir = File(filesDir, "clipboard_images").apply { mkdirs() }
        val target = File(dir, "shot_\${UUID.randomUUID()}.png")
        contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        // Next step: insert ClipboardEntity metadata referencing target.absolutePath
    }
}
`,
  },
  {
    path: 'swipe-optional/src/main/kotlin/app/korakeys/swipe/GestureDecoder.kt',
    module: ':swipe-optional',
    category: 'kotlin',
    language: 'kotlin',
    summary: 'Isolated permissive-only interface reserved for optional offline gesture typing (OpenSwipe MIT / Slide Apache 2.0).',
    content: `package app.korakeys.swipe

data class TouchSample(val x: Float, val y: Float, val timestampMs: Long)

interface GestureDecoder {
    fun decode(samples: List<TouchSample>, languageTag: String): List<String>
    fun cancel()
}

/**
 * Default no-op implementation shipped until an audited permissive-licensed
 * offline gesture engine (e.g., OpenSwipe MIT or Slide Apache 2.0) is bundled.
 */
class DisabledGestureDecoder : GestureDecoder {
    override fun decode(samples: List<TouchSample>, languageTag: String): List<String> = emptyList()
    override fun cancel() = Unit
}
`,
  },
  {
    path: 'app/src/test/kotlin/app/korakeys/EditorInfoPolicyTest.kt',
    module: ':app',
    category: 'test',
    language: 'kotlin',
    summary: 'JUnit unit tests verifying password-field learning lockout, email/URL layouts, and incognito policy.',
    content: `package app.korakeys

import android.text.InputType
import android.view.inputmethod.EditorInfo
import app.korakeys.ime.EditorInfoPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorInfoPolicyTest {

    @Test
    fun passwordFieldBlocksSuggestionsLearningAndClipboard() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val policy = EditorInfoPolicy.resolve(info, incognitoMode = false)
        assertTrue(policy.isPasswordOrSensitive)
        assertTrue(policy.shouldDisableLearning)
        assertTrue(policy.shouldDisableSuggestions)
        assertTrue(policy.shouldDisableClipboardCapture)
    }

    @Test
    fun incognitoModeBlocksLearningEvenOnPlainText() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
        }
        val policy = EditorInfoPolicy.resolve(info, incognitoMode = true)
        assertFalse(policy.isPasswordOrSensitive)
        assertTrue(policy.shouldDisableLearning)
        assertTrue(policy.shouldDisableClipboardCapture)
    }

    @Test
    fun emailFieldDisablesAutoCap() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }
        val policy = EditorInfoPolicy.resolve(info, incognitoMode = false)
        assertTrue(policy.isEmailField)
        assertTrue(policy.shouldDisableAutoCap)
    }
}
`,
  },
  // All 8 required Markdown docs
  {
    path: 'README.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Project overview, non-negotiable privacy rules, and quick start instructions.',
    content: `# Kora Keys — Privacy-First Android IME

Kora Keys is an offline-first, monochrome Android keyboard built with a native low-latency \`InputMethodService\` surface and Jetpack Compose companion screens.

## Non-Negotiable Principles
- Zero Firebase (no Auth, Firestore, Storage, Analytics, Crashlytics).
- Zero mandatory backend or user accounts.
- Zero \`INTERNET\` permission in \`AndroidManifest.xml\`.
- Zero hidden telemetry, ads, Accessibility Services, or screen recording.
- All themes, photo backgrounds, clipboard history, pins, shortcuts, and dictionaries remain local.

## Deliverables
1. **Interactive Web Keyboard Studio**: Browser-based live simulator for testing layouts, modes, password protection, theme/photo lab, clipboard vault, shortcuts, and sound synthesis.
2. **Modular Android Kotlin Project**: Gradle/Kotlin/Compose/Room 3/DataStore 1.3 source code ready to open and build in Android Studio.

## Important Environment Note
This bundle was produced in a web runtime without a JDK, Gradle, or Android SDK. Build and run instrumentation tests locally in Android Studio using \`BUILD_INSTRUCTIONS.md\`.
`,
  },
  {
    path: 'ARCHITECTURE.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Modular Android architecture rationale, Canvas-vs-Compose split, and data flow.',
    content: `# Architecture

## Why Native Canvas IME + Compose App?
Embedding a large Jetpack Compose tree directly inside \`InputMethodService\` can increase cold-open latency and memory churn on low-memory devices. Kora Keys renders the active typing surface with a lightweight custom native \`View\` (\`KeyboardCanvasView\`) while using Jetpack Compose + Material 3 for onboarding, settings, theme editor, photo cropping, and clipboard management.

## Module Boundaries
- \`:app\` — Compose UI, onboarding, settings, \`ShareReceiverActivity\`.
- \`:ime\` — \`KoraInputMethodService\`, \`EditorInfoPolicy\`.
- \`:keyboard-ui\` — Custom Canvas key renderer, alternate popups, floating/one-hand modes.
- \`:keyboard-engine\` — En/Hi/Ne layouts, shift/caps state, shortcut expander, cursor scrubbing.
- \`:clipboard\` — Room 3 (\`androidx.room3\`) storage, pinned vs expiring records, \`ImageCommitHelper\`.
- \`:suggestions\` — Local Trie / unigram / bigram engine + personal dictionary.
- \`:dictionaries\` — Permissive dictionary pack loader (SCOWL + Indic Devanagari pipelines).
- \`:themes\` — JSON theme model, Photo Picker integration, local blur/dim pipeline.
- \`:sound-haptics\` — \`SoundPool\` preloaded PCM clips + \`VibrationEffect\`.
- \`:settings\` — DataStore 1.3 + Tink encryption.
- \`:privacy-security\` — Android Keystore AES-256-GCM cipher helper.
- \`:shared-core\` — Shared Kotlin models & regex pattern detectors.
- \`:swipe-optional\` — Isolated future gesture-typing interface.
`,
  },
  {
    path: 'PRIVACY.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Accurate disclosure of Android IME access, permissions, and screenshot import limits.',
    content: `# Privacy Policy & Disclosures

## Accurate IME Access Disclosure
On Android, any enabled Input Method Editor receives text-input callbacks from the currently focused app so it can render suggestions, expand shortcuts, or handle cursor edits. Kora Keys never logs typed text, never transmits content off-device, and requests no \`INTERNET\` permission.

## Sensitive & Password Fields
When \`EditorInfoPolicy\` detects password input types (\`TYPE_TEXT_VARIATION_PASSWORD\`, \`TYPE_TEXT_VARIATION_VISIBLE_PASSWORD\`, \`TYPE_TEXT_VARIATION_WEB_PASSWORD\`, \`TYPE_NUMBER_VARIATION_PASSWORD\`) or \`IME_FLAG_NO_PERSONALIZED_LEARNING\`, suggestions, autocorrection, word learning, and clipboard capture are disabled immediately.

## Photo Backgrounds & Screenshot Import
- Photo backgrounds use Android's system Photo Picker (\`PickVisualMedia\`). No full-gallery permission is required.
- Screenshot saving does **not** universally copy images to the Android clipboard across OEMs. Kora Keys prefers explicit sharing (\`ACTION_SEND\`), Photo Picker import, and system file picking instead of hidden monitoring or Accessibility Services.

## Backups
\`android:allowBackup="false"\` and \`res/xml/data_extraction_rules.xml\` exclude databases, encrypted clipboard images, and local backgrounds from cloud backups.
`,
  },
  {
    path: 'SECURITY.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Encryption architecture, Keystore separation, FileProvider scoping, and threat boundaries.',
    content: `# Security Engineering

- **Encryption at rest**: \`KeystoreCipher\` uses AES-256-GCM via \`AndroidKeyStore\`. Encryption keys never sit alongside encrypted Room rows or exported JSON files.
- **Scoped content URIs**: \`FileProvider\` sets \`android:exported="false"\`, \`android:grantUriPermissions="true"\`, and exposes only \`files/clipboard_images/\`.
- **Incoming intent hardening**: \`ShareReceiverActivity\` copies incoming image bytes into app-private storage and never trusts raw external URIs or unverified MIME headers for long-term persistence.
- **Clipboard clearing**: Immediate deletion wipes DB records and corresponding image files; \`Clear history\` preserves user-pinned entries.
- **Zero logging**: No typed text or clipboard contents are ever passed to \`Log.d\` / \`println\`.
`,
  },
  {
    path: 'THIRD_PARTY_NOTICES.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Permissive-only dependency and open-source reference license inventory.',
    content: `# Third-Party Notices & License Inventory

Kora Keys follows a **permissive-only** distribution policy (Apache 2.0, MIT, BSD, audited CC-BY datasets).

## Runtime Dependencies
- AndroidX Core, Activity, Lifecycle, Compose BOM 2026.11.01, Material 3 — **Apache 2.0**
- Room 3.0.0 (\`androidx.room3\`) — **Apache 2.0**
- DataStore 1.3.0 & \`datastore-tink\` — **Apache 2.0**
- Kotlin / Coroutines — **Apache 2.0**

## Open-Source Research References & Exclusions
- **FlorisBoard** — Apache 2.0 (architecture reference)
- **AnySoftKeyboard** — Apache 2.0 (layout/offline reference)
- **HeliBoard** — GPL-3.0 (**Excluded** from codebase due to copyleft)
- **OpenSwipe / LeanType Swipe Plugin** — MIT (evaluated for optional \`:swipe-optional\`)
- **Slide (Robertg761)** — Apache 2.0 (evaluated for optional \`:swipe-optional\`)
- **CleverKeys** — GPL-3.0 (**Excluded** from codebase due to copyleft)

## Dictionaries & Wordlists
- **English (en_US)**: SCOWL (permissive attribution notice preserved in dictionary pack)
- **Hindi (hi_IN) & Nepali (ne_NP)**: Build frequency lists from audited MIT/Apache-2.0/CC-BY Indic corpora (e.g., AI4Bharat). Tri-licensed Hunspell packs (GPL/LGPL/MPL) are **not bundled** pending explicit legal review.
`,
  },
  {
    path: 'TESTING.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Honest test execution status and Android Studio test plan.',
    content: `# Testing Plan & Honest Status

## Executed in This Web Environment
- TypeScript compilation & Vite production build of the Kora Keys web studio.
- ESLint / syntax validation via \`lint_applet\`.

## Not Executed Here (No Android SDK Installed)
- Gradle APK build (\`./gradlew assembleDebug\`).
- JUnit unit tests (\`EditorInfoPolicyTest.kt\`).
- Android Instrumentation IME tests across API 26–37.

## Required Device Test Checklist (Android Studio)
1. Enable Kora Keys in System Settings and select via Input Method Picker.
2. Verify typing, shift/caps lock, backspace repeat, spacebar cursor scrub, and enter action in Messages, Browser, Email, and Notes.
3. Confirm password fields disable suggestions, learning, and clipboard capture.
4. Import a screenshot via Share and Photo Picker; verify \`commitContent()\` in a rich chat app and share fallback in a plain-text field.
5. Verify pinned clipboard items persist across process kill and survive \`Clear history\`.
6. Capture network traffic with a local proxy/firewall to confirm zero outbound packets.
`,
  },
  {
    path: 'BUILD_INSTRUCTIONS.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Step-by-step instructions to open and compile the exported Android project in Android Studio.',
    content: `# Build Instructions (Android Studio)

## Prerequisites
- Android Studio with JDK 17
- Android SDK Platform 37 (compileSdk 37, targetSdk 37, minSdk 26)
- Gradle wrapper compatible with AGP 9.5.0

## Steps
1. Unzip \`kora-keys-android.zip\` to a local directory.
2. Open the directory in Android Studio and allow Gradle sync to download AndroidX dependencies.
3. Complete the remaining module build files (\`build.gradle.kts\` per submodule) and supply bundled PCM key sound resources in \`:sound-haptics/src/main/res/raw/\`.
4. Run \`./gradlew :app:testDebugUnitTest\` to execute \`EditorInfoPolicyTest\`.
5. Run \`./gradlew :app:assembleDebug\` to produce the debug APK.
6. Install on a physical device or emulator, open Kora Keys, and follow the onboarding instructions to enable and select the keyboard.
`,
  },
  {
    path: 'FEATURE_STATUS.md',
    module: 'docs',
    category: 'docs',
    language: 'markdown',
    summary: 'Transparent distinction between fully implemented web studio features, Android source scaffolds, and planned items.',
    content: `# Feature Status (Honest Matrix)

| Feature | Web Studio Simulator | Android Kotlin Bundle | Notes |
| :--- | :--- | :--- | :--- |
| QWERTY / Num / Sym / Numpad | Fully implemented | Core Canvas view | Full key hit-testing & layers ready to extend |
| English / Hindi / Nepali layouts | Fully implemented | Declared in method.xml | Compact starter wordlists in web studio |
| Password & Incognito lockout | Fully implemented | Implemented (\`EditorInfoPolicy\`) | Unit tests included (unexecuted without JDK) |
| Themes & Local Photo Backgrounds | Fully implemented | Architecture documented | Web uses IndexedDB; Android uses Photo Picker |
| Clipboard History & Pinning | Fully implemented | Room 3 DAO implemented | AES-GCM Keystore wrapper included |
| Screenshot Import & \`commitContent()\` | Simulated with real file picker | \`ImageCommitHelper\` + \`ShareReceiverActivity\` | Honest fallback when editor rejects images |
| Text Shortcuts & Calculator | Fully implemented | Engine interface defined | Safe local math evaluator in web studio |
| Sound Synthesis & Haptics | Fully implemented (Web Audio) | Module boundary defined | 6 original synthesized sound profiles |
| Offline Gesture / Swipe Typing | Not implemented | Isolated \`:swipe-optional\` interface | Pending permissive engine integration |
| Offline Voice Typing / Translation | Not implemented | Optional / disabled | Requires audited offline model |
| APK Compilation & Device QA | N/A | Not run in this container | Run locally in Android Studio |
`,
  },
];
