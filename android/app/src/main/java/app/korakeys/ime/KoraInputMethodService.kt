package app.korakeys.ime

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import app.korakeys.KoraApplication
import app.korakeys.app.MainActivity
import app.korakeys.clipboard.ClipboardEntity
import app.korakeys.clipboard.DictionaryWordEntity
import app.korakeys.clipboard.ImageCommitHelper
import app.korakeys.emoji.EmojiHistoryStore
import app.korakeys.engine.KeyKind
import app.korakeys.engine.KeySpec
import app.korakeys.engine.KeyboardLayer
import app.korakeys.engine.KeyboardMode
import app.korakeys.engine.LanguageId
import app.korakeys.engine.ShiftState
import app.korakeys.settings.KoraSettings
import app.korakeys.sound.KeyFeedbackManager
import app.korakeys.suggestions.OfflineSuggestionEngine
import app.korakeys.ui.KeyboardCanvasView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

/**
 * System-wide Android Input Method Service for Kora Keys.
 * Works across WhatsApp, Chrome, SMS, search fields, and any app supporting InputConnection.
 *
 * Privacy invariants:
 * - Zero INTERNET permission.
 * - Zero typed-text logging.
 * - Password fields and incognito mode immediately disable learning, suggestions, and clipboard saving.
 */
class KoraInputMethodService : InputMethodService(), KeyboardCanvasView.Listener {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val app by lazy { application as KoraApplication }
    private lateinit var feedbackManager: KeyFeedbackManager
    private lateinit var clipboardManager: ClipboardManager
    private lateinit var emojiHistoryStore: EmojiHistoryStore

