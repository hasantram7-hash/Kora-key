package app.korakeys

import android.text.InputType
import android.view.inputmethod.EditorInfo
import app.korakeys.ime.EditorInfoPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorInfoPolicyTest {

    @Test
    fun passwordFieldBlocksSuggestionsLearningAndClipboard() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val policy = EditorInfoPolicy.resolve(info, incognitoMode = false)
        assertTrue(policy.isPasswordOrSensitive)
        assertTrue(policy.shouldDisableLearning)
        assertTrue(policy.shouldDisableSuggestions)
        assertTrue(policy.shouldDisableClipboardCapture)
    }

    @Test
    fun incognitoModeBlocksLearningAndClipboard() {
        val info = EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT }
        val policy = EditorInfoPolicy.resolve(info, incognitoMode = true)
        assertFalse(policy.isPasswordOrSensitive)
        assertTrue(policy.shouldDisableLearning)
        assertTrue(policy.shouldDisableClipboardCapture)
    }

    @Test
    fun emailAndUriAdaptBehaviorCorrectly() {
        val email = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        val emailPolicy = EditorInfoPolicy.resolve(email, incognitoMode = false)
        assertTrue(emailPolicy.isEmailField)
        assertTrue(emailPolicy.shouldDisableAutoCap)
        assertEquals("Next", emailPolicy.enterLabel)

        val uri = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
        }
        val uriPolicy = EditorInfoPolicy.resolve(uri, incognitoMode = false)
        assertTrue(uriPolicy.isUriField)
        assertTrue(uriPolicy.shouldDisableSuggestions)
        assertEquals("Go", uriPolicy.enterLabel)
    }
}
