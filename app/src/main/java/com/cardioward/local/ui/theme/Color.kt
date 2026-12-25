package com.cardioward.local.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ============================================================================
// CardioWard Prototype Clinical Palette — "Clinical Teal & Deep Navy"
// Matches approved prototype: Teal #0F766E, Navy #0B2A4A, Background #F6F8F7
// ============================================================================

// Primary: Clinical Teal (#0F766E)
val CardioTealLight = Color(0xFF0F766E)
val CardioTealDark = Color(0xFF2DD4BF)
val CardioTealContainerLight = Color(0xFFCCFBF1)
val CardioTealContainerDark = Color(0xFF134E4A)
val CardioOnTealContainerLight = Color(0xFF0F766E)
val CardioOnTealContainerDark = Color(0xFFCCFBF1)

// Secondary: Clinical Info Blue (#0369A1)
val ClinicalInfoLight = Color(0xFF0369A1)
val ClinicalInfoDark = Color(0xFF38BDF8)
val ClinicalInfoContainerLight = Color(0xFFE0F2FE)
val ClinicalInfoContainerDark = Color(0xFF082F49)
val ClinicalOnInfoContainerLight = Color(0xFF0369A1)
val ClinicalOnInfoContainerDark = Color(0xFFE0F2FE)

// Tertiary / Header Navy (#0B2A4A)
val NavyHeader = Color(0xFF0B2A4A)
val NavyHeaderElevated = Color(0xFF12365C)
val DeepSlateLight = Color(0xFF0B2A4A)
val DeepSlateDark = Color(0xFFE2E8F0)
val SlateContainerLight = Color(0xFFE2E8F0)
val SlateContainerDark = Color(0xFF1E293B)

// Light Surfaces
val LightBackground = Color(0xFFF6F8F7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEFF3F2)
val LightOutline = Color(0xFFD9E2E0)
val LightOutlineVariant = Color(0xFFCBD5E1)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

// Dark Night Mode Surfaces (no white cards, crisp contrast)
val DarkBackground = Color(0xFF0B1220)
val DarkSurface = Color(0xFF162032)
val DarkSurfaceVariant = Color(0xFF1E2B40)
val DarkOutline = Color(0xFF2B3B54)
val DarkOutlineVariant = Color(0xFF233147)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

// Keep legacy color aliases for untouched secondary screens
val CardioCrimsonLight = CardioTealLight
val CardioCrimsonDark = CardioTealDark
val ClinicalTealLight = CardioTealLight
val ClinicalTealDark = CardioTealDark

val CardioLightColorScheme = lightColorScheme(
    primary = CardioTealLight,
    onPrimary = Color.White,
    primaryContainer = CardioTealContainerLight,
    onPrimaryContainer = CardioOnTealContainerLight,
    secondary = ClinicalInfoLight,
    onSecondary = Color.White,
    secondaryContainer = ClinicalInfoContainerLight,
    onSecondaryContainer = ClinicalOnInfoContainerLight,
    tertiary = DeepSlateLight,
    onTertiary = Color.White,
    tertiaryContainer = SlateContainerLight,
    onTertiaryContainer = DeepSlateLight,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE2E8E7),
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

val CardioDarkColorScheme = darkColorScheme(
    primary = CardioTealDark,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = CardioTealContainerDark,
    onPrimaryContainer = CardioOnTealContainerDark,
    secondary = ClinicalInfoDark,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = ClinicalInfoContainerDark,
    onSecondaryContainer = ClinicalOnInfoContainerDark,
    tertiary = DeepSlateDark,
    onTertiary = Color(0xFF0B1220),
    tertiaryContainer = SlateContainerDark,
    onTertiaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = Color(0xFF23324A),
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF4C1118),
    onErrorContainer = Color(0xFFFECACA)
)

/**
 * Extended semantic clinical colors for high-contrast status pills, alerts,
 * headers, and subtle elevation borders across Light and Dark modes.
 */
@Immutable
data class CardioExtendedColors(
    val critical: Color,
    val criticalContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val stable: Color,
    val stableContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val headerGradientStart: Color,
    val headerGradientEnd: Color,
    val cardBorder: Color,
    val subtleText: Color
)

val LightCardioExtendedColors = CardioExtendedColors(
    critical = Color(0xFFDC2626),          // Critical #DC2626
    criticalContainer = Color(0xFFFEE2E2),
    warning = Color(0xFFD97706),           // Warning #D97706
    warningContainer = Color(0xFFFEF3C7),
    stable = Color(0xFF15803D),            // OK #15803D
    stableContainer = Color(0xFFDCFCE7),
    info = Color(0xFF0369A1),              // Info #0369A1
    infoContainer = Color(0xFFE0F2FE),
    headerGradientStart = NavyHeader,
    headerGradientEnd = NavyHeader,
    cardBorder = Color(0xFFD9E2E0),
    subtleText = Color(0xFF5B6B7C)
)

val DarkCardioExtendedColors = CardioExtendedColors(
    critical = Color(0xFFF87171),
    criticalContainer = Color(0xFF4C1118),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF451A03),
    stable = Color(0xFF4ADE80),
    stableContainer = Color(0xFF052E16),
    info = Color(0xFF38BDF8),
    infoContainer = Color(0xFF082F49),
    headerGradientStart = NavyHeader,
    headerGradientEnd = NavyHeader,
    cardBorder = Color(0xFF2B3B54),
    subtleText = Color(0xFF94A3B8)
)
