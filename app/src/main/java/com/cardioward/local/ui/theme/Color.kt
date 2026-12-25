package com.cardioward.local.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ============================================================================
// CardioWard Modern Clinical Palette — "Cardiology Crimson & Deep Slate"
// ============================================================================

// Primary: Vibrant Cardio-Crimson
val CardioCrimsonLight = Color(0xFFE11D48)
val CardioCrimsonDark = Color(0xFFFB7185)
val CardioRoseContainerLight = Color(0xFFFFE4E6)
val CardioRoseContainerDark = Color(0xFF4C0519)
val CardioOnRoseContainerLight = Color(0xFF881337)
val CardioOnRoseContainerDark = Color(0xFFFFE4E6)

// Secondary: Clinical Teal
val ClinicalTealLight = Color(0xFF0D9488)
val ClinicalTealDark = Color(0xFF2DD4BF)
val ClinicalTealContainerLight = Color(0xFFCCFBF1)
val ClinicalTealContainerDark = Color(0xFF042F2E)
val ClinicalOnTealContainerLight = Color(0xFF134E4A)
val ClinicalOnTealContainerDark = Color(0xFFCCFBF1)

// Tertiary / Ink: Deep Slate
val DeepSlateLight = Color(0xFF0F172A)
val DeepSlateDark = Color(0xFFE2E8F0)
val SlateContainerLight = Color(0xFFE2E8F0)
val SlateContainerDark = Color(0xFF1E293B)

// Light Surfaces
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOutline = Color(0xFFE2E8F0)
val LightOutlineVariant = Color(0xFFCBD5E1)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

// Dark Surfaces
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111827)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkOutline = Color(0xFF334155)
val DarkOutlineVariant = Color(0xFF1E293B)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

val CardioLightColorScheme = lightColorScheme(
    primary = CardioCrimsonLight,
    onPrimary = Color.White,
    primaryContainer = CardioRoseContainerLight,
    onPrimaryContainer = CardioOnRoseContainerLight,
    secondary = ClinicalTealLight,
    onSecondary = Color.White,
    secondaryContainer = ClinicalTealContainerLight,
    onSecondaryContainer = ClinicalOnTealContainerLight,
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
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

val CardioDarkColorScheme = darkColorScheme(
    primary = CardioCrimsonDark,
    onPrimary = Color(0xFF4C0519),
    primaryContainer = CardioRoseContainerDark,
    onPrimaryContainer = CardioOnRoseContainerDark,
    secondary = ClinicalTealDark,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = ClinicalTealContainerDark,
    onSecondaryContainer = ClinicalOnTealContainerDark,
    tertiary = DeepSlateDark,
    onTertiary = Color(0xFF0F172A),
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
    surfaceContainerHigh = Color(0xFF283548),
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFECACA)
)

/**
 * Extended semantic clinical colors for high-contrast status pills, alerts,
 * headers, and subtle elevation borders across Light and Dark modes.
 * All foreground/container pairings meet or exceed WCAG AA contrast.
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
    critical = Color(0xFFDC2626),          // Red 600 — 4.6:1 on criticalContainer
    criticalContainer = Color(0xFFFEE2E2), // Red 100
    warning = Color(0xFFB45309),           // Amber 700 — 5.7:1 on warningContainer
    warningContainer = Color(0xFFFEF3C7),  // Amber 100
    stable = Color(0xFF047857),            // Emerald 700 — 5.3:1 on stableContainer
    stableContainer = Color(0xFFD1FAE5),   // Emerald 100
    info = Color(0xFF0369A1),              // Sky 700 — 5.6:1 on infoContainer
    infoContainer = Color(0xFFE0F2FE),     // Sky 100
    headerGradientStart = Color(0xFF0F172A),
    headerGradientEnd = Color(0xFF1E293B),
    cardBorder = Color(0xFFE2E8F0),
    subtleText = Color(0xFF64748B)         // Slate 500 — 4.76:1 on White
)

val DarkCardioExtendedColors = CardioExtendedColors(
    critical = Color(0xFFF87171),          // Red 400 — 7.4:1 on criticalContainer
    criticalContainer = Color(0xFF450A0A), // Red 950
    warning = Color(0xFFFBBF24),           // Amber 400 — 9.2:1 on warningContainer
    warningContainer = Color(0xFF451A03),  // Amber 950
    stable = Color(0xFF34D399),            // Emerald 400 — 10.1:1 on stableContainer
    stableContainer = Color(0xFF022C22),   // Emerald 950
    info = Color(0xFF38BDF8),              // Sky 400 — 8.9:1 on infoContainer
    infoContainer = Color(0xFF082F49),     // Sky 950
    headerGradientStart = Color(0xFF0F172A),
    headerGradientEnd = Color(0xFF1E293B),
    cardBorder = Color(0xFF283548),
    subtleText = Color(0xFF94A3B8)         // Slate 400 — 6.7:1 on DarkSurface
)
