package app.korakeys.themes

import android.graphics.Color
import kotlin.math.abs

data class PhotoBackgroundConfig(
    val localFilePath: String,
    val zoom: Float = 1.05f,
    val offsetX: Float = 0f,          // -0.5f to 0.5f
    val offsetY: Float = 0f,          // -0.5f to 0.5f
    val brightness: Float = 0.78f,    // 0.30f to 1.50f
    val contrast: Float = 1.0f,       // 0.50f to 1.80f
    val saturation: Float = 1.0f,     // 0.00f to 1.80f
    val blurRadius: Float = 4f,       // 0f to 20f
    val imageOpacity: Float = 1.0f,   // 0.10f to 1.00f
    val scrimColor: Int = Color.BLACK,
    val scrimOpacity: Float = 0.48f,  // 0f to 0.85f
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
    val keyBgEnabled: Boolean = true,
    val specialKeyOpacity: Float = 1f,
    val autoTextContrast: Boolean = false,
    val textContrast: Float = 1f,     // 0.5f to 1f
    val toolbarBg: Int,
    val suggestionBg: Int,
    val pressedBg: Int,
    val popupBg: Int = if (isDark) 0xFF1F1F24.toInt() else Color.WHITE,
    val popupText: Int = keyText,
    val photo: PhotoBackgroundConfig? = null,
)

object ThemeContrast {
    fun luminance(argb: Int): Double {
        fun channel(c: Int): Double {
            val s = c / 255.0
            return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(Color.red(argb)) +
            0.7152 * channel(Color.green(argb)) +
            0.0722 * channel(Color.blue(argb))
    }

    fun blend(fg: Int, bg: Int, alpha: Float): Int {
        val a = alpha.coerceIn(0f, 1f)
        val r = (Color.red(fg) * a + Color.red(bg) * (1f - a)).toInt().coerceIn(0, 255)
        val g = (Color.green(fg) * a + Color.green(bg) * (1f - a)).toInt().coerceIn(0, 255)
        val b = (Color.blue(fg) * a + Color.blue(bg) * (1f - a)).toInt().coerceIn(0, 255)
        return Color.argb(255, r, g, b)
    }

    fun pickReadableText(bg: Int, darkText: Int = 0xFF111113.toInt(), lightText: Int = 0xFFF4F4F5.toInt()): Int =
        if (luminance(bg) > 0.42) darkText else lightText

    fun estimatePhotoBackdropLuminance(photo: PhotoBackgroundConfig, fallbackBoardBg: Int): Double {
        val baseLum = 0.45 * photo.brightness.coerceIn(0.3f, 1.5f)
        val scrimLum = luminance(photo.scrimColor)
        val op = photo.imageOpacity.coerceIn(0f, 1f)
        val withBoard = baseLum * op + luminance(fallbackBoardBg) * (1f - op)
        val sOp = photo.scrimOpacity.coerceIn(0f, 1f)
        return (withBoard * (1f - sOp) + scrimLum * sOp).coerceIn(0.0, 1.0)
    }

    fun contrastRatio(fg: Int, bg: Int): Double {
        val l1 = luminance(fg)
        val l2 = luminance(bg)
        val high = maxOf(l1, l2)
        val low = minOf(l1, l2)
        return (high + 0.05) / (low + 0.05)
    }

    fun isDarkColor(argb: Int): Boolean = luminance(argb) < 0.45 || abs(luminance(argb) - 0.0) < 0.01
}

object PresetThemes {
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
        popupBg = 0xFF1A1A1E.toInt(),
    )

