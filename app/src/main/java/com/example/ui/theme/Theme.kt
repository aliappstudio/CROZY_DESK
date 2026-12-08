package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalCozyPalette = staticCompositionLocalOf { paletteForTheme(HomeScreenTheme.CLASSIC_CREAM) }

@Composable
fun CozyDeskTheme(
    homeTheme: HomeScreenTheme = HomeScreenTheme.CLASSIC_CREAM,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(homeTheme)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.background,
            primaryContainer = palette.primarySoft,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondary,
            onSecondary = palette.background,
            secondaryContainer = palette.secondarySoft,
            onSecondaryContainer = palette.textPrimary,
            tertiary = palette.tertiary,
            onTertiary = palette.background,
            tertiaryContainer = palette.tertiarySoft,
            onTertiaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.softSand,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.cardSurface,
            primaryContainer = palette.primarySoft,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondary,
            onSecondary = palette.cardSurface,
            secondaryContainer = palette.secondarySoft,
            onSecondaryContainer = palette.textPrimary,
            tertiary = palette.tertiary,
            onTertiary = palette.textPrimary,
            tertiaryContainer = palette.tertiarySoft,
            onTertiaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.softSand,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalCozyPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
