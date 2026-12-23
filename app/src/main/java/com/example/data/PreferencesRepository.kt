package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.avenoteDataStore: DataStore<Preferences> by preferencesDataStore(name = "avenote_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Mode Terang"),
    DARK("Mode Gelap");

    companion object {
        fun fromName(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: LIGHT
    }
}

enum class FontPairingCategory(val label: String) {
    ALL("Semua"),
    BOLD("Kontras Bold"),
    PLAYFUL("Playful"),
    EDITORIAL("Editorial"),
    MODERN("Modern")
}

enum class AppFontOption(
    val label: String,
    val subtitle: String,
    val category: FontPairingCategory,
    val headingName: String,
    val bodyName: String,
    val contrastLabel: String
) {
    METROLIST_CLEAN(
        label = "Google Sans (Metrolist)",
        subtitle = "Font khas Metrolist: bersih, bulat halus & rapi.",
        category = FontPairingCategory.MODERN,
        headingName = "Google Sans Bold",
        bodyName = "Google Sans Regular",
        contrastLabel = "Metrolist Default"
    ),
    METROLIST_ROBOTO(
        label = "Roboto (Metrolist)",
        subtitle = "Font bawaan asli Metrolist yang netral & ringan.",
        category = FontPairingCategory.MODERN,
        headingName = "Roboto Bold",
        bodyName = "Roboto Regular",
        contrastLabel = "Native M3"
    ),
    METROLIST_ROBOTO_FLEX(
        label = "Roboto Flex",
        subtitle = "Versi modern Material You yang luwes & bersih.",
        category = FontPairingCategory.MODERN,
        headingName = "Roboto Flex Bold",
        bodyName = "Roboto Flex Regular",
        contrastLabel = "Material You"
    ),
    BOLD_MINIMAL(
        label = "Bold & Bersih",
        subtitle = "Judul tebal tegas, isi ringan rapi",
        category = FontPairingCategory.BOLD,
        headingName = "Archivo Black",
        bodyName = "Inter",
        contrastLabel = "Ultra Bold + Regular"
    ),
    PLAYFUL_CLEAN(
        label = "Playful & Rapi",
        subtitle = "Judul ceria tebal, isi modern bersih",
        category = FontPairingCategory.PLAYFUL,
        headingName = "Lilita One",
        bodyName = "DM Sans",
        contrastLabel = "Bold Playful + Clean"
    ),
    PLAYFUL_SOFT(
        label = "Santai & Bulat",
        subtitle = "Ramah, membulat, nyaman dibaca",
        category = FontPairingCategory.PLAYFUL,
        headingName = "Fredoka",
        bodyName = "Nunito",
        contrastLabel = "Rounded + Soft"
    ),
    HANDWRITTEN_CLEAN(
        label = "Jurnal & Rapi",
        subtitle = "Judul tulisan tangan, isi super bersih",
        category = FontPairingCategory.PLAYFUL,
        headingName = "Caveat",
        bodyName = "DM Sans",
        contrastLabel = "Handwritten + Clean"
    ),
    EDITORIAL_SOFT(
        label = "Editorial Hangat",
        subtitle = "Serif lembut dipadu sans modern",
        category = FontPairingCategory.EDITORIAL,
        headingName = "Fraunces",
        bodyName = "DM Sans",
        contrastLabel = "Soft Serif + Clean"
    ),
    EDITORIAL_CLASSIC(
        label = "Kontras Majalah",
        subtitle = "Serif klasik tajam dengan isi netral",
        category = FontPairingCategory.EDITORIAL,
        headingName = "Playfair Display",
        bodyName = "Inter",
        contrastLabel = "Serif + Minimal"
    ),
    CREATIVE_MODERN(
        label = "Indie Modern",
        subtitle = "Karakter unik dengan nuansa segar",
        category = FontPairingCategory.MODERN,
        headingName = "Bricolage Grotesque",
        bodyName = "Plus Jakarta Sans",
        contrastLabel = "Display + Friendly"
    ),
    TECH_CLEAN(
        label = "Geometris Tegas",
        subtitle = "Rapi, tajam, dan bergaya modern",
        category = FontPairingCategory.MODERN,
        headingName = "Space Grotesk",
        bodyName = "Inter",
        contrastLabel = "Grotesk + Minimal"
    ),
    DM_SANS(
        label = "DM Sans Polos",
        subtitle = "Minimalis seragam yang tenang",
        category = FontPairingCategory.MODERN,
        headingName = "DM Sans",
        bodyName = "DM Sans",
        contrastLabel = "Clean Monostyle"
    ),
    MANROPE_INTER(
        label = "Manrope + Inter",
        subtitle = "Modern, clean, profesional.",
        category = FontPairingCategory.MODERN,
        headingName = "Manrope Bold",
        bodyName = "Inter Regular",
        contrastLabel = "Bold + Regular"
    ),
    SORA_DM_SANS(
        label = "Sora + DM Sans",
        subtitle = "Tegas, modern, sedikit futuristik.",
        category = FontPairingCategory.BOLD,
        headingName = "Sora ExtraBold",
        bodyName = "DM Sans Regular",
        contrastLabel = "ExtraBold + Regular"
    ),
    JAKARTA_LATO(
        label = "Jakarta + Lato",
        subtitle = "Friendly, clean, nyaman.",
        category = FontPairingCategory.MODERN,
        headingName = "Plus Jakarta Sans Bold",
        bodyName = "Lato Regular",
        contrastLabel = "Bold + Regular"
    ),
    OUTFIT_OPEN_SANS(
        label = "Outfit + Open Sans",
        subtitle = "Fresh dan minimalis.",
        category = FontPairingCategory.MODERN,
        headingName = "Outfit Bold",
        bodyName = "Open Sans Regular",
        contrastLabel = "Bold + Regular"
    ),
    URBANIST_INTER(
        label = "Urbanist + Inter",
        subtitle = "Modern dengan karakter unik.",
        category = FontPairingCategory.MODERN,
        headingName = "Urbanist Bold",
        bodyName = "Inter Regular",
        contrastLabel = "Bold + Regular"
    ),
    MONTSERRAT_NUNITO_SANS(
        label = "Montserrat + Nunito Sans",
        subtitle = "Tegas tapi tetap lembut.",
        category = FontPairingCategory.BOLD,
        headingName = "Montserrat Bold",
        bodyName = "Nunito Sans Regular",
        contrastLabel = "Bold + Regular"
    ),
    GEIST_MANROPE(
        label = "Geist + Manrope",
        subtitle = "Minimal, premium, tech-inspired.",
        category = FontPairingCategory.MODERN,
        headingName = "Geist Bold",
        bodyName = "Manrope Regular",
        contrastLabel = "Bold + Regular"
    ),
    JAKARTA_SOURCE_SANS(
        label = "Jakarta + Source Sans 3",
        subtitle = "Bersih, modern, nyaman dibaca.",
        category = FontPairingCategory.MODERN,
        headingName = "Plus Jakarta Sans Bold",
        bodyName = "Source Sans 3 Regular",
        contrastLabel = "Bold + Regular"
    );

    companion object {
        fun fromName(value: String?): AppFontOption = when (value) {
            "OUTFIT" -> TECH_CLEAN
            "PLUS_JAKARTA" -> CREATIVE_MODERN
            "NUNITO" -> PLAYFUL_SOFT
            "INTER" -> BOLD_MINIMAL
            "PLAYFAIR" -> EDITORIAL_CLASSIC
            "FREDOKA" -> PLAYFUL_SOFT
            else -> entries.firstOrNull { it.name == value } ?: METROLIST_CLEAN
        }
    }
}

