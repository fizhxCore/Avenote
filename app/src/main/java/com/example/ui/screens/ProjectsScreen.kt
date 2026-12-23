package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ChapterEntity
import com.example.data.CharacterEntity
import com.example.data.NoteEntity
import com.example.data.ProjectEntity
import com.example.data.ProjectWithStats
import com.example.data.UserPreferences
import com.example.ui.components.AccentColorPickerRow
import com.example.ui.components.AnimatedWordmarkAccent
import com.example.ui.components.AvenoteEmptyState
import com.example.ui.components.AvenoteSearchField
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LabelCodec
import com.example.ui.components.LabelFilterChip
import com.example.ui.components.LabelPickerBottomSheet
import com.example.ui.components.LabelRowChips
import com.example.ui.components.LucideIcons
import com.example.ui.components.formatNumberId
import com.example.ui.components.formatRelativeTimeId
import com.example.ui.components.initialsFromName
import com.example.ui.components.metrolistAmbientWash
import com.example.ui.components.parseHexColor
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandSkyLogo
import com.example.ui.theme.SoftBlueTint
import java.io.File
import java.util.Calendar

private val BentoInk = Color(0xFF141926)
private val BentoSubInk = Color(0xFF3E4B63)

private enum class RecentDateBucket(val label: String) {
    TODAY("Hari ini"),
    YESTERDAY("Kemarin"),
    THIS_WEEK("Minggu ini"),
    OLDER("Lebih lama")
}

