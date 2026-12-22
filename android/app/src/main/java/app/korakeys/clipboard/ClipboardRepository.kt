package app.korakeys.clipboard

import android.content.Context
import android.net.Uri
import app.korakeys.security.KeystoreCipher
import java.io.File
import java.util.UUID

object ClipboardCategoryDetector {
    private val urlRegex = Regex("^(https?://\\S+|www\\.\\S+\\.\\S+)$", RegexOption.IGNORE_CASE)
    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$", RegexOption.IGNORE_CASE)
    private val addressRegex = Regex(
        "\\b\\d{1,5}\\s+[A-Za-z0-9.\\s]+(street|st|avenue|ave|road|rd|boulevard|blvd|lane|ln|drive|dr|marg|chowk|tole)\\b",
        RegexOption.IGNORE_CASE,
    )

    fun detect(text: String): String {
        val trimmed = text.trim()
        return when {
            urlRegex.matches(trimmed) -> "link"
            emailRegex.matches(trimmed) -> "email"
            addressRegex.containsMatchIn(trimmed) -> "address"
            trimmed.length > 90 || trimmed.contains('\n') -> "snippet"
            else -> "text"
        }
    }
}

class ClipboardRepository(
    private val context: Context,
    private val db: KoraDatabase,
) {
    private val imagesDir: File
        get() = File(context.filesDir, "clipboard_images").apply { mkdirs() }

    private val backgroundsDir: File
        get() = File(context.filesDir, "backgrounds").apply { mkdirs() }

    fun observeEntries() = db.clipboardDao().observeAll()
    fun observeFolders() = db.folderDao().observeAll()
    fun observeShortcuts() = db.shortcutDao().observeAll()
    fun observeDictionary() = db.dictionaryDao().observeAll()

    suspend fun saveTextClip(
        text: String,
        title: String? = null,
        folderId: String? = null,
        pinned: Boolean = false,
        encrypt: Boolean = true,
        expiryHours: Int = 24,
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val now = System.currentTimeMillis()
        val encrypted = if (encrypt) runCatching { KeystoreCipher.encrypt(trimmed) }.getOrNull() else null
        val entry = ClipboardEntity(
            id = "clip_${UUID.randomUUID()}",
            kind = "text",
            title = title?.takeIf { it.isNotBlank() } ?: trimmed.take(36),
            plainPreview = if (encrypted == null) trimmed else null,
            ciphertextB64 = encrypted?.ciphertextB64,
            ivB64 = encrypted?.ivB64,
            localImagePath = null,
            imageMime = null,
            category = ClipboardCategoryDetector.detect(trimmed),
            pinned = pinned,
            pinOrder = 0,
            favorite = false,
            folderId = folderId,
            createdAt = now,
            expiresAt = if (pinned || expiryHours <= 0) null else now + expiryHours * 3_600_000L,
        )
        db.clipboardDao().upsert(entry)
    }

    fun readPlainText(entry: ClipboardEntity): String {
        if (!entry.ciphertextB64.isNullOrBlank() && !entry.ivB64.isNullOrBlank()) {
            return KeystoreCipher.decrypt(
                KeystoreCipher.EncryptedPayload(entry.ciphertextB64, entry.ivB64)
            ) ?: ""
        }
        return entry.plainPreview.orEmpty()
    }

    suspend fun importImageFromUri(
        uri: Uri,
        mimeType: String?,
        title: String? = null,
        pinned: Boolean = false,
        expiryHours: Int = 24,
    ): Boolean = runCatching {
        val resolvedMime = mimeType ?: context.contentResolver.getType(uri) ?: "image/png"
        val ext = when (resolvedMime.lowercase()) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            else -> "png"
        }
        val dest = File(imagesDir, "shot_${UUID.randomUUID()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching false

        val now = System.currentTimeMillis()
        db.clipboardDao().upsert(
            ClipboardEntity(
                id = "img_${UUID.randomUUID()}",
                kind = "image",
                title = title?.takeIf { it.isNotBlank() } ?: "Screenshot",
                plainPreview = null,
                ciphertextB64 = null,
                ivB64 = null,
                localImagePath = dest.absolutePath,
                imageMime = resolvedMime,
                category = "image",
                pinned = pinned,
                pinOrder = 0,
                favorite = false,
                folderId = null,
                createdAt = now,
                expiresAt = if (pinned || expiryHours <= 0) null else now + expiryHours * 3_600_000L,
            )
        )
        true
    }.getOrDefault(false)

    fun copyPhotoBackgroundFromUri(uri: Uri): String? = runCatching {
        val dest = File(backgroundsDir, "bg_active_${System.currentTimeMillis()}.jpg")
        // Remove previous background images so storage stays bounded
        backgroundsDir.listFiles()?.forEach { it.delete() }
        context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        dest.absolutePath
    }.getOrNull()

    suspend fun togglePin(entry: ClipboardEntity, expiryHours: Int) {
        val nextPinned = !entry.pinned
        val nextExpiry = if (nextPinned || expiryHours <= 0) {
            null
        } else {
            System.currentTimeMillis() + expiryHours * 3_600_000L
        }
        db.clipboardDao().setPinned(entry.id, nextPinned, if (nextPinned) 0 else entry.pinOrder, nextExpiry)
    }

    suspend fun deleteEntry(entry: ClipboardEntity) {
        entry.localImagePath?.let { path -> runCatching { File(path).delete() } }
        db.clipboardDao().deleteById(entry.id)
    }

    suspend fun cleanupExpired() {
        db.clipboardDao().deleteExpired(System.currentTimeMillis())
    }

    suspend fun clearHistoryPreservePins() {
        val all = db.clipboardDao().getRecent(500)
        all.filter { !it.pinned && it.localImagePath != null }
            .forEach { runCatching { File(it.localImagePath!!).delete() } }
        db.clipboardDao().clearHistoryPreservePins()
    }

    suspend fun wipeAllData() {
        db.clipboardDao().wipeAll()
        db.folderDao().wipeAll()
        db.shortcutDao().wipeAll()
        db.dictionaryDao().wipeAll()
        imagesDir.listFiles()?.forEach { it.delete() }
        backgroundsDir.listFiles()?.forEach { it.delete() }
        KeystoreCipher.wipeKey()
    }
}
