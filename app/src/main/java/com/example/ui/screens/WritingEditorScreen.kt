package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File
import com.example.data.AvenoteRepository
import com.example.data.CharacterEntity
import com.example.data.EditorFontOption
import com.example.data.FormatSpan
import com.example.data.NoteCategory
import com.example.data.NoteEntity
import com.example.data.RichTextCodec
import com.example.data.UserPreferences
import com.example.ui.components.LucideIcons
import com.example.ui.components.formatNumberId
import com.example.ui.components.initialsFromName
import com.example.ui.components.parseHexColor
import com.example.ui.theme.resolveEditorFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class EditorSnapshot(
    val text: String,
    val spans: List<FormatSpan>,
    val selection: TextRange
)

private enum class SaveStatus {
    SAVED, PENDING, SAVING
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingEditorScreen(
    chapterId: Long,
    projectId: Long,
    repository: AvenoteRepository,
    preferences: UserPreferences,
    projectNotes: List<NoteEntity>,
    projectCharacters: List<CharacterEntity>,
    onBack: () -> Unit,
    onExportChapterTxt: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var isLoaded by remember(chapterId) { mutableStateOf(false) }
    var projectTitle by remember(chapterId) { mutableStateOf("") }
    var chapterTitle by remember(chapterId) { mutableStateOf("") }
    var spans by remember(chapterId) { mutableStateOf<List<FormatSpan>>(emptyList()) }
    var textFieldValue by remember(chapterId) { mutableStateOf(TextFieldValue("")) }

    var activeBold by remember { mutableStateOf(false) }
    var activeItalic by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf(false) }
    var showReferenceSheet by remember { mutableStateOf(false) }
    var saveStatus by remember { mutableStateOf(SaveStatus.SAVED) }
    var editVersion by remember(chapterId) { mutableIntStateOf(0) }

    val undoStack = remember(chapterId) { mutableStateListOf<EditorSnapshot>() }
    val redoStack = remember(chapterId) { mutableStateListOf<EditorSnapshot>() }

    fun pushUndoSnapshot() {
        val snap = EditorSnapshot(textFieldValue.text, spans, textFieldValue.selection)
        if (undoStack.lastOrNull()?.text == snap.text && undoStack.lastOrNull()?.spans == snap.spans) {
            return
        }
        undoStack.add(snap)
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
    }

    suspend fun persistNow() {
        if (!isLoaded) return
        saveStatus = SaveStatus.SAVING
        repository.updateChapterContent(
            chapterId = chapterId,
            projectId = projectId,
            title = chapterTitle,
            content = textFieldValue.text,
            formattingJson = RichTextCodec.encode(spans)
        )
        saveStatus = SaveStatus.SAVED
    }

    fun handleBack() {
        scope.launch {
            persistNow()
            onBack()
        }
    }

    BackHandler { handleBack() }

    LaunchedEffect(chapterId) {
        val chapter = repository.getChapter(chapterId)
        val project = repository.getProject(projectId)
        projectTitle = project?.title.orEmpty()
        if (chapter != null) {
            chapterTitle = chapter.title
            val decodedSpans = RichTextCodec.decode(chapter.formattingJson, chapter.content.length)
            spans = decodedSpans
            textFieldValue = TextFieldValue(
                annotatedString = RichTextCodec.buildAnnotatedString(chapter.content, decodedSpans),
                selection = TextRange(chapter.content.length)
            )
        }
        isLoaded = true
    }

    LaunchedEffect(editVersion, isLoaded) {
        if (!isLoaded || editVersion == 0) return@LaunchedEffect
        saveStatus = SaveStatus.PENDING
        delay(600)
        persistNow()
    }

    DisposableEffect(chapterId) {
        onDispose {
            if (isLoaded && saveStatus != SaveStatus.SAVED) {
                val titleSnapshot = chapterTitle
                val textSnapshot = textFieldValue.text
                val formattingSnapshot = RichTextCodec.encode(spans)
                scope.launch {
                    repository.updateChapterContent(
                        chapterId = chapterId,
                        projectId = projectId,
                        title = titleSnapshot,
                        content = textSnapshot,
                        formattingJson = formattingSnapshot
                    )
                }
            }
        }
    }

    val wordCount by remember {
        derivedStateOf { RichTextCodec.countWords(textFieldValue.text) }
    }
    val charCount by remember {
        derivedStateOf { textFieldValue.text.length }
    }

    val hasSelection = textFieldValue.selection.start != textFieldValue.selection.end
    val isBoldHighlighted = if (hasSelection) {
        RichTextCodec.isSelectionAllBold(
            textFieldValue.text.length,
            spans,
            textFieldValue.selection.start,
            textFieldValue.selection.end
        )
    } else {
        activeBold
    }
    val isItalicHighlighted = if (hasSelection) {
        RichTextCodec.isSelectionAllItalic(
            textFieldValue.text.length,
            spans,
            textFieldValue.selection.start,
            textFieldValue.selection.end
        )
    } else {
        activeItalic
    }