enum class EditorFontOption(val label: String, val category: String, val sampleText: String) {
    SANS("Inter", "Sans", "Bersih, tajam, dan nyaman dibaca."),
    DM_SANS("DM Sans", "Sans", "Proporsional untuk menulis bab panjang."),
    JAKARTA("Plus Jakarta Sans", "Sans", "Geometris lembut dan ramah di mata."),
    NUNITO("Nunito", "Rounded", "Membulat halus dengan kesan santai."),
    SERIF("Lora", "Serif", "Nuansa sastra hangat untuk cerita fiksi."),
    MERRIWEATHER("Merriweather", "Serif", "Klasik seperti buku novel cetak."),
    MONO("JetBrains Mono", "Mono", "Gaya mesin tik untuk draf & skrip.");

    companion object {
        fun fromName(value: String?): EditorFontOption =
            entries.firstOrNull { it.name == value } ?: DM_SANS
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val appFont: AppFontOption = AppFontOption.METROLIST_CLEAN,
    val editorFontSizeSp: Int = 17,
    val editorFont: EditorFontOption = EditorFontOption.DM_SANS,
    val lastBackupTimestamp: Long? = null,
    val hasSeededSample: Boolean = false,
    val writerName: String = "Penulis",
    val writerBio: String = "Menulis cerita offline dengan tenang",
    val writerPhotoPath: String? = null,
    val dailyWordGoal: Int = 500
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_FONT = stringPreferencesKey("app_font")
        val EDITOR_FONT_SIZE = intPreferencesKey("editor_font_size")
        val EDITOR_FONT = stringPreferencesKey("editor_font")
        val LAST_BACKUP = longPreferencesKey("last_backup_timestamp")
        val HAS_SEEDED_SAMPLE = booleanPreferencesKey("has_seeded_sample")
        val WRITER_NAME = stringPreferencesKey("writer_name")
        val WRITER_BIO = stringPreferencesKey("writer_bio")
        val WRITER_PHOTO_PATH = stringPreferencesKey("writer_photo_path")
        val DAILY_WORD_GOAL = intPreferencesKey("daily_word_goal")
    }

