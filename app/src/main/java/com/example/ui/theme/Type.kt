package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppFontOption
import com.example.data.EditorFontOption

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val DmSansFontFamily = FontFamily(
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans, FontWeight.Medium),
    Font(R.font.dm_sans, FontWeight.SemiBold),
    Font(R.font.dm_sans, FontWeight.Bold)
)

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

val NunitoFontFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold)
)

val FredokaFontFamily = FontFamily(
    Font(R.font.fredoka, FontWeight.Normal),
    Font(R.font.fredoka, FontWeight.Medium),
    Font(R.font.fredoka, FontWeight.SemiBold),
    Font(R.font.fredoka, FontWeight.Bold)
)

val ArchivoBlackFontFamily = FontFamily(
    Font(R.font.archivo_black, FontWeight.Normal),
    Font(R.font.archivo_black, FontWeight.Medium),
    Font(R.font.archivo_black, FontWeight.SemiBold),
    Font(R.font.archivo_black, FontWeight.Bold)
)

val LilitaOneFontFamily = FontFamily(
    Font(R.font.lilita_one, FontWeight.Normal),
    Font(R.font.lilita_one, FontWeight.Medium),
    Font(R.font.lilita_one, FontWeight.SemiBold),
    Font(R.font.lilita_one, FontWeight.Bold)
)

val CaveatFontFamily = FontFamily(
    Font(R.font.caveat, FontWeight.Normal),
    Font(R.font.caveat, FontWeight.Medium),
    Font(R.font.caveat, FontWeight.SemiBold),
    Font(R.font.caveat, FontWeight.Bold)
)

val FrauncesFontFamily = FontFamily(
    Font(R.font.fraunces, FontWeight.Normal),
    Font(R.font.fraunces, FontWeight.Medium),
    Font(R.font.fraunces, FontWeight.SemiBold),
    Font(R.font.fraunces, FontWeight.Bold)
)

