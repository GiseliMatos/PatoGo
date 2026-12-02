package br.edu.utfpr.patogo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PatoGoColorScheme = darkColorScheme(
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
    background = AppBackground,
    onBackground = AppOnSurface,
    surface = AppSurface,
    onSurface = AppOnSurface,
    surfaceVariant = AppSurfaceHighest,
    onSurfaceVariant = AppOnSurfaceVariant,
    outline = AppOutline,
    outlineVariant = AppOutlineVariant
)

@Composable
fun PatoGoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PatoGoColorScheme,
        typography = PatoGoTypography,
        content = content
    )
}
