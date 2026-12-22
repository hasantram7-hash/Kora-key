package app.korakeys

import app.korakeys.clipboard.ClipboardCategoryDetector
import app.korakeys.engine.LanguageId
import app.korakeys.suggestions.OfflineSuggestionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardCategoryAndSuggestionTest {

    @Test
    fun detectsUrlsEmailsAndAddressesLocally() {
        assertEquals("link", ClipboardCategoryDetector.detect("https://developer.android.com"))
        assertEquals("email", ClipboardCategoryDetector.detect("user@example.org"))
        assertEquals("address", ClipboardCategoryDetector.detect("240 Mercer Street"))
        assertEquals("text", ClipboardCategoryDetector.detect("hello"))
    }

    @Test
    fun suggestsEnglishPrefixAndBigramNextWord() {
        val prefix = OfflineSuggestionEngine.suggest(LanguageId.EN_US, "keyb", emptySet())
        assertTrue(prefix.suggestions.contains("keyboard"))

        val bigram = OfflineSuggestionEngine.suggest(LanguageId.EN_US, "thank ", emptySet())
        assertTrue(bigram.suggestions.contains("you"))
    }

    @Test
    fun includesPersonalDictionaryWords() {
        val result = OfflineSuggestionEngine.suggest(LanguageId.EN_US, "Kor", setOf("KoraKeys"))
        assertTrue(result.suggestions.contains("KoraKeys"))
    }
}
