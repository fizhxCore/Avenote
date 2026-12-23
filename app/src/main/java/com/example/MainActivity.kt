package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BackupManager
import com.example.data.ThemeMode
import com.example.ui.AppDestination
import com.example.ui.AvenoteViewModel
import com.example.ui.MainTab
import com.example.ui.components.AvenoteSplashScreen
import com.example.ui.components.LucideIcons
import com.example.ui.screens.CharactersScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsHomeScreen
import com.example.ui.screens.RestoreBackupConfirmDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WritingEditorScreen
import com.example.ui.theme.AvenoteTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AvenoteApp()
        }
    }
}

private data class NavTabMeta(
    val tab: MainTab,
    val icon: ImageVector,
    val testTag: String
)

private val mainNavTabs = listOf(
    NavTabMeta(MainTab.PROJECTS, LucideIcons.Home, "nav_tab_projects"),
    NavTabMeta(MainTab.NOTES, LucideIcons.StickyNote, "nav_tab_notes"),
    NavTabMeta(MainTab.CHARACTERS, LucideIcons.Users, "nav_tab_characters"),
    NavTabMeta(MainTab.SETTINGS, LucideIcons.Settings, "nav_tab_settings")
)

@Composable
private fun AvenoteApp(viewModel: AvenoteViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val splashState by viewModel.splashState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val projectsWithStats by viewModel.projectsWithStats.collectAsStateWithLifecycle()
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val allChapters by viewModel.allChapters.collectAsStateWithLifecycle()
    val latestChapter by viewModel.latestChapter.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val allCharacters by viewModel.allCharacters.collectAsStateWithLifecycle()
    val pendingRestore by viewModel.pendingRestore.collectAsStateWithLifecycle()

    val darkTheme = when (preferences.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var pendingTxtContent by remember { mutableStateOf<String?>(null) }

    val backupCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = viewModel.generateBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Tidak dapat membuka file tujuan.")
                }
            }
            result.onSuccess {
                viewModel.markBackupExported()
            }.onFailure {
                viewModel.notify("Gagal menyimpan backup JSON.")
            }
        }
    }

    val backupOpenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Tidak dapat membaca file.")
                }
            }
            result.onSuccess { content ->
                viewModel.parseBackupJson(content)
            }.onFailure {
                viewModel.notify("Gagal membaca file backup.")
            }
        }
    }

    val txtExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        val txt = pendingTxtContent
        pendingTxtContent = null
        if (uri == null || txt == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(txt.toByteArray(Charsets.UTF_8))
                    } ?: error("Tidak dapat menyimpan file TXT.")
                }
            }
            result.onSuccess {
                viewModel.notify("File TXT berhasil diekspor.")
            }.onFailure {
                viewModel.notify("Gagal mengekspor file TXT.")
            }
        }
    }

    fun launchProjectTxtExport(projectId: Long) {
        scope.launch {
            val pair = viewModel.buildProjectTxt(projectId) ?: return@launch
            pendingTxtContent = pair.second
            txtExportLauncher.launch(pair.first)
        }
    }

    fun launchChapterTxtExport(chapterId: Long) {
        scope.launch {
            val pair = viewModel.buildChapterTxt(chapterId) ?: return@launch
            pendingTxtContent = pair.second
            txtExportLauncher.launch(pair.first)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val recentChapters = remember(allChapters) {
        allChapters.sortedByDescending { it.updatedAt }
    }

    AvenoteTheme(
        darkTheme = darkTheme,
        appFont = preferences.appFont
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = splashState.isReady,
                animationSpec = tween(durationMillis = 360),
                label = "splash_transition"
            ) { isReady ->
                if (!isReady) {
                    AvenoteSplashScreen(
                        loadingProgress = splashState.progress,
                        statusMessage = splashState.statusMessage
                    )
                } else {
                    when (val dest = destination) {
                        is AppDestination.Editor -> {
                            val projectNotes = remember(allNotes, dest.projectId) {
                                allNotes.filter { it.projectId == dest.projectId }
                            }
                            val projectChars = remember(allCharacters, dest.projectId) {
                                allCharacters.filter { it.projectId == dest.projectId }
                            }
                            WritingEditorScreen(
                                chapterId = dest.chapterId,
                                projectId = dest.projectId,
                                repository = viewModel.repository,
                                preferences = preferences,
                                projectNotes = projectNotes,
                                projectCharacters = projectChars,
                                onBack = { viewModel.navigateBack() },
                                onExportChapterTxt = { launchChapterTxtExport(dest.chapterId) }
                            )
                        }

                        is AppDestination.ProjectDetail -> {
                            val project = allProjects.firstOrNull { it.id == dest.projectId }
                            val chapters = remember(allChapters, dest.projectId) {
                                allChapters.filter { it.projectId == dest.projectId }.sortedBy { it.orderIndex }
                            }
                            val projectNotes = remember(allNotes, dest.projectId) {
                                allNotes.filter { it.projectId == dest.projectId }
                            }
                            val projectChars = remember(allCharacters, dest.projectId) {
                                allCharacters.filter { it.projectId == dest.projectId }
                            }
                            if (project != null) {
                                ProjectDetailScreen(
                                    project = project,
                                    allProjects = allProjects,
                                    chapters = chapters,
                                    notes = projectNotes,
                                    characters = projectChars,
                                    onBack = { viewModel.navigateBack() },
                                    onEditProject = { title, genre, synopsis, colorHex, target ->
                                        viewModel.saveProject(project.id, title, genre, synopsis, colorHex, target, false)
                                    },
                                    onDeleteProject = { viewModel.deleteProject(project) },
                                    onCreateChapter = { title ->
                                        viewModel.createChapterAndOpen(project.id, title)
                                    },
                                    onOpenChapter = { chapterId ->
                                        viewModel.openEditor(chapterId, project.id, returnToProject = true)
                                    },
                                    onRenameChapter = { ch, newTitle ->
                                        viewModel.renameChapter(ch, newTitle)
                                    },
                                    onDeleteChapter = { ch -> viewModel.deleteChapter(ch) },
                                    onExportProjectTxt = { launchProjectTxtExport(project.id) },
                                    onExportChapterTxt = { ch -> launchChapterTxtExport(ch.id) },
                                    onSaveCharacter = { ch -> viewModel.saveCharacter(ch) },
                                    onDeleteCharacter = { ch -> viewModel.deleteCharacter(ch) },
                                    onSaveNote = { note -> viewModel.saveNote(note) },
                                    onTogglePinNote = { note -> viewModel.togglePinNote(note) },
                                    onDeleteNote = { note -> viewModel.deleteNote(note) },
                                    onUpdateProjectLabels = { proj, labels -> viewModel.updateProjectLabels(proj, labels) },
                                    onUpdateChapterLabels = { ch, labels -> viewModel.updateChapterLabels(ch, labels) },
                                    onOpenNotesTab = { viewModel.selectTab(MainTab.NOTES) },
                                    onOpenCharactersTab = { viewModel.selectTab(MainTab.CHARACTERS) }
                                )
                            } else {
                                LaunchedEffect(dest.projectId) { viewModel.navigateBack() }
                            }
                        }

                        AppDestination.Home -> {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val useRail = maxWidth >= 600.dp

                                Scaffold(
                                    contentWindowInsets = WindowInsets.safeDrawing,
                                    containerColor = MaterialTheme.colorScheme.background
                                ) { _ ->
                                    Box(
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            if (useRail) {
                                                NavigationRail(
                                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .statusBarsPadding()
                                                        .navigationBarsPadding()
                                                ) {
                                                    Spacer(modifier = Modifier.height(16.dp))
                                                    mainNavTabs.forEach { meta ->
                                                        val isSelected = selectedTab == meta.tab
                                                        NavigationRailItem(
                                                            selected = isSelected,
                                                            onClick = { viewModel.selectTab(meta.tab) },
                                                            icon = {
                                                                Icon(
                                                                    imageVector = meta.icon,
                                                                    contentDescription = meta.tab.label,
                                                                    modifier = Modifier.size(20.dp)
                                                                )
                                                            },
                                                            label = {
                                                                Text(
                                                                    text = meta.tab.label,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    maxLines = 1
                                                                )
                                                            },
                                                            colors = NavigationRailItemDefaults.colors(
                                                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                                indicatorColor = MaterialTheme.colorScheme.primary,
                                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                            ),
                                                            modifier = Modifier.testTag(meta.testTag)
                                                        )
                                                    }
                                                }
                                            }

                                            AnimatedContent(
                                                targetState = selectedTab,
                                                transitionSpec = {
                                                    fadeIn(tween(160)) togetherWith fadeOut(tween(110))
                                                },
                                                modifier = Modifier.weight(1f),
                                                label = "tab_content"
                                            ) { tab ->
                                                when (tab) {
                                                    MainTab.PROJECTS -> ProjectsHomeScreen(
                                                        projectsWithStats = projectsWithStats,
                                                        recentChapters = recentChapters,
                                                        latestChapter = latestChapter,
                                                        allNotes = allNotes,
                                                        totalCharactersCount = allCharacters.size,
                                                        onOpenProject = { id -> viewModel.openProject(id) },
                                                        onContinueWriting = { chId, pId ->
                                                            viewModel.openEditor(chId, pId, returnToProject = false)
                                                        },
                                                        onCreateQuickChapter = { projectId ->
                                                            viewModel.createChapterAndOpen(projectId, "")
                                                        },
                                                        onSaveProject = { id, title, genre, synopsis, colorHex, target, openAfter ->
                                                            viewModel.saveProject(id, title, genre, synopsis, colorHex, target, openAfter)
                                                        },
                                                        onDeleteProject = { project -> viewModel.deleteProject(project) },
                                                        onExportChapterTxt = { ch -> launchChapterTxtExport(ch.id) },
                                                        onExportProjectTxt = { pId -> launchProjectTxtExport(pId) },
                                                        onJumpToNotes = { viewModel.selectTab(MainTab.NOTES) },
                                                        onJumpToCharacters = { viewModel.selectTab(MainTab.CHARACTERS) },
                                                        onJumpToSettings = { viewModel.selectTab(MainTab.SETTINGS) },
                                                        preferences = preferences,
                                                        onSaveProfile = { name, bio, photoPath, goal ->
                                                            viewModel.updateWriterProfile(name, bio, photoPath, goal)
                                                        },
                                                        onExportBackupJson = {
                                                            backupCreateLauncher.launch(BackupManager.buildBackupFileName())
                                                        },
                                                        onUpdateProjectLabels = { proj, labels -> viewModel.updateProjectLabels(proj, labels) },
                                                        onUpdateChapterLabels = { ch, labels -> viewModel.updateChapterLabels(ch, labels) }
                                                    )

                                                    MainTab.NOTES -> NotesScreen(
                                                        notes = allNotes,
                                                        projects = allProjects,
                                                        onSaveNote = { note -> viewModel.saveNote(note) },
                                                        onTogglePin = { note -> viewModel.togglePinNote(note) },
                                                        onDeleteNote = { note -> viewModel.deleteNote(note) }
                                                    )

                                                    MainTab.CHARACTERS -> CharactersScreen(
                                                        characters = allCharacters,
                                                        projects = allProjects,
                                                        onSaveCharacter = { ch -> viewModel.saveCharacter(ch) },
                                                        onDeleteCharacter = { ch -> viewModel.deleteCharacter(ch) }
                                                    )

                                                    MainTab.SETTINGS -> SettingsScreen(
                                                        preferences = preferences,
                                                        projectCount = allProjects.size,
                                                        chapterCount = allChapters.size,
                                                        noteCount = allNotes.size,
                                                        characterCount = allCharacters.size,
                                                        onSelectTheme = { mode -> viewModel.setThemeMode(mode) },
                                                        onSelectAppFont = { font -> viewModel.setAppFont(font) },
                                                        onSelectFontSize = { size -> viewModel.setEditorFontSize(size) },
                                                        onSelectEditorFont = { font -> viewModel.setEditorFont(font) },
                                                        onExportBackupJson = {
                                                            backupCreateLauncher.launch(BackupManager.buildBackupFileName())
                                                        },
                                                        onPickRestoreJson = {
                                                            backupOpenLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        if (!useRail) {
                                            FloatingDarkPillBottomBar(
                                                selectedTab = selectedTab,
                                                darkTheme = darkTheme,
                                                onSelectTab = { viewModel.selectTab(it) },
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .navigationBarsPadding()
                                                    .padding(horizontal = 24.dp, vertical = 14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(bottom = if (destination == AppDestination.Home) 92.dp else 16.dp, start = 16.dp, end = 16.dp)
            )
        }

        pendingRestore?.let { payload ->
            RestoreBackupConfirmDialog(
                payload = payload,
                onMerge = { viewModel.confirmRestore(replaceAll = false) },
                onReplaceAll = { viewModel.confirmRestore(replaceAll = true) },
                onDismiss = { viewModel.dismissPendingRestore() }
            )
        }
    }
}

@Composable
private fun FloatingDarkPillBottomBar(
    selectedTab: MainTab,
    darkTheme: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillContainer = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
        alpha = if (darkTheme) 0.92f else 0.94f
    )
    val pillBorder = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (darkTheme) 0.48f else 0.56f
    )
    val activeIndicatorColor = MaterialTheme.colorScheme.primaryContainer
    val activeIconTint = MaterialTheme.colorScheme.primary
    val inactiveIconTint = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .widthIn(max = 328.dp)
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(50),
        color = pillContainer,
        border = BorderStroke(1.dp, pillBorder),
        shadowElevation = if (darkTheme) 6.dp else 8.dp,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            mainNavTabs.forEach { meta ->
                val isSelected = selectedTab == meta.tab
                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 60.dp else 48.dp,
                    animationSpec = spring(dampingRatio = 0.76f, stiffness = 420f),
                    label = "nav_pill_width"
                )
                val indicatorBg by animateColorAsState(
                    targetValue = if (isSelected) activeIndicatorColor else Color.Transparent,
                    animationSpec = tween(durationMillis = 180),
                    label = "nav_pill_bg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) activeIconTint else inactiveIconTint,
                    animationSpec = tween(durationMillis = 180),
                    label = "nav_icon_tint"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(44.dp)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) { onSelectTab(meta.tab) }
                        .semantics { contentDescription = meta.tab.label }
                        .testTag(meta.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = indicatorWidth, height = 36.dp)
                            .clip(RoundedCornerShape(50))
                            .background(indicatorBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = meta.icon,
                            contentDescription = meta.tab.label,
                            tint = iconTint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }
}