    val preferencesFlow: Flow<UserPreferences> = context.avenoteDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE]),
            appFont = AppFontOption.fromName(prefs[Keys.APP_FONT]),
            editorFontSizeSp = (prefs[Keys.EDITOR_FONT_SIZE] ?: 17).coerceIn(13, 26),
            editorFont = EditorFontOption.fromName(prefs[Keys.EDITOR_FONT]),
            lastBackupTimestamp = prefs[Keys.LAST_BACKUP],
            hasSeededSample = prefs[Keys.HAS_SEEDED_SAMPLE] ?: false,
            writerName = prefs[Keys.WRITER_NAME]?.takeIf { it.isNotBlank() } ?: "Penulis",
            writerBio = prefs[Keys.WRITER_BIO] ?: "Menulis cerita offline dengan tenang",
            writerPhotoPath = prefs[Keys.WRITER_PHOTO_PATH]?.takeIf { it.isNotBlank() },
            dailyWordGoal = (prefs[Keys.DAILY_WORD_GOAL] ?: 500).coerceIn(50, 20_000)
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.avenoteDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAppFont(option: AppFontOption) {
        context.avenoteDataStore.edit { it[Keys.APP_FONT] = option.name }
    }

    suspend fun setEditorFontSize(sizeSp: Int) {
        context.avenoteDataStore.edit { it[Keys.EDITOR_FONT_SIZE] = sizeSp.coerceIn(13, 26) }
    }

    suspend fun setEditorFont(option: EditorFontOption) {
        context.avenoteDataStore.edit { it[Keys.EDITOR_FONT] = option.name }
    }

    suspend fun setLastBackupTimestamp(timestamp: Long) {
        context.avenoteDataStore.edit { it[Keys.LAST_BACKUP] = timestamp }
    }

    suspend fun markSampleSeeded() {
        context.avenoteDataStore.edit { it[Keys.HAS_SEEDED_SAMPLE] = true }
    }

    suspend fun updateWriterProfile(
        name: String,
        bio: String,
        photoPath: String?,
        dailyWordGoal: Int
    ) {
        context.avenoteDataStore.edit { prefs ->
            prefs[Keys.WRITER_NAME] = name.trim().ifBlank { "Penulis" }
            prefs[Keys.WRITER_BIO] = bio.trim()
            if (photoPath.isNullOrBlank()) {
                prefs.remove(Keys.WRITER_PHOTO_PATH)
            } else {
                prefs[Keys.WRITER_PHOTO_PATH] = photoPath
            }
            prefs[Keys.DAILY_WORD_GOAL] = dailyWordGoal.coerceIn(50, 20_000)
        }
    }
}
