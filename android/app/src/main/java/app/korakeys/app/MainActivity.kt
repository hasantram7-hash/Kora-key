package app.korakeys.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.korakeys.KoraApplication
import app.korakeys.clipboard.ClipboardEntity
import app.korakeys.clipboard.DictionaryWordEntity
import app.korakeys.clipboard.FolderEntity
import app.korakeys.clipboard.ShortcutEntity
import app.korakeys.emoji.EmojiHistoryStore
import app.korakeys.engine.KeyKind
import app.korakeys.engine.KeySpec
import app.korakeys.engine.KeyboardMode
import app.korakeys.engine.LanguageId
import app.korakeys.engine.ShiftState
import app.korakeys.engine.SoundProfile
import app.korakeys.ime.EditorInfoPolicy
import app.korakeys.settings.KoraSettings
import app.korakeys.themes.PresetThemes
import app.korakeys.ui.KeyboardCanvasView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private val MonoBg = Color(0xFF0A0A0B)
private val MonoSurface = Color(0xFF141416)
private val MonoSurfaceAlt = Color(0xFF1E1E22)
private val MonoBorder = Color(0xFF27272B)
private val MonoText = Color(0xFFF4F4F5)
private val MonoMuted = Color(0xFFA1A1AA)
private val MonoDim = Color(0xFF52525B)
private val MonoDanger = Color(0xFFF87171)

private val KoraMonoScheme = darkColorScheme(
    primary = MonoText,
    onPrimary = MonoBg,
    primaryContainer = MonoSurfaceAlt,
    onPrimaryContainer = MonoText,
    secondary = Color(0xFFD4D4D8),
    onSecondary = MonoBg,
    secondaryContainer = MonoSurfaceAlt,
    onSecondaryContainer = MonoText,
    tertiary = Color(0xFFA1A1AA),
    onTertiary = MonoBg,
    background = MonoBg,
    onBackground = MonoText,
    surface = MonoSurface,
    onSurface = MonoText,
    surfaceVariant = MonoSurfaceAlt,
    onSurfaceVariant = MonoMuted,
    outline = MonoDim,
    outlineVariant = MonoBorder,
    error = MonoDanger,
    onError = MonoBg,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as KoraApplication
        setContent {
            MaterialTheme(colorScheme = KoraMonoScheme) {
                KoraAppScreen(app)
            }
        }
    }
}

@Composable
private fun KoraAppScreen(app: KoraApplication) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val settings by app.settingsStore.settingsFlow.collectAsState(initial = KoraSettings())
    val clips by app.clipboardRepository.observeEntries().collectAsState(initial = emptyList())
    val folders by app.clipboardRepository.observeFolders().collectAsState(initial = emptyList())
    val shortcuts by app.clipboardRepository.observeShortcuts().collectAsState(initial = emptyList())
    val dictWords by app.clipboardRepository.observeDictionary().collectAsState(initial = emptyList())

    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MonoText,
        selectedTextColor = MonoText,
        indicatorColor = MonoSurfaceAlt,
        unselectedIconColor = MonoDim,
        unselectedTextColor = MonoDim,
    )

    Scaffold(
        containerColor = MonoBg,
        bottomBar = {
            Column {
                HorizontalDivider(color = MonoBorder)
                NavigationBar(containerColor = MonoSurface) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        colors = navColors,
                        icon = { Icon(Icons.Outlined.Keyboard, contentDescription = "Keyboard") },
                        label = { Text("Keyboard") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        colors = navColors,
                        icon = { Icon(Icons.Outlined.Palette, contentDescription = "Themes") },
                        label = { Text("Themes") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        colors = navColors,
                        icon = { Icon(Icons.Outlined.ContentPaste, contentDescription = "Clipboard") },
                        label = { Text("Clipboard") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        colors = navColors,
                        icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> KeyboardHomeScreen(settings, clips) { selectedTab = 1 }
                1 -> ThemesScreen(app, settings, clips)
                2 -> ClipboardScreen(app, settings, clips, folders)
                3 -> SettingsScreen(app, settings, shortcuts, dictWords)
            }
        }
    }
}

private fun isKoraEnabled(context: Context): Boolean {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    return imm.enabledInputMethodList.any { it.packageName == context.packageName }
}

private fun isKoraDefault(context: Context): Boolean {
    val current = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
    return current?.startsWith("${context.packageName}/") == true
}

private fun decodeSampledBitmap(path: String, maxDimension: Int): Bitmap? {
    val file = File(path)
    if (!file.exists()) return null
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(path, opts)
    }.getOrNull()
}

@Composable
private fun MonoSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MonoMuted)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MonoText,
                activeTrackColor = MonoText,
                inactiveTrackColor = MonoBorder,
            ),
        )
    }
}