    private var keyboardView: KeyboardCanvasView? = null
    private var settings: KoraSettings = KoraSettings()
    private var activePolicy: FieldPolicy = EditorInfoPolicy.resolve(null, incognitoMode = false)
    private var clipboardCache: List<ClipboardEntity> = emptyList()
    private var personalWords: Set<String> = emptySet()
    private var shortcutMap: Map<String, String> = emptyMap()
    private var lastPrefixLength: Int = 0
    private var lastAutocorrect: Pair<String, String>? = null // original -> corrected

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (activePolicy.shouldDisableClipboardCapture) return@OnPrimaryClipChangedListener
        val clip = clipboardManager.primaryClip ?: return@OnPrimaryClipChangedListener
        if (clip.itemCount <= 0) return@OnPrimaryClipChangedListener
        val text = clip.getItemAt(0).text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) return@OnPrimaryClipChangedListener
        // Respect Android 13+ sensitive clip flag
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            clip.description?.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE) == true
        ) {
            return@OnPrimaryClipChangedListener
        }
        serviceScope.launch(Dispatchers.IO) {
            app.clipboardRepository.saveTextClip(
                text = text,
                encrypt = settings.encryptClipboard,
                expiryHours = settings.clipboardExpiryHours,
            )
            app.clipboardRepository.enforceHistoryLimit(settings.clipboardHistoryLimit)
        }
    }

    override fun onCreate() {
        super.onCreate()
        feedbackManager = KeyFeedbackManager(this)
        emojiHistoryStore = EmojiHistoryStore(this)
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        runCatching { clipboardManager.addPrimaryClipChangedListener(clipListener) }

        serviceScope.launch {
            app.settingsStore.settingsFlow.collectLatest { latest ->
                settings = latest
                refreshView()
            }
        }
        serviceScope.launch {
            app.clipboardRepository.observeEntries().collectLatest { list ->
                clipboardCache = list
                refreshView()
            }
        }
        serviceScope.launch {
            app.clipboardRepository.observeShortcuts().collectLatest { list ->
                shortcutMap = list.associate { it.trigger to it.expansion }
            }
        }
        serviceScope.launch {
            app.clipboardRepository.observeDictionary().collectLatest { list ->
                personalWords = list.map { it.word }.toSet()
                refreshView()
            }
        }
        serviceScope.launch(Dispatchers.IO) {
            app.clipboardRepository.cleanupExpired()
            app.clipboardRepository.enforceHistoryLimit(settings.clipboardHistoryLimit)
        }
    }

    override fun onCreateInputView(): View {
        val view = KeyboardCanvasView(
            context = this,
            listener = this,
            emojiStore = emojiHistoryStore,
            isPreviewMode = false,
        )
        keyboardView = view
        refreshView()
        return view
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        keyboardView?.requestLayout()
        refreshView()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        activePolicy = EditorInfoPolicy.resolve(info, settings.incognitoMode)
        lastAutocorrect = null
        keyboardView?.closeDrawers()
        if (!activePolicy.shouldDisableAutoCap && settings.autoCapitalize && settings.language == LanguageId.EN_US) {
            val before = currentInputConnection?.getTextBeforeCursor(4, 0)?.toString().orEmpty()
            if (before.isEmpty() || before.endsWith(". ") || before.endsWith("\n")) {
                keyboardView?.setShift(ShiftState.ONCE)
            }
        }
        refreshView()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        lastAutocorrect = null
        currentInputConnection?.finishComposingText()
    }

    override fun onDestroy() {
        runCatching { clipboardManager.removePrimaryClipChangedListener(clipListener) }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun refreshView() {
        val view = keyboardView ?: return
        var addableWord: String? = null
        val suggestions = if (activePolicy.shouldDisableSuggestions || !settings.showSuggestions) {
            lastPrefixLength = 0
            emptyList()
        } else {
            val before = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString().orEmpty()
            val result = OfflineSuggestionEngine.suggest(settings.language, before, personalWords)
            lastPrefixLength = result.activePrefix.length
            if (!activePolicy.shouldDisableLearning &&
                result.activePrefix.length >= 2 &&
                !result.isCorrection &&
                result.suggestions.size == 1 &&
                result.suggestions.first() == result.activePrefix &&
                personalWords.none { it.equals(result.activePrefix, ignoreCase = true) }
            ) {
                addableWord = result.activePrefix
            }
            result.suggestions
        }

        view.updateState(
            theme = settings.resolveTheme(),
            language = settings.language,
            mode = settings.mode,
            showNumberRow = settings.showNumberRow,
            incognito = settings.incognitoMode,
            policy = activePolicy,
            suggestions = suggestions,
            clipboardItems = clipboardCache,
            lastAutocorrectOriginal = lastAutocorrect?.first,
            addableWord = addableWord,
        )
    }

    override fun onKeyPress(key: KeySpec) {
        feedbackManager.playKeyFeedback(
            kind = key.kind,
            soundEnabled = settings.soundEnabled,
            soundProfile = settings.soundProfile,
            volume = settings.soundVolume,
            hapticEnabled = settings.hapticEnabled,
            hapticIntensity = settings.hapticIntensity,
        )
        val ic = currentInputConnection ?: return

        when (key.kind) {
            KeyKind.SHIFT -> return
            KeyKind.BACKSPACE -> {
                lastAutocorrect = null
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) {
                    ic.commitText("", 1)
                } else {
                    ic.deleteSurroundingText(1, 0)
                }
                refreshView()
            }
            KeyKind.SPACE -> {
                if (tryExpandShortcut(ic, " ")) {
                    lastAutocorrect = null
                } else if (!tryAutocorrectOnSpace(ic)) {
                    lastAutocorrect = null
                    ic.commitText(" ", 1)
                }
                refreshView()
            }
            KeyKind.ENTER -> {
                lastAutocorrect = null
                val action = activePolicy.imeAction
                if (action != EditorInfo.IME_ACTION_NONE &&
                    action != EditorInfo.IME_ACTION_UNSPECIFIED &&
                    !activePolicy.isMultiLine
                ) {
                    ic.performEditorAction(action)
                } else {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                }
            }
            KeyKind.CHAR -> {
                lastAutocorrect = null
                val view = keyboardView
                val text = if (view?.getShift() != ShiftState.OFF && key.shiftLabel != null) {
                    key.shiftLabel
                } else {
                    key.label
                }
                if (text in listOf(".", ",", "!", "?") && tryExpandShortcut(ic, text)) {
                    // Shortcut expanded
                } else {
                    ic.commitText(text, 1)
                }
                if (view?.getShift() == ShiftState.ONCE) {
                    view.setShift(ShiftState.OFF)
                }
                refreshView()
            }
            else -> Unit
        }
    }

    private fun tryAutocorrectOnSpace(ic: InputConnection): Boolean {
        if (!settings.autocorrectEnabled ||
            activePolicy.shouldDisableSuggestions ||
            activePolicy.isEmailField ||
            activePolicy.isUriField ||
            activePolicy.useNumericKeypad
        ) {
            return false
        }
        val before = ic.getTextBeforeCursor(48, 0)?.toString().orEmpty()
        val result = OfflineSuggestionEngine.suggest(settings.language, before, personalWords)
        if (!result.isCorrection || result.activePrefix.length < 3) return false
        val rawReplacement = result.suggestions.firstOrNull() ?: return false
        val replacement = if (result.activePrefix.first().isUpperCase()) {
            rawReplacement.replaceFirstChar { it.titlecase() }
        } else {
            rawReplacement
        }
        if (replacement == result.activePrefix) return false
        ic.deleteSurroundingText(result.activePrefix.length, 0)
        ic.commitText("$replacement ", 1)
        lastAutocorrect = result.activePrefix to replacement
        return true
    }

    private fun tryExpandShortcut(ic: InputConnection, delimiter: String): Boolean {
        if (activePolicy.isPasswordOrSensitive || shortcutMap.isEmpty()) return false
        val before = ic.getTextBeforeCursor(32, 0)?.toString().orEmpty()
        val token = before.substringAfterLast(' ').substringAfterLast('\n')
        val expansion = shortcutMap[token] ?: return false
        ic.deleteSurroundingText(token.length, 0)
        ic.commitText(expansion + delimiter, 1)
        return true
    }

    override fun onCommitText(text: String) {
        lastAutocorrect = null
        feedbackManager.playKeyFeedback(
            kind = KeyKind.CHAR,
            soundEnabled = settings.soundEnabled,
            soundProfile = settings.soundProfile,
            volume = settings.soundVolume,
            hapticEnabled = settings.hapticEnabled,
            hapticIntensity = settings.hapticIntensity,
        )
        currentInputConnection?.commitText(text, 1)
        refreshView()
    }

    override fun onCursorMove(delta: Int) {
        val ic = currentInputConnection ?: return
        val extracted = ic.getExtractedText(ExtractedTextRequest(), 0) ?: return
        val target = (extracted.selectionStart + delta).coerceIn(0, extracted.text?.length ?: 0)
        ic.setSelection(target, target)
    }

    override fun onSuggestionClick(word: String) {
        lastAutocorrect = null
        val ic = currentInputConnection ?: return
        if (lastPrefixLength > 0) {
            ic.deleteSurroundingText(lastPrefixLength, 0)
        }
        ic.commitText("$word ", 1)
        refreshView()
    }

    override fun onUndoAutocorrect() {
        val pair = lastAutocorrect ?: return
        lastAutocorrect = null
        val ic = currentInputConnection ?: return
        val (original, corrected) = pair
        val target = "$corrected "
        val before = ic.getTextBeforeCursor(target.length, 0)?.toString().orEmpty()
        if (before == target) {
            ic.deleteSurroundingText(target.length, 0)
            ic.commitText("$original ", 1)
        }
        refreshView()
    }

    override fun onAddPersonalWord(word: String) {
        if (activePolicy.shouldDisableLearning) return
        val trimmed = word.trim()
        if (trimmed.length < 2) return
        serviceScope.launch(Dispatchers.IO) {
            app.database.dictionaryDao().insert(
                DictionaryWordEntity(
                    word = trimmed,
                    languageTag = settings.language.localeTag,
                    addedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    override fun onToolbarClipboard() {
        keyboardView?.toggleClipboardDrawer()
    }

    override fun onToolbarEmoji() {
        keyboardView?.toggleEmojiDrawer()
    }

    override fun onToolbarIncognito() {
        lastAutocorrect = null
        serviceScope.launch {
            app.settingsStore.setIncognito(!settings.incognitoMode)
        }
    }

    override fun onToolbarNumberRow() {
        serviceScope.launch {
            app.settingsStore.setNumberRow(!settings.showNumberRow)
        }
    }

    override fun onToolbarModeCycle() {
        val modes = listOf(
            KeyboardMode.STANDARD,
            KeyboardMode.ONE_HAND_LEFT,
            KeyboardMode.ONE_HAND_RIGHT,
            KeyboardMode.FLOATING,
            KeyboardMode.SPLIT,
            KeyboardMode.COMPACT,
        )
        val idx = modes.indexOf(settings.mode)
        val next = modes[(idx + 1) % modes.size]
        serviceScope.launch {
            app.settingsStore.setMode(next)
        }
    }

    override fun onResetModeStandard() {
        serviceScope.launch {
            app.settingsStore.setMode(KeyboardMode.STANDARD)
        }
    }

    override fun onToolbarOpenSettings() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }

    override fun onClipboardItemClick(entry: ClipboardEntity) {
        val ic = currentInputConnection ?: return
        if (entry.kind == "image") {
            val path = entry.localImagePath ?: return
            val file = File(path)
            val mime = entry.imageMime ?: "image/png"
            val committed = ImageCommitHelper.commitImage(
                context = this,
                ic = ic,
                editorInfo = currentInputEditorInfo,
                imageFile = file,
                mimeType = mime,
                label = entry.title,
            )
            if (!committed) {
                ImageCommitHelper.launchShareFallback(this, file, mime)
            }
            keyboardView?.closeDrawers()
            return
        }
        val text = app.clipboardRepository.readPlainText(entry)
        if (text.isNotEmpty()) {
            ic.commitText(text, 1)
            keyboardView?.closeDrawers()
            refreshView()
        }
    }

    override fun onRequestReadClipText(entry: ClipboardEntity): String =
        app.clipboardRepository.readPlainText(entry)

    override fun onLanguageSwitch() {
        lastAutocorrect = null
        val all = LanguageId.entries
        val next = all[(all.indexOf(settings.language) + 1) % all.size]
        keyboardView?.setLayer(KeyboardLayer.ALPHA)
        serviceScope.launch {
            app.settingsStore.setLanguage(next)
        }
    }
}