private fun classifyDateBucket(timestamp: Long, nowMs: Long = System.currentTimeMillis()): RecentDateBucket {
    val startToday = Calendar.getInstance().apply {
        timeInMillis = nowMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val oneDayMs = 86_400_000L
    return when {
        timestamp >= startToday -> RecentDateBucket.TODAY
        timestamp >= startToday - oneDayMs -> RecentDateBucket.YESTERDAY
        timestamp >= startToday - (6 * oneDayMs) -> RecentDateBucket.THIS_WEEK
        else -> RecentDateBucket.OLDER
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsHomeScreen(
    projectsWithStats: List<ProjectWithStats>,
    recentChapters: List<ChapterEntity>,
    latestChapter: ChapterEntity?,
    allNotes: List<NoteEntity>,
    totalCharactersCount: Int,
    onOpenProject: (Long) -> Unit,
    onContinueWriting: (chapterId: Long, projectId: Long) -> Unit,
    onSaveProject: (id: Long, title: String, genre: String, synopsis: String, colorHex: String, target: Int, openAfter: Boolean) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onExportChapterTxt: (ChapterEntity) -> Unit,
    onExportProjectTxt: (Long) -> Unit,
    onJumpToNotes: () -> Unit,
    onJumpToCharacters: () -> Unit,
    onJumpToSettings: () -> Unit,
    preferences: UserPreferences = UserPreferences(),
    onSaveProfile: (name: String, bio: String, photoPath: String?, dailyWordGoal: Int) -> Unit = { _, _, _, _ -> },
    onExportBackupJson: () -> Unit = {},
    onUpdateProjectLabels: (ProjectEntity, String) -> Unit = { _, _ -> },
    onUpdateChapterLabels: (ChapterEntity, String) -> Unit = { _, _ -> },
    onCreateQuickChapter: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var activeLabelFilter by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showQuickCreateSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var deletingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var labelingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var labelingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Terbaru (Word Recent), 1 = Proyek

    val writerPhotoFile = remember(preferences.writerPhotoPath) {
        preferences.writerPhotoPath?.let { File(it) }?.takeIf { it.exists() }
    }
    val totalWordsAll = remember(recentChapters) { recentChapters.sumOf { it.wordCount } }
    val wordsUpdatedToday = remember(recentChapters) {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        recentChapters.filter { it.updatedAt >= startOfDay }.sumOf { it.wordCount }
    }

    val projectById = remember(projectsWithStats) {
        projectsWithStats.associate { it.project.id to it.project }
    }

    val latestProject = remember(latestChapter, projectById) {
        latestChapter?.let { projectById[it.projectId] }
    }

    val allUsedLabels = remember(projectsWithStats, recentChapters) {
        val seen = LinkedHashMap<String, String>()
        projectsWithStats.forEach { stats ->
            LabelCodec.parse(stats.project.labels).forEach { label ->
                val key = label.lowercase()
                if (!seen.containsKey(key)) seen[key] = label
            }
        }
        recentChapters.forEach { ch ->
            LabelCodec.parse(ch.labels).forEach { label ->
                val key = label.lowercase()
                if (!seen.containsKey(key)) seen[key] = label
            }
        }
        seen.values.toList()
    }

    val effectiveLabelFilter = remember(activeLabelFilter, allUsedLabels) {
        activeLabelFilter?.takeIf { filter ->
            allUsedLabels.any { it.equals(filter, ignoreCase = true) }
        }
    }

    val filteredProjects = remember(projectsWithStats, searchQuery, effectiveLabelFilter) {
        projectsWithStats.filter { stats ->
            val matchesLabel = LabelCodec.matchesFilter(stats.project.labels, effectiveLabelFilter)
            val matchesSearch = searchQuery.isBlank() ||
                stats.project.title.contains(searchQuery, ignoreCase = true) ||
                stats.project.genre.contains(searchQuery, ignoreCase = true) ||
                stats.project.synopsis.contains(searchQuery, ignoreCase = true) ||
                stats.project.labels.contains(searchQuery, ignoreCase = true)
            matchesLabel && matchesSearch
        }
    }

    val filteredChapters = remember(recentChapters, projectById, searchQuery, effectiveLabelFilter) {
        recentChapters.filter { ch ->
            val parent = projectById[ch.projectId]
            val matchesLabel = effectiveLabelFilter == null ||
                LabelCodec.matchesFilter(ch.labels, effectiveLabelFilter) ||
                (parent != null && LabelCodec.matchesFilter(parent.labels, effectiveLabelFilter))
            val matchesSearch = searchQuery.isBlank() ||
                ch.title.contains(searchQuery, ignoreCase = true) ||
                ch.content.contains(searchQuery, ignoreCase = true) ||
                ch.labels.contains(searchQuery, ignoreCase = true) ||
                parent?.title.orEmpty().contains(searchQuery, ignoreCase = true)
            matchesLabel && matchesSearch
        }
    }

    val groupedChapters = remember(filteredChapters) {
        val grouped = filteredChapters.groupBy { classifyDateBucket(it.updatedAt) }
        RecentDateBucket.entries.mapNotNull { bucket ->
            grouped[bucket]?.takeIf { it.isNotEmpty() }?.let { bucket to it }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .metrolistAmbientWash(washHeight = 280.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            // 1. Metrolist-washed Microsoft Word Mobile Top Bar (transparent over gradient)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                        // Left Word-style writer profile avatar -> opens WriterProfileSheet
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { showProfileSheet = true }
                                .testTag("home_avatar_settings"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (writerPhotoFile != null) {
                                AsyncImage(
                                    model = writerPhotoFile,
                                    contentDescription = "Profil ${preferences.writerName}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = initialsFromName(preferences.writerName).take(1),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Beranda",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                searchExpanded = !searchExpanded
                                if (!searchExpanded) searchQuery = ""
                            },
                            modifier = Modifier.testTag("projects_search_toggle")
                        ) {
                            Icon(
                                imageVector = if (searchExpanded) LucideIcons.X else LucideIcons.Search,
                                contentDescription = if (searchExpanded) "Tutup pencarian" else "Cari dokumen",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Expandable Word-style Search Bar
                    AnimatedVisibility(
                        visible = searchExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)) {
                            AvenoteSearchField(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                placeholder = "Cari bab, proyek, atau isi naskah...",
                                testTag = "projects_search_input"
                            )
                        }
                    }

                    // 2. Classic Microsoft Word Underline Tab Strip (Terbaru | Proyek)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        WordUnderlineTab(
                            label = "Terbaru",
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            testTag = "recent_tab_chapters"
                        )
                        WordUnderlineTab(
                            label = "Proyek",
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            testTag = "recent_tab_projects"
                        )
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                    )
                }

            // Optional compact Label Filter Strip (shown once at least one label is assigned)
            if (allUsedLabels.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LabelFilterChip(
                        label = "Semua",
                        selected = effectiveLabelFilter == null,
                        onClick = { activeLabelFilter = null },
                        testTag = "home_label_filter_all"
                    )
                    allUsedLabels.forEach { label ->
                        LabelFilterChip(
                            label = label,
                            selected = effectiveLabelFilter?.equals(label, ignoreCase = true) == true,
                            onClick = {
                                activeLabelFilter = if (effectiveLabelFilter?.equals(label, ignoreCase = true) == true) null else label
                            },
                            showTagIcon = true,
                            testTag = "home_label_filter_${label.lowercase().replace(' ', '_')}"
                        )
                    }
                }
            }

            // 3. Clean Flat Document / Project Feed
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = 6.dp, bottom = 168.dp)
            ) {
                if (activeTab == 0) {
                    // Subtle single-row "Terakhir dibuka" shortcut at top (no giant banner)
                    if (searchQuery.isBlank() && effectiveLabelFilter == null && latestChapter != null && latestProject != null) {
                        item(key = "continue_strip") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onContinueWriting(latestChapter.id, latestChapter.projectId)
                                    }
                                    .testTag("continue_writing_card"),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    BrandSkyLogo.copy(alpha = 0.16f),
                                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                                                )
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    WordDocumentIcon(
                                        accent = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(width = 32.dp, height = 38.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Lanjutkan menulis",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.5.sp
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${latestChapter.title.ifBlank { "Tanpa judul" }} · ${latestProject.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${formatNumberId(latestChapter.wordCount)} kata",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = LucideIcons.ChevronRight,
                                        contentDescription = "Buka",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (filteredChapters.isEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                                AvenoteEmptyState(
                                    title = if (searchQuery.isBlank()) "Belum ada dokumen" else "Dokumen tidak ditemukan",
                                    subtitle = if (searchQuery.isBlank()) {
                                        "Ketuk tombol + untuk membuat dokumen bab atau proyek pertamamu."
                                    } else {
                                        "Coba kata kunci lain untuk menemukan tulisanmu."
                                    },
                                    actionLabel = if (searchQuery.isBlank()) "Buat Dokumen" else null,
                                    onAction = if (searchQuery.isBlank()) {
                                        { showQuickCreateSheet = true }
                                    } else null,
                                    icon = LucideIcons.FileText
                                )
                            }
                        }
                    } else if (searchQuery.isNotBlank() || effectiveLabelFilter != null) {
                        itemsIndexed(filteredChapters, key = { _, ch -> "search_${ch.id}" }) { index, chapter ->
                            val parentProject = projectById[chapter.projectId]
                            Column {
                                WordRecentChapterRow(
                                    chapter = chapter,
                                    projectTitle = parentProject?.title ?: "Proyek",
                                    accent = parseHexColor(parentProject?.colorHex ?: "#3E5F8A"),
                                    onOpen = { onContinueWriting(chapter.id, chapter.projectId) },
                                    onOpenProject = { onOpenProject(chapter.projectId) },
                                    onLabel = { labelingChapter = chapter },
                                    onExportTxt = { onExportChapterTxt(chapter) }
                                )
                                if (index < filteredChapters.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    } else {
                        groupedChapters.forEach { (bucket, chaptersInBucket) ->
                            item(key = "header_${bucket.name}") {
                                Text(
                                    text = bucket.label,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 14.dp,
                                        bottom = 4.dp
                                    )
                                )
                            }
                            itemsIndexed(
                                items = chaptersInBucket,
                                key = { _, ch -> "ch_${ch.id}" }
                            ) { index, chapter ->
                                val parentProject = projectById[chapter.projectId]
                                Column {
                                    WordRecentChapterRow(
                                        chapter = chapter,
                                        projectTitle = parentProject?.title ?: "Proyek",
                                        accent = parseHexColor(parentProject?.colorHex ?: "#3E5F8A"),
                                        onOpen = { onContinueWriting(chapter.id, chapter.projectId) },
                                        onOpenProject = { onOpenProject(chapter.projectId) },
                                        onLabel = { labelingChapter = chapter },
                                        onExportTxt = { onExportChapterTxt(chapter) }
                                    )
                                    if (index < chaptersInBucket.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Proyek Tab (clean Word-style folder/notebook list)
                    if (filteredProjects.isEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                                AvenoteEmptyState(
                                    title = if (searchQuery.isBlank()) "Belum ada proyek" else "Proyek tidak ditemukan",
                                    subtitle = if (searchQuery.isBlank()) {
                                        "Kelompokkan novel, cerpen, atau naskah panjang ke dalam folder proyek."
                                    } else {
                                        "Coba kata kunci lain untuk menemukan proyek."
                                    },
                                    actionLabel = if (searchQuery.isBlank()) "Buat Proyek" else null,
                                    onAction = if (searchQuery.isBlank()) {
                                        { showCreateDialog = true }
                                    } else null,
                                    icon = LucideIcons.Folder
                                )
                            }
                        }
                    } else {
                        item(key = "projects_summary_header") {
                            Text(
                                text = "${filteredProjects.size} proyek · ${allNotesCountLabel(allNotes.size, totalCharactersCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
                            )
                        }
                        itemsIndexed(filteredProjects, key = { _, stats -> "pr_${stats.project.id}" }) { index, stats ->
                            Column {
                                WordProjectRow(
                                    stats = stats,
                                    onOpen = { onOpenProject(stats.project.id) },
                                    onEdit = { editingProject = stats.project },
                                    onLabel = { labelingProject = stats.project },
                                    onExportTxt = { onExportProjectTxt(stats.project.id) },
                                    onDelete = { deletingProject = stats.project }
                                )
                                if (index < filteredProjects.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                        if (searchQuery.isBlank()) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { showCreateDialog = true }
                                        .padding(horizontal = 16.dp, vertical = 13.dp)
                                        .testTag("add_project_text_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = LucideIcons.Plus,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Buat proyek baru",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Small, transparent animated Avenote wordmark accent (no background box)
                item(key = "home_wordmark_accent") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedWordmarkAccent(
                            width = 58.dp,
                            height = 23.dp,
                            baseAlpha = 0.88f,
                            enableFloat = true
                        )
                    }
                }
            }
        }

        // 4. Classic Microsoft Word Mobile Bottom-Right "+" FAB
        FloatingActionButton(
            onClick = { showQuickCreateSheet = true },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 4.dp,
                pressedElevation = 6.dp
            ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 98.dp)
                .testTag("create_project_fab")
        ) {
            Icon(
                imageVector = LucideIcons.Plus,
                contentDescription = "Buat baru",
                modifier = Modifier.size(24.dp)
            )
        }
    }

    if (showQuickCreateSheet) {
        val targetProject = latestProject ?: projectsWithStats.firstOrNull()?.project
        WordQuickCreateSheet(
            defaultProjectTitle = targetProject?.title,
            onCreateChapter = {
                showQuickCreateSheet = false
                if (targetProject != null && onCreateQuickChapter != null) {
                    onCreateQuickChapter(targetProject.id)
                } else {
                    showCreateDialog = true
                }
            },
            onCreateProject = {
                showQuickCreateSheet = false
                showCreateDialog = true
            },
            onOpenNotes = {
                showQuickCreateSheet = false
                onJumpToNotes()
            },
            onOpenCharacters = {
                showQuickCreateSheet = false
                onJumpToCharacters()
            },
            onDismiss = { showQuickCreateSheet = false }
        )
    }

    if (showProfileSheet) {
        WriterProfileSheet(
            preferences = preferences,
            totalWords = totalWordsAll,
            wordsToday = wordsUpdatedToday,
            projectCount = projectsWithStats.size,
            chapterCount = recentChapters.size,
            noteCount = allNotes.size,
            characterCount = totalCharactersCount,
            onSaveProfile = onSaveProfile,
            onOpenSettings = onJumpToSettings,
            onExportBackup = onExportBackupJson,
            onDismiss = { showProfileSheet = false }
        )
    }

    if (showCreateDialog) {
        ProjectEditorDialog(
            initial = null,
            onDismiss = { showCreateDialog = false },
            onSave = { title, genre, synopsis, colorHex, target ->
                showCreateDialog = false
                onSaveProject(0L, title, genre, synopsis, colorHex, target, true)
            }
        )
    }

    editingProject?.let { project ->
        ProjectEditorDialog(
            initial = project,
            onDismiss = { editingProject = null },
            onSave = { title, genre, synopsis, colorHex, target ->
                editingProject = null
                onSaveProject(project.id, title, genre, synopsis, colorHex, target, false)
            }
        )
    }

    deletingProject?.let { project ->
        ConfirmDeleteDialog(
            title = "Hapus proyek?",
            message = "Proyek \"${project.title}\" beserta seluruh bab di dalamnya akan dihapus permanen. Catatan dan karakter terkait tetap tersimpan sebagai Umum.",
            onConfirm = {
                deletingProject = null
                onDeleteProject(project)
            },
            onDismiss = { deletingProject = null }
        )
    }

    labelingProject?.let { project ->
        LabelPickerBottomSheet(
            targetTitle = project.title,
            currentLabelsRaw = project.labels,
            suggestedLabels = allUsedLabels,
            onSaveLabels = { encoded ->
                labelingProject = null
                onUpdateProjectLabels(project, encoded)
            },
            onDismiss = { labelingProject = null }
        )
    }

    labelingChapter?.let { chapter ->
        LabelPickerBottomSheet(
            targetTitle = chapter.title,
            currentLabelsRaw = chapter.labels,
            suggestedLabels = allUsedLabels,
            onSaveLabels = { encoded ->
                labelingChapter = null
                onUpdateChapterLabels(chapter, encoded)
            },
            onDismiss = { labelingChapter = null }
        )
    }
}

private fun allNotesCountLabel(noteCount: Int, charCount: Int): String =
    "$noteCount catatan · $charCount karakter"

@Composable
private fun WordUnderlineTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(top = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.5.sp
            ),
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
        )
    }
}

@Composable
private fun WordDocumentIcon(
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
    ) {
        // Subtle Word-like top blue header band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(accent.copy(alpha = 0.85f))
        )
        // Clean minimal horizontal document lines
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.35f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f))
            )
        }
    }
}