@Composable
private fun LiveKeyboardPreview(
    settings: KoraSettings,
    clips: List<ClipboardEntity>,
    onTextChange: ((String) -> Unit)? = null,
    currentText: String = "",
    onOpenThemes: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val emojiStore = remember { EmojiHistoryStore(context) }
    val previewPolicy = remember(settings.incognitoMode) {
        EditorInfoPolicy.resolve(null, incognitoMode = settings.incognitoMode)
    }
    val resolvedTheme = settings.resolveTheme()
    val viewRef = remember { mutableStateOf<KeyboardCanvasView?>(null) }
    val latestText by rememberUpdatedState(currentText)
    val latestOnTextChange by rememberUpdatedState(onTextChange)
    val latestOnOpenThemes by rememberUpdatedState(onOpenThemes)

    val listener = remember {
        object : KeyboardCanvasView.Listener {
            override fun onKeyPress(key: KeySpec) {
                val callback = latestOnTextChange ?: return
                val view = viewRef.value
                when (key.kind) {
                    KeyKind.CHAR -> {
                        val txt = if (view?.getShift() != ShiftState.OFF && key.shiftLabel != null) {
                            key.shiftLabel
                        } else {
                            key.label
                        }
                        callback(latestText + txt)
                        if (view?.getShift() == ShiftState.ONCE) view.setShift(ShiftState.OFF)
                    }
                    KeyKind.SPACE -> callback("$latestText ")
                    KeyKind.BACKSPACE -> if (latestText.isNotEmpty()) callback(latestText.dropLast(1))
                    KeyKind.ENTER -> callback("$latestText\n")
                    else -> Unit
                }
            }

            override fun onCommitText(text: String) {
                latestOnTextChange?.invoke(latestText + text)
            }

            override fun onCursorMove(delta: Int) = Unit
            override fun onSuggestionClick(word: String) {
                latestOnTextChange?.invoke("$latestText$word ")
            }
            override fun onUndoAutocorrect() = Unit
            override fun onAddPersonalWord(word: String) = Unit
            override fun onToolbarClipboard() { viewRef.value?.toggleClipboardDrawer() }
            override fun onToolbarEmoji() { viewRef.value?.toggleEmojiDrawer() }
            override fun onToolbarIncognito() = Unit
            override fun onToolbarNumberRow() = Unit
            override fun onToolbarModeCycle() = Unit
            override fun onResetModeStandard() = Unit
            override fun onToolbarOpenSettings() { latestOnOpenThemes?.invoke() }
            override fun onClipboardItemClick(entry: ClipboardEntity) {
                val preview = entry.plainPreview ?: entry.title
                latestOnTextChange?.invoke("$latestText$preview")
                viewRef.value?.closeDrawers()
            }
            override fun onRequestReadClipText(entry: ClipboardEntity): String = entry.plainPreview.orEmpty()
            override fun onLanguageSwitch() = Unit
        }
    }

    AndroidView(
        factory = { ctx ->
            KeyboardCanvasView(
                context = ctx,
                listener = listener,
                emojiStore = emojiStore,
                isPreviewMode = true,
            ).also { v ->
                viewRef.value = v
                v.updateState(
                    theme = resolvedTheme,
                    language = settings.language,
                    mode = settings.mode,
                    showNumberRow = settings.showNumberRow,
                    incognito = settings.incognitoMode,
                    policy = previewPolicy,
                    suggestions = listOf("Kora", "Keys", "Offline"),
                    clipboardItems = clips.take(12),
                )
            }
        },
        update = { v ->
            viewRef.value = v
            v.updateState(
                theme = resolvedTheme,
                language = settings.language,
                mode = settings.mode,
                showNumberRow = settings.showNumberRow,
                incognito = settings.incognitoMode,
                policy = previewPolicy,
                suggestions = listOf("Kora", "Keys", "Offline"),
                clipboardItems = clips.take(12),
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MonoBorder, RoundedCornerShape(12.dp)),
    )
}

@Composable
private fun KeyboardHomeScreen(
    settings: KoraSettings,
    clips: List<ClipboardEntity>,
    onOpenThemes: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var enabled by remember { mutableStateOf(isKoraEnabled(context)) }
    var isDefault by remember { mutableStateOf(isKoraDefault(context)) }
    var testText by remember { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                enabled = isKoraEnabled(context)
                isDefault = isKoraDefault(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Kora Keys", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${PresetThemes.byId(settings.themeId).name} · ${settings.language.displayName} · Offline",
                        color = MonoMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                TextButton(onClick = onOpenThemes) {
                    Text("Customize", color = MonoText)
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MonoSurface)
                    .border(1.dp, MonoBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (enabled) MonoText else MonoDim,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("1. Enable keyboard", fontWeight = FontWeight.Medium)
                        Text(
                            if (enabled) "Enabled in Languages & input" else "Turn on Kora Keys in system settings",
                            color = MonoMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }) {
                        Text(if (enabled) "Open" else "Enable")
                    }
                }
                HorizontalDivider(color = MonoBorder)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (isDefault) MonoText else MonoDim,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("2. Select as default", fontWeight = FontWeight.Medium)
                        Text(
                            if (isDefault) "Active system keyboard" else "Choose Kora Keys in the input picker",
                            color = MonoMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Button(
                        onClick = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.showInputMethodPicker()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                    ) {
                        Text("Switch")
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = testText,
                onValueChange = { testText = it },
                placeholder = { Text("Tap to type with Kora Keys or test preview below…") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
            )
        }
        item {
            Text("Live keyboard preview", style = MaterialTheme.typography.bodySmall, color = MonoMuted)
            Spacer(Modifier.height(6.dp))
            LiveKeyboardPreview(
                settings = settings,
                clips = clips,
                currentText = testText,
                onTextChange = { testText = it },
                onOpenThemes = onOpenThemes,
            )
        }
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    selectedColor: Int?,
    swatches: List<Int>,
    onPick: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MonoMuted)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            swatches.forEach { argb ->
                val isSelected = selectedColor == argb
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) MonoText else MonoBorder,
                            shape = CircleShape,
                        )
                        .clickable { onPick(argb) },
                )
            }
        }
    }
}

