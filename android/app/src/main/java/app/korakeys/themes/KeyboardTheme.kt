package app.korakeys.themes

import android.graphics.Color

data class PhotoBackgroundConfig(
    val localFilePath: String,
    val zoom: Float = 1.05f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val brightness: Float = 0.78f,
    val blurRadius: Float = 4f,
    val scrimColor: Int = Color.BLACK,
    val scrimOpacity: Float = 0.48f,
    val readabilityShadow: Boolean = true,
)

data class KeyboardTheme(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val boardBg: Int,
    val keyBg: Int,
    val keyText: Int,
    val specialKeyBg: Int,
    val specialKeyText: Int,
    val accentBg: Int,
    val accentText: Int,
    val keyBorderColor: Int,
    val keyBorderWidthDp: Float = 1f,
    val keyRadiusDp: Float = 7f,
    val keyGapXDp: Float = 5f,
    val keyGapYDp: Float = 7f,
    val boardHeightDp: Float = 268f,
    val fontSizeSp: Float = 17f,
    val keyOpacity: Float = 1f,
    val toolbarBg: Int,
    val suggestionBg: Int,
    val pressedBg: Int,
    val photo: PhotoBackgroundConfig? = null,
)

object PresetThemes {
    val DarkCharcoal = KeyboardTheme(
        id = "charcoal",
        name = "Dark Charcoal",
        isDark = true,
        boardBg = 0xFF111113.toInt(),
        keyBg = 0xFF232327.toInt(),
        keyText = 0xFFF4F4F5.toInt(),
        specialKeyBg = 0xFF19191D.toInt(),
        specialKeyText = 0xFFD4D4D8.toInt(),
        accentBg = 0xFFF4F4F5.toInt(),
        accentText = 0xFF111113.toInt(),
        keyBorderColor = 0xFF2E2E34.toInt(),
        toolbarBg = 0xFF151518.toInt(),
        suggestionBg = 0xFF151518.toInt(),
        pressedBg = 0xFF3A3A41.toInt(),
    )

    val PureBlack = KeyboardTheme(
        id = "pure_black",
        name = "Pure Black",
        isDark = true,
        boardBg = 0xFF000000.toInt(),
        keyBg = 0xFF141416.toInt(),
        keyText = 0xFFFFFFFF.toInt(),
        specialKeyBg = 0xFF0B0B0D.toInt(),
        specialKeyText = 0xFFA1A1AA.toInt(),
        accentBg = 0xFFFFFFFF.toInt(),
        accentText = 0xFF000000.toInt(),
        keyBorderColor = 0xFF222226.toInt(),
        keyRadiusDp = 6f,
        toolbarBg = 0xFF050506.toInt(),
        suggestionBg = 0xFF050506.toInt(),
        pressedBg = 0xFF2B2B30.toInt(),
    )

    val CrispWhite = KeyboardTheme(
        id = "crisp_white",
        name = "Crisp White",
        isDark = false,
        boardBg = 0xFFEAEAE7.toInt(),
        keyBg = 0xFFFFFFFF.toInt(),
        keyText = 0xFF111113.toInt(),
        specialKeyBg = 0xFFDCDCD8.toInt(),
        specialKeyText = 0xFF3F3F46.toInt(),
        accentBg = 0xFF111113.toInt(),
        accentText = 0xFFFFFFFF.toInt(),
        keyBorderColor = 0xFFD4D4CE.toInt(),
        toolbarBg = 0xFFF4F4F2.toInt(),
        suggestionBg = 0xFFF4F4F2.toInt(),
        pressedBg = 0xFFE4E4E0.toInt(),
    )

    val WarmWhite = KeyboardTheme(
        id = "warm_white",
        name = "Warm White",
        isDark = false,
        boardBg = 0xFFE9E5DD.toInt(),
        keyBg = 0xFFFAF8F4.toInt(),
        keyText = 0xFF1C1917.toInt(),
        specialKeyBg = 0xFFDDD8CE.toInt(),
        specialKeyText = 0xFF44403C.toInt(),
        accentBg = 0xFF292524.toInt(),
        accentText = 0xFFFAF8F4.toInt(),
        keyBorderColor = 0xFFD6D0C4.toInt(),
        keyRadiusDp = 8f,
        toolbarBg = 0xFFF3EFE8.toInt(),
        suggestionBg = 0xFFF3EFE8.toInt(),
        pressedBg = 0xFFE5DFD3.toInt(),
    )

    val SilverMono = KeyboardTheme(
        id = "silver_mono",
        name = "Silver Mono",
        isDark = false,
        boardBg = 0xFFD4D6DA.toInt(),
        keyBg = 0xFFEFF0F2.toInt(),
        keyText = 0xFF18181B.toInt(),
        specialKeyBg = 0xFFC4C7CD.toInt(),
        specialKeyText = 0xFF27272A.toInt(),
        accentBg = 0xFF27272A.toInt(),
        accentText = 0xFFFAFAFA.toInt(),
        keyBorderColor = 0xFFB8BBC2.toInt(),
        keyRadiusDp = 4f,
        keyGapXDp = 4f,
        keyGapYDp = 6f,
        toolbarBg = 0xFFE1E3E6.toInt(),
        suggestionBg = 0xFFE1E3E6.toInt(),
        pressedBg = 0xFFD4D7DC.toInt(),
    )

    val HighContrast = KeyboardTheme(
        id = "high_contrast",
        name = "High Contrast",
        isDark = true,
        boardBg = 0xFF000000.toInt(),
        keyBg = 0xFF0A0A0A.toInt(),
        keyText = 0xFFFFFFFF.toInt(),
        specialKeyBg = 0xFF000000.toInt(),
        specialKeyText = 0xFFFFFFFF.toInt(),
        accentBg = 0xFFFFFFFF.toInt(),
        accentText = 0xFF000000.toInt(),
        keyBorderColor = 0xFFFFFFFF.toInt(),
        keyBorderWidthDp = 1.5f,
        keyRadiusDp = 5f,
        boardHeightDp = 280f,
        fontSizeSp = 18f,
        toolbarBg = 0xFF000000.toInt(),
        suggestionBg = 0xFF000000.toInt(),
        pressedBg = 0xFF333333.toInt(),
    )

    val GraphiteCobalt = KeyboardTheme(
        id = "graphite_cobalt",
        name = "Graphite Cobalt",
        isDark = true,
        boardBg = 0xFF101216.toInt(),
        keyBg = 0xFF1C2027.toInt(),
        keyText = 0xFFF1F5F9.toInt(),
        specialKeyBg = 0xFF15181E.toInt(),
        specialKeyText = 0xFF94A3B8.toInt(),
        accentBg = 0xFF2563EB.toInt(),
        accentText = 0xFFFFFFFF.toInt(),
        keyBorderColor = 0xFF272C36.toInt(),
        keyRadiusDp = 8f,
        toolbarBg = 0xFF13161B.toInt(),
        suggestionBg = 0xFF13161B.toInt(),
        pressedBg = 0xFF2E3542.toInt(),
    )

    val all: List<KeyboardTheme> = listOf(
        DarkCharcoal,
        PureBlack,
        CrispWhite,
        WarmWhite,
        SilverMono,
        HighContrast,
        GraphiteCobalt,
    )

    fun byId(id: String): KeyboardTheme = all.firstOrNull { it.id == id } ?: DarkCharcoal
}