@Composable
private fun WordRecentChapterRow(
    chapter: ChapterEntity,
    projectTitle: String,
    accent: Color,
    onOpen: () -> Unit,
    onOpenProject: () -> Unit,
    onLabel: () -> Unit,
    onExportTxt: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(start = 16.dp, end = 6.dp, top = 11.dp, bottom = 11.dp)
            .testTag("recent_chapter_row_${chapter.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WordDocumentIcon(
            accent = accent,
            modifier = Modifier.size(width = 36.dp, height = 44.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chapter.title.ifBlank { "Tanpa judul" },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$projectTitle · ${formatNumberId(chapter.wordCount)} kata · ${formatRelativeTimeId(chapter.updatedAt)}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (chapter.labels.isNotBlank()) {
                Spacer(modifier = Modifier.height(5.dp))
                LabelRowChips(rawLabels = chapter.labels, maxVisible = 3)
            }
        }

        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = LucideIcons.MoreHorizontal,
                    contentDescription = "Opsi dokumen",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                DropdownMenuItem(
                    text = { Text("Buka dokumen", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.FileText, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onOpen()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Beri label", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.Tag, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onLabel()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Buka proyek", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.Folder, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onOpenProject()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Ekspor ke TXT", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.Download, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onExportTxt()
                    }
                )
            }
        }
    }
}

