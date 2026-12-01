package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.MedicineForm
import com.example.domain.PosLayoutTheme

@Immutable
data class LayoutThemeSpec(
    val theme: PosLayoutTheme,
    val cardCornerDp: Dp,
    val cardInnerPaddingDp: Dp,
    val gridSpacingDp: Dp,
    val badgeAccent: Color,
)

@Immutable
data class CategoryPalette(
    val containerBg: Color,
    val border: Color,
    val accentInk: Color,
)

data class SonaliExtendedColors(
    val headerPrimaryBg: Color,
    val headerPrimaryContent: Color,
    val headerSubtleSurface: Color,
    val pillBackground: Color,
    val badgePositiveBg: Color,
    val badgePositiveText: Color,
    val badgeDueBg: Color,
    val badgeDueText: Color,
    val priceHighlight: Color,
    val cardBorder: Color,
    val inputWellBg: Color,
    val stepperContainerBg: Color,
    val stepperButtonBg: Color,
    val stepperButtonContent: Color,
    val selectedChipText: Color,
    val brightAddBg: Color,
    val brightAddDisabledBg: Color,
    val brightAddText: Color,
    val warningAccent: Color,
    val mutedLabel: Color,
    val tabletPalette: CategoryPalette,
    val capsulePalette: CategoryPalette,
    val syrupPalette: CategoryPalette,
) {
    fun categoryPaletteFor(form: MedicineForm): CategoryPalette = when (form) {
        MedicineForm.TABLET -> tabletPalette
        MedicineForm.CAPSULE -> capsulePalette
        MedicineForm.SYRUP -> syrupPalette
    }
}

private val LightExtendedColors = SonaliExtendedColors(
    headerPrimaryBg = BrandDeepBlue,
    headerPrimaryContent = Color.White,
    headerSubtleSurface = Color(0xFF2848A3),
    pillBackground = LightPillSurface,
    badgePositiveBg = BrandSoftEmeraldTint,
    badgePositiveText = BrandSoftEmeraldInk,
    badgeDueBg = LightCoralDueBg,
    badgeDueText = LightCoralDue,
    priceHighlight = BrandSoftEmeraldPressed,
    cardBorder = LightBorderSubtle,
    inputWellBg = LightElevatedWell,
    stepperContainerBg = LightElevatedWell,
    stepperButtonBg = BrandSoftEmerald,
    stepperButtonContent = Color.White,
    selectedChipText = Color.White,
    brightAddBg = BrandSoftEmerald,
    brightAddDisabledBg = LightPillSurface,
    brightAddText = Color.White,
    warningAccent = LightAmberWarning,
    mutedLabel = LightInkSecondary,
    tabletPalette = CategoryPalette(LightTabletBg, LightTabletBorder, LightTabletInk),
    capsulePalette = CategoryPalette(LightCapsuleBg, LightCapsuleBorder, LightCapsuleInk),
    syrupPalette = CategoryPalette(LightSyrupBg, LightSyrupBorder, LightSyrupInk),
)

private val DarkExtendedColors = SonaliExtendedColors(
    headerPrimaryBg = BrandDeepBlue,
    headerPrimaryContent = Color.White,
    headerSubtleSurface = Color(0xFF2848A3),
    pillBackground = DarkNavyPillSurface,
    badgePositiveBg = DarkSoftEmeraldBadgeBg,
    badgePositiveText = DarkSoftEmeraldBadgeText,
    badgeDueBg = CoralDueBg,
    badgeDueText = CoralDue,
    priceHighlight = DarkSoftEmeraldText,
    cardBorder = DarkNavyBorder,
    inputWellBg = DarkSlateNavyWell,
    stepperContainerBg = DarkSlateNavyWell,
    stepperButtonBg = DarkSoftEmeraldButton,
    stepperButtonContent = Color.White,
    selectedChipText = Color.White,
    brightAddBg = DarkSoftEmeraldButton,
    brightAddDisabledBg = DarkSoftEmeraldMuted,
    brightAddText = Color.White,
    warningAccent = AmberWarning,
    mutedLabel = DarkInkSecondary,
    tabletPalette = CategoryPalette(DarkTabletBg, DarkTabletBorder, DarkTabletInk),
    capsulePalette = CategoryPalette(DarkCapsuleBg, DarkCapsuleBorder, DarkCapsuleInk),
    syrupPalette = CategoryPalette(DarkSyrupBg, DarkSyrupBorder, DarkSyrupInk),
)

