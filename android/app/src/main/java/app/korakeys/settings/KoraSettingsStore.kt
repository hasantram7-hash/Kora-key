package app.korakeys.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.korakeys.engine.KeyboardMode
import app.korakeys.engine.LanguageId
import app.korakeys.engine.SoundProfile
import app.korakeys.themes.KeyboardTheme
import app.korakeys.themes.PhotoBackgroundConfig
import app.korakeys.themes.PresetThemes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.koraDataStore: DataStore<Preferences> by preferencesDataStore(name = "kora_settings")

data class KoraSettings(
    val themeId: String = PresetThemes.DarkCharcoal.id,
    val language: LanguageId = LanguageId.EN_US,
    val mode: KeyboardMode = KeyboardMode.STANDARD,
    val showNumberRow: Boolean = false,
    val autoCapitalize: Boolean = true,
    val showSuggestions: Boolean = true,
    val incognitoMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val soundProfile: SoundProfile = SoundProfile.SOFT,
    val soundVolume: Float = 0.65f,
    val hapticEnabled: Boolean = true,
    val hapticIntensity: Float = 0.55f,
    val keyRadiusDp: Float = 7f,
    val boardHeightDp: Float = 268f,
    val fontSizeSp: Float = 17f,
    val keyOpacity: Float = 1f,
    val photoPath: String? = null,
    val photoZoom: Float = 1.05f,
    val photoBrightness: Float = 0.78f,
    val photoBlur: Float = 4f,
    val photoScrimOpacity: Float = 0.48f,
    val clipboardExpiryHours: Int = 24,
    val clipboardHistoryLimit: Int = 60,
    val encryptClipboard: Boolean = true,
) {
    fun resolveTheme(): KeyboardTheme {
        val base = PresetThemes.byId(themeId)
        val photoCfg = photoPath?.takeIf { it.isNotBlank() }?.let { path ->
            PhotoBackgroundConfig(
                localFilePath = path,
                zoom = photoZoom,
                brightness = photoBrightness,
                blurRadius = photoBlur,
                scrimOpacity = photoScrimOpacity,
            )
        }
        return base.copy(
            keyRadiusDp = keyRadiusDp,
            boardHeightDp = boardHeightDp,
            fontSizeSp = fontSizeSp,
            keyOpacity = if (photoCfg != null) keyOpacity.coerceAtMost(0.85f) else keyOpacity,
            photo = photoCfg,
        )
    }
}

