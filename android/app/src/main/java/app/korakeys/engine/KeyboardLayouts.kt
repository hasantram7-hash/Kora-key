package app.korakeys.engine

object KeyboardLayouts {

    val numberRow: List<KeySpec> = listOf(
        KeySpec("1", "1", alternates = listOf("¹", "½", "⅓")),
        KeySpec("2", "2", alternates = listOf("²", "⅔")),
        KeySpec("3", "3", alternates = listOf("³", "¾")),
        KeySpec("4", "4", alternates = listOf("⁴", "¼")),
        KeySpec("5", "5", alternates = listOf("⁵")),
        KeySpec("6", "6", alternates = listOf("⁶")),
        KeySpec("7", "7", alternates = listOf("⁷")),
        KeySpec("8", "8", alternates = listOf("⁸")),
        KeySpec("9", "9", alternates = listOf("⁹")),
        KeySpec("0", "0", alternates = listOf("⁰", "°")),
    )

    private val enRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("q", "q", "Q", listOf("1")),
            KeySpec("w", "w", "W", listOf("2")),
            KeySpec("e", "e", "E", listOf("3", "è", "é", "ê", "ë")),
            KeySpec("r", "r", "R", listOf("4")),
            KeySpec("t", "t", "T", listOf("5")),
            KeySpec("y", "y", "Y", listOf("6", "ý", "ÿ")),
            KeySpec("u", "u", "U", listOf("7", "ù", "ú", "û", "ü")),
            KeySpec("i", "i", "I", listOf("8", "ì", "í", "î", "ï")),
            KeySpec("o", "o", "O", listOf("9", "ò", "ó", "ô", "ö", "õ")),
            KeySpec("p", "p", "P", listOf("0")),
        ),
        listOf(
            KeySpec("a", "a", "A", listOf("@", "à", "á", "â", "ä", "ã")),
            KeySpec("s", "s", "S", listOf("$", "ß", "š")),
            KeySpec("d", "d", "D"),
            KeySpec("f", "f", "F"),
            KeySpec("g", "g", "G"),
            KeySpec("h", "h", "H"),
            KeySpec("j", "j", "J"),
            KeySpec("k", "k", "K"),
            KeySpec("l", "l", "L"),
        ),
        listOf(
            KeySpec("SHIFT", "⇧", weight = 1.45f, kind = KeyKind.SHIFT),
            KeySpec("z", "z", "Z", listOf("ž")),
            KeySpec("x", "x", "X"),
            KeySpec("c", "c", "C", listOf("ç", "ć")),
            KeySpec("v", "v", "V"),
            KeySpec("b", "b", "B"),
            KeySpec("n", "n", "N", listOf("ñ", "ń")),
            KeySpec("m", "m", "M"),
            KeySpec("DEL", "⌫", weight = 1.45f, kind = KeyKind.BACKSPACE),
        ),
    )

    private val hiRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("ौ", "ौ", "औ", listOf("१")),
            KeySpec("ै", "ै", "ऐ", listOf("२")),
            KeySpec("ा", "ा", "आ", listOf("३")),
            KeySpec("ी", "ी", "ई", listOf("४")),
            KeySpec("ू", "ू", "ऊ", listOf("५")),
            KeySpec("ब", "ब", "भ", listOf("६")),
            KeySpec("ह", "ह", "ङ", listOf("७")),
            KeySpec("ग", "ग", "घ", listOf("८")),
            KeySpec("द", "द", "ध", listOf("९")),
            KeySpec("ज", "ज", "झ", listOf("०")),
        ),
        listOf(
            KeySpec("ो", "ो", "ओ"),
            KeySpec("े", "े", "ए"),
            KeySpec("्", "्", "अ"),
            KeySpec("ि", "ि", "इ"),
            KeySpec("ु", "ु", "उ"),
            KeySpec("प", "प", "फ"),
            KeySpec("र", "र", "ऋ"),
            KeySpec("क", "क", "ख"),
            KeySpec("त", "त", "थ"),
            KeySpec("च", "च", "छ"),
        ),
        listOf(
            KeySpec("SHIFT", "⇧", weight = 1.35f, kind = KeyKind.SHIFT),
            KeySpec("ं", "ं", "ँ", listOf("ः")),
            KeySpec("म", "म", "ण"),
            KeySpec("न", "न", "ञ"),
            KeySpec("व", "व", "ळ"),
            KeySpec("ल", "ल", "श"),
            KeySpec("स", "स", "ष"),
            KeySpec("य", "य", "ट", listOf("ड", "ढ", "ठ")),
            KeySpec("DEL", "⌫", weight = 1.35f, kind = KeyKind.BACKSPACE),
        ),
    )

    private val neRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("ट", "ट", "ठ", listOf("१")),
            KeySpec("ौ", "ौ", "औ", listOf("२")),
            KeySpec("े", "े", "ए", listOf("३")),
            KeySpec("र", "र", "ऋ", listOf("४")),
            KeySpec("त", "त", "थ", listOf("५")),
            KeySpec("य", "य", "ऐ", listOf("६")),
            KeySpec("ु", "ु", "उ", listOf("७")),
            KeySpec("ि", "ि", "इ", listOf("८")),
            KeySpec("ो", "ो", "ओ", listOf("९")),
            KeySpec("प", "प", "फ", listOf("०")),
        ),
        listOf(
            KeySpec("ा", "ा", "आ"),
            KeySpec("स", "स", "श", listOf("ष")),
            KeySpec("द", "द", "ध", listOf("ड", "ढ")),
            KeySpec("्", "्", "अ"),
            KeySpec("ग", "ग", "घ"),
            KeySpec("ह", "ह", "ः"),
            KeySpec("ज", "ज", "झ"),
            KeySpec("क", "क", "ख"),
            KeySpec("ल", "ल", "ळ"),
            KeySpec("ी", "ी", "ई"),
        ),
        listOf(
            KeySpec("SHIFT", "⇧", weight = 1.35f, kind = KeyKind.SHIFT),
            KeySpec("ं", "ं", "ँ"),
            KeySpec("ू", "ू", "ऊ"),
            KeySpec("च", "च", "छ"),
            KeySpec("व", "व", "ऊ", listOf("ॐ")),
            KeySpec("ब", "ब", "भ"),
            KeySpec("न", "न", "ण", listOf("ङ", "ञ")),
            KeySpec("म", "म", "ज्ञ", listOf("क्ष", "त्र")),
            KeySpec("DEL", "⌫", weight = 1.35f, kind = KeyKind.BACKSPACE),
        ),
    )

    private val numberLayerRows: List<List<KeySpec>> = listOf(
        numberRow,
        listOf(
            KeySpec("@", "@"),
            KeySpec("#", "#"),
            KeySpec("$", "$", alternates = listOf("€", "£", "¥", "₹", "रू")),
            KeySpec("_", "_"),
            KeySpec("&", "&"),
            KeySpec("-", "-", alternates = listOf("–", "—")),
            KeySpec("+", "+"),
            KeySpec("(", "("),
            KeySpec(")", ")"),
            KeySpec("/", "/"),
        ),
        listOf(
            KeySpec("SYM", "=\\<", weight = 1.45f, kind = KeyKind.LAYER_SYM),
            KeySpec("*", "*"),
            KeySpec("\"", "\"", alternates = listOf("“", "”")),
            KeySpec("'", "'", alternates = listOf("‘", "’")),
            KeySpec(":", ":"),
            KeySpec(";", ";"),
            KeySpec("!", "!", alternates = listOf("¡")),
            KeySpec("?", "?", alternates = listOf("¿")),
            KeySpec("DEL", "⌫", weight = 1.45f, kind = KeyKind.BACKSPACE),
        ),
    )

    private val symbolLayerRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("~", "~"),
            KeySpec("`", "`"),
            KeySpec("|", "|"),
            KeySpec("•", "•"),
            KeySpec("√", "√"),
            KeySpec("π", "π"),
            KeySpec("÷", "÷"),
            KeySpec("×", "×"),
            KeySpec("¶", "¶"),
            KeySpec("Δ", "Δ"),
        ),
        listOf(
            KeySpec("£", "£"),
            KeySpec("¢", "¢"),
            KeySpec("€", "€"),
            KeySpec("¥", "¥"),
            KeySpec("₹", "₹"),
            KeySpec("^", "^"),
            KeySpec("°", "°"),
            KeySpec("=", "="),
            KeySpec("{", "{"),
            KeySpec("}", "}"),
        ),
        listOf(
            KeySpec("NUM", "?123", weight = 1.45f, kind = KeyKind.LAYER_NUM),
            KeySpec("\\", "\\"),
            KeySpec("©", "©"),
            KeySpec("®", "®"),
            KeySpec("™", "™"),
            KeySpec("%", "%"),
            KeySpec("[", "["),
            KeySpec("]", "]"),
            KeySpec("DEL", "⌫", weight = 1.45f, kind = KeyKind.BACKSPACE),
        ),
    )

    private val numpadRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("1", "1"),
            KeySpec("2", "2"),
            KeySpec("3", "3"),
            KeySpec("-", "-"),
        ),
        listOf(
            KeySpec("4", "4"),
            KeySpec("5", "5"),
            KeySpec("6", "6"),
            KeySpec(" ", "␣", kind = KeyKind.SPACE),
        ),
        listOf(
            KeySpec("7", "7"),
            KeySpec("8", "8"),
            KeySpec("9", "9"),
            KeySpec("DEL", "⌫", kind = KeyKind.BACKSPACE),
        ),
        listOf(
            KeySpec("*", "*"),
            KeySpec("0", "0", alternates = listOf("+")),
            KeySpec(".", "."),
            KeySpec("ENTER", "Done", kind = KeyKind.ENTER),
        ),
    )

    fun buildRows(
        language: LanguageId,
        layer: KeyboardLayer,
        showNumberRow: Boolean,
        isEmailField: Boolean,
        isUriField: Boolean,
        useNumericKeypad: Boolean,
        enterLabel: String,
    ): List<List<KeySpec>> {
        if (useNumericKeypad) return numpadRows

        val body = when (layer) {
            KeyboardLayer.NUMBERS -> numberLayerRows
            KeyboardLayer.SYMBOLS -> symbolLayerRows
            KeyboardLayer.ALPHA -> when (language) {
                LanguageId.HI_IN -> hiRows
                LanguageId.NE_NP -> neRows
                LanguageId.EN_US -> enRows
            }
        }

        val leftSwitch = if (layer == KeyboardLayer.ALPHA) {
            KeySpec("NUM", "?123", weight = 1.3f, kind = KeyKind.LAYER_NUM)
        } else {
            KeySpec("ABC", "ABC", weight = 1.3f, kind = KeyKind.LAYER_ALPHA)
        }

        val secondKey = when {
            isEmailField -> KeySpec("@", "@", weight = 0.9f)
            isUriField -> KeySpec("/", "/", weight = 0.9f)
            else -> KeySpec("GLOBE", "🌐", weight = 0.9f, kind = KeyKind.GLOBE)
        }

        val commaKey = if (language == LanguageId.EN_US) {
            KeySpec(",", ",", weight = 0.8f)
        } else {
            KeySpec("।", "।", weight = 0.8f)
        }

        val rightPunct = when {
            isEmailField || isUriField -> KeySpec(".com", ".com", weight = 1.1f)
            else -> KeySpec(".", ".", alternates = listOf(",", "?", "!", "'", "-", ";", ":"), weight = 0.8f)
        }

        val bottomRow = listOf(
            leftSwitch,
            secondKey,
            commaKey,
            KeySpec("SPACE", language.nativeName, weight = 3.4f, kind = KeyKind.SPACE),
            rightPunct,
            KeySpec("ENTER", enterLabel, weight = 1.45f, kind = KeyKind.ENTER),
        )

        return buildList {
            if (showNumberRow && layer == KeyboardLayer.ALPHA) add(numberRow)
            addAll(body)
            add(bottomRow)
        }
    }
}