@Composable
private fun ThemesScreen(
    app: KoraApplication,
    settings: KoraSettings,
    clips: List<ClipboardEntity>,
) {
    val scope = rememberCoroutineScope()
    var draft by remember(settings) { mutableStateOf(settings) }
    val hasChanges = draft != settings
    val resolvedDraft = draft.resolveTheme()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val savedPath = app.clipboardRepository.copyPhotoBackgroundFromUri(uri, draft.photoPath)
                if (savedPath != null) {
                    withContext(Dispatchers.Main) {
                        draft = draft.copy(
                            themeId = PresetThemes.CustomPhoto.id,
                            previousPhotoPath = draft.photoPath ?: draft.previousPhotoPath,
                            photoPath = savedPath,
                            keyOpacity = if (draft.keyOpacity > 0.85f) 0.65f else draft.keyOpacity,
                            specialKeyOpacity = if (draft.specialKeyOpacity > 0.85f) 0.58f else draft.specialKeyOpacity,
                            autoTextContrast = true,
                        )
                    }
                }
            }
        }
    }

    val boardSwatches = listOf(
        0xFF000000.toInt(), 0xFF090A0D.toInt(), 0xFF111113.toInt(),
        0xFF1C1C1F.toInt(), 0xFF27272A.toInt(), 0xFFD4D6DA.toInt(),
        0xFFEAEAE7.toInt(), 0xFFE9E5DD.toInt(), 0xFFF4F5F7.toInt(),
    )
    val keySwatches = listOf(
        0xFF0A0A0A.toInt(), 0xFF141416.toInt(), 0xFF1F1F24.toInt(),
        0xFF2C2C31.toInt(), 0xFF3A3A42.toInt(), 0xFFEFF0F2.toInt(),
        0xFFFAF8F4.toInt(), 0xFFFFFFFF.toInt(),
    )
    val textSwatches = listOf(
        0xFFFFFFFF.toInt(), 0xFFF4F4F5.toInt(), 0xFFD4D4D8.toInt(),
        0xFFA1A1AA.toInt(), 0xFF18181B.toInt(), 0xFF000000.toInt(),
    )
    val accentSwatches = listOf(
        0xFFFFFFFF.toInt(), 0xFFF4F4F5.toInt(), 0xFFD4D4D8.toInt(),
        0xFF52525B.toInt(), 0xFF27272A.toInt(), 0xFF111113.toInt(),
        0xFF000000.toInt(),
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Sticky live preview + Apply / Cancel controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MonoBg)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Themes & Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (hasChanges) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { draft = settings },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        ) { Text("Cancel") }
                        Button(
                            onClick = {
                                val toSave = draft
                                scope.launch { app.settingsStore.applyThemeEditorDraft(toSave) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        ) { Text("Apply") }
                    }
                } else {
                    Text("Saved", color = MonoMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
            LiveKeyboardPreview(settings = draft, clips = clips)
        }
        HorizontalDivider(color = MonoBorder)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 12 Monochrome Presets (2-column compact rows)
            item {
                Text("Presets (12)", fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PresetThemes.all.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { preset ->
                                val selected = draft.themeId == preset.id
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, if (selected) MonoText else MonoBorder, RoundedCornerShape(10.dp))
                                        .background(MonoSurface)
                                        .clickable {
                                            draft = draft.copy(
                                                themeId = preset.id,
                                                customBoardBg = null,
                                                customKeyBg = null,
                                                customSpecialKeyBg = null,
                                                customKeyText = null,
                                                customAccentBg = null,
                                                keyRadiusDp = preset.keyRadiusDp,
                                                keyOpacity = preset.keyOpacity,
                                                specialKeyOpacity = preset.specialKeyOpacity,
                                                autoTextContrast = preset.autoTextContrast,
                                            )
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp, 20.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(preset.boardBg))
                                            .border(1.dp, Color(preset.keyBorderColor), RoundedCornerShape(4.dp)),
                                    )
                                    Text(
                                        preset.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Custom Photo Background Editor
            item {
                HorizontalDivider(color = MonoBorder)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Custom photo background", fontWeight = FontWeight.Medium)
                    if (draft.photoPath != null) {
                        TextButton(
                            onClick = {
                                draft = draft.copy(
                                    photoZoom = 1.05f,
                                    photoOffsetX = 0f,
                                    photoOffsetY = 0f,
                                    photoBrightness = 0.78f,
                                    photoContrast = 1.0f,
                                    photoSaturation = 1.0f,
                                    photoBlur = 4f,
                                    photoImageOpacity = 1.0f,
                                    photoScrimColor = android.graphics.Color.BLACK,
                                    photoScrimOpacity = 0.48f,
                                    photoReadabilityShadow = true,
                                    keyBgEnabled = true,
                                    keyOpacity = 0.65f,
                                    specialKeyOpacity = 0.58f,
                                    autoTextContrast = true,
                                    textContrast = 1f,
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Reset")
                        }
                    }
                }
                Text(
                    "Uses Android Photo Picker (no gallery permission). Stored offline inside app-private storage.",
                    color = MonoMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (draft.photoPath != null) "Replace photo" else "Pick photo")
                    }
                    if (!draft.previousPhotoPath.isNullOrBlank() && draft.previousPhotoPath != draft.photoPath) {
                        OutlinedButton(
                            onClick = {
                                draft = draft.copy(
                                    photoPath = draft.previousPhotoPath,
                                    previousPhotoPath = draft.photoPath,
                                    themeId = PresetThemes.CustomPhoto.id,
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Restore previous")
                        }
                    }
                    if (draft.photoPath != null) {
                        OutlinedButton(
                            onClick = {
                                draft = draft.copy(
                                    previousPhotoPath = draft.photoPath,
                                    photoPath = null,
                                    keyOpacity = 1f,
                                    specialKeyOpacity = 1f,
                                    keyBgEnabled = true,
                                )
                            },
                        ) {
                            Text("Remove")
                        }
                    }
                }

                if (draft.photoPath != null) {
                    Spacer(Modifier.height(12.dp))
                    Text("Crop & position", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    MonoSlider("Zoom: ${"%.2f".format(draft.photoZoom)}x", draft.photoZoom, 1f..3f) {
                        draft = draft.copy(photoZoom = it)
                    }
                    MonoSlider("Horizontal offset: ${(draft.photoOffsetX * 100).toInt()}%", draft.photoOffsetX, -0.5f..0.5f) {
                        draft = draft.copy(photoOffsetX = it)
                    }
                    MonoSlider("Vertical offset: ${(draft.photoOffsetY * 100).toInt()}%", draft.photoOffsetY, -0.5f..0.5f) {
                        draft = draft.copy(photoOffsetY = it)
                    }
                    TextButton(
                        onClick = { draft = draft.copy(photoZoom = 1.05f, photoOffsetX = 0f, photoOffsetY = 0f) },
                    ) { Text("Reset crop & position") }

                    Spacer(Modifier.height(6.dp))
                    Text("Image adjustments", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    MonoSlider("Brightness: ${(draft.photoBrightness * 100).toInt()}%", draft.photoBrightness, 0.3f..1.5f) {
                        draft = draft.copy(photoBrightness = it)
                    }
                    MonoSlider("Contrast: ${(draft.photoContrast * 100).toInt()}%", draft.photoContrast, 0.5f..1.8f) {
                        draft = draft.copy(photoContrast = it)
                    }
                    MonoSlider("Saturation: ${(draft.photoSaturation * 100).toInt()}%", draft.photoSaturation, 0f..1.8f) {
                        draft = draft.copy(photoSaturation = it)
                    }
                    MonoSlider("Blur: ${draft.photoBlur.toInt()} px", draft.photoBlur, 0f..20f) {
                        draft = draft.copy(photoBlur = it)
                    }
                    MonoSlider("Image opacity: ${(draft.photoImageOpacity * 100).toInt()}%", draft.photoImageOpacity, 0.1f..1f) {
                        draft = draft.copy(photoImageOpacity = it)
                    }
                    MonoSlider("Background dim / overlay: ${(draft.photoScrimOpacity * 100).toInt()}%", draft.photoScrimOpacity, 0f..0.85f) {
                        draft = draft.copy(photoScrimOpacity = it)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChipButton("Dark overlay", draft.photoScrimColor == android.graphics.Color.BLACK) {
                            draft = draft.copy(photoScrimColor = android.graphics.Color.BLACK)
                        }
                        FilterChipButton("Light overlay", draft.photoScrimColor == android.graphics.Color.WHITE) {
                            draft = draft.copy(photoScrimColor = android.graphics.Color.WHITE)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    ToggleRow("Text readability shadow", draft.photoReadabilityShadow) {
                        draft = draft.copy(photoReadabilityShadow = it)
                    }
                }
            }

            // Key transparency & readability
            item {
                HorizontalDivider(color = MonoBorder)
                Spacer(Modifier.height(10.dp))
                Text("Key appearance & contrast", fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                ToggleRow("Key backgrounds", draft.keyBgEnabled) {
                    draft = draft.copy(keyBgEnabled = it)
                }
                ToggleRow("Auto dark/light text contrast", draft.autoTextContrast) {
                    draft = draft.copy(autoTextContrast = it)
                }
                MonoSlider("Key opacity: ${(draft.keyOpacity * 100).toInt()}%", draft.keyOpacity, 0f..1f) {
                    draft = draft.copy(keyOpacity = it)
                }
                MonoSlider("Special key opacity: ${(draft.specialKeyOpacity * 100).toInt()}%", draft.specialKeyOpacity, 0f..1f) {
                    draft = draft.copy(specialKeyOpacity = it)
                }
                MonoSlider("Text contrast: ${(draft.textContrast * 100).toInt()}%", draft.textContrast, 0.5f..1f) {
                    draft = draft.copy(textContrast = it)
                }
            }

            // Custom Color Overrides
            item {
                HorizontalDivider(color = MonoBorder)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Custom colors", fontWeight = FontWeight.Medium)
                    if (draft.customBoardBg != null || draft.customKeyBg != null || draft.customSpecialKeyBg != null || draft.customKeyText != null || draft.customAccentBg != null) {
                        TextButton(onClick = {
                            draft = draft.copy(
                                customBoardBg = null,
                                customKeyBg = null,
                                customSpecialKeyBg = null,
                                customKeyText = null,
                                customAccentBg = null,
                            )
                        }) { Text("Reset colors") }
                    }
                }
                Spacer(Modifier.height(6.dp))
                ColorSwatchRow("Board background", resolvedDraft.boardBg, boardSwatches) {
                    draft = draft.copy(customBoardBg = it)
                }
                Spacer(Modifier.height(8.dp))
                ColorSwatchRow("Key surface", resolvedDraft.keyBg, keySwatches) {
                    draft = draft.copy(customKeyBg = it)
                }
                Spacer(Modifier.height(8.dp))
                ColorSwatchRow("Special keys", resolvedDraft.specialKeyBg, keySwatches) {
                    draft = draft.copy(customSpecialKeyBg = it)
                }
                Spacer(Modifier.height(8.dp))
                ColorSwatchRow("Key text", resolvedDraft.keyText, textSwatches) {
                    draft = draft.copy(customKeyText = it)
                }
                Spacer(Modifier.height(8.dp))
                ColorSwatchRow("Accent / Enter / Shift", resolvedDraft.accentBg, accentSwatches) {
                    draft = draft.copy(customAccentBg = it)
                }
            }

            // Key Size & Geometry
            item {
                HorizontalDivider(color = MonoBorder)
                Spacer(Modifier.height(10.dp))
                Text("Key size & geometry", fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                MonoSlider("Keyboard height: ${draft.boardHeightDp.toInt()} dp", draft.boardHeightDp, 220f..340f) {
                    draft = draft.copy(boardHeightDp = it)
                }
                MonoSlider("Key label size: ${draft.fontSizeSp.toInt()} sp", draft.fontSizeSp, 13f..22f) {
                    draft = draft.copy(fontSizeSp = it)
                }
                MonoSlider("Key corner radius: ${draft.keyRadiusDp.toInt()} dp", draft.keyRadiusDp, 0f..16f) {
                    draft = draft.copy(keyRadiusDp = it)
                }
                MonoSlider("Horizontal gap: ${draft.keyGapXDp.toInt()} dp", draft.keyGapXDp, 1f..10f) {
                    draft = draft.copy(keyGapXDp = it)
                }
                MonoSlider("Vertical gap: ${draft.keyGapYDp.toInt()} dp", draft.keyGapYDp, 2f..12f) {
                    draft = draft.copy(keyGapYDp = it)
                }
            }
        }
    }
}

@Composable
private fun ClipboardScreen(
    app: KoraApplication,
    settings: KoraSettings,
    clips: List<ClipboardEntity>,
    folders: List<FolderEntity>,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var newClip by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("all") } // "all" | "pinned" | "fav" | "images" | folderId
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var editingEntry by remember { mutableStateOf<ClipboardEntity?>(null) }
    var previewImageEntry by remember { mutableStateOf<ClipboardEntity?>(null) }
    var decryptedIndex by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    // Decrypt text clips in memory on IO when clips or search changes so encrypted search works
    LaunchedEffect(clips, search) {
        if (search.isBlank()) {
            decryptedIndex = emptyMap()
            return@LaunchedEffect
        }
        decryptedIndex = withContext(Dispatchers.IO) {
            clips.filter { it.kind == "text" }.associate { entry ->
                entry.id to app.clipboardRepository.readPlainText(entry)
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                app.clipboardRepository.importImageFromUri(
                    uri = uri,
                    mimeType = context.contentResolver.getType(uri),
                    title = "Imported screenshot",
                    expiryHours = settings.clipboardExpiryHours,
                )
                app.clipboardRepository.enforceHistoryLimit(settings.clipboardHistoryLimit)
            }
        }
    }

    val pinnedIds = remember(clips) {
        clips.filter { it.pinned }
            .sortedWith(compareBy<ClipboardEntity> { it.pinOrder }.thenByDescending { it.createdAt })
            .map { it.id }
    }

    val filtered = clips.filter { entry ->
        val matchesFilter = when (activeFilter) {
            "all" -> true
            "pinned" -> entry.pinned
            "fav" -> entry.favorite
            "images" -> entry.kind == "image"
            else -> entry.folderId == activeFilter
        }
        val plain = decryptedIndex[entry.id] ?: entry.plainPreview.orEmpty()
        val matchesSearch = search.isBlank() ||
            entry.title.contains(search, ignoreCase = true) ||
            plain.contains(search, ignoreCase = true) ||
            entry.category.contains(search, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Clipboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(
                "Encrypted with Android Keystore AES-256-GCM. Pinned clips survive history cleanup.",
                color = MonoMuted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newClip,
                    onValueChange = { newClip = it },
                    placeholder = { Text("Add snippet…") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                Button(
                    onClick = {
                        val txt = newClip.trim()
                        if (txt.isNotEmpty()) {
                            val targetFolder = activeFilter.takeIf { it.startsWith("fld_") }
                            scope.launch(Dispatchers.IO) {
                                app.clipboardRepository.saveTextClip(
                                    text = txt,
                                    folderId = targetFolder,
                                    encrypt = settings.encryptClipboard,
                                    expiryHours = settings.clipboardExpiryHours,
                                )
                                app.clipboardRepository.enforceHistoryLimit(settings.clipboardHistoryLimit)
                            }
                            newClip = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                ) {
                    Text("Save")
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Import image") }
                OutlinedButton(onClick = { showNewFolderDialog = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Folder")
                }
                OutlinedButton(onClick = { showClearConfirm = true }) { Text("Clear") }
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChipButton("All", activeFilter == "all") { activeFilter = "all" }
                FilterChipButton("Pinned", activeFilter == "pinned") { activeFilter = "pinned" }
                FilterChipButton("Favorites", activeFilter == "fav") { activeFilter = "fav" }
                FilterChipButton("Images", activeFilter == "images") { activeFilter = "images" }
                folders.forEach { folder ->
                    FilterChipButton(folder.name, activeFilter == folder.id) { activeFilter = folder.id }
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search clips (including encrypted)…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        if (filtered.isEmpty()) {
            item {
                Text(
                    "No clips match this filter.",
                    color = MonoDim,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        items(filtered, key = { it.id }) { entry ->
            val folderName = folders.firstOrNull { it.id == entry.folderId }?.name
            val thumbBitmap = remember(entry.localImagePath) {
                entry.localImagePath?.let { decodeSampledBitmap(it, 180) }
            }
            val pinIdx = if (entry.pinned) pinnedIds.indexOf(entry.id) else -1
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MonoBorder, RoundedCornerShape(10.dp))
                    .background(MonoSurface, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (entry.kind == "image" && thumbBitmap != null) {
                        Image(
                            bitmap = thumbBitmap.asImageBitmap(),
                            contentDescription = entry.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, MonoBorder, RoundedCornerShape(6.dp))
                                .clickable { previewImageEntry = entry },
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${if (entry.pinned) "Pinned · " else ""}${entry.title}",
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            buildString {
                                if (entry.kind == "image") {
                                    append(entry.imageMime ?: "Image")
                                } else if (entry.ciphertextB64 != null) {
                                    append("${entry.category} · Encrypted with Keystore")
                                } else {
                                    append(entry.plainPreview.orEmpty())
                                }
                                if (folderName != null) append(" · $folderName")
                            },
                            color = MonoMuted,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (entry.pinned && pinIdx >= 0) {
                        if (pinIdx > 0) {
                            IconButton(onClick = {
                                scope.launch(Dispatchers.IO) { app.clipboardRepository.movePinOrder(clips, entry.id, -1) }
                            }) { Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move pin up", modifier = Modifier.size(18.dp)) }
                        }
                        if (pinIdx < pinnedIds.lastIndex) {
                            IconButton(onClick = {
                                scope.launch(Dispatchers.IO) { app.clipboardRepository.movePinOrder(clips, entry.id, 1) }
                            }) { Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move pin down", modifier = Modifier.size(18.dp)) }
                        }
                    }
                    if (entry.kind == "text") {
                        IconButton(onClick = {
                            val plain = app.clipboardRepository.readPlainText(entry)
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText(entry.title, plain))
                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                        }) { Icon(Icons.Outlined.ContentPaste, contentDescription = "Copy", modifier = Modifier.size(18.dp)) }
                    }
                    IconButton(onClick = {
                        scope.launch(Dispatchers.IO) { app.clipboardRepository.toggleFavorite(entry) }
                    }) {
                        Icon(
                            if (entry.favorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorite",
                            tint = if (entry.favorite) MonoText else MonoDim,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = { editingEntry = entry }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = {
                        scope.launch(Dispatchers.IO) {
                            app.clipboardRepository.togglePin(entry, settings.clipboardExpiryHours)
                        }
                    }) {
                        Icon(
                            Icons.Outlined.PushPin,
                            contentDescription = "Pin",
                            tint = if (entry.pinned) MonoText else MonoDim,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = {
                        scope.launch(Dispatchers.IO) { app.clipboardRepository.deleteEntry(entry) }
                    }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp)) }
                }
            }
        }
        if (activeFilter.startsWith("fld_")) {
            item {
                val activeFolder = folders.firstOrNull { it.id == activeFilter }
                if (activeFolder != null) {
                    TextButton(
                        onClick = {
                            scope.launch(Dispatchers.IO) { app.clipboardRepository.deleteFolder(activeFolder.id) }
                            activeFilter = "all"
                        },
                    ) {
                        Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Delete folder \"${activeFolder.name}\" (keeps clips)", color = MonoDanger)
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = MonoSurface,
            title = { Text("Clear clipboard history?") },
            text = { Text("Unpinned clips and screenshots will be deleted. Pinned items will be preserved.") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch(Dispatchers.IO) { app.clipboardRepository.clearHistoryPreservePins() }
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            containerColor = MonoSurface,
            title = { Text("New clipboard folder") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    placeholder = { Text("Work, Addresses, Replies…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = newFolderName.trim()
                        if (name.isNotEmpty()) {
                            scope.launch(Dispatchers.IO) { app.clipboardRepository.createFolder(name) }
                        }
                        newFolderName = ""
                        showNewFolderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            },
        )
    }

    editingEntry?.let { entry ->
        var editTitle by remember(entry.id) { mutableStateOf(entry.title) }
        var editText by remember(entry.id) {
            mutableStateOf(if (entry.kind == "text") app.clipboardRepository.readPlainText(entry) else "")
        }
        var editFolderId by remember(entry.id) { mutableStateOf(entry.folderId) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            containerColor = MonoSurface,
            title = { Text("Edit clip") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (entry.kind == "text") {
                        OutlinedTextField(
                            value = editText,
                            onValueChange = { editText = it },
                            label = { Text("Content") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (folders.isNotEmpty()) {
                        Text("Folder", style = MaterialTheme.typography.bodySmall, color = MonoMuted)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilterChipButton("None", editFolderId == null) { editFolderId = null }
                            folders.forEach { fld ->
                                FilterChipButton(fld.name, editFolderId == fld.id) { editFolderId = fld.id }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            app.clipboardRepository.updateClip(
                                entry = entry,
                                newTitle = editTitle,
                                newText = if (entry.kind == "text") editText else null,
                                newFolderId = editFolderId,
                                encrypt = settings.encryptClipboard,
                            )
                        }
                        editingEntry = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) { Text("Cancel") }
            },
        )
    }

    previewImageEntry?.let { entry ->
        val fullBitmap = remember(entry.localImagePath) {
            entry.localImagePath?.let { decodeSampledBitmap(it, 1080) }
        }
        Dialog(onDismissRequest = { previewImageEntry = null }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MonoSurface)
                    .border(1.dp, MonoBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(entry.title, fontWeight = FontWeight.SemiBold)
                if (fullBitmap != null) {
                    Image(
                        bitmap = fullBitmap.asImageBitmap(),
                        contentDescription = entry.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(fullBitmap.width.toFloat() / fullBitmap.height.toFloat().coerceAtLeast(1f))
                            .clip(RoundedCornerShape(8.dp)),
                    )
                } else {
                    Text("Image file missing or unreadable.", color = MonoMuted)
                }
                Text(
                    "Stored locally in app-private storage. Tap inside the Kora Keys clipboard drawer to insert into compatible apps.",
                    color = MonoMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedButton(
                    onClick = { previewImageEntry = null },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Close") }
            }
        }
    }
}

@Composable
private fun FilterChipButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MonoText else MonoSurface
    val fg = if (selected) MonoBg else Color(0xFFD4D4D8)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, if (selected) MonoText else MonoBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(label, color = fg, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MonoSurface)
            .border(1.dp, MonoBorder, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SettingsScreen(
    app: KoraApplication,
    settings: KoraSettings,
    shortcuts: List<ShortcutEntity>,
    dictWords: List<DictionaryWordEntity>,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var trigger by remember { mutableStateOf("") }
    var expansion by remember { mutableStateOf("") }
    var newWord by remember { mutableStateOf("") }
    var showWipeConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Offline-only · Zero network access · Zero telemetry", color = MonoMuted, style = MaterialTheme.typography.bodySmall)
        }
        item {
            SettingsGroup("Typing & Languages") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LanguageId.entries.forEach { lang ->
                        FilterChipButton(lang.displayName, settings.language == lang) {
                            scope.launch { app.settingsStore.setLanguage(lang) }
                        }
                    }
                }
                HorizontalDivider(color = MonoBorder)
                ToggleRow("Number row", settings.showNumberRow) {
                    scope.launch { app.settingsStore.setNumberRow(it) }
                }
                ToggleRow("Auto-capitalization", settings.autoCapitalize) {
                    scope.launch { app.settingsStore.setAutoCapitalize(it) }
                }
                ToggleRow("Offline suggestions", settings.showSuggestions) {
                    scope.launch { app.settingsStore.setSuggestions(it) }
                }
                ToggleRow("Autocorrect on Space", settings.autocorrectEnabled) {
                    scope.launch { app.settingsStore.setAutocorrect(it) }
                }
            }
        }
        item {
            SettingsGroup("Layout Mode") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(KeyboardMode.STANDARD, KeyboardMode.ONE_HAND_LEFT, KeyboardMode.ONE_HAND_RIGHT).forEach { m ->
                        FilterChipButton(m.label, settings.mode == m) {
                            scope.launch { app.settingsStore.setMode(m) }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(KeyboardMode.FLOATING, KeyboardMode.SPLIT, KeyboardMode.COMPACT).forEach { m ->
                        FilterChipButton(m.label, settings.mode == m) {
                            scope.launch { app.settingsStore.setMode(m) }
                        }
                    }
                }
            }
        }
        item {
            SettingsGroup("Sound & Haptics") {
                ToggleRow("Key sound", settings.soundEnabled) {
                    scope.launch { app.settingsStore.setSound(it, settings.soundProfile, settings.soundVolume) }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SoundProfile.entries.forEach { p ->
                        FilterChipButton(p.label, settings.soundProfile == p) {
                            scope.launch { app.settingsStore.setSound(p != SoundProfile.SILENT, p, settings.soundVolume) }
                        }
                    }
                }
                MonoSlider("Sound volume: ${(settings.soundVolume * 100).toInt()}%", settings.soundVolume, 0f..1f) { v ->
                    scope.launch { app.settingsStore.setSound(settings.soundEnabled, settings.soundProfile, v) }
                }
                ToggleRow("Haptic vibration", settings.hapticEnabled) {
                    scope.launch { app.settingsStore.setHaptic(it, settings.hapticIntensity) }
                }
                MonoSlider("Haptic intensity: ${(settings.hapticIntensity * 100).toInt()}%", settings.hapticIntensity, 0.15f..1f) { h ->
                    scope.launch { app.settingsStore.setHaptic(settings.hapticEnabled, h) }
                }
            }
        }
        item {
            SettingsGroup("Clipboard & Privacy") {
                ToggleRow("Incognito mode", settings.incognitoMode) {
                    scope.launch { app.settingsStore.setIncognito(it) }
                }
                ToggleRow("Encrypt clipboard with Keystore", settings.encryptClipboard) {
                    scope.launch { app.settingsStore.setClipboardPolicy(settings.clipboardExpiryHours, settings.clipboardHistoryLimit, it) }
                }
                Text("Auto-expire unpinned clips", style = MaterialTheme.typography.bodySmall, color = MonoMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "1 hour", 24 to "24 hours", 168 to "7 days", 0 to "Manual").forEach { (hours, label) ->
                        FilterChipButton(label, settings.clipboardExpiryHours == hours) {
                            scope.launch {
                                app.settingsStore.setClipboardPolicy(hours, settings.clipboardHistoryLimit, settings.encryptClipboard)
                                app.clipboardRepository.cleanupExpired()
                            }
                        }
                    }
                }
                Text("History limit (unpinned)", style = MaterialTheme.typography.bodySmall, color = MonoMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(20, 60, 100, 200).forEach { limit ->
                        FilterChipButton("$limit", settings.clipboardHistoryLimit == limit) {
                            scope.launch {
                                app.settingsStore.setClipboardPolicy(settings.clipboardExpiryHours, limit, settings.encryptClipboard)
                                app.clipboardRepository.enforceHistoryLimit(limit)
                            }
                        }
                    }
                }
            }
        }
        item {
            SettingsGroup("Text Shortcuts (${shortcuts.size})") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = trigger,
                        onValueChange = { trigger = it },
                        placeholder = { Text(";;sig") },
                        modifier = Modifier.weight(0.4f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = expansion,
                        onValueChange = { expansion = it },
                        placeholder = { Text("Full text") },
                        modifier = Modifier.weight(0.6f),
                        singleLine = true,
                    )
                }
                Button(
                    onClick = {
                        if (trigger.isNotBlank() && expansion.isNotBlank()) {
                            scope.launch(Dispatchers.IO) {
                                app.database.shortcutDao().upsert(
                                    ShortcutEntity(
                                        id = "sc_${UUID.randomUUID()}",
                                        trigger = trigger.trim(),
                                        expansion = expansion,
                                        folder = "General",
                                    ),
                                )
                            }
                            trigger = ""
                            expansion = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                ) { Text("Add shortcut") }
                shortcuts.forEach { sc ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sc.trigger, fontWeight = FontWeight.Medium)
                            Text(sc.expansion, color = MonoMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = {
                            scope.launch(Dispatchers.IO) { app.database.shortcutDao().deleteById(sc.id) }
                        }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete shortcut") }
                    }
                }
            }
        }
        item {
            SettingsGroup("Personal Dictionary (${dictWords.size})") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newWord,
                        onValueChange = { newWord = it },
                        placeholder = { Text("Add local word") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    Button(
                        onClick = {
                            val w = newWord.trim()
                            if (w.isNotEmpty()) {
                                scope.launch(Dispatchers.IO) {
                                    app.database.dictionaryDao().insert(
                                        DictionaryWordEntity(w, settings.language.localeTag, System.currentTimeMillis())
                                    )
                                }
                                newWord = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MonoText, contentColor = MonoBg),
                    ) { Text("Add") }
                }
                dictWords.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${entry.word}  ·  ${entry.languageTag}", style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = {
                            scope.launch(Dispatchers.IO) { app.database.dictionaryDao().delete(entry.word) }
                        }) { Icon(Icons.Outlined.Delete, contentDescription = "Remove word") }
                    }
                }
            }
        }
        item {
            SettingsGroup("Local Data") {
                OutlinedButton(
                    onClick = {
                        EmojiHistoryStore(context).clearHistory()
                        Toast.makeText(context, "Emoji history cleared", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Clear emoji history") }
                OutlinedButton(
                    onClick = { showWipeConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Delete all local data", color = MonoDanger)
                }
                Text(
                    "Package: ${context.packageName}",
                    color = MonoDim,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            containerColor = MonoSurface,
            title = { Text("Delete all local data?") },
            text = { Text("This permanently erases all clipboard clips, imported images, folders, shortcuts, personal dictionary words, emoji history, custom photos, and settings.") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            app.clipboardRepository.wipeAllData()
                            app.settingsStore.clearAll()
                            EmojiHistoryStore(context).clearHistory()
                        }
                        showWipeConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MonoDanger, contentColor = MonoBg),
                ) { Text("Delete everything") }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MonoBg,
                checkedTrackColor = MonoText,
                uncheckedThumbColor = MonoMuted,
                uncheckedTrackColor = MonoSurfaceAlt,
                uncheckedBorderColor = MonoBorder,
            ),
        )
    }
}
