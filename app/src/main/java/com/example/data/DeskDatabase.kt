package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "fs_entries")
data class FsEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val parentPath: String,
    val name: String,
    val fullPath: String,
    val isDirectory: Boolean,
    val content: String = "",
    val sizeBytes: Long = 0L,
    val modifiedAt: Long = System.currentTimeMillis(),
    val mimeTag: String = "folder",
)

@Entity(tableName = "calc_history")
data class CalcHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val expression: String,
    val result: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface FsDao {
    @Query("SELECT * FROM fs_entries WHERE parentPath = :parentPath ORDER BY isDirectory DESC, name COLLATE NOCASE ASC")
    fun observeChildren(parentPath: String): Flow<List<FsEntryEntity>>

    @Query("SELECT * FROM fs_entries ORDER BY isDirectory DESC, fullPath COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<FsEntryEntity>>

    @Query("SELECT * FROM fs_entries WHERE parentPath = :parentPath ORDER BY isDirectory DESC, name COLLATE NOCASE ASC")
    suspend fun getChildren(parentPath: String): List<FsEntryEntity>

    @Query("SELECT * FROM fs_entries WHERE LOWER(fullPath) = LOWER(:fullPath) LIMIT 1")
    suspend fun findByPath(fullPath: String): FsEntryEntity?

    @Query("SELECT * FROM fs_entries WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): FsEntryEntity?

    @Query("SELECT * FROM fs_entries WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' ORDER BY isDirectory DESC, name COLLATE NOCASE ASC")
    suspend fun search(query: String): List<FsEntryEntity>

    @Query("SELECT COUNT(*) FROM fs_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FsEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<FsEntryEntity>)

    @Update
    suspend fun update(entry: FsEntryEntity)

    @Delete
    suspend fun delete(entry: FsEntryEntity)

    @Query("DELETE FROM fs_entries WHERE LOWER(fullPath) = LOWER(:prefix) OR LOWER(fullPath) LIKE LOWER(:prefix) || '\\%'")
    suspend fun deleteTree(prefix: String)

    @Query("DELETE FROM fs_entries")
    suspend fun clearAll()
}

@Dao
interface CalcHistoryDao {
    @Query("SELECT * FROM calc_history ORDER BY createdAt DESC LIMIT 40")
    fun observeHistory(): Flow<List<CalcHistoryEntity>>

    @Insert
    suspend fun insert(item: CalcHistoryEntity)

    @Query("DELETE FROM calc_history")
    suspend fun clear()
}

@Database(
    entities = [FsEntryEntity::class, CalcHistoryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class DeskDatabase : RoomDatabase() {
    abstract fun fsDao(): FsDao
    abstract fun calcHistoryDao(): CalcHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: DeskDatabase? = null

        fun getInstance(context: Context): DeskDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeskDatabase::class.java,
                    "windesk_workspace.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object DeskPaths {
    const val ROOT = "C:\\"
    const val USER_HOME = "C:\\Users\\Desk"
    const val DESKTOP = "C:\\Users\\Desk\\Desktop"
    const val DOCUMENTS = "C:\\Users\\Desk\\Documents"
    const val DOWNLOADS = "C:\\Users\\Desk\\Downloads"
    const val PICTURES = "C:\\Users\\Desk\\Pictures"
    const val PROJECTS = "C:\\Users\\Desk\\Projects"

    fun normalize(path: String): String {
        val cleaned = path.trim().replace('/', '\\').trimEnd('\\')
        return if (cleaned.equals("C:", ignoreCase = true) || cleaned.isEmpty()) ROOT else cleaned
    }

    fun join(parent: String, name: String): String {
        val p = normalize(parent)
        return if (p == ROOT) "C:\\$name" else "$p\\$name"
    }

    fun parentOf(path: String): String {
        val norm = normalize(path)
        if (norm == ROOT) return ROOT
        val idx = norm.lastIndexOf('\\')
        if (idx <= 2) return ROOT
        return norm.substring(0, idx)
    }

    fun breadcrumbs(path: String): List<Pair<String, String>> {
        val norm = normalize(path)
        val result = mutableListOf<Pair<String, String>>("Local Disk (C:)" to ROOT)
        if (norm == ROOT) return result
        val parts = norm.removePrefix("C:\\").split('\\').filter { it.isNotBlank() }
        var acc = ROOT
        for (part in parts) {
            acc = join(acc, part)
            result.add(part to acc)
        }
        return result
    }

    fun inferMimeTag(name: String, isDir: Boolean): String {
        if (isDir) return "folder"
        return when (name.substringAfterLast('.', "").lowercase()) {
            "txt", "log", "cfg", "ini" -> "text"
            "md" -> "markdown"
            "kt", "java", "py", "js", "ts", "json", "xml", "html", "css", "bat", "sh" -> "code"
            "jpg", "jpeg", "png", "webp" -> "image"
            else -> "file"
        }
    }

    fun seedEntries(now: Long = System.currentTimeMillis()): List<FsEntryEntity> {
        fun dir(parent: String, name: String) = FsEntryEntity(
            parentPath = parent,
            name = name,
            fullPath = join(parent, name),
            isDirectory = true,
            modifiedAt = now,
            mimeTag = "folder",
        )

        fun file(parent: String, name: String, content: String) = FsEntryEntity(
            parentPath = parent,
            name = name,
            fullPath = join(parent, name),
            isDirectory = false,
            content = content,
            sizeBytes = content.toByteArray(Charsets.UTF_8).size.toLong(),
            modifiedAt = now,
            mimeTag = inferMimeTag(name, false),
        )

        val welcome = """
            Welcome to WinDesk!
            ====================
            Your pocket Windows-style computer desktop on Android.

            Quick tips:
            - Tap any desktop icon or taskbar button to launch a window.
            - Tap the Keyboard icon on the taskbar to toggle the full PC Keyboard.
            - Use Ctrl+S in Notepad to save files directly to C:\Users\Desk\.
            - Open Command Prompt (CMD) and try: help, dir, systeminfo, beep, tree.
            - Check Task Manager for live Android RAM, Storage, Battery, and Uptime.
        """.trimIndent()

        val shortcuts = """
            WinDesk Keyboard Shortcuts
            --------------------------
            Ctrl + S   : Save active file in Notepad
            Ctrl + A   : Select/Jump or quick action
            Ctrl + L   : Clear Command Prompt screen
            Ctrl + Z   : Undo edit in Notepad
            Ctrl + Y   : Redo edit in Notepad
            Ctrl + C   : Copy text / Cancel command
            Ctrl + V   : Paste clipboard into Notepad/CMD
            Tab        : Autocomplete command or insert indent
            Up / Down  : Cycle Command Prompt history
            Esc        : Close Start Menu or clear Calculator
        """.trimIndent()

        val todo = """
            # Workspace Checklist
            - [x] Launch WinDesk desktop environment
            - [x] Test full PC virtual keyboard with sound
            - [ ] Create a note in Notepad and save it
            - [ ] Run `systeminfo` inside Command Prompt
            - [ ] Draw a sketch in Paint Studio
        """.trimIndent()

        val helloKt = """
            fun main() {
                val osName = "WinDesk PC"
                val version = "1.0"
                println("Hello from ${'$'}osName v${'$'}version!")
            }
        """.trimIndent()

        val scriptBat = """
            @echo off
            echo Starting WinDesk workspace...
            dir
            systeminfo
        """.trimIndent()

        val notes = """
            Release Notes - WinDesk 1.0
            ---------------------------
            * Multi-window desktop shell with frosted glass chrome
            * Drag floating windows on wide screens or maximize on phone
            * Full mechanical-feel PC keyboard with Function keys & Ctrl combos
            * Persistent virtual filesystem (C:\) synced across Explorer, Notepad & CMD
            * Real-time hardware monitor via Android system APIs
        """.trimIndent()

        return listOf(
            dir(ROOT, "Users"),
            dir("C:\\Users", "Desk"),
            dir(USER_HOME, "Desktop"),
            dir(USER_HOME, "Documents"),
            dir(USER_HOME, "Downloads"),
            dir(USER_HOME, "Pictures"),
            dir(USER_HOME, "Projects"),
            file(DOCUMENTS, "welcome.txt", welcome),
            file(DOCUMENTS, "shortcuts.txt", shortcuts),
            file(DOCUMENTS, "todo.md", todo),
            file(PROJECTS, "hello.kt", helloKt),
            file(PROJECTS, "startup.bat", scriptBat),
            file(DOWNLOADS, "release_notes.txt", notes),
            file(DESKTOP, "README.txt", "Tip: Create your own files here or in Documents!"),
            file(PICTURES, "Workstation_Setup.jpg", "[Bundled Image: Open in Photos app]"),
            file(PICTURES, "Glass_Bloom_Wallpaper.jpg", "[Bundled Image: Open in Photos app]"),
            file(PICTURES, "Aurora_Night_Wallpaper.jpg", "[Bundled Image: Open in Photos app]"),
        )
    }
}