@Composable
private fun WordProjectRow(
    stats: ProjectWithStats,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onLabel: () -> Unit,
    onExportTxt: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val accent = parseHexColor(stats.project.colorHex)
    val progress = (stats.totalWords.toFloat() / stats.project.targetWordCount.coerceAtLeast(100)).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("project_row_${stats.project.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 42.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = LucideIcons.Folder,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stats.project.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${stats.project.genre} · ${stats.chapterCount} bab · ${formatNumberId(stats.totalWords)} kata · ${formatRelativeTimeId(stats.project.updatedAt)}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (stats.project.labels.isNotBlank()) {
                Spacer(modifier = Modifier.height(5.dp))
                LabelRowChips(rawLabels = stats.project.labels, maxVisible = 3)
            }
            if (stats.totalWords > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(3.dp)
                        .clip(CircleShape),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.14f),
                    strokeCap = StrokeCap.Round
                )
            }
        }

        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = LucideIcons.MoreHorizontal,
                    contentDescription = "Opsi proyek",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                DropdownMenuItem(
                    text = { Text("Beri label", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.Tag, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onLabel()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Edit proyek", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.PenLine, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Ekspor TXT", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.Download, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onExportTxt()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Hapus proyek", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(LucideIcons.Trash2, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WordQuickCreateSheet(
    defaultProjectTitle: String?,
    onCreateChapter: () -> Unit,
    onCreateProject: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenCharacters: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Buat Baru",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))

            QuickCreateOptionRow(
                icon = LucideIcons.FileText,
                title = "Dokumen Kosong (Bab Baru)",
                subtitle = defaultProjectTitle?.let { "Tambahkan ke proyek \"$it\"" }
                    ?: "Buat proyek baru terlebih dahulu",
                tint = BrandBlue,
                onClick = onCreateChapter,
                testTag = "quick_create_chapter"
            )
            QuickCreateOptionRow(
                icon = LucideIcons.Folder,
                title = "Proyek Baru",
                subtitle = "Kelompokkan novel, cerpen, atau naskah panjang",
                tint = BrandBlue,
                onClick = onCreateProject,
                testTag = "quick_create_project"
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
            QuickCreateOptionRow(
                icon = LucideIcons.StickyNote,
                title = "Catatan & Ide",
                subtitle = "Simpan potongan dialog atau ide adegan",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onOpenNotes,
                testTag = "quick_notes_button"
            )
            QuickCreateOptionRow(
                icon = LucideIcons.Users,
                title = "Profil Karakter",
                subtitle = "Kelola tokoh lengkap dengan foto & biodata",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onOpenCharacters,
                testTag = "quick_characters_button"
            )
        }
    }
}

@Composable
private fun QuickCreateOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = LucideIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    project: ProjectEntity,
    allProjects: List<ProjectEntity> = listOf(project),
    chapters: List<ChapterEntity>,
    notes: List<NoteEntity>,
    characters: List<CharacterEntity>,
    onBack: () -> Unit,
    onEditProject: (title: String, genre: String, synopsis: String, colorHex: String, target: Int) -> Unit,
    onDeleteProject: () -> Unit,
    onCreateChapter: (String) -> Unit,
    onOpenChapter: (Long) -> Unit,
    onRenameChapter: (ChapterEntity, String) -> Unit,
    onDeleteChapter: (ChapterEntity) -> Unit,
    onExportProjectTxt: () -> Unit,
    onExportChapterTxt: (ChapterEntity) -> Unit,
    onSaveCharacter: (CharacterEntity) -> Unit = {},
    onDeleteCharacter: (CharacterEntity) -> Unit = {},
    onSaveNote: (NoteEntity) -> Unit = {},
    onTogglePinNote: (NoteEntity) -> Unit = {},
    onDeleteNote: (NoteEntity) -> Unit = {},
    onUpdateProjectLabels: (ProjectEntity, String) -> Unit = { _, _ -> },
    onUpdateChapterLabels: (ChapterEntity, String) -> Unit = { _, _ -> },
    onOpenNotesTab: () -> Unit,
    onOpenCharactersTab: () -> Unit
) {
    BackHandler { onBack() }

    var detailTab by remember { mutableIntStateOf(0) } // 0 = Bab, 1 = Karakter, 2 = Catatan
    var showEditProject by remember { mutableStateOf(false) }
    var showDeleteProject by remember { mutableStateOf(false) }
    var showNewChapterDialog by remember { mutableStateOf(false) }
    var showProjectLabelSheet by remember { mutableStateOf(false) }
    var labelingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var renamingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var deletingChapter by remember { mutableStateOf<ChapterEntity?>(null) }

    var showCharacterSheet by remember { mutableStateOf(false) }
    var editingCharacter by remember { mutableStateOf<CharacterEntity?>(null) }
    var deletingCharacter by remember { mutableStateOf<CharacterEntity?>(null) }

    var showNoteSheet by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var deletingNote by remember { mutableStateOf<NoteEntity?>(null) }

    val existingDetailLabels = remember(project.labels, chapters) {
        LabelCodec.parse(project.labels) + chapters.flatMap { LabelCodec.parse(it.labels) }
    }

    val accent = parseHexColor(project.colorHex)
    val totalWords = remember(chapters) { chapters.sumOf { it.wordCount } }
    val progressPct = ((totalWords.toFloat() / project.targetWordCount.coerceAtLeast(100)).coerceIn(0f, 1f) * 100).toInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .metrolistAmbientWash(accent = accent, washHeight = 310.dp)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("project_detail_back_button")) {
                            Icon(LucideIcons.ArrowLeft, contentDescription = "Kembali", modifier = Modifier.size(20.dp))
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showProjectLabelSheet = true },
                            modifier = Modifier.testTag("project_label_button")
                        ) {
                            Icon(LucideIcons.Tag, contentDescription = "Beri label proyek", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = onExportProjectTxt,
                            modifier = Modifier.testTag("export_project_txt_button")
                        ) {
                            Icon(LucideIcons.Download, contentDescription = "Ekspor TXT", modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = { showEditProject = true }) {
                            Icon(LucideIcons.PenLine, contentDescription = "Edit proyek", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { showDeleteProject = true }) {
                            Icon(
                                LucideIcons.Trash2,
                                contentDescription = "Hapus proyek",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Soft gradient project summary banner (Metrolist accent card feel)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.16f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = accent.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(18.dp)
                    ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = project.genre,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = BentoInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${chapters.size} bab · ${formatNumberId(totalWords)} / ${formatNumberId(project.targetWordCount)} kata ($progressPct%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = BentoSubInk
                        )
                    }

                    if (project.labels.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LabelRowChips(
                            rawLabels = project.labels,
                            maxVisible = 5,
                            modifier = Modifier.clickable { showProjectLabelSheet = true }
                        )
                    }

                    if (project.synopsis.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = project.synopsis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BentoInk
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { (progressPct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape),
                        color = BrandBlue,
                        trackColor = Color.White.copy(alpha = 0.7f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            // Inline Project Workspace Underline Tabs: Bab | Karakter | Catatan
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        WordUnderlineTab(
                            label = "Bab (${chapters.size})",
                            selected = detailTab == 0,
                            onClick = { detailTab = 0 },
                            testTag = "project_tab_chapters"
                        )
                        WordUnderlineTab(
                            label = "Karakter (${characters.size})",
                            selected = detailTab == 1,
                            onClick = { detailTab = 1 },
                            testTag = "project_tab_characters"
                        )
                        WordUnderlineTab(
                            label = "Catatan (${notes.size})",
                            selected = detailTab == 2,
                            onClick = { detailTab = 2 },
                            testTag = "project_tab_notes"
                        )
                    }
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                    )
                }
            }

            when (detailTab) {
                0 -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daftar Bab",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showNewChapterDialog = true }
                                    .testTag("add_chapter_fab"),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(LucideIcons.Plus, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Bab baru",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (chapters.isEmpty()) {
                        item {
                            AvenoteEmptyState(
                                title = "Belum ada bab",
                                subtitle = "Tambahkan bab pertamamu dan mulai menulis.",
                                actionLabel = "Buat Bab 1",
                                onAction = { onCreateChapter("Bab 1") },
                                icon = LucideIcons.FileText
                            )
                        }
                    } else {
                        itemsIndexed(chapters, key = { _, ch -> "ch_${ch.id}" }) { idx, chapter ->
                            Column {
                                WordChapterRow(
                                    number = idx + 1,
                                    chapter = chapter,
                                    accent = accent,
                                    onOpen = { onOpenChapter(chapter.id) },
                                    onLabel = { labelingChapter = chapter },
                                    onRename = { renamingChapter = chapter },
                                    onExportTxt = { onExportChapterTxt(chapter) },
                                    onDelete = { deletingChapter = chapter }
                                )
                                if (idx < chapters.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 54.dp),
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Karakter di Proyek Ini",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        editingCharacter = null
                                        showCharacterSheet = true
                                    }
                                    .testTag("project_add_character_button"),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(LucideIcons.Plus, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Karakter",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (characters.isEmpty()) {
                        item {
                            AvenoteEmptyState(
                                title = "Belum ada karakter",
                                subtitle = "Tambahkan tokoh cerita langsung di proyek \"${project.title}\" biar mudah dilihat saat menulis.",
                                actionLabel = "Tambah Karakter",
                                onAction = {
                                    editingCharacter = null
                                    showCharacterSheet = true
                                },
                                icon = LucideIcons.Users
                            )
                        }
                    } else {
                        itemsIndexed(characters, key = { _, ch -> "char_${ch.id}" }) { idx, character ->
                            Column {
                                CharacterWordRow(
                                    character = character,
                                    projectTitle = null,
                                    onClick = {
                                        editingCharacter = character
                                        showCharacterSheet = true
                                    },
                                    onDelete = { deletingCharacter = character }
                                )
                                if (idx < characters.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 60.dp),
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Catatan di Proyek Ini",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        editingNote = null
                                        showNoteSheet = true
                                    }
                                    .testTag("project_add_note_button"),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(LucideIcons.Plus, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Catatan",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (notes.isEmpty()) {
                        item {
                            AvenoteEmptyState(
                                title = "Belum ada catatan",
                                subtitle = "Simpan ide adegan, dialog, atau riset khusus untuk \"${project.title}\".",
                                actionLabel = "Tambah Catatan",
                                onAction = {
                                    editingNote = null
                                    showNoteSheet = true
                                },
                                icon = LucideIcons.StickyNote
                            )
                        }
                    } else {
                        itemsIndexed(notes, key = { _, n -> "note_${n.id}" }) { idx, note ->
                            Column {
                                NoteWordRow(
                                    note = note,
                                    projectTitle = null,
                                    onClick = {
                                        editingNote = note
                                        showNoteSheet = true
                                    },
                                    onTogglePin = { onTogglePinNote(note) },
                                    onDelete = { deletingNote = note }
                                )
                                if (idx < notes.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (showCharacterSheet) {
        CharacterEditorBottomSheet(
            initial = editingCharacter,
            projects = allProjects,
            defaultProjectId = project.id,
            onDismiss = {
                showCharacterSheet = false
                editingCharacter = null
            },
            onSave = { updated ->
                showCharacterSheet = false
                editingCharacter = null
                onSaveCharacter(updated)
            }
        )
    }

    deletingCharacter?.let { ch ->
        ConfirmDeleteDialog(
            title = "Hapus karakter?",
            message = "Profil \"${ch.name}\" akan dihapus permanen.",
            onConfirm = {
                deletingCharacter = null
                onDeleteCharacter(ch)
            },
            onDismiss = { deletingCharacter = null }
        )
    }

    if (showNoteSheet) {
        NoteEditorBottomSheet(
            initial = editingNote,
            projects = allProjects,
            defaultProjectId = project.id,
            onDismiss = {
                showNoteSheet = false
                editingNote = null
            },
            onSave = { updated ->
                showNoteSheet = false
                editingNote = null
                onSaveNote(updated)
            }
        )
    }

    deletingNote?.let { note ->
        ConfirmDeleteDialog(
            title = "Hapus catatan?",
            message = "Catatan \"${note.title}\" akan dihapus permanen.",
            onConfirm = {
                deletingNote = null
                onDeleteNote(note)
            },
            onDismiss = { deletingNote = null }
        )
    }

    if (showEditProject) {
        ProjectEditorDialog(
            initial = project,
            onDismiss = { showEditProject = false },
            onSave = { title, genre, synopsis, colorHex, target ->
                showEditProject = false
                onEditProject(title, genre, synopsis, colorHex, target)
            }
        )
    }

    if (showDeleteProject) {
        ConfirmDeleteDialog(
            title = "Hapus proyek ini?",
            message = "Seluruh bab di \"${project.title}\" akan ikut terhapus.",
            onConfirm = {
                showDeleteProject = false
                onDeleteProject()
            },
            onDismiss = { showDeleteProject = false }
        )
    }

    if (showNewChapterDialog) {
        SimpleTitleDialog(
            dialogTitle = "Tambah Bab Baru",
            initialTitle = "Bab ${chapters.size + 1}",
            confirmLabel = "Buat & Tulis",
            onDismiss = { showNewChapterDialog = false },
            onConfirm = { title ->
                showNewChapterDialog = false
                onCreateChapter(title)
            }
        )
    }

    renamingChapter?.let { ch ->
        SimpleTitleDialog(
            dialogTitle = "Ubah Judul Bab",
            initialTitle = ch.title,
            confirmLabel = "Simpan",
            onDismiss = { renamingChapter = null },
            onConfirm = { title ->
                renamingChapter = null
                onRenameChapter(ch, title)
            }
        )
    }

    deletingChapter?.let { ch ->
        ConfirmDeleteDialog(
            title = "Hapus bab?",
            message = "Bab \"${ch.title}\" akan dihapus permanen.",
            onConfirm = {
                deletingChapter = null
                onDeleteChapter(ch)
            },
            onDismiss = { deletingChapter = null }
        )
    }

    if (showProjectLabelSheet) {
        LabelPickerBottomSheet(
            targetTitle = project.title,
            currentLabelsRaw = project.labels,
            suggestedLabels = existingDetailLabels,
            onSaveLabels = { encoded ->
                showProjectLabelSheet = false
                onUpdateProjectLabels(project, encoded)
            },
            onDismiss = { showProjectLabelSheet = false }
        )
    }

    labelingChapter?.let { chapter ->
        LabelPickerBottomSheet(
            targetTitle = chapter.title,
            currentLabelsRaw = chapter.labels,
            suggestedLabels = existingDetailLabels,
            onSaveLabels = { encoded ->
                labelingChapter = null
                onUpdateChapterLabels(chapter, encoded)
            },
            onDismiss = { labelingChapter = null }
        )
    }
}

@Composable
private fun WordChapterRow(
    number: Int,
    chapter: ChapterEntity,
    accent: Color,
    onOpen: () -> Unit,
    onLabel: () -> Unit,
    onRename: () -> Unit,
    onExportTxt: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(vertical = 11.dp)
            .testTag("chapter_card_${chapter.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val preview = chapter.content.replace("\n", " ").trim()
            if (preview.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${formatNumberId(chapter.wordCount)} kata · ${formatRelativeTimeId(chapter.updatedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
            )
            if (chapter.labels.isNotBlank()) {
                Spacer(modifier = Modifier.height(5.dp))
                LabelRowChips(rawLabels = chapter.labels, maxVisible = 3)
            }
        }
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = LucideIcons.MoreHorizontal,
                    contentDescription = "Opsi bab",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                DropdownMenuItem(
                    text = { Text("Beri label", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.Tag, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onLabel()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Ubah judul", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.PenLine, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onRename()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Ekspor ke TXT", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(LucideIcons.Download, null, modifier = Modifier.size(16.dp)) },
                    onClick = {
                        menuExpanded = false
                        onExportTxt()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Hapus bab", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(LucideIcons.Trash2, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}

@Composable
private fun ProjectEditorDialog(
    initial: ProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, genre: String, synopsis: String, colorHex: String, target: Int) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var genre by remember { mutableStateOf(initial?.genre ?: "Fiksi") }
    var synopsis by remember { mutableStateOf(initial?.synopsis.orEmpty()) }
    var colorHex by remember { mutableStateOf(initial?.colorHex ?: "#6D5CE7") }
    var targetText by remember { mutableStateOf((initial?.targetWordCount ?: 5000).toString()) }
    var showError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial == null) "Proyek Baru" else "Edit Proyek",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = { Text("Judul proyek") },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Judul wajib diisi") }
                    } else null,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("project_title_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = genre,
                        onValueChange = { genre = it },
                        label = { Text("Genre") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Target kata") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Deskripsi singkat") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Warna penanda",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AccentColorPickerRow(selectedHex = colorHex, onSelect = { colorHex = it })
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        val target = targetText.toIntOrNull()?.coerceAtLeast(100) ?: 5000
                        onSave(title, genre, synopsis, colorHex, target)
                    }
                },
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("save_project_button")
            ) {
                Text(if (initial == null) "Buat" else "Simpan")
            }
        }
    )
}

@Composable
private fun SimpleTitleDialog(
    dialogTitle: String,
    initialTitle: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(dialogTitle, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul bab") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_title_dialog_input")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title) },
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("confirm_chapter_title_button")
            ) {
                Text(confirmLabel)
            }
        }
    )
}
