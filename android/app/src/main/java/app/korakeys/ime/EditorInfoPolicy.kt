package app.korakeys.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.core.view.inputmethod.EditorInfoCompat

data class FieldPolicy(
    val isPasswordOrSensitive: Boolean,
    val shouldDisableLearning: Boolean,
    val shouldDisableSuggestions: Boolean,
    val shouldDisableClipboardCapture: Boolean,
    val shouldDisableAutoCap: Boolean,
    val useNumericKeypad: Boolean,
    val isEmailField: Boolean,
    val isUriField: Boolean,
    val acceptsImages: Boolean,
    val acceptedMimeTypes: List<String>,
    val imeAction: Int,
    val enterLabel: String,
    val isMultiLine: Boolean,
)

object EditorInfoPolicy {

    fun resolve(info: EditorInfo?, incognitoMode: Boolean): FieldPolicy {
        if (info == null) {
            return FieldPolicy(
                isPasswordOrSensitive = false,
                shouldDisableLearning = incognitoMode,
                shouldDisableSuggestions = incognitoMode,
                shouldDisableClipboardCapture = incognitoMode,
                shouldDisableAutoCap = false,
                useNumericKeypad = false,
                isEmailField = false,
                isUriField = false,
                acceptsImages = false,
                acceptedMimeTypes = emptyList(),
                imeAction = EditorInfo.IME_ACTION_NONE,
                enterLabel = "↵",
                isMultiLine = false,
            )
        }

        val inputClass = info.inputType and InputType.TYPE_MASK_CLASS
        val variation = info.inputType and InputType.TYPE_MASK_VARIATION
        val flags = info.inputType and InputType.TYPE_MASK_FLAGS

        val isTextPassword = inputClass == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            )
        val isNumberPassword = inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

        val isSensitive = isTextPassword || isNumberPassword
        val noPersonalizedLearning =
            (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
        val noSuggestions = (flags and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0
        val isMultiLine = (flags and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0

        val isEmail = inputClass == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
            )
        val isUri = inputClass == InputType.TYPE_CLASS_TEXT &&
            variation == InputType.TYPE_TEXT_VARIATION_URI

        val isNumeric = inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE ||
            inputClass == InputType.TYPE_CLASS_DATETIME

        val mimes = runCatching { EditorInfoCompat.getContentMimeTypes(info).toList() }.getOrDefault(emptyList())
        val supportsImages = mimes.any { mime ->
            mime == "image/*" ||
                mime.equals("image/png", ignoreCase = true) ||
                mime.equals("image/jpeg", ignoreCase = true) ||
                mime.equals("image/webp", ignoreCase = true) ||
                mime.equals("image/gif", ignoreCase = true)
        }

        val noEnterAction = (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        val rawAction = info.imeOptions and EditorInfo.IME_MASK_ACTION
        val effectiveAction = if (noEnterAction && isMultiLine) EditorInfo.IME_ACTION_NONE else rawAction

        val enterLabel = when (effectiveAction) {
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_SEARCH -> "Search"
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "↵"
        }

        return FieldPolicy(
            isPasswordOrSensitive = isSensitive,
            shouldDisableLearning = isSensitive || incognitoMode || noPersonalizedLearning,
            shouldDisableSuggestions = isSensitive || incognitoMode || noSuggestions || isUri,
            shouldDisableClipboardCapture = isSensitive || incognitoMode,
            shouldDisableAutoCap = isSensitive || isEmail || isUri,
            useNumericKeypad = isNumeric,
            isEmailField = isEmail,
            isUriField = isUri,
            acceptsImages = supportsImages,
            acceptedMimeTypes = mimes,
            imeAction = effectiveAction,
            enterLabel = enterLabel,
            isMultiLine = isMultiLine,
        )
    }
}