    val editorFontFamily = remember(preferences.editorFont) {
        resolveEditorFontFamily(preferences.editorFont)
    }

    val toggleBoldAction: () -> Unit = {
        if (hasSelection) {
            pushUndoSnapshot()
            val updated = RichTextCodec.toggleRangeStyle(
                textLength = textFieldValue.text.length,
                spans = spans,
                selStart = textFieldValue.selection.start,
                selEnd = textFieldValue.selection.end,
                toggleBold = true
            )
            spans = updated
            textFieldValue = textFieldValue.copy(
                annotatedString = RichTextCodec.buildAnnotatedString(textFieldValue.text, updated)
            )
            editVersion++
        } else {
            activeBold = !activeBold
        }
    }

    val toggleItalicAction: () -> Unit = {
        if (hasSelection) {
            pushUndoSnapshot()
            val updated = RichTextCodec.toggleRangeStyle(
                textLength = textFieldValue.text.length,
                spans = spans,
                selStart = textFieldValue.selection.start,
                selEnd = textFieldValue.selection.end,
                toggleItalic = true
            )
            spans = updated
            textFieldValue = textFieldValue.copy(
                annotatedString = RichTextCodec.buildAnnotatedString(textFieldValue.text, updated)
            )
            editVersion++
        } else {
            activeItalic = !activeItalic
        }
    }

    val undoAction: () -> Unit = {
        if (undoStack.isNotEmpty()) {
            redoStack.add(EditorSnapshot(textFieldValue.text, spans, textFieldValue.selection))
            val prev = undoStack.removeAt(undoStack.lastIndex)
            spans = prev.spans
            textFieldValue = TextFieldValue(
                annotatedString = RichTextCodec.buildAnnotatedString(prev.text, prev.spans),
                selection = TextRange(
                    prev.selection.start.coerceIn(0, prev.text.length),
                    prev.selection.end.coerceIn(0, prev.text.length)
                )
            )
            editVersion++
        }
    }

