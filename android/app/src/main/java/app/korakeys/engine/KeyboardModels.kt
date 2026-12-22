package app.korakeys.engine

enum class LanguageId(val localeTag: String, val displayName: String, val nativeName: String) {
    EN_US("en_US", "English", "English"),
    HI_IN("hi_IN", "Hindi", "हिन्दी"),
    NE_NP("ne_NP", "Nepali", "नेपाली"),
}

enum class KeyboardLayer {
    ALPHA,
    NUMBERS,
    SYMBOLS,
}

enum class ShiftState {
    OFF,
    ONCE,
    CAPS,
}

enum class KeyboardMode(val label: String) {
    STANDARD("Standard"),
    ONE_HAND_LEFT("One-hand left"),
    ONE_HAND_RIGHT("One-hand right"),
    FLOATING("Floating"),
    COMPACT("Compact"),
    SPLIT("Split"),
    NUMPAD("Numpad"),
}

enum class SoundProfile(val label: String) {
    SOFT("Soft click"),
    MECHANICAL("Mechanical"),
    BUBBLE("Gentle bubble"),
    SYSTEM("System tick"),
    SILENT("Silent"),
}

enum class KeyKind {
    CHAR,
    SHIFT,
    BACKSPACE,
    LAYER_NUM,
    LAYER_SYM,
    LAYER_ALPHA,
    GLOBE,
    SPACE,
    ENTER,
    EMOJI,
    CLIPBOARD,
}

data class KeySpec(
    val code: String,
    val label: String,
    val shiftLabel: String? = null,
    val alternates: List<String> = emptyList(),
    val weight: Float = 1f,
    val kind: KeyKind = KeyKind.CHAR,
)
