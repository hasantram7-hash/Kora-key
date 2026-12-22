package app.korakeys.settings

import android.content.Context
import android.graphics.Color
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
import app.korakeys.themes.ThemeContrast
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.koraDataStore: DataStore<Preferences> by preferencesDataStore(name = "kora_settings")

data class KoraSettings(
    val themeId: String = PresetThemes.PureBlack.id,
    val language: LanguageId = LanguageId.EN_US,
    val mode: KeyboardMode = KeyboardMode.STANDARD,
    val showNumberRow: Boolean = false,
    val autoCapitalize: Boolean = true,
    val autocorrectEnabled: Boolean = true,
    val showSuggestions: Boolean = true,
    val incognitoMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val soundProfile: SoundProfile = SoundProfile.SOFT,
    val soundVolume: Float = 0.65f,
    val hapticEnabled: Boolean = true,
    val hapticIntensity: Float = 0.55f,
    val keyRadiusDp: Float = 7f,
    val keyGapXDp: Float = 5f,
    val keyGapYDp: Float = 7f,
    val boardHeightDp: Float = 268f,
    val fontSizeSp: Float = 17f,
    val keyOpacity: Float = 1f,
    val keyBgEnabled: Boolean = true,
    val specialKeyOpacity: Float = 1f,
    val autoTextContrast: Boolean = false,
    val textContrast: Float = 1f,
    val customBoardBg: Int? = null,
    val customKeyBg: Int? = null,
    val customSpecialKeyBg: Int? = null,
    val customKeyText: Int? = null,
    val customAccentBg: Int? = null,
    val photoPath: String? = null,
    val previousPhotoPath: String? = null,
    val photoZoom: Float = 1.05f,
    val photoOffsetX: Float = 0f,
    val photoOffsetY: Float = 0f,
    val photoBrightness: Float = 0.78f,
    val photoContrast: Float = 1.0f,
    val photoSaturation: Float = 1.0f,
    val photoBlur: Float = 4f,
    val photoImageOpacity: Float = 1.0f,
    val photoScrimColor: Int = Color.BLACK,
    val photoScrimOpacity: Float = 0.48f,
    val photoReadabilityShadow: Boolean = true,
    val clipboardExpiryHours: Int = 24,
    val clipboardHistoryLimit: Int = 60,
    val encryptClipboard: Boolean = true,
) {
    fun resolveTheme(): KeyboardTheme {
        val base = PresetThemes.byId(themeId)
        val photoCfg = photoPath?.takeIf { it.isNotBlank() }?.let { path ->
            PhotoBackgroundConfig(
                localFilePath = path,
                zoom = photoZoom.coerceIn(1f, 3f),
                offsetX = photoOffsetX.coerceIn(-0.5f, 0.5f),
                offsetY = photoOffsetY.coerceIn(-0.5f, 0.5f),
                brightness = photoBrightness.coerceIn(0.3f, 1.5f),
                contrast = photoContrast.coerceIn(0.5f, 1.8f),
                saturation = photoSaturation.coerceIn(0f, 1.8f),
                blurRadius = photoBlur.coerceIn(0f, 20f),
                imageOpacity = photoImageOpacity.coerceIn(0.1f, 1f),
                scrimColor = photoScrimColor,
                scrimOpacity = photoScrimOpacity.coerceIn(0f, 0.85f),
                readabilityShadow = photoReadabilityShadow,
            )
        }

        val resolvedBoardBg = customBoardBg ?: base.boardBg
        val resolvedKeyBg = customKeyBg ?: base.keyBg
        val resolvedSpecialKeyBg = customSpecialKeyBg ?: base.specialKeyBg
        val resolvedAccentBg = customAccentBg ?: base.accentBg
        val resolvedKeyOpacity = keyOpacity.coerceIn(0f, 1f)
        val resolvedSpecialOpacity = specialKeyOpacity.coerceIn(0f, 1f)
        val effectiveAutoContrast = autoTextContrast || base.autoTextContrast

        var resolvedKeyText = customKeyText ?: base.keyText
        var resolvedSpecialText = base.specialKeyText
        if (effectiveAutoContrast && customKeyText == null) {
            val backdropLum = if (photoCfg != null) {
                ThemeContrast.estimatePhotoBackdropLuminance(photoCfg, resolvedBoardBg)
            } else {
                ThemeContrast.luminance(resolvedBoardBg)
            }
            val keyAlpha = if (keyBgEnabled) resolvedKeyOpacity else 0f
            val effKeyLum = ThemeContrast.luminance(resolvedKeyBg) * keyAlpha + backdropLum * (1f - keyAlpha)
            val useDarkKeyText = effKeyLum > 0.44
            resolvedKeyText = if (useDarkKeyText) 0xFF111113.toInt() else 0xFFFFFFFF.toInt()

            val specAlpha = if (keyBgEnabled) resolvedSpecialOpacity else 0f
            val effSpecLum = ThemeContrast.luminance(resolvedSpecialKeyBg) * specAlpha + backdropLum * (1f - specAlpha)
            resolvedSpecialText = if (effSpecLum > 0.44) 0xFF27272A.toInt() else 0xFFE4E4E7.toInt()
        }

        val contrastLevel = textContrast.coerceIn(0.5f, 1f)
        if (contrastLevel < 0.99f) {
            resolvedKeyText = ThemeContrast.blend(resolvedKeyText, resolvedBoardBg, contrastLevel)
            resolvedSpecialText = ThemeContrast.blend(resolvedSpecialText, resolvedBoardBg, contrastLevel)
        }

        val resolvedAccentText = ThemeContrast.pickReadableText(resolvedAccentBg, 0xFF0A0A0C.toInt(), 0xFFFFFFFF.toInt())

        return base.copy(
            boardBg = resolvedBoardBg,
            keyBg = resolvedKeyBg,
            keyText = resolvedKeyText,
            specialKeyBg = resolvedSpecialKeyBg,
            specialKeyText = resolvedSpecialText,
            accentBg = resolvedAccentBg,
            accentText = resolvedAccentText,
            keyRadiusDp = keyRadiusDp.coerceIn(0f, 16f),
            keyGapXDp = keyGapXDp.coerceIn(1f, 10f),
            keyGapYDp = keyGapYDp.coerceIn(2f, 12f),
            boardHeightDp = boardHeightDp.coerceIn(220f, 340f),
            fontSizeSp = fontSizeSp.coerceIn(13f, 22f),
            keyOpacity = resolvedKeyOpacity,
            keyBgEnabled = keyBgEnabled,
            specialKeyOpacity = resolvedSpecialOpacity,
            autoTextContrast = effectiveAutoContrast,
            textContrast = contrastLevel,
            popupText = resolvedKeyText,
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
        val AUTOCORRECT = booleanPreferencesKey("autocorrect")
        val SUGGESTIONS = booleanPreferencesKey("suggestions")
        val INCOGNITO = booleanPreferencesKey("incognito")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_PROFILE = stringPreferencesKey("sound_profile")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_INTENSITY = floatPreferencesKey("haptic_intensity")
        val KEY_RADIUS = floatPreferencesKey("key_radius_dp")
        val KEY_GAP_X = floatPreferencesKey("key_gap_x_dp")
        val KEY_GAP_Y = floatPreferencesKey("key_gap_y_dp")
        val BOARD_HEIGHT = floatPreferencesKey("board_height_dp")
        val FONT_SIZE = floatPreferencesKey("font_size_sp")
        val KEY_OPACITY = floatPreferencesKey("key_opacity")
        val KEY_BG_ENABLED = booleanPreferencesKey("key_bg_enabled")
        val SPECIAL_KEY_OPACITY = floatPreferencesKey("special_key_opacity")
        val AUTO_TEXT_CONTRAST = booleanPreferencesKey("auto_text_contrast")
        val TEXT_CONTRAST = floatPreferencesKey("text_contrast")
        val CUSTOM_BOARD_BG = intPreferencesKey("custom_board_bg")
        val CUSTOM_KEY_BG = intPreferencesKey("custom_key_bg")
        val CUSTOM_SPECIAL_KEY_BG = intPreferencesKey("custom_special_key_bg")
        val CUSTOM_KEY_TEXT = intPreferencesKey("custom_key_text")
        val CUSTOM_ACCENT_BG = intPreferencesKey("custom_accent_bg")
        val PHOTO_PATH = stringPreferencesKey("photo_path")
        val PREV_PHOTO_PATH = stringPreferencesKey("prev_photo_path")
        val PHOTO_ZOOM = floatPreferencesKey("photo_zoom")
        val PHOTO_OFFSET_X = floatPreferencesKey("photo_offset_x")
        val PHOTO_OFFSET_Y = floatPreferencesKey("photo_offset_y")
        val PHOTO_BRIGHTNESS = floatPreferencesKey("photo_brightness")
        val PHOTO_CONTRAST = floatPreferencesKey("photo_contrast")
        val PHOTO_SATURATION = floatPreferencesKey("photo_saturation")
        val PHOTO_BLUR = floatPreferencesKey("photo_blur")
        val PHOTO_IMAGE_OPACITY = floatPreferencesKey("photo_image_opacity")
        val PHOTO_SCRIM_COLOR = intPreferencesKey("photo_scrim_color")
        val PHOTO_SCRIM = floatPreferencesKey("photo_scrim")
        val PHOTO_READABILITY_SHADOW = booleanPreferencesKey("photo_readability_shadow")
        val CLIPBOARD_EXPIRY = intPreferencesKey("clipboard_expiry_hours")
        val CLIPBOARD_LIMIT = intPreferencesKey("clipboard_limit")
        val ENCRYPT_CLIPBOARD = booleanPreferencesKey("encrypt_clipboard")
    }

    val settingsFlow: Flow<KoraSettings> = context.koraDataStore.data.map { prefs ->
        KoraSettings(
            themeId = prefs[Keys.THEME_ID] ?: PresetThemes.PureBlack.id,
            language = prefs[Keys.LANGUAGE]?.let { tag ->
                LanguageId.entries.firstOrNull { it.localeTag == tag }
            } ?: LanguageId.EN_US,
            mode = prefs[Keys.MODE]?.let { name ->
                runCatching { KeyboardMode.valueOf(name) }.getOrNull()
            } ?: KeyboardMode.STANDARD,
            showNumberRow = prefs[Keys.NUMBER_ROW] ?: false,
            autoCapitalize = prefs[Keys.AUTO_CAP] ?: true,
            autocorrectEnabled = prefs[Keys.AUTOCORRECT] ?: true,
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
            keyGapXDp = prefs[Keys.KEY_GAP_X] ?: 5f,
            keyGapYDp = prefs[Keys.KEY_GAP_Y] ?: 7f,
            boardHeightDp = prefs[Keys.BOARD_HEIGHT] ?: 268f,
            fontSizeSp = prefs[Keys.FONT_SIZE] ?: 17f,
            keyOpacity = prefs[Keys.KEY_OPACITY] ?: 1f,
            keyBgEnabled = prefs[Keys.KEY_BG_ENABLED] ?: true,
            specialKeyOpacity = prefs[Keys.SPECIAL_KEY_OPACITY] ?: 1f,
            autoTextContrast = prefs[Keys.AUTO_TEXT_CONTRAST] ?: false,
            textContrast = prefs[Keys.TEXT_CONTRAST] ?: 1f,
            customBoardBg = prefs[Keys.CUSTOM_BOARD_BG],
            customKeyBg = prefs[Keys.CUSTOM_KEY_BG],
            customSpecialKeyBg = prefs[Keys.CUSTOM_SPECIAL_KEY_BG],
            customKeyText = prefs[Keys.CUSTOM_KEY_TEXT],
            customAccentBg = prefs[Keys.CUSTOM_ACCENT_BG],
            photoPath = prefs[Keys.PHOTO_PATH],
            previousPhotoPath = prefs[Keys.PREV_PHOTO_PATH],
            photoZoom = prefs[Keys.PHOTO_ZOOM] ?: 1.05f,
            photoOffsetX = prefs[Keys.PHOTO_OFFSET_X] ?: 0f,
            photoOffsetY = prefs[Keys.PHOTO_OFFSET_Y] ?: 0f,
            photoBrightness = prefs[Keys.PHOTO_BRIGHTNESS] ?: 0.78f,
            photoContrast = prefs[Keys.PHOTO_CONTRAST] ?: 1.0f,
            photoSaturation = prefs[Keys.PHOTO_SATURATION] ?: 1.0f,
            photoBlur = prefs[Keys.PHOTO_BLUR] ?: 4f,
            photoImageOpacity = prefs[Keys.PHOTO_IMAGE_OPACITY] ?: 1.0f,
            photoScrimColor = prefs[Keys.PHOTO_SCRIM_COLOR] ?: Color.BLACK,
            photoScrimOpacity = prefs[Keys.PHOTO_SCRIM] ?: 0.48f,
            photoReadabilityShadow = prefs[Keys.PHOTO_READABILITY_SHADOW] ?: true,
            clipboardExpiryHours = prefs[Keys.CLIPBOARD_EXPIRY] ?: 24,
            clipboardHistoryLimit = prefs[Keys.CLIPBOARD_LIMIT] ?: 60,
            encryptClipboard = prefs[Keys.ENCRYPT_CLIPBOARD] ?: true,
        )
    }

    suspend fun setTheme(themeId: String) {
        val preset = PresetThemes.byId(themeId)
        context.koraDataStore.edit {
            it[Keys.THEME_ID] = preset.id
            it.remove(Keys.CUSTOM_BOARD_BG)
            it.remove(Keys.CUSTOM_KEY_BG)
            it.remove(Keys.CUSTOM_SPECIAL_KEY_BG)
            it.remove(Keys.CUSTOM_KEY_TEXT)
            it.remove(Keys.CUSTOM_ACCENT_BG)
            it[Keys.KEY_RADIUS] = preset.keyRadiusDp
            it[Keys.KEY_OPACITY] = preset.keyOpacity
            it[Keys.SPECIAL_KEY_OPACITY] = preset.specialKeyOpacity
            it[Keys.AUTO_TEXT_CONTRAST] = preset.autoTextContrast
        }
    }

    suspend fun setCustomColors(
        boardBg: Int?,
        keyBg: Int?,
        accentBg: Int?,
        specialKeyBg: Int? = null,
        keyText: Int? = null,
    ) {
        context.koraDataStore.edit {
            if (boardBg == null) it.remove(Keys.CUSTOM_BOARD_BG) else it[Keys.CUSTOM_BOARD_BG] = boardBg
            if (keyBg == null) it.remove(Keys.CUSTOM_KEY_BG) else it[Keys.CUSTOM_KEY_BG] = keyBg
            if (specialKeyBg == null) it.remove(Keys.CUSTOM_SPECIAL_KEY_BG) else it[Keys.CUSTOM_SPECIAL_KEY_BG] = specialKeyBg
            if (keyText == null) it.remove(Keys.CUSTOM_KEY_TEXT) else it[Keys.CUSTOM_KEY_TEXT] = keyText
            if (accentBg == null) it.remove(Keys.CUSTOM_ACCENT_BG) else it[Keys.CUSTOM_ACCENT_BG] = accentBg
        }
    }

    suspend fun applyThemeEditorDraft(draft: KoraSettings) {
        context.koraDataStore.edit {
            it[Keys.THEME_ID] = draft.themeId
            it[Keys.KEY_RADIUS] = draft.keyRadiusDp.coerceIn(0f, 16f)
            it[Keys.KEY_GAP_X] = draft.keyGapXDp.coerceIn(1f, 10f)
            it[Keys.KEY_GAP_Y] = draft.keyGapYDp.coerceIn(2f, 12f)
            it[Keys.BOARD_HEIGHT] = draft.boardHeightDp.coerceIn(220f, 340f)
            it[Keys.FONT_SIZE] = draft.fontSizeSp.coerceIn(13f, 22f)
            it[Keys.KEY_OPACITY] = draft.keyOpacity.coerceIn(0f, 1f)
            it[Keys.KEY_BG_ENABLED] = draft.keyBgEnabled
            it[Keys.SPECIAL_KEY_OPACITY] = draft.specialKeyOpacity.coerceIn(0f, 1f)
            it[Keys.AUTO_TEXT_CONTRAST] = draft.autoTextContrast
            it[Keys.TEXT_CONTRAST] = draft.textContrast.coerceIn(0.5f, 1f)

            if (draft.customBoardBg == null) it.remove(Keys.CUSTOM_BOARD_BG) else it[Keys.CUSTOM_BOARD_BG] = draft.customBoardBg
            if (draft.customKeyBg == null) it.remove(Keys.CUSTOM_KEY_BG) else it[Keys.CUSTOM_KEY_BG] = draft.customKeyBg
            if (draft.customSpecialKeyBg == null) it.remove(Keys.CUSTOM_SPECIAL_KEY_BG) else it[Keys.CUSTOM_SPECIAL_KEY_BG] = draft.customSpecialKeyBg
            if (draft.customKeyText == null) it.remove(Keys.CUSTOM_KEY_TEXT) else it[Keys.CUSTOM_KEY_TEXT] = draft.customKeyText
            if (draft.customAccentBg == null) it.remove(Keys.CUSTOM_ACCENT_BG) else it[Keys.CUSTOM_ACCENT_BG] = draft.customAccentBg

            if (draft.photoPath.isNullOrBlank()) {
                it.remove(Keys.PHOTO_PATH)
            } else {
                it[Keys.PHOTO_PATH] = draft.photoPath
            }
            if (draft.previousPhotoPath.isNullOrBlank()) {
                it.remove(Keys.PREV_PHOTO_PATH)
            } else {
                it[Keys.PREV_PHOTO_PATH] = draft.previousPhotoPath
            }
            it[Keys.PHOTO_ZOOM] = draft.photoZoom.coerceIn(1f, 3f)
            it[Keys.PHOTO_OFFSET_X] = draft.photoOffsetX.coerceIn(-0.5f, 0.5f)
            it[Keys.PHOTO_OFFSET_Y] = draft.photoOffsetY.coerceIn(-0.5f, 0.5f)
            it[Keys.PHOTO_BRIGHTNESS] = draft.photoBrightness.coerceIn(0.3f, 1.5f)
            it[Keys.PHOTO_CONTRAST] = draft.photoContrast.coerceIn(0.5f, 1.8f)
            it[Keys.PHOTO_SATURATION] = draft.photoSaturation.coerceIn(0f, 1.8f)
            it[Keys.PHOTO_BLUR] = draft.photoBlur.coerceIn(0f, 20f)
            it[Keys.PHOTO_IMAGE_OPACITY] = draft.photoImageOpacity.coerceIn(0.1f, 1f)
            it[Keys.PHOTO_SCRIM_COLOR] = draft.photoScrimColor
            it[Keys.PHOTO_SCRIM] = draft.photoScrimOpacity.coerceIn(0f, 0.85f)
            it[Keys.PHOTO_READABILITY_SHADOW] = draft.photoReadabilityShadow
        }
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

    suspend fun setAutocorrect(enabled: Boolean) {
        context.koraDataStore.edit { it[Keys.AUTOCORRECT] = enabled }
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

    suspend fun setGeometry(
        radiusDp: Float,
        heightDp: Float,
        fontSp: Float,
        opacity: Float,
        gapXDp: Float = 5f,
        gapYDp: Float = 7f,
    ) {
        context.koraDataStore.edit {
            it[Keys.KEY_RADIUS] = radiusDp
            it[Keys.BOARD_HEIGHT] = heightDp
            it[Keys.FONT_SIZE] = fontSp
            it[Keys.KEY_OPACITY] = opacity.coerceIn(0f, 1f)
            it[Keys.KEY_GAP_X] = gapXDp.coerceIn(1f, 10f)
            it[Keys.KEY_GAP_Y] = gapYDp.coerceIn(2f, 12f)
        }
    }

    suspend fun setKeyAppearance(
        keyBgEnabled: Boolean,
        keyOpacity: Float,
        specialKeyOpacity: Float,
        autoTextContrast: Boolean,
        textContrast: Float,
    ) {
        context.koraDataStore.edit {
            it[Keys.KEY_BG_ENABLED] = keyBgEnabled
            it[Keys.KEY_OPACITY] = keyOpacity.coerceIn(0f, 1f)
            it[Keys.SPECIAL_KEY_OPACITY] = specialKeyOpacity.coerceIn(0f, 1f)
            it[Keys.AUTO_TEXT_CONTRAST] = autoTextContrast
            it[Keys.TEXT_CONTRAST] = textContrast.coerceIn(0.5f, 1f)
        }
    }

    suspend fun setPhotoBackground(
        path: String?,
        zoom: Float = 1.05f,
        offsetX: Float = 0f,
        offsetY: Float = 0f,
        brightness: Float = 0.78f,
        contrast: Float = 1.0f,
        saturation: Float = 1.0f,
        blur: Float = 4f,
        imageOpacity: Float = 1.0f,
        scrimColor: Int = Color.BLACK,
        scrimOpacity: Float = 0.48f,
        readabilityShadow: Boolean = true,
    ) {
        context.koraDataStore.edit {
            val currentPath = it[Keys.PHOTO_PATH]
            if (path == null) {
                if (!currentPath.isNullOrBlank()) {
                    it[Keys.PREV_PHOTO_PATH] = currentPath
                }
                it.remove(Keys.PHOTO_PATH)
                it[Keys.KEY_OPACITY] = 1f
            } else {
                if (!currentPath.isNullOrBlank() && currentPath != path) {
                    it[Keys.PREV_PHOTO_PATH] = currentPath
                }
                it[Keys.PHOTO_PATH] = path
                it[Keys.PHOTO_ZOOM] = zoom.coerceIn(1f, 3f)
                it[Keys.PHOTO_OFFSET_X] = offsetX.coerceIn(-0.5f, 0.5f)
                it[Keys.PHOTO_OFFSET_Y] = offsetY.coerceIn(-0.5f, 0.5f)
                it[Keys.PHOTO_BRIGHTNESS] = brightness.coerceIn(0.3f, 1.5f)
                it[Keys.PHOTO_CONTRAST] = contrast.coerceIn(0.5f, 1.8f)
                it[Keys.PHOTO_SATURATION] = saturation.coerceIn(0f, 1.8f)
                it[Keys.PHOTO_BLUR] = blur.coerceIn(0f, 20f)
                it[Keys.PHOTO_IMAGE_OPACITY] = imageOpacity.coerceIn(0.1f, 1f)
                it[Keys.PHOTO_SCRIM_COLOR] = scrimColor
                it[Keys.PHOTO_SCRIM] = scrimOpacity.coerceIn(0f, 0.85f)
                it[Keys.PHOTO_READABILITY_SHADOW] = readabilityShadow
                if ((it[Keys.KEY_OPACITY] ?: 1f) > 0.85f) {
                    it[Keys.KEY_OPACITY] = 0.72f
                }
            }
        }
    }

    suspend fun restorePreviousPhoto() {
        context.koraDataStore.edit {
            val prev = it[Keys.PREV_PHOTO_PATH]
            val current = it[Keys.PHOTO_PATH]
            if (!prev.isNullOrBlank()) {
                it[Keys.PHOTO_PATH] = prev
                if (!current.isNullOrBlank() && current != prev) {
                    it[Keys.PREV_PHOTO_PATH] = current
                } else {
                    it.remove(Keys.PREV_PHOTO_PATH)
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

