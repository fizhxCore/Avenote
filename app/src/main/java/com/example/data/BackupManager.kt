package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupPayload(
    val schemaVersion: Int,
    val exportedAt: Long,
    val projects: List<ProjectEntity>,
    val chapters: List<ChapterEntity>,
    val notes: List<NoteEntity>,
    val characters: List<CharacterEntity>
) {
    val summaryText: String
        get() = "${projects.size} proyek, ${chapters.size} bab, ${notes.size} catatan, ${characters.size} karakter"
}

object BackupManager {
    private const val CURRENT_SCHEMA_VERSION = 1

    fun serialize(
        projects: List<ProjectEntity>,
        chapters: List<ChapterEntity>,
        notes: List<NoteEntity>,
        characters: List<CharacterEntity>,
        exportedAt: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject()
        root.put("app", "Avenote")
        root.put("schemaVersion", CURRENT_SCHEMA_VERSION)
        root.put("exportedAt", exportedAt)

        val projectsArray = JSONArray()
        projects.forEach { p ->
            projectsArray.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("genre", p.genre)
                    put("synopsis", p.synopsis)
                    put("colorHex", p.colorHex)
                    put("targetWordCount", p.targetWordCount)
                    put("labels", p.labels)
                    put("createdAt", p.createdAt)
                    put("updatedAt", p.updatedAt)
                }
            )
        }
        root.put("projects", projectsArray)

        val chaptersArray = JSONArray()
        chapters.forEach { c ->
            chaptersArray.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("projectId", c.projectId)
                    put("title", c.title)
                    put("content", c.content)
                    put("formattingJson", c.formattingJson)
                    put("wordCount", c.wordCount)
                    put("orderIndex", c.orderIndex)
                    put("labels", c.labels)
                    put("updatedAt", c.updatedAt)
                }
            )
        }
        root.put("chapters", chaptersArray)

        val notesArray = JSONArray()
        notes.forEach { n ->
            notesArray.put(
                JSONObject().apply {
                    put("id", n.id)
                    if (n.projectId != null) put("projectId", n.projectId) else put("projectId", JSONObject.NULL)
                    put("title", n.title)
                    put("content", n.content)
                    put("category", n.category)
                    put("isPinned", n.isPinned)
                    put("updatedAt", n.updatedAt)
                }
            )
        }
        root.put("notes", notesArray)

        val charsArray = JSONArray()
        characters.forEach { ch ->
            charsArray.put(
                JSONObject().apply {
                    put("id", ch.id)
                    if (ch.projectId != null) put("projectId", ch.projectId) else put("projectId", JSONObject.NULL)
                    put("name", ch.name)
                    put("role", ch.role)
                    put("age", ch.age)
                    put("appearance", ch.appearance)
                    put("personality", ch.personality)
                    put("backstory", ch.backstory)
                    put("notes", ch.notes)
                    put("avatarColorHex", ch.avatarColorHex)
                    if (!ch.photoPath.isNullOrBlank()) put("photoPath", ch.photoPath) else put("photoPath", JSONObject.NULL)
                    put("updatedAt", ch.updatedAt)
                }
            )
        }
        root.put("characters", charsArray)

        return root.toString(2)
    }

    fun parse(jsonString: String): Result<BackupPayload> = runCatching {
        val root = JSONObject(jsonString)
        val appName = root.optString("app", "")
        if (!appName.equals("Avenote", ignoreCase = true) && !root.has("projects")) {
            throw IllegalArgumentException("File bukan format backup Avenote yang valid.")
        }
        val schemaVersion = root.optInt("schemaVersion", 1)
        val exportedAt = root.optLong("exportedAt", System.currentTimeMillis())

        val projects = mutableListOf<ProjectEntity>()
        val pArr = root.optJSONArray("projects") ?: JSONArray()
        for (i in 0 until pArr.length()) {
            val o = pArr.getJSONObject(i)
            projects.add(
                ProjectEntity(
                    id = o.optLong("id", (i + 1).toLong()),
                    title = o.optString("title", "Proyek Tanpa Judul"),
                    genre = o.optString("genre", "Fiksi"),
                    synopsis = o.optString("synopsis", ""),
                    colorHex = o.optString("colorHex", "#4A86F7"),
                    targetWordCount = o.optInt("targetWordCount", 5000),
                    labels = o.optString("labels", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val chapters = mutableListOf<ChapterEntity>()
        val cArr = root.optJSONArray("chapters") ?: JSONArray()
        for (i in 0 until cArr.length()) {
            val o = cArr.getJSONObject(i)
            val content = o.optString("content", "")
            chapters.add(
                ChapterEntity(
                    id = o.optLong("id", (i + 1).toLong()),
                    projectId = o.optLong("projectId", 0L),
                    title = o.optString("title", "Bab Tanpa Judul"),
                    content = content,
                    formattingJson = o.optString("formattingJson", "[]"),
                    wordCount = o.optInt("wordCount", RichTextCodec.countWords(content)),
                    orderIndex = o.optInt("orderIndex", i),
                    labels = o.optString("labels", ""),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val notes = mutableListOf<NoteEntity>()
        val nArr = root.optJSONArray("notes") ?: JSONArray()
        for (i in 0 until nArr.length()) {
            val o = nArr.getJSONObject(i)
            val projectId = if (o.isNull("projectId")) null else o.optLong("projectId").takeIf { it > 0L }
            notes.add(
                NoteEntity(
                    id = o.optLong("id", (i + 1).toLong()),
                    projectId = projectId,
                    title = o.optString("title", "Catatan"),
                    content = o.optString("content", ""),
                    category = o.optString("category", NoteCategory.IDE.name),
                    isPinned = o.optBoolean("isPinned", false),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val characters = mutableListOf<CharacterEntity>()
        val chArr = root.optJSONArray("characters") ?: JSONArray()
        for (i in 0 until chArr.length()) {
            val o = chArr.getJSONObject(i)
            val projectId = if (o.isNull("projectId")) null else o.optLong("projectId").takeIf { it > 0L }
            characters.add(
                CharacterEntity(
                    id = o.optLong("id", (i + 1).toLong()),
                    projectId = projectId,
                    name = o.optString("name", "Karakter"),
                    role = o.optString("role", "Tokoh Pendukung"),
                    age = o.optString("age", ""),
                    appearance = o.optString("appearance", ""),
                    personality = o.optString("personality", ""),
                    backstory = o.optString("backstory", ""),
                    notes = o.optString("notes", ""),
                    avatarColorHex = o.optString("avatarColorHex", "#3E5F8A"),
                    photoPath = if (o.isNull("photoPath")) null else o.optString("photoPath").takeIf { it.isNotBlank() },
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        BackupPayload(
            schemaVersion = schemaVersion,
            exportedAt = exportedAt,
            projects = projects,
            chapters = chapters,
            notes = notes,
            characters = characters
        )
    }

    fun formatChapterAsTxt(projectTitle: String?, chapter: ChapterEntity): String = buildString {
        if (!projectTitle.isNullOrBlank()) {
            appendLine(projectTitle.uppercase(Locale.getDefault()))
            appendLine("=".repeat(projectTitle.length.coerceIn(10, 40)))
            appendLine()
        }
        appendLine(chapter.title)
        appendLine()
        appendLine(chapter.content.trimEnd())
        appendLine()
        appendLine("—")
        append("Jumlah kata: ${RichTextCodec.countWords(chapter.content)} • Diekspor dari Avenote")
    }

    fun formatProjectAsTxt(project: ProjectEntity, chapters: List<ChapterEntity>): String = buildString {
        appendLine(project.title)
        if (project.genre.isNotBlank()) appendLine("Genre: ${project.genre}")
        if (project.synopsis.isNotBlank()) {
            appendLine()
            appendLine(project.synopsis)
        }
        appendLine()
        appendLine("=".repeat(36))
        chapters.sortedBy { it.orderIndex }.forEach { ch ->
            appendLine()
            appendLine(ch.title)
            appendLine("-".repeat(ch.title.length.coerceIn(8, 32)))
            appendLine()
            appendLine(ch.content.trimEnd())
            appendLine()
        }
        appendLine("=".repeat(36))
        val totalWords = chapters.sumOf { RichTextCodec.countWords(it.content) }
        append("Total kata: $totalWords • Diekspor dari Avenote")
    }

    fun buildBackupFileName(): String {
        val fmt = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault())
        return "Avenote_Backup_${fmt.format(Date())}.json"
    }

    fun sanitizeFileName(raw: String, extension: String): String {
        val cleaned = raw
            .lowercase(Locale.getDefault())
            .replace(Regex("[^a-z0-9\\s_-]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(40)
            .ifEmpty { "cerita_avenote" }
        return "$cleaned.$extension"
    }
}