    val redoAction: () -> Unit = {
        if (redoStack.isNotEmpty()) {
            undoStack.add(EditorSnapshot(textFieldValue.text, spans, textFieldValue.selection))
            val next = redoStack.removeAt(redoStack.lastIndex)
            spans = next.spans
            textFieldValue = TextFieldValue(
                annotatedString = RichTextCodec.buildAnnotatedString(next.text, next.spans),
                selection = TextRange(
                    next.selection.start.coerceIn(0, next.text.length),
                    next.selection.end.coerceIn(0, next.text.length)
                )
            )
            editVersion++
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        color = MaterialTheme.colorScheme.surface
    ) {
        if (!isLoaded) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = !focusMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { handleBack() },
                            modifier = Modifier.testTag("editor_back_button")
                        ) {
                            Icon(
                                imageVector = LucideIcons.ArrowLeft,
                                contentDescription = "Kembali",
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = projectTitle.ifBlank { "Avenote" },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val statusIcon = when (saveStatus) {
                                    SaveStatus.SAVED -> LucideIcons.CheckCircle2
                                    SaveStatus.SAVING -> LucideIcons.RefreshCw
                                    SaveStatus.PENDING -> LucideIcons.Clock
                                }
                                val statusColor = when (saveStatus) {
                                    SaveStatus.SAVED -> MaterialTheme.colorScheme.secondary
                                    SaveStatus.SAVING -> MaterialTheme.colorScheme.primary
                                    SaveStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                val statusText = when (saveStatus) {
                                    SaveStatus.SAVED -> "Tersimpan otomatis"
                                    SaveStatus.SAVING -> "Menyimpan..."
                                    SaveStatus.PENDING -> "Mengetik..."
                                }
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    modifier = Modifier.testTag("editor_save_status")
                                )
                            }
                        }

                        IconButton(
                            onClick = undoAction,
                            enabled = undoStack.isNotEmpty(),
                            modifier = Modifier.testTag("editor_undo_button")
                        ) {
                            Icon(
                                imageVector = LucideIcons.Undo2,
                                contentDescription = "Urungkan (Undo)",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = redoAction,
                            enabled = redoStack.isNotEmpty(),
                            modifier = Modifier.testTag("editor_redo_button")
                        ) {
                            Icon(
                                imageVector = LucideIcons.Redo2,
                                contentDescription = "Ulangi (Redo)",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { showReferenceSheet = true },
                            modifier = Modifier.testTag("editor_reference_button")
                        ) {
                            Icon(
                                imageVector = LucideIcons.PanelRight,
                                contentDescription = "Referensi proyek",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    persistNow()
                                    onExportChapterTxt()
                                }
                            },
                            modifier = Modifier.testTag("editor_export_txt_button")
                        ) {
                            Icon(
                                imageVector = LucideIcons.Download,
                                contentDescription = "Ekspor bab ke TXT",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = { focusMode = true },
                            modifier = Modifier.testTag("editor_focus_mode_button")
                        ) {
                            Icon(
                                imageVector = LucideIcons.Maximize2,
                                contentDescription = "Mode fokus",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = focusMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatNumberId(wordCount)} kata",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { focusMode = false },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = LucideIcons.Minimize2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Keluar fokus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                    ) {
                        BasicTextField(
                            value = chapterTitle,
                            onValueChange = {
                                chapterTitle = it
                                editVersion++
                            },
                            textStyle = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_chapter_title_input"),
                            decorationBox = { innerTextField ->
                                if (chapterTitle.isEmpty()) {
                                    Text(
                                        text = "Tanpa judul",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        BasicTextField(
                            value = textFieldValue,
                            onValueChange = { incoming ->
                                val oldText = textFieldValue.text
                                val newText = incoming.text
                                val updatedSpans = if (oldText != newText) {
                                    pushUndoSnapshot()
                                    val adjusted = RichTextCodec.adjustSpansForTextChange(
                                        oldText = oldText,
                                        newText = newText,
                                        oldSpans = spans,
                                        activeBold = activeBold,
                                        activeItalic = activeItalic
                                    )
                                    editVersion++
                                    adjusted
                                } else {
                                    spans
                                }
                                spans = updatedSpans
                                textFieldValue = TextFieldValue(
                                    annotatedString = RichTextCodec.buildAnnotatedString(newText, updatedSpans),
                                    selection = incoming.selection,
                                    composition = incoming.composition
                                )
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = editorFontFamily,
                                fontSize = preferences.editorFontSizeSp.sp,
                                lineHeight = (preferences.editorFontSizeSp * 1.62f).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(560.dp)
                                .testTag("editor_body_input"),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (textFieldValue.text.isEmpty()) {
                                        Text(
                                            text = "Mulai menulis di sini...\n\nGunakan tombol B atau I di bawah untuk menebalkan dan memiringkan teks.",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = editorFontFamily,
                                                fontSize = preferences.editorFontSizeSp.sp,
                                                lineHeight = (preferences.editorFontSizeSp * 1.62f).sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                }

                // Word-style Floating Formatting Ribbon
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FormatToggleButton(
                            icon = LucideIcons.Bold,
                            contentDescription = "Tebal (Bold)",
                            isActive = isBoldHighlighted,
                            onClick = toggleBoldAction,
                            testTag = "editor_bold_button"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        FormatToggleButton(
                            icon = LucideIcons.Italic,
                            contentDescription = "Miring (Italic)",
                            isActive = isItalicHighlighted,
                            onClick = toggleItalicAction,
                            testTag = "editor_italic_button"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        FormatToggleButton(
                            icon = LucideIcons.StickyNote,
                            contentDescription = "Referensi proyek",
                            isActive = false,
                            onClick = { showReferenceSheet = true },
                            testTag = "editor_toolbar_reference_button"
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.testTag("editor_word_counter_pill")
                        ) {
                            Text(
                                text = "${formatNumberId(wordCount)} kata",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showReferenceSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var refTab by remember { mutableIntStateOf(0) }
        ModalBottomSheet(
            onDismissRequest = { showReferenceSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Referensi Proyek",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TabRow(
                    selectedTabIndex = refTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = refTab == 0,
                        onClick = { refTab = 0 },
                        text = { Text("Catatan (${projectNotes.size})", style = MaterialTheme.typography.labelLarge) },
                        icon = { Icon(LucideIcons.StickyNote, null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = refTab == 1,
                        onClick = { refTab = 1 },
                        text = { Text("Karakter (${projectCharacters.size})", style = MaterialTheme.typography.labelLarge) },
                        icon = { Icon(LucideIcons.Users, null, modifier = Modifier.size(16.dp)) }
                    )
                }

                if (refTab == 0) {
                    if (projectNotes.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada catatan tertaut ke proyek ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(projectNotes, key = { it.id }) { note ->
                                val cat = NoteCategory.fromName(note.category)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.background
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = "${cat.label} · ${note.title}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (note.content.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = note.content,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (projectCharacters.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada karakter tertaut ke proyek ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(projectCharacters, key = { it.id }) { ch ->
                                val color = parseHexColor(ch.avatarColorHex)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.background
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        val charPhoto = remember(ch.photoPath) {
                                            ch.photoPath?.let { File(it) }?.takeIf { it.exists() }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(color.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (charPhoto != null) {
                                                AsyncImage(
                                                    model = charPhoto,
                                                    contentDescription = "Foto ${ch.name}",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Text(
                                                    text = initialsFromName(ch.name),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = color
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "${ch.name} (${ch.role})",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            if (ch.personality.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = ch.personality,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (ch.appearance.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "Fisik: ${ch.appearance}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
        }
    }
}

@Composable
private fun FormatToggleButton(
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(50),
        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
