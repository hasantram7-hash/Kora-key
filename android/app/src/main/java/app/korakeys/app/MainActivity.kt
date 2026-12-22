package app.korakeys.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import app.korakeys.KoraApplication
import app.korakeys.clipboard.ClipboardEntity
import app.korakeys.clipboard.DictionaryWordEntity
import app.korakeys.clipboard.ShortcutEntity
import app.korakeys.engine.KeyboardMode
import app.korakeys.engine.LanguageId
import app.korakeys.engine.SoundProfile
import app.korakeys.settings.KoraSettings
import app.korakeys.themes.PresetThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as KoraApplication
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF0C0C0E),
                    surface = Color(0xFF141416),
                    primary = Color(0xFFF4F4F5),
                    onPrimary = Color(0xFF0C0C0E),
                    onBackground = Color(0xFFF4F4F5),
                    onSurface = Color(0xFFF4F4F5),
                ),
            ) {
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
    val shortcuts by app.clipboardRepository.observeShortcuts().collectAsState(initial = emptyList())
    val dictWords by app.clipboardRepository.observeDictionary().collectAsState(initial = emptyList())

    Scaffold(
        containerColor = Color(0xFF0C0C0E),
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF141416)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Outlined.Keyboard, contentDescription = "Setup") },
                    label = { Text("Setup") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Outlined.Palette, contentDescription = "Themes") },
                    label = { Text("Themes") },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Outlined.ContentPaste, contentDescription = "Clipboard") },
                    label = { Text("Clipboard") },
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> SetupScreen()
                1 -> ThemesScreen(app, settings)
                2 -> ClipboardScreen(app, settings, clips)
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

