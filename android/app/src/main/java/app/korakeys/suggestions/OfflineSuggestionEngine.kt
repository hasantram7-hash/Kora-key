package app.korakeys.suggestions

import app.korakeys.engine.LanguageId
import kotlin.math.abs

data class SuggestionResult(
    val suggestions: List<String>,
    val activePrefix: String,
    val isCorrection: Boolean,
)

object OfflineSuggestionEngine {

    // Compact permissive starter wordlists bundled locally.
    // Replace or extend with audited SCOWL (English) / MIT-CC-BY Indic frequency lists.
    private val wordlists: Map<LanguageId, List<String>> = mapOf(
        LanguageId.EN_US to listOf(
            "the", "this", "that", "with", "from", "have", "will", "would", "about", "there",
            "their", "which", "when", "where", "please", "thanks", "thank", "hello", "morning",
            "afternoon", "evening", "tomorrow", "today", "meeting", "message", "notes", "privacy",
            "private", "offline", "keyboard", "android", "clipboard", "pinned", "theme", "photo",
            "custom", "settings", "security", "local", "storage", "device", "screen", "screenshot",
            "image", "paste", "insert", "share", "folder", "search", "delete", "clear", "history",
            "shortcut", "dictionary", "language", "sound", "haptic", "minimal", "black", "white",
            "charcoal", "monochrome", "compact", "cursor", "enter", "space", "email", "address",
            "project", "update", "working", "ready", "quick", "smooth", "clean", "before", "after",
            "Monday", "Friday", "week", "time", "minutes", "hours", "support", "good", "great",
            "okay", "sure", "send", "going", "home", "work", "call", "later", "soon", "really",
        ),
        LanguageId.HI_IN to listOf(
            "नमस्ते", "धन्यवाद", "कृपया", "कैसे", "ठीक", "अच्छा", "बहुत", "समय", "आज", "कल",
            "सुबह", "शाम", "बात", "काम", "संदेश", "भाषा", "कीबोर्ड", "गोपनीयता", "सुरक्षा",
            "स्थानीय", "फ़ोटो", "क्लिपबोर्ड", "सहेजें", "खोजें", "हटाएँ", "पिन", "नया", "मित्र",
        ),
        LanguageId.NE_NP to listOf(
            "नमस्ते", "धन्यवाद", "कृपया", "सन्चै", "ठीक", "राम्रो", "धेरै", "समय", "आज", "भोलि",
            "बिहान", "बेलुका", "भेटौँ", "काम", "संदेश", "भाषा", "किबोर्ड", "गोपनीयता", "सुरक्षा",
            "स्थानीय", "फोटो", "क्लिपबोर्ड", "खोज्नुहोस्", "हटाउनुहोस्", "पिन", "नयाँ", "साथी", "नेपाल",
        ),
    )

    private val bigrams: Map<String, List<String>> = mapOf(
        "hello" to listOf("there", "everyone", "team"),
        "thank" to listOf("you", "so", "for"),
        "thanks" to listOf("for", "again", "everyone"),
        "good" to listOf("morning", "afternoon", "evening"),
        "please" to listOf("share", "send", "confirm"),
        "see" to listOf("you", "tomorrow", "soon"),
        "on" to listOf("my", "the", "device"),
        "my" to listOf("way", "notes", "device"),
        "call" to listOf("you", "me", "later"),
        "नमस्ते" to listOf("धन्यवाद", "सन्चै", "कैसे"),
    )

    private val wordRegex = Regex("[\\p{L}\\p{M}]+$")

    fun suggest(
        language: LanguageId,
        textBeforeCursor: String,
        personalWords: Set<String>,
    ): SuggestionResult {
        val combined = buildList {
            addAll(personalWords)
            addAll(wordlists[language].orEmpty())
        }.distinct()

        val match = wordRegex.find(textBeforeCursor)
        if (match == null) {
            val prevWord = wordRegex.find(textBeforeCursor.trimEnd())?.value
            val next = prevWord?.let { bigrams[it.lowercase()] ?: bigrams[it] }
            if (!next.isNullOrEmpty()) {
                return SuggestionResult(next.take(3), "", isCorrection = false)
            }
            val defaults = when (language) {
                LanguageId.EN_US -> listOf("Hello", "Thanks", "Please")
                LanguageId.HI_IN -> listOf("नमस्ते", "धन्यवाद", "कृपया")
                LanguageId.NE_NP -> listOf("नमस्ते", "धन्यवाद", "सन्चै")
            }
            return SuggestionResult(defaults, "", isCorrection = false)
        }

        val prefix = match.value
        val lower = prefix.lowercase()
        val starts = combined.filter {
            it.lowercase().startsWith(lower) && it.lowercase() != lower
        }

        if (starts.size >= 2) {
            return SuggestionResult(starts.take(3), prefix, isCorrection = false)
        }

        val near = combined.filter {
            val lw = it.lowercase()
            lw != lower && abs(lw.length - lower.length) <= 1 && isDistanceOne(lw, lower)
        }

        val merged = (starts + near).distinct()
        return if (merged.isNotEmpty()) {
            SuggestionResult(
                suggestions = merged.take(3),
                activePrefix = prefix,
                isCorrection = starts.isEmpty() && near.isNotEmpty(),
            )
        } else {
            SuggestionResult(listOf(prefix), prefix, isCorrection = false)
        }
    }

    private fun isDistanceOne(a: String, b: String): Boolean {
        if (abs(a.length - b.length) > 1) return false
        var diffs = 0
        var i = 0
        var j = 0
        while (i < a.length && j < b.length) {
            if (a[i] != b[j]) {
                diffs++
                if (diffs > 1) return false
                when {
                    a.length > b.length -> i++
                    b.length > a.length -> j++
                    else -> {
                        i++
                        j++
                    }
                }
            } else {
                i++
                j++
            }
        }
        return diffs + (a.length - i) + (b.length - j) == 1
    }
}