    val Midnight = KeyboardTheme(
        id = "midnight",
        name = "Midnight",
        isDark = true,
        boardBg = 0xFF090A0D.toInt(),
        keyBg = 0xFF171920.toInt(),
        keyText = 0xFFF2F4F8.toInt(),
        specialKeyBg = 0xFF101218.toInt(),
        specialKeyText = 0xFF9EA6B8.toInt(),
        accentBg = 0xFFE4E7EE.toInt(),
        accentText = 0xFF090A0D.toInt(),
        keyBorderColor = 0xFF252834.toInt(),
        keyRadiusDp = 8f,
        toolbarBg = 0xFF0C0E13.toInt(),
        suggestionBg = 0xFF0C0E13.toInt(),
        pressedBg = 0xFF2B2F3D.toInt(),
        popupBg = 0xFF1D202A.toInt(),
    )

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
        popupBg = 0xFF26262B.toInt(),
    )

    val Graphite = KeyboardTheme(
        id = "graphite",
        name = "Graphite",
        isDark = true,
        boardBg = 0xFF1C1C1F.toInt(),
        keyBg = 0xFF2C2C31.toInt(),
        keyText = 0xFFF5F5F7.toInt(),
        specialKeyBg = 0xFF232328.toInt(),
        specialKeyText = 0xFFC8C8CF.toInt(),
        accentBg = 0xFFF5F5F7.toInt(),
        accentText = 0xFF18181B.toInt(),
        keyBorderColor = 0xFF3A3A42.toInt(),
        keyRadiusDp = 7f,
        toolbarBg = 0xFF202024.toInt(),
        suggestionBg = 0xFF202024.toInt(),
        pressedBg = 0xFF42424A.toInt(),
        popupBg = 0xFF323238.toInt(),
    )

    val BlackGlass = KeyboardTheme(
        id = "black_glass",
        name = "Black Glass",
        isDark = true,
        boardBg = 0xFF0A0A0C.toInt(),
        keyBg = 0xFF1F1F24.toInt(),
        keyText = 0xFFFFFFFF.toInt(),
        specialKeyBg = 0xFF141418.toInt(),
        specialKeyText = 0xFFD4D4D8.toInt(),
        accentBg = 0xFFFFFFFF.toInt(),
        accentText = 0xFF0A0A0C.toInt(),
        keyBorderColor = 0xFF3A3A42.toInt(),
        keyBorderWidthDp = 0.75f,
        keyRadiusDp = 10f,
        keyOpacity = 0.72f,
        specialKeyOpacity = 0.62f,
        toolbarBg = 0xFF0E0E11.toInt(),
        suggestionBg = 0xFF0E0E11.toInt(),
        pressedBg = 0xFF3F3F46.toInt(),
        popupBg = 0xFF1C1C22.toInt(),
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
        popupBg = 0xFFFFFFFF.toInt(),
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
        popupBg = 0xFFFFFDF9.toInt(),
    )

    val SnowWhite = KeyboardTheme(
        id = "snow_white",
        name = "Snow White",
        isDark = false,
        boardBg = 0xFFF4F5F7.toInt(),
        keyBg = 0xFFFFFFFF.toInt(),
        keyText = 0xFF0F1115.toInt(),
        specialKeyBg = 0xFFE5E7EB.toInt(),
        specialKeyText = 0xFF374151.toInt(),
        accentBg = 0xFF111827.toInt(),
        accentText = 0xFFFFFFFF.toInt(),
        keyBorderColor = 0xFFDCDFE4.toInt(),
        keyRadiusDp = 9f,
        toolbarBg = 0xFFF9FAFB.toInt(),
        suggestionBg = 0xFFF9FAFB.toInt(),
        pressedBg = 0xFFE5E7EB.toInt(),
        popupBg = 0xFFFFFFFF.toInt(),
    )

    val SilverMono = KeyboardTheme(
        id = "silver_mono",
        name = "Silver",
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
        popupBg = 0xFFF4F5F7.toInt(),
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
        popupBg = 0xFF000000.toInt(),
    )

    val Monochrome = KeyboardTheme(
        id = "monochrome",
        name = "Monochrome",
        isDark = true,
        boardBg = 0xFF141414.toInt(),
        keyBg = 0xFF141414.toInt(),
        keyText = 0xFFF0F0F0.toInt(),
        specialKeyBg = 0xFF1E1E1E.toInt(),
        specialKeyText = 0xFFBDBDBD.toInt(),
        accentBg = 0xFFF0F0F0.toInt(),
        accentText = 0xFF141414.toInt(),
        keyBorderColor = 0xFF383838.toInt(),
        keyBorderWidthDp = 1f,
        keyRadiusDp = 6f,
        toolbarBg = 0xFF101010.toInt(),
        suggestionBg = 0xFF101010.toInt(),
        pressedBg = 0xFF2E2E2E.toInt(),
        popupBg = 0xFF202020.toInt(),
    )

    val CustomPhoto = KeyboardTheme(
        id = "custom_photo",
        name = "Custom Photo",
        isDark = true,
        boardBg = 0xFF0C0C0E.toInt(),
        keyBg = 0xFF18181C.toInt(),
        keyText = 0xFFFFFFFF.toInt(),
        specialKeyBg = 0xFF101014.toInt(),
        specialKeyText = 0xFFE4E4E7.toInt(),
        accentBg = 0xFFFFFFFF.toInt(),
        accentText = 0xFF0C0C0E.toInt(),
        keyBorderColor = 0xFF3F3F46.toInt(),
        keyBorderWidthDp = 0.75f,
        keyRadiusDp = 8f,
        keyOpacity = 0.65f,
        specialKeyOpacity = 0.58f,
        autoTextContrast = true,
        toolbarBg = 0xFF0E0E11.toInt(),
        suggestionBg = 0xFF0E0E11.toInt(),
        pressedBg = 0xFF3F3F46.toInt(),
        popupBg = 0xFF1C1C22.toInt(),
    )

    val all: List<KeyboardTheme> = listOf(
        PureBlack,
        Midnight,
        DarkCharcoal,
        Graphite,
        BlackGlass,
        CrispWhite,
        WarmWhite,
        SnowWhite,
        SilverMono,
        HighContrast,
        Monochrome,
        CustomPhoto,
    )

    fun byId(id: String): KeyboardTheme = all.firstOrNull { it.id == id } ?: PureBlack
}
