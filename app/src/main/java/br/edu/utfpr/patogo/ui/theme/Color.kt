package br.edu.utfpr.patogo.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal data class PatoGoPalette(
    val background: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val accent: Color,
    val accentOn: Color
)

internal val DarkPatoGoPalette = PatoGoPalette(
    background = Color(0xFF0B1326),
    surfaceLowest = Color(0xFF060E20),
    surfaceLow = Color(0xFF131B2E),
    surface = Color(0xFF171F33),
    surfaceHigh = Color(0xFF222A3D),
    surfaceHighest = Color(0xFF2D3449),
    onSurface = Color(0xFFDAE2FD),
    onSurfaceVariant = Color(0xFFC4C9AC),
    outline = Color(0xFF8E9379),
    outlineVariant = Color(0xFF444933),
    accent = Color(0xFFC3F400),
    accentOn = Color(0xFF283500)
)

internal val LightPatoGoPalette = PatoGoPalette(
    background = Color(0xFFF5F7FA),
    surfaceLowest = Color(0xFFFFFFFF),
    surfaceLow = Color(0xFFF1F3F8),
    surface = Color(0xFFE8EBF2),
    surfaceHigh = Color(0xFFE9ECF3),
    surfaceHighest = Color(0xFFDDE2EC),
    onSurface = Color(0xFF101828),
    onSurfaceVariant = Color(0xFF465164),
    outline = Color(0xFF606B7A),
    outlineVariant = Color(0xFFBCC5D2),
    accent = Color(0xFF38466A),
    accentOn = Color.White
)

internal val LocalPatoGoPalette = staticCompositionLocalOf { DarkPatoGoPalette }

val AppBackground: Color @Composable get() = LocalPatoGoPalette.current.background
val AppSurfaceLowest: Color @Composable get() = LocalPatoGoPalette.current.surfaceLowest
val AppSurfaceLow: Color @Composable get() = LocalPatoGoPalette.current.surfaceLow
val AppSurface: Color @Composable get() = LocalPatoGoPalette.current.surface
val AppSurfaceHigh: Color @Composable get() = LocalPatoGoPalette.current.surfaceHigh
val AppSurfaceHighest: Color @Composable get() = LocalPatoGoPalette.current.surfaceHighest

val AppOnSurface: Color @Composable get() = LocalPatoGoPalette.current.onSurface
val AppOnSurfaceVariant: Color @Composable get() = LocalPatoGoPalette.current.onSurfaceVariant
val AppOutline: Color @Composable get() = LocalPatoGoPalette.current.outline
val AppOutlineVariant: Color @Composable get() = LocalPatoGoPalette.current.outlineVariant
val AppAccent: Color @Composable get() = LocalPatoGoPalette.current.accent
val AppAccentOn: Color @Composable get() = LocalPatoGoPalette.current.accentOn
val AppSecondaryUi: Color @Composable get() = if (LocalPatoGoPalette.current === LightPatoGoPalette) Color(0xFF36556B) else AppSecondary
val AppTertiaryUi: Color @Composable get() = if (LocalPatoGoPalette.current === LightPatoGoPalette) Color(0xFF087653) else AppTertiary

val AppPrimary = Color(0xFFC3F400)
val AppPrimaryDim = Color(0xFFABD600)
val OnAppPrimary = Color(0xFF283500)
val OnAppPrimaryContainer = Color(0xFF556D00)

// Accent used in light mode, based on the deep indigo background of dark mode.
val LightAppPrimary = Color(0xFF38466A)
val LightOnAppPrimary = Color.White
val LightAppPrimaryContainer = Color(0xFFE0E6F5)
val LightOnAppPrimaryContainer = Color(0xFF1C2848)

val AppSecondary = Color(0xFF4CD7F6)
val AppSecondaryContainer = Color(0xFF03B5D3)
val OnAppSecondary = Color(0xFF003640)
val OnAppSecondaryContainer = Color(0xFF00424E)

val AppTertiary = Color(0xFF6FFBBE)
val AppTertiaryDim = Color(0xFF4EDEA3)
val OnAppTertiary = Color(0xFF003824)
val OnAppTertiaryContainer = Color(0xFF00734E)

val RankGold = Color(0xFFFACC15)
val RankSilver = Color(0xFF94A3B8)
val RankBronze = Color(0xFFF97316)
val PulseRed = Color(0xFFEF4444)

val AppError = Color(0xFFFFB4AB)
val OnAppError = Color(0xFF690005)
val AppErrorContainer = Color(0xFF93000A)
val OnAppErrorContainer = Color(0xFFFFDAD6)
