package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppFontOption
import com.example.data.AvenoteDatabase
import com.example.data.AvenoteRepository
import com.example.data.BackupManager
import com.example.data.BackupPayload
import com.example.data.ChapterEntity
import com.example.data.CharacterEntity
import com.example.data.EditorFontOption
import com.example.data.NoteEntity
import com.example.data.PreferencesRepository
import com.example.data.ProjectEntity
import com.example.data.ProjectWithStats
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    PROJECTS("Proyek"),
    NOTES("Catatan"),
    CHARACTERS("Karakter"),
    SETTINGS("Pengaturan")
}

sealed interface AppDestination {
    data object Home : AppDestination
    data class ProjectDetail(val projectId: Long) : AppDestination
    data class Editor(val chapterId: Long, val projectId: Long, val returnToProject: Boolean = true) : AppDestination
}

data class SplashState(
    val isReady: Boolean = false,
    val progress: Float = 0.15f,
    val statusMessage: String = "Menyiapkan meja tulis"
)

class AvenoteViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AvenoteDatabase.getInstance(application)
    private val prefsRepo = PreferencesRepository(application)
    val repository = AvenoteRepository(database, prefsRepo)

    private val _splashState = MutableStateFlow(SplashState())
    val splashState: StateFlow<SplashState> = _splashState.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.PROJECTS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _destination = MutableStateFlow<AppDestination>(AppDestination.Home)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val preferences: StateFlow<UserPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val projectsWithStats: StateFlow<List<ProjectWithStats>> = repository.projectsWithStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProjects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChapters: StateFlow<List<ChapterEntity>> = repository.allChapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestChapter: StateFlow<ChapterEntity?> = repository.latestChapter
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allNotes: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCharacters: StateFlow<List<CharacterEntity>> = repository.allCharacters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _pendingRestore = MutableStateFlow<BackupPayload?>(null)
    val pendingRestore: StateFlow<BackupPayload?> = _pendingRestore.asStateFlow()

    init {
        viewModelScope.launch {
            _splashState.value = SplashState(progress = 0.35f, statusMessage = "")
            repository.initializeSampleDataIfNeeded()
            _splashState.value = SplashState(progress = 0.75f, statusMessage = "")
            repository.preferences.first()
            delay(180)
            _splashState.value = SplashState(progress = 1f, statusMessage = "")
            delay(140)
            _splashState.value = _splashState.value.copy(isReady = true)
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _destination.value = AppDestination.Home
    }

    fun openProject(projectId: Long) {
        _destination.value = AppDestination.ProjectDetail(projectId)
    }

    fun openEditor(chapterId: Long, projectId: Long, returnToProject: Boolean = true) {
        _destination.value = AppDestination.Editor(chapterId, projectId, returnToProject)
    }

    fun navigateBack() {
        when (val current = _destination.value) {
            is AppDestination.Editor -> {
                _destination.value = if (current.returnToProject) {
                    AppDestination.ProjectDetail(current.projectId)
                } else {
                    AppDestination.Home
                }
            }
            is AppDestination.ProjectDetail -> {
                _destination.value = AppDestination.Home
            }
            AppDestination.Home -> Unit
        }
    }

    fun notify(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    // Projects
    fun saveProject(
        id: Long = 0L,
        title: String,
        genre: String,
        synopsis: String,
        colorHex: String,
        targetWordCount: Int,
        openAfterCreate: Boolean = false
    ) {
        if (title.isBlank()) {
            notify("Judul proyek tidak boleh kosong.")
            return
        }
        viewModelScope.launch {
            val savedId = repository.saveProject(
                id = id,
                title = title,
                genre = genre,
                synopsis = synopsis,
                colorHex = colorHex,
                targetWordCount = targetWordCount
            )
            notify(if (id == 0L) "Proyek baru berhasil dibuat." else "Proyek diperbarui.")
            if (openAfterCreate) {
                _destination.value = AppDestination.ProjectDetail(savedId)
            }
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
            if (_destination.value is AppDestination.ProjectDetail &&
                (_destination.value as AppDestination.ProjectDetail).projectId == project.id
            ) {
                _destination.value = AppDestination.Home
            }
            notify("Proyek \"${project.title}\" dihapus.")
        }
    }

    fun updateProjectLabels(project: ProjectEntity, encodedLabels: String) {
        viewModelScope.launch {
            repository.updateProjectLabels(project, encodedLabels)
            notify(if (encodedLabels.isBlank()) "Label proyek dihapus." else "Label proyek diperbarui.")
        }
    }

    // Chapters
    fun createChapterAndOpen(projectId: Long, title: String) {
        viewModelScope.launch {
            val chapterId = repository.createChapter(projectId, title)
            _destination.value = AppDestination.Editor(chapterId, projectId, returnToProject = true)
        }
    }

    fun renameChapter(chapter: ChapterEntity, newTitle: String) {
        viewModelScope.launch {
            repository.renameChapter(chapter, newTitle)
            notify("Judul bab diperbarui.")
        }
    }

    fun deleteChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            repository.deleteChapter(chapter)
            notify("Bab \"${chapter.title}\" dihapus.")
        }
    }

    fun updateChapterLabels(chapter: ChapterEntity, encodedLabels: String) {
        viewModelScope.launch {
            repository.updateChapterLabels(chapter, encodedLabels)
            notify(if (encodedLabels.isBlank()) "Label dokumen dihapus." else "Label dokumen diperbarui.")
        }
    }

    // Notes
    fun saveNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.saveNote(note)
            notify(if (note.id == 0L) "Catatan disimpan." else "Catatan diperbarui.")
        }
    }

    fun togglePinNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.togglePinNote(note)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            notify("Catatan dihapus.")
        }
    }

    // Characters
    fun saveCharacter(character: CharacterEntity) {
        if (character.name.isBlank()) {
            notify("Nama karakter tidak boleh kosong.")
            return
        }
        viewModelScope.launch {
            repository.saveCharacter(character)
            notify(if (character.id == 0L) "Karakter ditambahkan." else "Profil karakter diperbarui.")
        }
    }

    fun deleteCharacter(character: CharacterEntity) {
        viewModelScope.launch {
            com.example.data.CharacterPhotoStorage.deleteIfOwned(getApplication(), character.photoPath)
            repository.deleteCharacter(character)
            notify("Karakter \"${character.name}\" dihapus.")
        }
    }

    // Settings
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setAppFont(option: AppFontOption) {
        viewModelScope.launch { repository.setAppFont(option) }
    }

    fun setEditorFontSize(sizeSp: Int) {
        viewModelScope.launch { repository.setEditorFontSize(sizeSp) }
    }

    fun setEditorFont(option: EditorFontOption) {
        viewModelScope.launch { repository.setEditorFont(option) }
    }

    fun updateWriterProfile(name: String, bio: String, photoPath: String?, dailyWordGoal: Int) {
        viewModelScope.launch {
            repository.updateWriterProfile(name, bio, photoPath, dailyWordGoal)
            notify("Profil penulis diperbarui.")
        }
    }

    // Backup / Restore / Export helpers
    suspend fun generateBackupJson(): String = repository.buildBackupJson()

    fun markBackupExported() {
        viewModelScope.launch {
            repository.recordBackupSuccess()
            notify("Backup JSON berhasil disimpan.")
        }
    }

    fun parseBackupJson(content: String) {
        BackupManager.parse(content)
            .onSuccess { payload ->
                _pendingRestore.value = payload
            }
            .onFailure { error ->
                notify(error.message ?: "File backup tidak valid atau rusak.")
            }
    }

    fun dismissPendingRestore() {
        _pendingRestore.value = null
    }

    fun confirmRestore(replaceAll: Boolean) {
        val payload = _pendingRestore.value ?: return
        _pendingRestore.value = null
        viewModelScope.launch {
            runCatching {
                repository.restoreBackup(payload, replaceAll = replaceAll)
            }.onSuccess {
                val modeText = if (replaceAll) "diganti" else "digabungkan"
                notify("Data berhasil $modeText (${payload.summaryText}).")
            }.onFailure {
                notify("Gagal memulihkan backup. Pastikan file utuh.")
            }
        }
    }

    suspend fun buildProjectTxt(projectId: Long): Pair<String, String>? {
        val project = repository.getProject(projectId) ?: return null
        val chapters = repository.getChaptersForProject(projectId)
        val txt = BackupManager.formatProjectAsTxt(project, chapters)
        val fileName = BackupManager.sanitizeFileName(project.title, "txt")
        return fileName to txt
    }

    suspend fun buildChapterTxt(chapterId: Long): Pair<String, String>? {
        val chapter = repository.getChapter(chapterId) ?: return null
        val project = repository.getProject(chapter.projectId)
        val txt = BackupManager.formatChapterAsTxt(project?.title, chapter)
        val fileName = BackupManager.sanitizeFileName("${project?.title.orEmpty()}_${chapter.title}", "txt")
        return fileName to txt
    }
}
