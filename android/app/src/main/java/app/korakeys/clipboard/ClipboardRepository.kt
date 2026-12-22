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
        val nextPinOrder = if (pinned) {
            val currentMax = db.clipboardDao().getRecent(200).filter { it.pinned }.maxOfOrNull { it.pinOrder } ?: -1
            currentMax + 1
        } else {
            0
        }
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
            pinOrder = nextPinOrder,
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

    fun copyPhotoBackgroundFromUri(uri: Uri, currentActivePath: String? = null): String? = runCatching {
        val dest = File(backgroundsDir, "bg_active_${System.currentTimeMillis()}.jpg")
        val prevBackup = currentActivePath
            ?.takeIf { it.isNotBlank() }
            ?.let { File(it) }
            ?.takeIf { it.exists() }
        // Keep only the new active photo and one previous backup so Restore works offline
        context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        backgroundsDir.listFiles()?.forEach { file ->
            if (file.absolutePath != dest.absolutePath && file.absolutePath != prevBackup?.absolutePath) {
                runCatching { file.delete() }
            }
        }
        dest.absolutePath
    }.getOrNull()

    suspend fun togglePin(entry: ClipboardEntity, expiryHours: Int) {
        val nextPinned = !entry.pinned
        val nextExpiry = if (nextPinned || expiryHours <= 0) {
            null
        } else {
            System.currentTimeMillis() + expiryHours * 3_600_000L
        }
        val nextOrder = if (nextPinned) {
            val currentMax = db.clipboardDao().getRecent(200).filter { it.pinned && it.id != entry.id }.maxOfOrNull { it.pinOrder } ?: -1
            currentMax + 1
        } else {
            0
        }
        db.clipboardDao().setPinned(entry.id, nextPinned, nextOrder, nextExpiry)
    }

    suspend fun toggleFavorite(entry: ClipboardEntity) {
        db.clipboardDao().setFavorite(entry.id, !entry.favorite)
    }

    suspend fun movePinOrder(entries: List<ClipboardEntity>, entryId: String, direction: Int) {
        val pinned = entries.filter { it.pinned }
            .sortedWith(compareBy<ClipboardEntity> { it.pinOrder }.thenByDescending { it.createdAt })
            .toMutableList()
        val idx = pinned.indexOfFirst { it.id == entryId }
        if (idx < 0) return
        val target = idx + direction
        if (target !in pinned.indices) return
        val moved = pinned.removeAt(idx)
        pinned.add(target, moved)
        pinned.forEachIndexed { order, item ->
            db.clipboardDao().setPinned(item.id, true, order, item.expiresAt)
        }
    }

    suspend fun createFolder(name: String): FolderEntity? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val folder = FolderEntity(id = "fld_${UUID.randomUUID()}", name = trimmed.take(32))
        db.folderDao().upsert(folder)
        return folder
    }

    suspend fun deleteFolder(folderId: String) {
        db.clipboardDao().clearFolder(folderId)
        db.folderDao().deleteById(folderId)
    }

    suspend fun updateClip(
        entry: ClipboardEntity,
        newTitle: String,
        newText: String?,
        newFolderId: String?,
        encrypt: Boolean,
    ) {
        val resolvedTitle = newTitle.trim().ifEmpty { entry.title }
        if (entry.kind == "image" || newText == null) {
            db.clipboardDao().upsert(
                entry.copy(title = resolvedTitle, folderId = newFolderId)
            )
            return
        }
        val trimmedText = newText.trim()
        if (trimmedText.isEmpty()) {
            db.clipboardDao().upsert(
                entry.copy(title = resolvedTitle, folderId = newFolderId)
            )
            return
        }
        val encrypted = if (encrypt) runCatching { KeystoreCipher.encrypt(trimmedText) }.getOrNull() else null
        db.clipboardDao().upsert(
            entry.copy(
                title = resolvedTitle,
                plainPreview = if (encrypted == null) trimmedText else null,
                ciphertextB64 = encrypted?.ciphertextB64,
                ivB64 = encrypted?.ivB64,
                category = ClipboardCategoryDetector.detect(trimmedText),
                folderId = newFolderId,
            )
        )
    }

    suspend fun deleteEntry(entry: ClipboardEntity) {
        entry.localImagePath?.let { path -> runCatching { File(path).delete() } }
        db.clipboardDao().deleteById(entry.id)
    }

    suspend fun cleanupExpired() {
        db.clipboardDao().deleteExpired(System.currentTimeMillis())
    }

    suspend fun enforceHistoryLimit(limit: Int) {
        if (limit <= 0) return
        val recent = db.clipboardDao().getRecent(500)
        val unpinned = recent.filter { !it.pinned }
        if (unpinned.size <= limit) return
        val overflow = unpinned.drop(limit)
        overflow.forEach { entry ->
            entry.localImagePath?.let { path -> runCatching { File(path).delete() } }
        }
        db.clipboardDao().deleteByIds(overflow.map { it.id })
    }

    suspend fun clearHistoryPreservePins() {
        val all = db.clipboardDao().getRecent(500)
        all.filter { !it.pinned }
            .forEach { entry ->
                entry.localImagePath?.let { path -> runCatching { File(path).delete() } }
            }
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
