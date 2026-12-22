package app.korakeys.clipboard

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "clipboard_entries")
data class ClipboardEntity(
    @PrimaryKey val id: String,
    val kind: String, // "text" | "image"
    val title: String,
    val plainPreview: String?, // nullable when encrypted-only
    val ciphertextB64: String?,
    val ivB64: String?,
    val localImagePath: String?,
    val imageMime: String?,
    val category: String, // "text" | "link" | "email" | "address" | "snippet" | "image"
    val pinned: Boolean,
    val pinOrder: Int,
    val favorite: Boolean,
    val folderId: String?,
    val createdAt: Long,
    val expiresAt: Long?, // null for pinned entries
)

@Entity(tableName = "clipboard_folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
)

@Entity(tableName = "text_shortcuts")
data class ShortcutEntity(
    @PrimaryKey val id: String,
    val trigger: String,
    val expansion: String,
    val folder: String,
)

@Entity(tableName = "personal_dictionary")
data class DictionaryWordEntity(
    @PrimaryKey val word: String,
    val languageTag: String,
    val addedAt: Long,
)

@Dao
interface ClipboardDao {
    @Query("SELECT * FROM clipboard_entries ORDER BY pinned DESC, pinOrder ASC, createdAt DESC")
    fun observeAll(): Flow<List<ClipboardEntity>>

    @Query("SELECT * FROM clipboard_entries ORDER BY pinned DESC, pinOrder ASC, createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<ClipboardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: ClipboardEntity)

    @Query("UPDATE clipboard_entries SET pinned = :pinned, pinOrder = :pinOrder, expiresAt = :expiresAt WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean, pinOrder: Int, expiresAt: Long?)

    @Query("UPDATE clipboard_entries SET title = :title WHERE id = :id")
    suspend fun rename(id: String, title: String)

    @Query("UPDATE clipboard_entries SET folderId = :folderId WHERE id = :id")
    suspend fun updateFolder(id: String, folderId: String?)

    @Query("UPDATE clipboard_entries SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolder(folderId: String)

    @Query("UPDATE clipboard_entries SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("DELETE FROM clipboard_entries WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM clipboard_entries WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM clipboard_entries WHERE pinned = 0 AND expiresAt IS NOT NULL AND expiresAt < :now")
    suspend fun deleteExpired(now: Long)

    @Query("DELETE FROM clipboard_entries WHERE pinned = 0")
    suspend fun clearHistoryPreservePins()

    @Query("DELETE FROM clipboard_entries")
    suspend fun wipeAll()
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM clipboard_folders ORDER BY name ASC")
    fun observeAll(): Flow<List<FolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(folder: FolderEntity)

    @Query("DELETE FROM clipboard_folders WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM clipboard_folders")
    suspend fun wipeAll()
}

@Dao
interface ShortcutDao {
    @Query("SELECT * FROM text_shortcuts ORDER BY trigger ASC")
    fun observeAll(): Flow<List<ShortcutEntity>>

    @Query("SELECT * FROM text_shortcuts")
    suspend fun getAll(): List<ShortcutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(shortcut: ShortcutEntity)

    @Query("DELETE FROM text_shortcuts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM text_shortcuts")
    suspend fun wipeAll()
}

@Dao
interface DictionaryDao {
    @Query("SELECT * FROM personal_dictionary ORDER BY word ASC")
    fun observeAll(): Flow<List<DictionaryWordEntity>>

    @Query("SELECT word FROM personal_dictionary WHERE languageTag = :lang")
    suspend fun wordsForLanguage(lang: String): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: DictionaryWordEntity)

    @Query("DELETE FROM personal_dictionary WHERE word = :word")
    suspend fun delete(word: String)

    @Query("DELETE FROM personal_dictionary")
    suspend fun wipeAll()
}

@Database(
    entities = [
        ClipboardEntity::class,
        FolderEntity::class,
        ShortcutEntity::class,
        DictionaryWordEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class KoraDatabase : RoomDatabase() {
    abstract fun clipboardDao(): ClipboardDao
    abstract fun folderDao(): FolderDao
    abstract fun shortcutDao(): ShortcutDao
    abstract fun dictionaryDao(): DictionaryDao

    companion object {
        @Volatile
        private var INSTANCE: KoraDatabase? = null

        fun getInstance(context: Context): KoraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KoraDatabase::class.java,
                    "kora_keys_local.db",
                ).build().also { INSTANCE = it }
            }
    }
}