class KoraSettingsStore(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val LANGUAGE = stringPreferencesKey("language")
        val MODE = stringPreferencesKey("mode")
        val NUMBER_ROW = booleanPreferencesKey("number_row")
        val AUTO_CAP = booleanPreferencesKey("auto_cap")
        val SUGGESTIONS = booleanPreferencesKey("suggestions")
        val INCOGNITO = booleanPreferencesKey("incognito")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_PROFILE = stringPreferencesKey("sound_profile")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_INTENSITY = floatPreferencesKey("haptic_intensity")
        val KEY_RADIUS = floatPreferencesKey("key_radius_dp")
        val BOARD_HEIGHT = floatPreferencesKey("board_height_dp")
        val FONT_SIZE = floatPreferencesKey("font_size_sp")
        val KEY_OPACITY = floatPreferencesKey("key_opacity")
        val PHOTO_PATH = stringPreferencesKey("photo_path")
        val PHOTO_ZOOM = floatPreferencesKey("photo_zoom")
        val PHOTO_BRIGHTNESS = floatPreferencesKey("photo_brightness")
        val PHOTO_BLUR = floatPreferencesKey("photo_blur")
        val PHOTO_SCRIM = floatPreferencesKey("photo_scrim")
        val CLIPBOARD_EXPIRY = intPreferencesKey("clipboard_expiry_hours")
        val CLIPBOARD_LIMIT = intPreferencesKey("clipboard_limit")
        val ENCRYPT_CLIPBOARD = booleanPreferencesKey("encrypt_clipboard")
    }

    val settingsFlow: Flow<KoraSettings> = context.koraDataStore.data.map { prefs ->
        KoraSettings(
            themeId = prefs[Keys.THEME_ID] ?: PresetThemes.DarkCharcoal.id,
            language = prefs[Keys.LANGUAGE]?.let { tag ->
                LanguageId.entries.firstOrNull { it.localeTag == tag }
            } ?: LanguageId.EN_US,
            mode = prefs[Keys.MODE]?.let { name ->
                runCatching { KeyboardMode.valueOf(name) }.getOrNull()
            } ?: KeyboardMode.STANDARD,
            showNumberRow = prefs[Keys.NUMBER_ROW] ?: false,
            autoCapitalize = prefs[Keys.AUTO_CAP] ?: true,
            showSuggestions = prefs[Keys.SUGGESTIONS] ?: true,
            incognitoMode = prefs[Keys.INCOGNITO] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundProfile = prefs[Keys.SOUND_PROFILE]?.let { name ->
                runCatching { SoundProfile.valueOf(name) }.getOrNull()
            } ?: SoundProfile.SOFT,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.65f,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticIntensity = prefs[Keys.HAPTIC_INTENSITY] ?: 0.55f,
            keyRadiusDp = prefs[Keys.KEY_RADIUS] ?: 7f,
            boardHeightDp = prefs[Keys.BOARD_HEIGHT] ?: 268f,
            fontSizeSp = prefs[Keys.FONT_SIZE] ?: 17f,
            keyOpacity = prefs[Keys.KEY_OPACITY] ?: 1f,
            photoPath = prefs[Keys.PHOTO_PATH],
            photoZoom = prefs[Keys.PHOTO_ZOOM] ?: 1.05f,
            photoBrightness = prefs[Keys.PHOTO_BRIGHTNESS] ?: 0.78f,
            photoBlur = prefs[Keys.PHOTO_BLUR] ?: 4f,
            photoScrimOpacity = prefs[Keys.PHOTO_SCRIM] ?: 0.48f,
            clipboardExpiryHours = prefs[Keys.CLIPBOARD_EXPIRY] ?: 24,
            clipboardHistoryLimit = prefs[Keys.CLIPBOARD_LIMIT] ?: 60,
            encryptClipboard = prefs[Keys.ENCRYPT_CLIPBOARD] ?: true,
        )
    }

    suspend fun setTheme(themeId: String) {
        context.koraDataStore.edit { it[Keys.THEME_ID] = themeId }
    }

    suspend fun setLanguage(language: LanguageId) {
        context.koraDataStore.edit { it[Keys.LANGUAGE] = language.localeTag }
    }

    suspend fun setMode(mode: KeyboardMode) {
        context.koraDataStore.edit { it[Keys.MODE] = mode.name }
    }

    suspend fun setNumberRow(enabled: Boolean) {
        context.koraDataStore.edit { it[Keys.NUMBER_ROW] = enabled }
    }

    suspend fun setAutoCapitalize(enabled: Boolean) {
        context.koraDataStore.edit { it[Keys.AUTO_CAP] = enabled }
    }

    suspend fun setSuggestions(enabled: Boolean) {
        context.koraDataStore.edit { it[Keys.SUGGESTIONS] = enabled }
    }

    suspend fun setIncognito(enabled: Boolean) {
        context.koraDataStore.edit { it[Keys.INCOGNITO] = enabled }
    }

    suspend fun setSound(enabled: Boolean, profile: SoundProfile, volume: Float) {
        context.koraDataStore.edit {
            it[Keys.SOUND_ENABLED] = enabled
            it[Keys.SOUND_PROFILE] = profile.name
            it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun setHaptic(enabled: Boolean, intensity: Float) {
        context.koraDataStore.edit {
            it[Keys.HAPTIC_ENABLED] = enabled
            it[Keys.HAPTIC_INTENSITY] = intensity.coerceIn(0.15f, 1f)
        }
    }

    suspend fun setGeometry(radiusDp: Float, heightDp: Float, fontSp: Float, opacity: Float) {
        context.koraDataStore.edit {
            it[Keys.KEY_RADIUS] = radiusDp
            it[Keys.BOARD_HEIGHT] = heightDp
            it[Keys.FONT_SIZE] = fontSp
            it[Keys.KEY_OPACITY] = opacity.coerceIn(0.35f, 1f)
        }
    }

    suspend fun setPhotoBackground(
        path: String?,
        zoom: Float = 1.05f,
        brightness: Float = 0.78f,
        blur: Float = 4f,
        scrimOpacity: Float = 0.48f,
    ) {
        context.koraDataStore.edit {
            if (path == null) {
                it.remove(Keys.PHOTO_PATH)
                it[Keys.KEY_OPACITY] = 1f
            } else {
                it[Keys.PHOTO_PATH] = path
                it[Keys.PHOTO_ZOOM] = zoom
                it[Keys.PHOTO_BRIGHTNESS] = brightness
                it[Keys.PHOTO_BLUR] = blur
                it[Keys.PHOTO_SCRIM] = scrimOpacity
                if ((it[Keys.KEY_OPACITY] ?: 1f) > 0.85f) {
                    it[Keys.KEY_OPACITY] = 0.74f
                }
            }
        }
    }

    suspend fun setClipboardPolicy(expiryHours: Int, limit: Int, encrypt: Boolean) {
        context.koraDataStore.edit {
            it[Keys.CLIPBOARD_EXPIRY] = expiryHours
            it[Keys.CLIPBOARD_LIMIT] = limit
            it[Keys.ENCRYPT_CLIPBOARD] = encrypt
        }
    }

    suspend fun clearAll() {
        context.koraDataStore.edit { it.clear() }
    }
}