@Composable
private fun SetupScreen() {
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
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Kora Keys", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Offline-first Android keyboard. Zero Firebase, zero INTERNET permission, zero telemetry.",
                color = Color(0xFFA1A1AA),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = if (enabled) Color(0xFFF4F4F5) else Color(0xFF52525B),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("1. Enable in Android Settings", fontWeight = FontWeight.Medium)
                    Text(
                        if (enabled) "Enabled in Languages & input" else "Tap to enable Kora Keys",
                        color = Color(0xFFA1A1AA),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4F4F5), contentColor = Color(0xFF0C0C0E)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (enabled) "Open Keyboard Settings" else "Enable Kora Keys")
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = if (isDefault) Color(0xFFF4F4F5) else Color(0xFF52525B),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("2. Set as default keyboard", fontWeight = FontWeight.Medium)
                    Text(
                        if (isDefault) "Currently selected as default IME" else "Select Kora Keys from the system picker",
                        color = Color(0xFFA1A1AA),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Choose Input Method")
            }
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
            Spacer(Modifier.height(12.dp))
            Text("3. Test typing right here", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = testText,
                onValueChange = { testText = it },
                placeholder = { Text("Tap here after enabling Kora Keys…") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Privacy note: Any Android keyboard receives text events from the focused app while active. Kora Keys requests no network permission and never saves or learns from password fields.",
                color = Color(0xFFA1A1AA),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ThemesScreen(app: KoraApplication, settings: KoraSettings) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val savedPath = app.clipboardRepository.copyPhotoBackgroundFromUri(uri)
                if (savedPath != null) {
                    app.settingsStore.setPhotoBackground(
                        path = savedPath,
                        zoom = settings.photoZoom,
                        brightness = settings.photoBrightness,
                        blur = settings.photoBlur,
                        scrimOpacity = settings.photoScrimOpacity,
                    )
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Themes & photo background", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("All changes apply immediately to the live system keyboard.", color = Color(0xFFA1A1AA), style = MaterialTheme.typography.bodySmall)
        }
        items(PresetThemes.all) { theme ->
            val selected = settings.themeId == theme.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, if (selected) Color(0xFFF4F4F5) else Color(0xFF27272B), RoundedCornerShape(10.dp))
                    .background(Color(0xFF141416))
                    .clickable { scope.launch { app.settingsStore.setTheme(theme.id) } }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp, 28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(theme.boardBg))
                            .border(1.dp, Color(theme.keyBorderColor), RoundedCornerShape(6.dp)),
                    )
                    Text(theme.name, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
                if (selected) Text("Active", color = Color(0xFFA1A1AA), style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
            Spacer(Modifier.height(10.dp))
            Text("Photo background (Android Photo Picker)", fontWeight = FontWeight.Medium)
            Text("No full-gallery permission needed. Photos stay strictly inside app-private storage.", color = Color(0xFFA1A1AA), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4F4F5), contentColor = Color(0xFF0C0C0E)),
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (settings.photoPath != null) "Replace photo" else "Pick photo")
                }
                if (settings.photoPath != null) {
                    OutlinedButton(onClick = { scope.launch { app.settingsStore.setPhotoBackground(null) } }) {
                        Text("Remove")
                    }
                }
            }
            if (settings.photoPath != null) {
                Spacer(Modifier.height(12.dp))
                Text("Zoom: ${"%.2f".format(settings.photoZoom)}x", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = settings.photoZoom,
                    onValueChange = { z ->
                        scope.launch {
                            app.settingsStore.setPhotoBackground(settings.photoPath, z, settings.photoBrightness, settings.photoBlur, settings.photoScrimOpacity)
                        }
                    },
                    valueRange = 1f..2.2f,
                )
                Text("Brightness: ${(settings.photoBrightness * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = settings.photoBrightness,
                    onValueChange = { b ->
                        scope.launch {
                            app.settingsStore.setPhotoBackground(settings.photoPath, settings.photoZoom, b, settings.photoBlur, settings.photoScrimOpacity)
                        }
                    },
                    valueRange = 0.35f..1.4f,
                )
                Text("Background dim: ${(settings.photoScrimOpacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = settings.photoScrimOpacity,
                    onValueChange = { s ->
                        scope.launch {
                            app.settingsStore.setPhotoBackground(settings.photoPath, settings.photoZoom, settings.photoBrightness, settings.photoBlur, s)
                        }
                    },
                    valueRange = 0f..0.85f,
                )
            }
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
            Spacer(Modifier.height(10.dp))
            Text("Key radius: ${settings.keyRadiusDp.toInt()} dp", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.keyRadiusDp,
                onValueChange = { r ->
                    scope.launch { app.settingsStore.setGeometry(r, settings.boardHeightDp, settings.fontSizeSp, settings.keyOpacity) }
                },
                valueRange = 0f..16f,
            )
            Text("Keyboard height: ${settings.boardHeightDp.toInt()} dp", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.boardHeightDp,
                onValueChange = { h ->
                    scope.launch { app.settingsStore.setGeometry(settings.keyRadiusDp, h, settings.fontSizeSp, settings.keyOpacity) }
                },
                valueRange = 220f..330f,
            )
            Text("Key opacity: ${(settings.keyOpacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.keyOpacity,
                onValueChange = { o ->
                    scope.launch { app.settingsStore.setGeometry(settings.keyRadiusDp, settings.boardHeightDp, settings.fontSizeSp, o) }
                },
                valueRange = 0.4f..1f,
            )
            Spacer(Modifier.height(4.dp))
            Text("Context: ${context.packageName}", color = Color(0xFF52525B), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ClipboardScreen(
    app: KoraApplication,
    settings: KoraSettings,
    clips: List<ClipboardEntity>,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var newClip by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }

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
            }
        }
    }

    val filtered = clips.filter {
        search.isBlank() || it.title.contains(search, ignoreCase = true) ||
            it.plainPreview.orEmpty().contains(search, ignoreCase = true)
    }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Clipboard vault", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(
                "Encrypted at rest with Android Keystore AES-256-GCM. Pinned clips survive history cleanup.",
                color = Color(0xFFA1A1AA),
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
                            scope.launch(Dispatchers.IO) {
                                app.clipboardRepository.saveTextClip(
                                    text = txt,
                                    encrypt = settings.encryptClipboard,
                                    expiryHours = settings.clipboardExpiryHours,
                                )
                            }
                            newClip = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4F4F5), contentColor = Color(0xFF0C0C0E)),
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
                ) {
                    Text("Import screenshot")
                }
                OutlinedButton(
                    onClick = { scope.launch(Dispatchers.IO) { app.clipboardRepository.clearHistoryPreservePins() } },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Clear history")
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search clips…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        items(filtered, key = { it.id }) { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF27272B), RoundedCornerShape(8.dp))
                    .background(Color(0xFF141416), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${if (entry.pinned) "Pinned · " else ""}${entry.title}",
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        if (entry.kind == "image") {
                            "Image · ${entry.imageMime ?: "local"}"
                        } else if (entry.ciphertextB64 != null) {
                            "${entry.category} · Encrypted with Keystore"
                        } else {
                            entry.plainPreview.orEmpty()
                        },
                        color = Color(0xFFA1A1AA),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                    )
                }
                if (entry.kind == "text") {
                    IconButton(onClick = {
                        val plain = app.clipboardRepository.readPlainText(entry)
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(entry.title, plain))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Outlined.ContentPaste, contentDescription = "Copy")
                    }
                }
                IconButton(onClick = {
                    scope.launch(Dispatchers.IO) {
                        app.clipboardRepository.togglePin(entry, settings.clipboardExpiryHours)
                    }
                }) {
                    Icon(
                        Icons.Outlined.PushPin,
                        contentDescription = "Pin",
                        tint = if (entry.pinned) Color(0xFFF4F4F5) else Color(0xFF52525B),
                    )
                }
                IconButton(onClick = {
                    scope.launch(Dispatchers.IO) { app.clipboardRepository.deleteEntry(entry) }
                }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                }
            }
        }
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
    var trigger by remember { mutableStateOf("") }
    var expansion by remember { mutableStateOf("") }
    var newWord by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Settings & privacy", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        }
        item {
            Text("Language", fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LanguageId.entries.forEach { lang ->
                    val selected = settings.language == lang
                    OutlinedButton(onClick = { scope.launch { app.settingsStore.setLanguage(lang) } }) {
                        Text(if (selected) "● ${lang.displayName}" else lang.displayName)
                    }
                }
            }
        }
        item {
            Text("Keyboard mode", fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(KeyboardMode.STANDARD, KeyboardMode.ONE_HAND_LEFT, KeyboardMode.SPLIT).forEach { m ->
                    val selected = settings.mode == m
                    OutlinedButton(onClick = { scope.launch { app.settingsStore.setMode(m) } }) {
                        Text(if (selected) "● ${m.label}" else m.label)
                    }
                }
            }
        }
        item {
            ToggleRow("Number row", settings.showNumberRow) {
                scope.launch { app.settingsStore.setNumberRow(it) }
            }
            ToggleRow("Auto-capitalization", settings.autoCapitalize) {
                scope.launch { app.settingsStore.setAutoCapitalize(it) }
            }
            ToggleRow("Offline suggestions", settings.showSuggestions) {
                scope.launch { app.settingsStore.setSuggestions(it) }
            }
            ToggleRow("Incognito mode", settings.incognitoMode) {
                scope.launch { app.settingsStore.setIncognito(it) }
            }
            ToggleRow("Key sound", settings.soundEnabled) {
                scope.launch { app.settingsStore.setSound(it, settings.soundProfile, settings.soundVolume) }
            }
            ToggleRow("Haptic vibration", settings.hapticEnabled) {
                scope.launch { app.settingsStore.setHaptic(it, settings.hapticIntensity) }
            }
            ToggleRow("Encrypt clipboard with Keystore", settings.encryptClipboard) {
                scope.launch { app.settingsStore.setClipboardPolicy(settings.clipboardExpiryHours, settings.clipboardHistoryLimit, it) }
            }
        }
        item {
            Text("Sound profile: ${settings.soundProfile.label}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(SoundProfile.SOFT, SoundProfile.MECHANICAL, SoundProfile.SILENT).forEach { p ->
                    OutlinedButton(onClick = {
                        scope.launch { app.settingsStore.setSound(p != SoundProfile.SILENT, p, settings.soundVolume) }
                    }) { Text(p.label) }
                }
            }
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
            Text("Text shortcuts (${shortcuts.size})", fontWeight = FontWeight.Medium)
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
            Spacer(Modifier.height(6.dp))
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4F4F5), contentColor = Color(0xFF0C0C0E)),
            ) { Text("Add shortcut") }
        }
        items(shortcuts, key = { it.id }) { sc ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(sc.trigger, fontWeight = FontWeight.Medium)
                    Text(sc.expansion, color = Color(0xFFA1A1AA), style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = {
                    scope.launch(Dispatchers.IO) { app.database.shortcutDao().deleteById(sc.id) }
                }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete shortcut") }
            }
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
            Text("Personal dictionary (${dictWords.size})", fontWeight = FontWeight.Medium)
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4F4F5), contentColor = Color(0xFF0C0C0E)),
                ) { Text("Add") }
            }
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        app.clipboardRepository.wipeAllData()
                        app.settingsStore.clearAll()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Delete all local data", color = Color(0xFFF87171))
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
