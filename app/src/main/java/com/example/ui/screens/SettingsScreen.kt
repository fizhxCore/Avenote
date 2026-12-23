package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppFontOption
import com.example.data.BackupPayload
import com.example.data.EditorFontOption
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.ui.components.AnimatedWordmarkAccent
import com.example.ui.components.LucideIcons
import com.example.ui.components.formatDateTimeId
import com.example.ui.components.metrolistAmbientWash
import com.example.ui.theme.resolveAppBodyFontFamily
import com.example.ui.theme.resolveAppHeadingFontFamily

private val quickFontPairings = listOf(
    AppFontOption.METROLIST_CLEAN,
    AppFontOption.METROLIST_ROBOTO,
    AppFontOption.METROLIST_ROBOTO_FLEX,
    AppFontOption.MANROPE_INTER,
    AppFontOption.SORA_DM_SANS,
    AppFontOption.JAKARTA_LATO,
    AppFontOption.OUTFIT_OPEN_SANS,
    AppFontOption.URBANIST_INTER,
    AppFontOption.MONTSERRAT_NUNITO_SANS,
    AppFontOption.GEIST_MANROPE,
    AppFontOption.JAKARTA_SOURCE_SANS,
    AppFontOption.PLAYFUL_CLEAN,
    AppFontOption.BOLD_MINIMAL,
    AppFontOption.HANDWRITTEN_CLEAN,
    AppFontOption.EDITORIAL_SOFT
)

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    projectCount: Int,
    chapterCount: Int,
    noteCount: Int,
    characterCount: Int,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectAppFont: (AppFontOption) -> Unit,
    onSelectFontSize: (Int) -> Unit,
    onSelectEditorFont: (EditorFontOption) -> Unit,
    onExportBackupJson: () -> Unit,
    onPickRestoreJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAppFontSheet by remember { mutableStateOf(false) }
    var showEditorFontSheet by remember { mutableStateOf(false) }

    val activeHeadingFamily = resolveAppHeadingFontFamily(preferences.appFont)
    val activeBodyFamily = resolveAppBodyFontFamily(preferences.appFont)
    val isHandwritten = preferences.appFont == AppFontOption.HANDWRITTEN_CLEAN
    val isHeavy = preferences.appFont == AppFontOption.BOLD_MINIMAL ||
        preferences.appFont == AppFontOption.PLAYFUL_CLEAN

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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Pengaturan",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Atur tema, kombinasi huruf, dan backup lokal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Section 1: Appearance
            item {
                SettingsGroup(title = "TAMPILAN") {
                    Box(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemeSegmentButton(
                                label = "Terang",
                                icon = LucideIcons.Sun,
                                selected = preferences.themeMode == ThemeMode.LIGHT,
                                onClick = { onSelectTheme(ThemeMode.LIGHT) },
                                testTag = "theme_light_button",
                                modifier = Modifier.weight(1f)
                            )
                            ThemeSegmentButton(
                                label = "Gelap",
                                icon = LucideIcons.Moon,
                                selected = preferences.themeMode == ThemeMode.DARK,
                                onClick = { onSelectTheme(ThemeMode.DARK) },
                                testTag = "theme_dark_button",
                                modifier = Modifier.weight(1f)
                            )
                            ThemeSegmentButton(
                                label = "Sistem",
                                icon = LucideIcons.Monitor,
                                selected = preferences.themeMode == ThemeMode.SYSTEM,
                                onClick = { onSelectTheme(ThemeMode.SYSTEM) },
                                testTag = "theme_system_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Section 2: Typography (compact, unified, with live preview + bottom sheet pickers)
            item {
                SettingsGroup(title = "TIPOGRAFI & KOMBINASI") {
                    Column {
                        // Live contrast preview
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PRATINJAU AKTIF",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.7.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = preferences.appFont.contrastLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Pagi di Pelabuhan",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = activeHeadingFamily,
                                    fontWeight = if (preferences.appFont == AppFontOption.SORA_DM_SANS) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontSize = when {
                                        isHandwritten -> 28.sp
                                        isHeavy -> 19.sp
                                        else -> 21.sp
                                    },
                                    lineHeight = when {
                                        isHandwritten -> 32.sp
                                        else -> 26.sp
                                    }
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preferences.appFont.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = activeBodyFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }

                        // Quick combo pills row for instant 1-tap switching
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickFontPairings.forEach { option ->
                                val selected = preferences.appFont == option
                                val headingFam = resolveAppHeadingFontFamily(option)
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSelectAppFont(option) }
                                        .testTag("quick_font_${option.name.lowercase()}"),
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.background,
                                    border = if (selected) null
                                    else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Aa",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = headingFam,
                                                fontSize = if (option == AppFontOption.HANDWRITTEN_CLEAN) 15.sp else 13.sp
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        SettingsRowDivider()

                        SettingsActionRow(
                            icon = LucideIcons.Sparkles,
                            title = "Kombinasi Font Aplikasi",
                            subtitle = "${preferences.appFont.label} · ${preferences.appFont.headingName} + ${preferences.appFont.bodyName}",
                            onClick = { showAppFontSheet = true },
                            testTag = "open_app_font_sheet_row"
                        )

                        SettingsRowDivider()

                        SettingsActionRow(
                            icon = LucideIcons.TypeIcon,
                            title = "Font Naskah Editor",
                            subtitle = "${preferences.editorFont.label} (${preferences.editorFont.category}) · ${preferences.editorFontSizeSp} sp",
                            onClick = { showEditorFontSheet = true },
                            testTag = "open_editor_font_sheet_row"
                        )
                    }
                }
            }

            // Section 3: Data & Backup
            item {
                SettingsGroup(title = "DATA & BACKUP") {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = LucideIcons.DatabaseBackup,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "$projectCount proyek · $chapterCount bab · $noteCount catatan · $characterCount karakter",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val backupLabel = preferences.lastBackupTimestamp?.let {
                                    "Backup terakhir ${formatDateTimeId(it)}"
                                } ?: "Belum pernah dibackup"
                                Text(
                                    text = backupLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onExportBackupJson,
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("backup_export_json_button")
                            ) {
                                Icon(LucideIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Backup JSON", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onPickRestoreJson)
                                    .testTag("backup_restore_json_button"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        LucideIcons.Upload,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Pulihkan",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Ekspor ke file .txt tersedia di halaman detail proyek dan editor.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Minimal footer with transparent animated wordmark accent
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedWordmarkAccent(
                        width = 62.dp,
                        height = 24.dp,
                        baseAlpha = 0.9f,
                        enableFloat = true
                    )
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = LucideIcons.ShieldCheck,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Versi 1.0 · Penyimpanan lokal tanpa akun",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }

    if (showAppFontSheet) {
        AppFontPairPickerSheet(
            selectedOption = preferences.appFont,
            onSelectOption = { onSelectAppFont(it) },
            onDismiss = { showAppFontSheet = false }
        )
    }

    if (showEditorFontSheet) {
        EditorFontPickerSheet(
            selectedFont = preferences.editorFont,
            fontSizeSp = preferences.editorFontSizeSp,
            onSelectFont = { onSelectEditorFont(it) },
            onChangeFontSize = { onSelectFontSize(it) },
            onDismiss = { showEditorFontSheet = false }
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f))
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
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
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = LucideIcons.ChevronRight,
            contentDescription = "Buka",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ThemeSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RestoreBackupConfirmDialog(
    payload: BackupPayload,
    onMerge: () -> Unit,
    onReplaceAll: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text("Pulihkan Backup?", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Isi file backup yang ditemukan:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${payload.summaryText}\nDiekspor: ${formatDateTimeId(payload.exportedAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
                Text(
                    text = "Pilih \"Gabungkan\" untuk menambahkan ke data saat ini, atau \"Ganti Semua\" untuk mengganti seluruh data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                Button(
                    onClick = onMerge,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Gabungkan")
                }
                OutlinedButton(
                    onClick = onReplaceAll,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ganti Semua", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    )
}
