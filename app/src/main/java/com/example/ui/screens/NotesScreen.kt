package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoteCategory
import com.example.data.NoteEntity
import com.example.data.ProjectEntity
import com.example.ui.components.AvenoteEmptyState
import com.example.ui.components.AvenoteSearchField
import com.example.ui.components.CircleIconAction
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LucideIcons
import com.example.ui.components.MinimalFilterPill
import com.example.ui.components.ProjectTagSelectorRow
import com.example.ui.components.formatRelativeTimeId
import com.example.ui.components.metrolistAmbientWash
import com.example.ui.components.parseHexColor

@Composable
fun NotesScreen(
    notes: List<NoteEntity>,
    projects: List<ProjectEntity>,
    onSaveNote: (NoteEntity) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<NoteCategory?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var deletingNote by remember { mutableStateOf<NoteEntity?>(null) }

    val projectNameById = remember(projects) { projects.associateBy { it.id } }

    val filteredNotes = remember(notes, searchQuery, selectedCategory) {
        notes.filter { note ->
            val matchCat = selectedCategory == null ||
                note.category.equals(selectedCategory!!.name, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .metrolistAmbientWash(washHeight = 250.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Catatan",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${notes.size} ide, dialog, dan potongan adegan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircleIconAction(
                            icon = if (searchExpanded) LucideIcons.X else LucideIcons.Search,
                            contentDescription = "Cari catatan",
                            onClick = {
                                searchExpanded = !searchExpanded
                                if (!searchExpanded) searchQuery = ""
                            },
                            containerColor = if (searchExpanded) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            iconTint = if (searchExpanded) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                            borderColor = if (searchExpanded) Color.Transparent else MaterialTheme.colorScheme.outline,
                            testTag = "notes_search_toggle"
                        )
                        CircleIconAction(
                            icon = LucideIcons.Plus,
                            contentDescription = "Tambah catatan",
                            onClick = {
                                editingNote = null
                                showEditorSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            iconTint = MaterialTheme.colorScheme.onPrimary,
                            borderColor = null,
                            testTag = "create_note_fab"
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = searchExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    AvenoteSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Cari ide, dialog, atau adegan...",
                        testTag = "notes_search_input"
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MinimalFilterPill(
                        label = "Semua",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    NoteCategory.entries.forEach { category ->
                        val catColor = parseHexColor(category.colorHex)
                        MinimalFilterPill(
                            label = category.label,
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            dotColor = catColor
                        )
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    AvenoteEmptyState(
                        title = if (notes.isEmpty()) "Belum ada catatan" else "Tidak ada hasil",
                        subtitle = if (notes.isEmpty()) {
                            "Simpan ide cepat, potongan dialog, atau sketsa adegan di sini."
                        } else {
                            "Coba ubah filter kategori atau kata kunci pencarian."
                        },
                        actionLabel = if (notes.isEmpty()) "Buat Catatan" else null,
                        onAction = if (notes.isEmpty()) {
                            {
                                editingNote = null
                                showEditorSheet = true
                            }
                        } else null,
                        icon = LucideIcons.StickyNote
                    )
                }
            } else {
                itemsIndexed(filteredNotes, key = { _, n -> n.id }) { idx, note ->
                    Column {
                        NoteWordRow(
                            note = note,
                            projectTitle = note.projectId?.let { projectNameById[it]?.title },
                            onClick = {
                                editingNote = note
                                showEditorSheet = true
                            },
                            onTogglePin = { onTogglePin(note) },
                            onDelete = { deletingNote = note }
                        )
                        if (idx < filteredNotes.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        NoteEditorBottomSheet(
            initial = editingNote,
            projects = projects,
            onDismiss = {
                showEditorSheet = false
                editingNote = null
            },
            onSave = { updated ->
                showEditorSheet = false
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
}

@Composable
internal fun NoteWordRow(
    note: NoteEntity,
    projectTitle: String?,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val category = NoteCategory.fromName(note.category)
    val catColor = parseHexColor(category.colorHex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag("note_card_${note.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = catColor.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(catColor)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = catColor
                    )
                }
            }
            if (!projectTitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = projectTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 140.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = LucideIcons.Pin,
                    contentDescription = if (note.isPinned) "Lepas sematan" else "Sematkan catatan",
                    tint = if (note.isPinned) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(16.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = LucideIcons.Trash2,
                    contentDescription = "Hapus catatan",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Text(
            text = note.title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (note.content.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = formatRelativeTimeId(note.updatedAt),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NoteEditorBottomSheet(
    initial: NoteEntity?,
    projects: List<ProjectEntity>,
    defaultProjectId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (NoteEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var content by remember { mutableStateOf(initial?.content.orEmpty()) }
    var category by remember { mutableStateOf(NoteCategory.fromName(initial?.category ?: NoteCategory.IDE.name)) }
    var selectedProjectId by remember { mutableStateOf(initial?.projectId ?: defaultProjectId) }
    var isPinned by remember { mutableStateOf(initial?.isPinned ?: false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Catatan Baru" else "Edit Catatan",
                style = MaterialTheme.typography.headlineMedium
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoteCategory.entries.forEach { cat ->
                    val color = parseHexColor(cat.colorHex)
                    MinimalFilterPill(
                        label = cat.label,
                        selected = category == cat,
                        onClick = { category = cat },
                        dotColor = color
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul catatan") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input")
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Tulis ide, dialog, atau potongan adegan...") },
                minLines = 5,
                maxLines = 12,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_content_input")
            )

            if (projects.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tautkan ke proyek",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ProjectTagSelectorRow(
                        projects = projects,
                        selectedProjectId = selectedProjectId,
                        onSelect = { selectedProjectId = it }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            NoteEntity(
                                id = initial?.id ?: 0L,
                                projectId = selectedProjectId,
                                title = title,
                                content = content,
                                category = category.name,
                                isPinned = isPinned,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    },
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("save_note_button")
                ) {
                    Text("Simpan")
                }
            }
        }
    }
}
