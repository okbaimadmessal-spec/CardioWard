package com.cardioward.local.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Persisted theme preference values stored in SharedPreferences ("cardioward_prefs", key "theme_mode").
 */
enum class ThemeMode(val prefValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        const val PREFS_NAME = "cardioward_prefs"
        const val KEY_THEME_MODE = "theme_mode"

        fun fromPrefValue(value: String?): ThemeMode = when (value) {
            LIGHT.prefValue -> LIGHT
            DARK.prefValue -> DARK
            else -> SYSTEM
        }
    }
}

/**
 * Allows any composable in the hierarchy (such as WardOverviewScreen) to inspect
 * and toggle Light/Dark mode without threading callbacks through every screen signature.
 */
@Immutable
data class CardioThemeController(
    val isDarkTheme: Boolean,
    val onToggleTheme: () -> Unit
)

val LocalCardioColors = staticCompositionLocalOf { LightCardioExtendedColors }

val LocalCardioThemeController = staticCompositionLocalOf {
    CardioThemeController(isDarkTheme = false, onToggleTheme = {})
}

/**
 * Convenience accessor for extended CardioWard theme tokens.
 */
object CardioTheme {
    val colors: CardioExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCardioColors.current

    val controller: CardioThemeController
        @Composable
        @ReadOnlyComposable
        get() = LocalCardioThemeController.current
}

@Composable
fun CardioWardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CardioDarkColorScheme else CardioLightColorScheme
    val extendedColors = if (darkTheme) DarkCardioExtendedColors else LightCardioExtendedColors
    val themeController = CardioThemeController(
        isDarkTheme = darkTheme,
        onToggleTheme = onToggleTheme
    )

    CompositionLocalProvider(
        LocalCardioColors provides extendedColors,
        LocalCardioThemeController provides themeController
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CardioTypography,
            shapes = CardioShapes,
            content = content
        )
    }
}
