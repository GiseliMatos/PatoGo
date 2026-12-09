package br.edu.utfpr.patogo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val PatoGoDarkColorScheme = darkColorScheme(
    primary = AppPrimary,
    onPrimary = OnAppPrimary,
    primaryContainer = AppPrimary,
    onPrimaryContainer = OnAppPrimaryContainer,
    inversePrimary = AppPrimaryDim,
    secondary = AppSecondary,
    onSecondary = OnAppSecondary,
    secondaryContainer = AppSecondaryContainer,
    onSecondaryContainer = OnAppSecondaryContainer,
    tertiary = AppTertiary,
    onTertiary = OnAppTertiary,
    tertiaryContainer = AppTertiary,
    onTertiaryContainer = OnAppTertiaryContainer,
    error = AppError,
    onError = OnAppError,
    errorContainer = AppErrorContainer,
    onErrorContainer = OnAppErrorContainer,
    background = DarkPatoGoPalette.background,
    onBackground = DarkPatoGoPalette.onSurface,
    surface = DarkPatoGoPalette.surface,
    onSurface = DarkPatoGoPalette.onSurface,
    surfaceVariant = DarkPatoGoPalette.surfaceHighest,
    onSurfaceVariant = DarkPatoGoPalette.onSurfaceVariant,
    outline = DarkPatoGoPalette.outline,
    outlineVariant = DarkPatoGoPalette.outlineVariant
)

private val PatoGoLightColorScheme = lightColorScheme(
    primary = AppPrimary,
    onPrimary = OnAppPrimary,
    primaryContainer = AppPrimary,
    onPrimaryContainer = OnAppPrimaryContainer,
    inversePrimary = AppPrimaryDim,
    secondary = AppSecondary,
    onSecondary = OnAppSecondary,
    secondaryContainer = AppSecondaryContainer,
    onSecondaryContainer = OnAppSecondaryContainer,
    tertiary = AppTertiary,
    onTertiary = OnAppTertiary,
    tertiaryContainer = AppTertiary,
    onTertiaryContainer = OnAppTertiaryContainer,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = LightPatoGoPalette.background,
    onBackground = LightPatoGoPalette.onSurface,
    surface = LightPatoGoPalette.surfaceLowest,
    onSurface = LightPatoGoPalette.onSurface,
    surfaceVariant = LightPatoGoPalette.surface,
    onSurfaceVariant = LightPatoGoPalette.onSurfaceVariant,
    outline = LightPatoGoPalette.outline,
    outlineVariant = LightPatoGoPalette.outlineVariant
)

@Composable
fun PatoGoTheme(
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val palette = if (isDark) DarkPatoGoPalette else LightPatoGoPalette
    CompositionLocalProvider(LocalPatoGoPalette provides palette) {
        MaterialTheme(
            colorScheme = if (isDark) PatoGoDarkColorScheme else PatoGoLightColorScheme,
            typography = PatoGoTypography,
            content = content
        )
    }
}
