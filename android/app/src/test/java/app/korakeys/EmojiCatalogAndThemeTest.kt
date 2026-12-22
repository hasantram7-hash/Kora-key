package app.korakeys

import app.korakeys.emoji.EmojiCatalog
import app.korakeys.emoji.EmojiCategory
import app.korakeys.engine.KeyboardLayer
import app.korakeys.engine.KeyboardLayouts
import app.korakeys.engine.LanguageId
import app.korakeys.themes.PresetThemes
import app.korakeys.themes.ThemeContrast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiCatalogAndThemeTest {

    @Test
    fun presetThemesContainTwelveUniqueThemes() {
        assertEquals(12, PresetThemes.all.size)
        val ids = PresetThemes.all.map { it.id }.toSet()
        assertEquals(12, ids.size)
    }

    @Test
    fun themeContrastComputesReadableText() {
        val lightOnDark = ThemeContrast.pickReadableText(0xFF000000.toInt())
        val darkOnLight = ThemeContrast.pickReadableText(0xFFFFFFFF.toInt())
        assertTrue(ThemeContrast.contrastRatio(lightOnDark, 0xFF000000.toInt()) > 7.0)
        assertTrue(ThemeContrast.contrastRatio(darkOnLight, 0xFFFFFFFF.toInt()) > 7.0)
    }

    @Test
    fun emojiCatalogCoversAllThirteenPrimaryCategories() {
        val primary = listOf(
            EmojiCategory.SMILEYS,
            EmojiCategory.PEOPLE,
            EmojiCategory.ANIMALS,
            EmojiCategory.NATURE,
            EmojiCategory.FOOD,
            EmojiCategory.DRINKS,
            EmojiCategory.TRAVEL,
            EmojiCategory.PLACES,
            EmojiCategory.ACTIVITIES,
            EmojiCategory.SPORTS,
            EmojiCategory.OBJECTS,
            EmojiCategory.SYMBOLS,
            EmojiCategory.FLAGS,
        )
        primary.forEach { cat ->
            assertTrue("Category ${cat.name} must not be empty", EmojiCatalog.forCategory(cat).isNotEmpty())
        }
        assertTrue("Catalog should hold 400+ entries", EmojiCatalog.all.size >= 400)
    }

    @Test
    fun emojiSearchAndSkinToneWork() {
        val hits = EmojiCatalog.search("nepal")
        assertTrue(hits.any { it.char == "🇳🇵" })

        val wave = EmojiCatalog.all.first { it.char == "👋" }
        val toned = EmojiCatalog.applySkinTone(wave, "\uD83C\uDFFD")
        assertEquals("👋\uD83C\uDFFD", toned)
        assertEquals("👋", EmojiCatalog.stripSkinTone(toned))
    }

    @Test
    fun nepaliAlphaLayoutHasNoDuplicateShiftLabelOnVa() {
        val rows = KeyboardLayouts.buildRows(
            language = LanguageId.NE_NP,
            layer = KeyboardLayer.ALPHA,
            showNumberRow = false,
            isEmailField = false,
            isUriField = false,
            useNumericKeypad = false,
            enterLabel = "↵",
        )
        val keys = rows.flatten()
        val vaKey = keys.firstOrNull { it.label == "व" }
        assertTrue(vaKey != null)
        assertFalse("Shift label on व must not duplicate भ", vaKey?.shiftLabel == "भ")
    }
}
