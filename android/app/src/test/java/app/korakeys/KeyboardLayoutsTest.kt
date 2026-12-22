package app.korakeys

import app.korakeys.engine.KeyKind
import app.korakeys.engine.KeyboardLayer
import app.korakeys.engine.KeyboardLayouts
import app.korakeys.engine.LanguageId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutsTest {

    @Test
    fun englishAlphaHasExpectedRowsAndBottomControls() {
        val rows = KeyboardLayouts.buildRows(
            language = LanguageId.EN_US,
            layer = KeyboardLayer.ALPHA,
            showNumberRow = false,
            isEmailField = false,
            isUriField = false,
            useNumericKeypad = false,
            enterLabel = "Send",
        )
        assertEquals(4, rows.size)
        assertTrue(rows.last().any { it.kind == KeyKind.SPACE })
        assertTrue(rows.last().any { it.kind == KeyKind.ENTER && it.label == "Send" })
    }

    @Test
    fun emailFieldReplacesGlobeWithAtAndAddsDotCom() {
        val rows = KeyboardLayouts.buildRows(
            language = LanguageId.EN_US,
            layer = KeyboardLayer.ALPHA,
            showNumberRow = false,
            isEmailField = true,
            isUriField = false,
            useNumericKeypad = false,
            enterLabel = "Next",
        )
        val bottom = rows.last()
        assertTrue(bottom.any { it.code == "@" })
        assertTrue(bottom.any { it.code == ".com" })
    }

    @Test
    fun numericFieldSwitchesToCompactNumpad() {
        val rows = KeyboardLayouts.buildRows(
            language = LanguageId.EN_US,
            layer = KeyboardLayer.ALPHA,
            showNumberRow = false,
            isEmailField = false,
            isUriField = false,
            useNumericKeypad = true,
            enterLabel = "Done",
        )
        assertEquals(4, rows.size)
        assertEquals(4, rows.first().size)
    }

    @Test
    fun hindiAndNepaliLayoutsIncludeDevanagariDanda() {
        val hiRows = KeyboardLayouts.buildRows(LanguageId.HI_IN, KeyboardLayer.ALPHA, false, false, false, false, "↵")
        val neRows = KeyboardLayouts.buildRows(LanguageId.NE_NP, KeyboardLayer.ALPHA, false, false, false, false, "↵")
        assertTrue(hiRows.last().any { it.code == "।" })
        assertTrue(neRows.last().any { it.code == "।" })
    }
}
