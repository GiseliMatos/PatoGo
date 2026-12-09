package br.edu.utfpr.patogo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val PatoGoDarkColorScheme = darkColorScheme(
    primary = DarkPatoGoPalette.accent,
    onPrimary = DarkPatoGoPalette.accentOn,
    primaryContainer = DarkPatoGoPalette.accent,
    onPrimaryContainer = OnAppPrimaryContainer,
    inversePrimary = AppPrimaryDim,
    secondary = Color(0xFF007B91),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC5F4FA),
    onSecondaryContainer = Color(0xFF002027),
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
    primary = LightAppPrimary,
    onPrimary = LightOnAppPrimary,
    primaryContainer = LightAppPrimaryContainer,
    onPrimaryContainer = LightOnAppPrimaryContainer,
    inversePrimary = AppPrimary,
    secondary = Color(0xFF007B91),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC5F4FA),
    onSecondaryContainer = Color(0xFF002027),
    tertiary = Color(0xFF087653),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB8F2D9),
    onTertiaryContainer = Color(0xFF002114),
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
