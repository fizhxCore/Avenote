package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class AvenoteRepository(
    private val database: AvenoteDatabase,
    private val preferencesRepository: PreferencesRepository
) {
    private val projectDao = database.projectDao()
    private val chapterDao = database.chapterDao()
    private val noteDao = database.noteDao()
    private val characterDao = database.characterDao()

    val allProjects: Flow<List<ProjectEntity>> = projectDao.observeAll()
    val allChapters: Flow<List<ChapterEntity>> = chapterDao.observeAll()
    val latestChapter: Flow<ChapterEntity?> = chapterDao.observeLatest()
    val allNotes: Flow<List<NoteEntity>> = noteDao.observeAll()
    val allCharacters: Flow<List<CharacterEntity>> = characterDao.observeAll()
    val preferences: Flow<UserPreferences> = preferencesRepository.preferencesFlow

    val projectsWithStats: Flow<List<ProjectWithStats>> = combine(
        projectDao.observeAll(),
        chapterDao.observeAll(),
        noteDao.observeAll(),
        characterDao.observeAll()
    ) { projects, chapters, notes, characters ->
        val chaptersByProject = chapters.groupBy { it.projectId }
        val notesByProject = notes.groupBy { it.projectId }
        val charsByProject = characters.groupBy { it.projectId }

        projects.map { project ->
            val projectChapters = chaptersByProject[project.id].orEmpty()
            val latest = projectChapters.maxByOrNull { it.updatedAt }
            ProjectWithStats(
                project = project,
                chapterCount = projectChapters.size,
                totalWords = projectChapters.sumOf { it.wordCount },
                noteCount = notesByProject[project.id].orEmpty().size,
                characterCount = charsByProject[project.id].orEmpty().size,
                latestChapterId = latest?.id,
                latestChapterTitle = latest?.title
            )
        }
    }

    suspend fun initializeSampleDataIfNeeded() {
        val prefs = preferencesRepository.getSnapshot()
        if (!prefs.hasSeededSample) {
            val existingProjects = projectDao.getAll()
            if (existingProjects.isEmpty()) {
                val now = System.currentTimeMillis()
                database.withTransaction {
                    val projectId = projectDao.insert(SampleData.createSampleProject(now))
                    SampleData.createSampleChapters(projectId, now).forEach { chapterDao.insert(it) }
                    SampleData.createSampleNotes(projectId, now).forEach { noteDao.insert(it) }
                    SampleData.createSampleCharacters(projectId, now).forEach { characterDao.insert(it) }
                }
            }
            preferencesRepository.markSampleSeeded()
        }
    }

    // Projects
    fun observeProject(id: Long): Flow<ProjectEntity?> = projectDao.observeById(id)
    suspend fun getProject(id: Long): ProjectEntity? = projectDao.getById(id)

    suspend fun saveProject(
        id: Long = 0L,
        title: String,
        genre: String,
        synopsis: String,
        colorHex: String,
        targetWordCount: Int
    ): Long {
        val now = System.currentTimeMillis()
        return if (id == 0L) {
            val projectId = projectDao.insert(
                ProjectEntity(
                    title = title.trim(),
                    genre = genre.trim().ifBlank { "Fiksi" },
                    synopsis = synopsis.trim(),
                    colorHex = colorHex,
                    targetWordCount = targetWordCount.coerceAtLeast(100),
                    createdAt = now,
                    updatedAt = now
                )
            )
            // Create a starter blank chapter so users can write right away
            chapterDao.insert(
                ChapterEntity(
                    projectId = projectId,
                    title = "Bab 1",
                    content = "",
                    formattingJson = "[]",
                    wordCount = 0,
                    orderIndex = 0,
                    updatedAt = now
                )
            )
            projectId
        } else {
            val current = projectDao.getById(id)
            if (current != null) {
                projectDao.update(
                    current.copy(
                        title = title.trim(),
                        genre = genre.trim().ifBlank { "Fiksi" },
                        synopsis = synopsis.trim(),
                        colorHex = colorHex,
                        targetWordCount = targetWordCount.coerceAtLeast(100),
                        updatedAt = now
                    )
                )
            }
            id
        }
    }

    suspend fun deleteProject(project: ProjectEntity) = projectDao.delete(project)

    suspend fun updateProjectLabels(project: ProjectEntity, encodedLabels: String) {
        projectDao.update(project.copy(labels = encodedLabels, updatedAt = System.currentTimeMillis()))
    }

    // Chapters
    fun observeChaptersForProject(projectId: Long): Flow<List<ChapterEntity>> =
        chapterDao.observeByProject(projectId)

    suspend fun getChaptersForProject(projectId: Long): List<ChapterEntity> =
        chapterDao.getByProject(projectId)

    suspend fun getChapter(id: Long): ChapterEntity? = chapterDao.getById(id)

    suspend fun createChapter(projectId: Long, title: String): Long {
        val now = System.currentTimeMillis()
        val nextIndex = chapterDao.nextOrderIndex(projectId)
        val cleanTitle = title.trim().ifBlank { "Bab ${nextIndex + 1}" }
        val chapterId = chapterDao.insert(
            ChapterEntity(
                projectId = projectId,
                title = cleanTitle,
                content = "",
                formattingJson = "[]",
                wordCount = 0,
                orderIndex = nextIndex,
                updatedAt = now
            )
        )
        projectDao.touch(projectId, now)
        return chapterId
    }

    suspend fun updateChapterContent(
        chapterId: Long,
        projectId: Long,
        title: String,
        content: String,
        formattingJson: String
    ) {
        val existing = chapterDao.getById(chapterId) ?: return
        val now = System.currentTimeMillis()
        val wordCount = RichTextCodec.countWords(content)
        chapterDao.update(
            existing.copy(
                title = title.trim().ifBlank { existing.title },
                content = content,
                formattingJson = formattingJson,
                wordCount = wordCount,
                updatedAt = now
            )
        )
        projectDao.touch(projectId, now)
    }

    suspend fun renameChapter(chapter: ChapterEntity, newTitle: String) {
        val now = System.currentTimeMillis()
        chapterDao.update(chapter.copy(title = newTitle.trim().ifBlank { chapter.title }, updatedAt = now))
        projectDao.touch(chapter.projectId, now)
    }

    suspend fun deleteChapter(chapter: ChapterEntity) {
        chapterDao.delete(chapter)
        projectDao.touch(chapter.projectId, System.currentTimeMillis())
    }

    suspend fun updateChapterLabels(chapter: ChapterEntity, encodedLabels: String) {
        val now = System.currentTimeMillis()
        chapterDao.update(chapter.copy(labels = encodedLabels, updatedAt = now))
        projectDao.touch(chapter.projectId, now)
    }

    // Notes
    fun observeNotesForProject(projectId: Long): Flow<List<NoteEntity>> =
        noteDao.observeByProject(projectId)

    suspend fun saveNote(note: NoteEntity): Long {
        val updated = note.copy(
            title = note.title.trim().ifBlank { "Catatan Tanpa Judul" },
            content = note.content.trimEnd(),
            updatedAt = System.currentTimeMillis()
        )
        return if (note.id == 0L) {
            noteDao.insert(updated)
        } else {
            noteDao.update(updated)
            note.id
        }
    }

    suspend fun togglePinNote(note: NoteEntity) {
        noteDao.update(note.copy(isPinned = !note.isPinned))
    }

    suspend fun deleteNote(note: NoteEntity) = noteDao.delete(note)

    // Characters
    fun observeCharactersForProject(projectId: Long): Flow<List<CharacterEntity>> =
        characterDao.observeByProject(projectId)

    suspend fun saveCharacter(character: CharacterEntity): Long {
        val updated = character.copy(
            name = character.name.trim(),
            role = character.role.trim().ifBlank { "Tokoh Pendukung" },
            age = character.age.trim(),
            appearance = character.appearance.trim(),
            personality = character.personality.trim(),
            backstory = character.backstory.trim(),
            notes = character.notes.trim(),
            updatedAt = System.currentTimeMillis()
        )
        return if (character.id == 0L) {
            characterDao.insert(updated)
        } else {
            characterDao.update(updated)
            character.id
        }
    }

    suspend fun deleteCharacter(character: CharacterEntity) = characterDao.delete(character)

    // Preferences
    suspend fun setThemeMode(mode: ThemeMode) = preferencesRepository.setThemeMode(mode)
    suspend fun setAppFont(option: AppFontOption) = preferencesRepository.setAppFont(option)
    suspend fun setEditorFontSize(sizeSp: Int) = preferencesRepository.setEditorFontSize(sizeSp)
    suspend fun setEditorFont(option: EditorFontOption) = preferencesRepository.setEditorFont(option)
    suspend fun updateWriterProfile(name: String, bio: String, photoPath: String?, dailyWordGoal: Int) =
        preferencesRepository.updateWriterProfile(name, bio, photoPath, dailyWordGoal)

    // Backup & Restore
    suspend fun buildBackupJson(): String {
        val now = System.currentTimeMillis()
        val json = BackupManager.serialize(
            projects = projectDao.getAll(),
            chapters = chapterDao.getAll(),
            notes = noteDao.getAll(),
            characters = characterDao.getAll(),
            exportedAt = now
        )
        return json
    }

    suspend fun recordBackupSuccess() {
        preferencesRepository.setLastBackupTimestamp(System.currentTimeMillis())
    }

    suspend fun restoreBackup(payload: BackupPayload, replaceAll: Boolean) {
        database.withTransaction {
            if (replaceAll) {
                chapterDao.deleteAll()
                noteDao.deleteAll()
                characterDao.deleteAll()
                projectDao.deleteAll()
            }

            val projectIdMap = mutableMapOf<Long, Long>()
            payload.projects.forEach { oldProject ->
                val newId = projectDao.insert(oldProject.copy(id = 0L))
                projectIdMap[oldProject.id] = newId
            }

            payload.chapters.forEach { oldChapter ->
                val mappedProjectId = projectIdMap[oldChapter.projectId] ?: return@forEach
                chapterDao.insert(
                    oldChapter.copy(
                        id = 0L,
                        projectId = mappedProjectId,
                        wordCount = RichTextCodec.countWords(oldChapter.content)
                    )
                )
            }

            payload.notes.forEach { oldNote ->
                val mappedProjectId = oldNote.projectId?.let { projectIdMap[it] }
                noteDao.insert(
                    oldNote.copy(
                        id = 0L,
                        projectId = mappedProjectId
                    )
                )
            }

            payload.characters.forEach { oldChar ->
                val mappedProjectId = oldChar.projectId?.let { projectIdMap[it] }
                characterDao.insert(
                    oldChar.copy(
                        id = 0L,
                        projectId = mappedProjectId
                    )
                )
            }
        }
        preferencesRepository.markSampleSeeded()
    }
}
