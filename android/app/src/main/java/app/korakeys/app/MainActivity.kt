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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.korakeys.KoraApplication
import app.korakeys.clipboard.ClipboardEntity
import app.korakeys.clipboard.DictionaryWordEntity
import app.korakeys.clipboard.FolderEntity
import app.korakeys.clipboard.ShortcutEntity
import app.korakeys.engine.KeyboardMode
import app.korakeys.engine.LanguageId
import app.korakeys.engine.SoundProfile
import app.korakeys.settings.KoraSettings
import app.korakeys.themes.PresetThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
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
    val folders by app.clipboardRepository.observeFolders().collectAsState(initial = emptyList())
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
private fun ColorSwatchRow(
    label: String,
    selectedColor: Int?,
    swatches: List<Int>,
    onPick: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            swatches.forEach { argb ->
                val isSelected = selectedColor == argb
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFFF4F4F5) else Color(0xFF3F3F46),
                            shape = CircleShape,
                        )
                        .clickable { onPick(argb) },
                )
            }
        }
    }
}

@Composable
private fun ThemesScreen(app: KoraApplication, settings: KoraSettings) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val resolvedTheme = settings.resolveTheme()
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

    val boardSwatches = listOf(
        0xFF000000.toInt(), 0xFF111113.toInt(), 0xFF18181B.toInt(),
        0xFF27272A.toInt(), 0xFFD4D6DA.toInt(), 0xFFEAEAE7.toInt(),
        0xFFE9E5DD.toInt(), 0xFF101820.toInt(),
    )
    val keySwatches = listOf(
        0xFF0A0A0A.toInt(), 0xFF141416.toInt(), 0xFF232327.toInt(),
        0xFF323238.toInt(), 0xFFEFF0F2.toInt(), 0xFFFFFFFF.toInt(),
        0xFFFAF8F4.toInt(), 0xFF1E293B.toInt(),
    )
    val accentSwatches = listOf(
        0xFFFFFFFF.toInt(), 0xFFF4F4F5.toInt(), 0xFFD4D4D8.toInt(),
        0xFF111113.toInt(), 0xFF27272A.toInt(), 0xFF2563EB.toInt(),
        0xFF059669.toInt(), 0xFFD97706.toInt(),
    )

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
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Custom colors", fontWeight = FontWeight.Medium)
                if (settings.customBoardBg != null || settings.customKeyBg != null || settings.customAccentBg != null) {
                    TextButton(onClick = { scope.launch { app.settingsStore.setCustomColors(null, null, null) } }) {
                        Text("Reset")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            ColorSwatchRow("Board background", resolvedTheme.boardBg, boardSwatches) { color ->
                scope.launch { app.settingsStore.setCustomColors(color, settings.customKeyBg, settings.customAccentBg) }
            }
            Spacer(Modifier.height(8.dp))
            ColorSwatchRow("Key surface", resolvedTheme.keyBg, keySwatches) { color ->
                scope.launch { app.settingsStore.setCustomColors(settings.customBoardBg, color, settings.customAccentBg) }
            }
            Spacer(Modifier.height(8.dp))
            ColorSwatchRow("Accent / Enter / Shift", resolvedTheme.accentBg, accentSwatches) { color ->
                scope.launch { app.settingsStore.setCustomColors(settings.customBoardBg, settings.customKeyBg, color) }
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
                Text("Blur: ${settings.photoBlur.toInt()} px", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = settings.photoBlur,
                    onValueChange = { bl ->
                        scope.launch {
                            app.settingsStore.setPhotoBackground(settings.photoPath, settings.photoZoom, settings.photoBrightness, bl, settings.photoScrimOpacity)
                        }
                    },
                    valueRange = 0f..18f,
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
            Text("Key size & layout geometry", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text("Keyboard height: ${settings.boardHeightDp.toInt()} dp", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.boardHeightDp,
                onValueChange = { h ->
                    scope.launch {
                        app.settingsStore.setGeometry(settings.keyRadiusDp, h, settings.fontSizeSp, settings.keyOpacity, settings.keyGapXDp, settings.keyGapYDp)
                    }
                },
                valueRange = 220f..330f,
            )
            Text("Key label size: ${settings.fontSizeSp.toInt()} sp", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.fontSizeSp,
                onValueChange = { fs ->
                    scope.launch {
                        app.settingsStore.setGeometry(settings.keyRadiusDp, settings.boardHeightDp, fs, settings.keyOpacity, settings.keyGapXDp, settings.keyGapYDp)
                    }
                },
                valueRange = 13f..22f,
            )
            Text("Key corner radius: ${settings.keyRadiusDp.toInt()} dp", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.keyRadiusDp,
                onValueChange = { r ->
                    scope.launch {
                        app.settingsStore.setGeometry(r, settings.boardHeightDp, settings.fontSizeSp, settings.keyOpacity, settings.keyGapXDp, settings.keyGapYDp)
                    }
                },
                valueRange = 0f..16f,
            )
            Text("Horizontal key gap: ${settings.keyGapXDp.toInt()} dp", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.keyGapXDp,
                onValueChange = { gx ->
                    scope.launch {
                        app.settingsStore.setGeometry(settings.keyRadiusDp, settings.boardHeightDp, settings.fontSizeSp, settings.keyOpacity, gx, settings.keyGapYDp)
                    }
                },
                valueRange = 2f..10f,
            )
            Text("Vertical key gap: ${settings.keyGapYDp.toInt()} dp", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.keyGapYDp,
                onValueChange = { gy ->
                    scope.launch {
                        app.settingsStore.setGeometry(settings.keyRadiusDp, settings.boardHeightDp, settings.fontSizeSp, settings.keyOpacity, settings.keyGapXDp, gy)
                    }
                },
                valueRange = 3f..12f,
            )
            Text("Key opacity: ${(settings.keyOpacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.keyOpacity,
                onValueChange = { o ->
                    scope.launch {
                        app.settingsStore.setGeometry(settings.keyRadiusDp, settings.boardHeightDp, settings.fontSizeSp, o, settings.keyGapXDp, settings.keyGapYDp)
                    }
                },
                valueRange = 0.4f..1f,
            )
            Spacer(Modifier.height(4.dp))
            Text("Package: ${context.packageName}", color = Color(0xFF52525B), style = MaterialTheme.typography.labelSmall)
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
    var activeFilter by remember { mutableStateOf("all") } // "all" | "pinned" | "images" | folderId
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var editingEntry by remember { mutableStateOf<ClipboardEntity?>(null) }
    var previewImageEntry by remember { mutableStateOf<ClipboardEntity?>(null) }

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

    val filtered = clips.filter { entry ->
        val matchesFilter = when (activeFilter) {
            "all" -> true
            "pinned" -> entry.pinned
            "images" -> entry.kind == "image"
            else -> entry.folderId == activeFilter
        }
        val matchesSearch = search.isBlank() ||
            entry.title.contains(search, ignoreCase = true) ||
            entry.plainPreview.orEmpty().contains(search, ignoreCase = true) ||
            entry.category.contains(search, ignoreCase = true)
        matchesFilter && matchesSearch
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
                    Text("Import image")
                }
                OutlinedButton(
                    onClick = { showNewFolderDialog = true },
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Folder")
                }
                OutlinedButton(
                    onClick = { scope.launch(Dispatchers.IO) { app.clipboardRepository.clearHistoryPreservePins() } },
                ) {
                    Text("Clear")
                }
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChipButton("All", activeFilter == "all") { activeFilter = "all" }
                FilterChipButton("Pinned", activeFilter == "pinned") { activeFilter = "pinned" }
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
                placeholder = { Text("Search clips…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        if (filtered.isEmpty()) {
            item {
                Text(
                    "No clips match this filter.",
                    color = Color(0xFF71717A),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        items(filtered, key = { it.id }) { entry ->
            val folderName = folders.firstOrNull { it.id == entry.folderId }?.name
            val thumbBitmap = remember(entry.localImagePath) {
                entry.localImagePath?.let { decodeSampledBitmap(it, 180) }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF27272B), RoundedCornerShape(8.dp))
                    .background(Color(0xFF141416), RoundedCornerShape(8.dp))
                    .padding(12.dp),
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
                            .border(1.dp, Color(0xFF27272B), RoundedCornerShape(6.dp))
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
                            if (folderName != null) {
                                append(" · $folderName")
                            }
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
                IconButton(onClick = { editingEntry = entry }) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit")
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
        if (activeFilter.startsWith("fld_")) {
            item {
                val activeFolder = folders.firstOrNull { it.id == activeFilter }
                if (activeFolder != null) {
                    TextButton(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                app.clipboardRepository.deleteFolder(activeFolder.id)
                            }
                            activeFilter = "all"
                        },
                    ) {
                        Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Delete folder \"${activeFolder.name}\" (keeps clips)", color = Color(0xFFF87171))
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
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
                Button(onClick = {
                    val name = newFolderName.trim()
                    if (name.isNotEmpty()) {
                        scope.launch(Dispatchers.IO) { app.clipboardRepository.createFolder(name) }
                    }
                    newFolderName = ""
                    showNewFolderDialog = false
                }) { Text("Create") }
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
                        Text("Folder", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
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
                Button(onClick = {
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
                }) { Text("Save") }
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
                    .background(Color(0xFF141416))
                    .border(1.dp, Color(0xFF27272B), RoundedCornerShape(12.dp))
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
                    Text("Image file missing or unreadable.", color = Color(0xFFA1A1AA))
                }
                Text(
                    "Stored locally in app-private storage. Tap this clip inside the Kora Keys drawer to insert into compatible apps.",
                    color = Color(0xFFA1A1AA),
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
    val bg = if (selected) Color(0xFFF4F4F5) else Color(0xFF141416)
    val fg = if (selected) Color(0xFF0C0C0E) else Color(0xFFD4D4D8)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, if (selected) Color(0xFFF4F4F5) else Color(0xFF27272B), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(label, color = fg, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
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
            Spacer(Modifier.height(6.dp))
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
        }
        item {
            Text("Keyboard mode", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Spacer(Modifier.height(6.dp))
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
            Spacer(Modifier.height(6.dp))
            Text("Sound volume: ${(settings.soundVolume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.soundVolume,
                onValueChange = { v ->
                    scope.launch { app.settingsStore.setSound(settings.soundEnabled, settings.soundProfile, v) }
                },
                valueRange = 0f..1f,
            )
            Text("Haptic intensity: ${(settings.hapticIntensity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.hapticIntensity,
                onValueChange = { h ->
                    scope.launch { app.settingsStore.setHaptic(settings.hapticEnabled, h) }
                },
                valueRange = 0.15f..1f,
            )
        }
        item {
            HorizontalDivider(color = Color(0xFF27272B))
            Spacer(Modifier.height(6.dp))
            Text("Automatic clipboard cleanup", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Text("Auto-expire unpinned clips", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
            Spacer(Modifier.height(6.dp))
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
            Spacer(Modifier.height(8.dp))
            Text("History limit (unpinned)", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
            Spacer(Modifier.height(6.dp))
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
        items(dictWords, key = { it.word }) { entry ->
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