val LocalSonaliColors = staticCompositionLocalOf { LightExtendedColors }

val LocalLayoutThemeSpec = staticCompositionLocalOf {
    LayoutThemeSpec(
        theme = PosLayoutTheme.COMPACT_LIST,
        cardCornerDp = 18.dp,
        cardInnerPaddingDp = 10.dp,
        gridSpacingDp = 8.dp,
        badgeAccent = BrandDeepBlue,
    )
}

private fun layoutSpecFor(
    layoutTheme: PosLayoutTheme,
    extended: SonaliExtendedColors,
    isDark: Boolean,
): LayoutThemeSpec = when (layoutTheme) {
    PosLayoutTheme.COMPACT_LIST -> LayoutThemeSpec(
        theme = PosLayoutTheme.COMPACT_LIST,
        cardCornerDp = 16.dp,
        cardInnerPaddingDp = 10.dp,
        gridSpacingDp = 8.dp,
        badgeAccent = if (isDark) BrandDeepBlueBright else BrandDeepBlue,
    )
    PosLayoutTheme.TWO_COLUMN_GRID -> LayoutThemeSpec(
        theme = PosLayoutTheme.TWO_COLUMN_GRID,
        cardCornerDp = 16.dp,
        cardInnerPaddingDp = 9.dp,
        gridSpacingDp = 8.dp,
        badgeAccent = extended.priceHighlight,
    )
    PosLayoutTheme.QUICK_COUNTER -> LayoutThemeSpec(
        theme = PosLayoutTheme.QUICK_COUNTER,
        cardCornerDp = 14.dp,
        cardInnerPaddingDp = 8.dp,
        gridSpacingDp = 8.dp,
        badgeAccent = extended.warningAccent,
    )
}

private val SonaliLightColorScheme = lightColorScheme(
    primary = BrandDeepBlue,
    onPrimary = Color.White,
    primaryContainer = BrandDeepBlueContainer,
    onPrimaryContainer = BrandDeepBlue,
    secondary = BrandSoftEmerald,
    onSecondary = Color.White,
    secondaryContainer = BrandSoftEmeraldTint,
    onSecondaryContainer = BrandSoftEmeraldInk,
    tertiary = BrandSoftEmeraldPressed,
    background = LightAlabasterBg,
    onBackground = LightInkPrimary,
    surface = LightCardSurface,
    onSurface = LightInkPrimary,
    surfaceVariant = LightElevatedWell,
    onSurfaceVariant = LightInkSecondary,
    outline = LightBorderSubtle,
    error = LightCoralDue,
    onError = Color.White,
)

private val SonaliDarkColorScheme = darkColorScheme(
    primary = BrandDeepBlueBright,
    onPrimary = Color.White,
    primaryContainer = BrandDeepBlue,
    onPrimaryContainer = Color.White,
    secondary = DarkSoftEmeraldButton,
    onSecondary = Color.White,
    secondaryContainer = DarkSoftEmeraldBadgeBg,
    onSecondaryContainer = DarkSoftEmeraldBadgeText,
    tertiary = DarkSoftEmeraldText,
    background = DarkMidnightBg,
    onBackground = DarkInkPrimary,
    surface = DarkNavySurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSlateNavyWell,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkNavyBorder,
    error = CoralDue,
    onError = Color.White,
)

private val SonaliShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SonaliMedicalTheme(
    darkTheme: Boolean = false,
    layoutTheme: PosLayoutTheme = PosLayoutTheme.COMPACT_LIST,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SonaliDarkColorScheme else SonaliLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val layoutSpec = layoutSpecFor(layoutTheme, extendedColors, darkTheme)

    CompositionLocalProvider(
        LocalSonaliColors provides extendedColors,
        LocalLayoutThemeSpec provides layoutSpec,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = SonaliShapes,
            content = content,
        )
    }
}
