package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val genre: String = "Fiksi",
    val synopsis: String = "",
    val colorHex: String = "#4A86F7",
    val targetWordCount: Int = 5000,
    val labels: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val title: String,
    val content: String = "",
    val formattingJson: String = "[]",
    val wordCount: Int = 0,
    val orderIndex: Int = 0,
    val labels: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

enum class NoteCategory(val label: String, val colorHex: String) {
    IDE("Ide", "#4A86F7"),
    DIALOG("Dialog", "#7C6FF0"),
    ADEGAN("Adegan", "#2E9E7A"),
    RISET("Riset", "#E08A3C");

    companion object {
        fun fromName(name: String): NoteCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: IDE
    }
}

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("projectId")]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long? = null,
    val title: String,
    val content: String = "",
    val category: String = NoteCategory.IDE.name,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "characters",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("projectId")]
)
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long? = null,
    val name: String,
    val role: String = "Tokoh Utama",
    val age: String = "",
    val appearance: String = "",
    val personality: String = "",
    val backstory: String = "",
    val notes: String = "",
    val avatarColorHex: String = "#3E5F8A",
    val photoPath: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

data class ProjectWithStats(
    val project: ProjectEntity,
    val chapterCount: Int,
    val totalWords: Int,
    val noteCount: Int,
    val characterCount: Int,
    val latestChapterId: Long?,
    val latestChapterTitle: String?
)