val BricolageGrotesqueFontFamily = FontFamily(
    Font(R.font.bricolage_grotesque, FontWeight.Normal),
    Font(R.font.bricolage_grotesque, FontWeight.Medium),
    Font(R.font.bricolage_grotesque, FontWeight.SemiBold),
    Font(R.font.bricolage_grotesque, FontWeight.Bold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val LoraFontFamily = FontFamily(
    Font(R.font.lora, FontWeight.Normal),
    Font(R.font.lora, FontWeight.Medium),
    Font(R.font.lora, FontWeight.SemiBold),
    Font(R.font.lora, FontWeight.Bold),
    Font(R.font.lora, FontWeight.Normal, FontStyle.Italic)
)

val MerriweatherFontFamily = FontFamily(
    Font(R.font.merriweather, FontWeight.Normal),
    Font(R.font.merriweather, FontWeight.Medium),
    Font(R.font.merriweather, FontWeight.SemiBold),
    Font(R.font.merriweather, FontWeight.Bold)
)

val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

// Single-weight Regular definitions enable Compose weight synthesis (faux bold/extrabold)
// so Bold headings visually stand out from Regular body text on static TTFs.
val ManropeFontFamily = FontFamily(Font(R.font.manrope, FontWeight.Normal))
val SoraFontFamily = FontFamily(Font(R.font.sora, FontWeight.Normal))
val LatoFontFamily = FontFamily(Font(R.font.lato, FontWeight.Normal))
val OpenSansFontFamily = FontFamily(Font(R.font.open_sans, FontWeight.Normal))
val UrbanistFontFamily = FontFamily(Font(R.font.urbanist, FontWeight.Normal))
val MontserratFontFamily = FontFamily(Font(R.font.montserrat, FontWeight.Normal))
val NunitoSansFontFamily = FontFamily(Font(R.font.nunito_sans, FontWeight.Normal))
val GeistFontFamily = FontFamily(Font(R.font.geist, FontWeight.Normal))
val SourceSans3FontFamily = FontFamily(Font(R.font.source_sans_3, FontWeight.Normal))
val PlusJakartaSansSynthFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val OutfitSynthFontFamily = FontFamily(Font(R.font.outfit, FontWeight.Normal))
val InterSynthFontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
val DmSansSynthFontFamily = FontFamily(Font(R.font.dm_sans, FontWeight.Normal))

val GoogleSansFontFamily = FontFamily(Font(R.font.google_sans, FontWeight.Normal))
val RobotoFontFamily = FontFamily(Font(R.font.roboto, FontWeight.Normal))
val RobotoFlexFontFamily = FontFamily(Font(R.font.roboto_flex, FontWeight.Normal))

fun resolveAppHeadingFontFamily(option: AppFontOption): FontFamily = when (option) {
    AppFontOption.METROLIST_CLEAN -> GoogleSansFontFamily
    AppFontOption.METROLIST_ROBOTO -> RobotoFontFamily
    AppFontOption.METROLIST_ROBOTO_FLEX -> RobotoFlexFontFamily
    AppFontOption.BOLD_MINIMAL -> ArchivoBlackFontFamily
    AppFontOption.PLAYFUL_CLEAN -> LilitaOneFontFamily
    AppFontOption.PLAYFUL_SOFT -> FredokaFontFamily
    AppFontOption.HANDWRITTEN_CLEAN -> CaveatFontFamily
    AppFontOption.EDITORIAL_SOFT -> FrauncesFontFamily
    AppFontOption.EDITORIAL_CLASSIC -> PlayfairDisplayFontFamily
    AppFontOption.CREATIVE_MODERN -> BricolageGrotesqueFontFamily
    AppFontOption.TECH_CLEAN -> SpaceGroteskFontFamily
    AppFontOption.DM_SANS -> DmSansFontFamily
    AppFontOption.MANROPE_INTER -> ManropeFontFamily
    AppFontOption.SORA_DM_SANS -> SoraFontFamily
    AppFontOption.JAKARTA_LATO -> PlusJakartaSansSynthFontFamily
    AppFontOption.OUTFIT_OPEN_SANS -> OutfitSynthFontFamily
    AppFontOption.URBANIST_INTER -> UrbanistFontFamily
    AppFontOption.MONTSERRAT_NUNITO_SANS -> MontserratFontFamily
    AppFontOption.GEIST_MANROPE -> GeistFontFamily
    AppFontOption.JAKARTA_SOURCE_SANS -> PlusJakartaSansSynthFontFamily
}

fun resolveAppBodyFontFamily(option: AppFontOption): FontFamily = when (option) {
    AppFontOption.METROLIST_CLEAN -> GoogleSansFontFamily
    AppFontOption.METROLIST_ROBOTO -> RobotoFontFamily
    AppFontOption.METROLIST_ROBOTO_FLEX -> RobotoFlexFontFamily
    AppFontOption.BOLD_MINIMAL -> InterFontFamily
    AppFontOption.PLAYFUL_CLEAN -> DmSansFontFamily
    AppFontOption.PLAYFUL_SOFT -> NunitoFontFamily
    AppFontOption.HANDWRITTEN_CLEAN -> DmSansFontFamily
    AppFontOption.EDITORIAL_SOFT -> DmSansFontFamily
    AppFontOption.EDITORIAL_CLASSIC -> InterFontFamily
    AppFontOption.CREATIVE_MODERN -> PlusJakartaSansFontFamily
    AppFontOption.TECH_CLEAN -> InterFontFamily
    AppFontOption.DM_SANS -> DmSansFontFamily
    AppFontOption.MANROPE_INTER -> InterSynthFontFamily
    AppFontOption.SORA_DM_SANS -> DmSansSynthFontFamily
    AppFontOption.JAKARTA_LATO -> LatoFontFamily
    AppFontOption.OUTFIT_OPEN_SANS -> OpenSansFontFamily
    AppFontOption.URBANIST_INTER -> InterSynthFontFamily
    AppFontOption.MONTSERRAT_NUNITO_SANS -> NunitoSansFontFamily
    AppFontOption.GEIST_MANROPE -> ManropeFontFamily
    AppFontOption.JAKARTA_SOURCE_SANS -> SourceSans3FontFamily
}

fun resolveEditorFontFamily(option: EditorFontOption): FontFamily = when (option) {
    EditorFontOption.SANS -> InterFontFamily
    EditorFontOption.DM_SANS -> DmSansFontFamily
    EditorFontOption.JAKARTA -> PlusJakartaSansFontFamily
    EditorFontOption.NUNITO -> NunitoFontFamily
    EditorFontOption.SERIF -> LoraFontFamily
    EditorFontOption.MERRIWEATHER -> MerriweatherFontFamily
    EditorFontOption.MONO -> JetBrainsMonoFontFamily
}

fun buildAvenoteTypography(appFont: AppFontOption): Typography {
    val headingFont = resolveAppHeadingFontFamily(appFont)
    val bodyFont = resolveAppBodyFontFamily(appFont)

    val isHeavyDisplay = appFont == AppFontOption.BOLD_MINIMAL || appFont == AppFontOption.PLAYFUL_CLEAN
    val isExtraBoldSans = appFont == AppFontOption.SORA_DM_SANS
    val isHandwritten = appFont == AppFontOption.HANDWRITTEN_CLEAN
    val isDisplaySerif = appFont == AppFontOption.EDITORIAL_CLASSIC || appFont == AppFontOption.EDITORIAL_SOFT
    val keepLabelsClean = isHeavyDisplay || isHandwritten || isDisplaySerif
    val headingBoldWeight = if (isExtraBoldSans) FontWeight.ExtraBold else FontWeight.Bold

    val displayLargeSize = when {
        isHeavyDisplay -> 27.sp
        isHandwritten -> 36.sp
        else -> 30.sp
    }
    val displayMediumSize = when {
        isHeavyDisplay -> 22.5.sp
        isHandwritten -> 30.sp
        else -> 25.sp
    }
    val headlineLargeSize = when {
        isHeavyDisplay -> 20.sp
        isHandwritten -> 27.sp
        else -> 22.sp
    }
    val headlineMediumSize = when {
        isHeavyDisplay -> 18.5.sp
        isHandwritten -> 25.sp
        else -> 20.sp
    }
    val headlineSmallSize = when {
        isHeavyDisplay -> 16.5.sp
        isHandwritten -> 23.sp
        else -> 18.sp
    }
    val titleLargeSize = when {
        isHeavyDisplay -> 17.sp
        isHandwritten -> 23.sp
        else -> 18.sp
    }
    val titleMediumSize = when {
        isHeavyDisplay -> 15.sp
        isHandwritten -> 20.sp
        else -> 16.sp
    }
    val displayTracking = when {
        appFont == AppFontOption.METROLIST_CLEAN -> (-0.35).sp
        appFont == AppFontOption.METROLIST_ROBOTO -> (-0.25).sp
        appFont == AppFontOption.METROLIST_ROBOTO_FLEX -> (-0.25).sp
        appFont == AppFontOption.BOLD_MINIMAL -> (-0.2).sp
        appFont == AppFontOption.PLAYFUL_CLEAN -> 0.2.sp
        isHandwritten -> 0.sp
        isDisplaySerif -> (-0.15).sp
        isExtraBoldSans -> (-0.5).sp
        else -> (-0.4).sp
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = headingFont,
            fontWeight = headingBoldWeight,
            fontSize = displayLargeSize,
            lineHeight = (displayLargeSize.value * 1.18f).sp,
            letterSpacing = displayTracking
        ),
        displayMedium = TextStyle(
            fontFamily = headingFont,
            fontWeight = headingBoldWeight,
            fontSize = displayMediumSize,
            lineHeight = (displayMediumSize.value * 1.22f).sp,
            letterSpacing = displayTracking
        ),
        headlineLarge = TextStyle(
            fontFamily = headingFont,
            fontWeight = headingBoldWeight,
            fontSize = headlineLargeSize,
            lineHeight = (headlineLargeSize.value * 1.25f).sp,
            letterSpacing = displayTracking * 0.5f
        ),
        headlineMedium = TextStyle(
            fontFamily = headingFont,
            fontWeight = headingBoldWeight,
            fontSize = headlineMediumSize,
            lineHeight = (headlineMediumSize.value * 1.26f).sp,
            letterSpacing = displayTracking * 0.4f
        ),
        headlineSmall = TextStyle(
            fontFamily = headingFont,
            fontWeight = if (isExtraBoldSans) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = headlineSmallSize,
            lineHeight = (headlineSmallSize.value * 1.3f).sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = headingFont,
            fontWeight = headingBoldWeight,
            fontSize = titleLargeSize,
            lineHeight = (titleLargeSize.value * 1.3f).sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = if (isHandwritten) bodyFont else headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isHandwritten) 16.sp else titleMediumSize,
            lineHeight = (titleMediumSize.value * 1.32f).sp,
            letterSpacing = 0.sp
        ),
        titleSmall = TextStyle(
            fontFamily = if (keepLabelsClean) bodyFont else headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            lineHeight = 19.sp,
            letterSpacing = (-0.05).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.5.sp,
            lineHeight = 20.5.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 18.5.sp
        ),
        labelLarge = TextStyle(
            fontFamily = if (keepLabelsClean) bodyFont else headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 17.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    )
}

val Typography = buildAvenoteTypography(AppFontOption.METROLIST_CLEAN)
