package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CharacterEntity
import com.example.data.CharacterPhotoStorage
import com.example.data.ProjectEntity
import com.example.ui.components.AccentColorPickerRow
import com.example.ui.components.AvenoteEmptyState
import com.example.ui.components.AvenoteSearchField
import com.example.ui.components.CircleIconAction
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LucideIcons
import com.example.ui.components.ProjectTagSelectorRow
import com.example.ui.components.initialsFromName
import com.example.ui.components.metrolistAmbientWash
import com.example.ui.components.parseHexColor
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun CharactersScreen(
    characters: List<CharacterEntity>,
    projects: List<ProjectEntity>,
    onSaveCharacter: (CharacterEntity) -> Unit,
    onDeleteCharacter: (CharacterEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var filterProjectId by remember { mutableStateOf<Long?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var editingCharacter by remember { mutableStateOf<CharacterEntity?>(null) }
    var deletingCharacter by remember { mutableStateOf<CharacterEntity?>(null) }

    val projectById = remember(projects) { projects.associateBy { it.id } }

    val filteredCharacters = remember(characters, searchQuery, filterProjectId) {
        characters.filter { ch ->
            val matchProject = filterProjectId == null || ch.projectId == filterProjectId
            val matchQuery = searchQuery.isBlank() ||
                ch.name.contains(searchQuery, ignoreCase = true) ||
                ch.role.contains(searchQuery, ignoreCase = true) ||
                ch.personality.contains(searchQuery, ignoreCase = true)
            matchProject && matchQuery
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
                            text = "Karakter",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${characters.size} profil tokoh ceritamu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircleIconAction(
                            icon = if (searchExpanded) LucideIcons.X else LucideIcons.Search,
                            contentDescription = "Cari karakter",
                            onClick = {
                                searchExpanded = !searchExpanded
                                if (!searchExpanded) searchQuery = ""
                            },
                            containerColor = if (searchExpanded) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            iconTint = if (searchExpanded) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                            borderColor = if (searchExpanded) Color.Transparent else MaterialTheme.colorScheme.outline,
                            testTag = "characters_search_toggle"
                        )
                        CircleIconAction(
                            icon = LucideIcons.Plus,
                            contentDescription = "Tambah karakter",
                            onClick = {
                                editingCharacter = null
                                showSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            iconTint = MaterialTheme.colorScheme.onPrimary,
                            borderColor = null,
                            testTag = "create_character_fab"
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
                        placeholder = "Cari nama atau peran karakter...",
                        testTag = "characters_search_input"
                    )
                }
            }

            if (projects.isNotEmpty()) {
                item {
                    ProjectTagSelectorRow(
                        projects = projects,
                        selectedProjectId = filterProjectId,
                        onSelect = { filterProjectId = it }
                    )
                }
            }

            if (filteredCharacters.isEmpty()) {
                item {
                    AvenoteEmptyState(
                        title = if (characters.isEmpty()) "Belum ada karakter" else "Karakter tidak ditemukan",
                        subtitle = if (characters.isEmpty()) {
                            "Catat detail tokoh utama dan pendukung lengkap dengan foto referensi."
                        } else {
                            "Coba ubah filter proyek atau kata kunci pencarian."
                        },
                        actionLabel = if (characters.isEmpty()) "Tambah Karakter" else null,
                        onAction = if (characters.isEmpty()) {
                            {
                                editingCharacter = null
                                showSheet = true
                            }
                        } else null,
                        icon = LucideIcons.Users
                    )
                }
            } else {
                itemsIndexed(filteredCharacters, key = { _, c -> c.id }) { idx, character ->
                    Column {
                        CharacterWordRow(
                            character = character,
                            projectTitle = character.projectId?.let { projectById[it]?.title },
                            onClick = {
                                editingCharacter = character
                                showSheet = true
                            },
                            onDelete = { deletingCharacter = character }
                        )
                        if (idx < filteredCharacters.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 60.dp),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        CharacterEditorBottomSheet(
            initial = editingCharacter,
            projects = projects,
            onDismiss = {
                showSheet = false
                editingCharacter = null
            },
            onSave = { updated ->
                showSheet = false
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
}

@Composable
internal fun CharacterWordRow(
    character: CharacterEntity,
    projectTitle: String?,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val avatarColor = parseHexColor(character.avatarColorHex)
    val photoFile = remember(character.photoPath) {
        character.photoPath?.let { File(it) }?.takeIf { it.exists() }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag("character_card_${character.id}"),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(avatarColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            if (photoFile != null) {
                AsyncImage(
                    model = photoFile,
                    contentDescription = "Foto ${character.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initialsFromName(character.name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = avatarColor
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = avatarColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = character.role,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = avatarColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            val meta = listOfNotNull(
                character.age.takeIf { it.isNotBlank() },
                projectTitle?.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            if (meta.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val snippet = character.personality.ifBlank { character.backstory.ifBlank { character.appearance } }
            if (snippet.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = snippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = LucideIcons.Trash2,
                contentDescription = "Hapus karakter",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CharacterEditorBottomSheet(
    initial: CharacterEntity?,
    projects: List<ProjectEntity>,
    defaultProjectId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (CharacterEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var role by remember { mutableStateOf(initial?.role ?: "Tokoh Utama") }
    var age by remember { mutableStateOf(initial?.age.orEmpty()) }
    var appearance by remember { mutableStateOf(initial?.appearance.orEmpty()) }
    var personality by remember { mutableStateOf(initial?.personality.orEmpty()) }
    var backstory by remember { mutableStateOf(initial?.backstory.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var avatarColorHex by remember { mutableStateOf(initial?.avatarColorHex ?: "#3E5F8A") }
    var selectedProjectId by remember { mutableStateOf(initial?.projectId ?: defaultProjectId) }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }
    var newlyPickedPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var isCopyingPhoto by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isCopyingPhoto = true
            val savedPath = CharacterPhotoStorage.copyFromUri(context, uri)
            isCopyingPhoto = false
            if (savedPath != null) {
                photoPath = savedPath
                newlyPickedPhotos = newlyPickedPhotos + savedPath
            }
        }
    }

    val launchPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val cancelAndCleanup = {
        newlyPickedPhotos.forEach { CharacterPhotoStorage.deleteIfOwned(context, it) }
        onDismiss()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
    )

    val currentPhotoFile = remember(photoPath) {
        photoPath?.let { File(it) }?.takeIf { it.exists() }
    }

    ModalBottomSheet(
        onDismissRequest = cancelAndCleanup,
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
                text = if (initial == null) "Karakter Baru" else "Edit Karakter",
                style = MaterialTheme.typography.headlineMedium
            )

            // Photo Picker & Avatar Preview Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val color = parseHexColor(avatarColorHex)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("character_photo_picker_avatar")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(color.copy(alpha = 0.14f))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                            .clickable(enabled = !isCopyingPhoto) { launchPhotoPicker() },
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isCopyingPhoto -> {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            currentPhotoFile != null -> {
                                AsyncImage(
                                    model = currentPhotoFile,
                                    contentDescription = "Foto karakter",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Text(
                                    text = initialsFromName(name.ifBlank { "A" }),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = color
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = LucideIcons.Camera,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (currentPhotoFile != null) "Foto karakter" else "Tambahkan foto",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pilih dari galeri tanpa izin penyimpanan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = !isCopyingPhoto) { launchPhotoPicker() }
                                .testTag("pick_character_photo_button"),
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = if (currentPhotoFile != null) "Ganti foto" else "Pilih foto",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        if (currentPhotoFile != null) {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { photoPath = null }
                                    .testTag("remove_character_photo_button"),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "Hapus",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    showError = false
                },
                label = { Text("Nama karakter") },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text("Nama wajib diisi") }
                } else null,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("character_name_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Peran") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Umur") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(0.7f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Warna penanda",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AccentColorPickerRow(selectedHex = avatarColorHex, onSelect = { avatarColorHex = it })
            }

            if (projects.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Proyek terkait",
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

            OutlinedTextField(
                value = appearance,
                onValueChange = { appearance = it },
                label = { Text("Ciri fisik / penampilan") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = personality,
                onValueChange = { personality = it },
                label = { Text("Sifat & kepribadian") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = backstory,
                onValueChange = { backstory = it },
                label = { Text("Latar belakang") },
                minLines = 2,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan tambahan") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = cancelAndCleanup) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            showError = true
                        } else {
                            // Remove any unused temporary photos and old replaced photo
                            val finalPhoto = photoPath
                            newlyPickedPhotos.filter { it != finalPhoto }.forEach {
                                CharacterPhotoStorage.deleteIfOwned(context, it)
                            }
                            if (initial?.photoPath != null && initial.photoPath != finalPhoto) {
                                CharacterPhotoStorage.deleteIfOwned(context, initial.photoPath)
                            }
                            onSave(
                                CharacterEntity(
                                    id = initial?.id ?: 0L,
                                    projectId = selectedProjectId,
                                    name = name,
                                    role = role,
                                    age = age,
                                    appearance = appearance,
                                    personality = personality,
                                    backstory = backstory,
                                    notes = notes,
                                    avatarColorHex = avatarColorHex,
                                    photoPath = finalPhoto,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    },
                    enabled = !isCopyingPhoto,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("save_character_button")
                ) {
                    Text("Simpan")
                }
            }
        }
    }
}
