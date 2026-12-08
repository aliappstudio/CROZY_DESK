package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class HomeScreenTheme(val label: String, val badgeHex: Long) {
    CLASSIC_CREAM("Classic Cream", 0xFFE07A5F),
    MATCHA_LATTE("Matcha Latte", 0xFF5F8D6B),
    LAVENDER_DUSK("Lavender Dusk", 0xFF8B6FC9),
    ESPRESSO_DARK("Espresso Night", 0xFFE09F5A),
    SAKURA_BLOSSOM("Sakura Milk", 0xFFD96B8A),
    OCEAN_MIST("Coastal Mist", 0xFF3A8CA3)
}

@Immutable
data class CozyPalette(
    val isDark: Boolean,
    val background: Color,
    val cardSurface: Color,
    val softSand: Color,
    val border: Color,
    val primary: Color,
    val primarySoft: Color,
    val secondary: Color,
    val secondarySoft: Color,
    val tertiary: Color,
    val tertiarySoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val goldCoin: Color
)

fun paletteForTheme(theme: HomeScreenTheme): CozyPalette = when (theme) {
    HomeScreenTheme.CLASSIC_CREAM -> CozyPalette(
        isDark = false,
        background = Color(0xFFFDF6E3),
        cardSurface = Color(0xFFFFFBF0),
        softSand = Color(0xFFF4EBD3),
        border = Color(0xFFE6D7BC),
        primary = Color(0xFFE07A5F),
        primarySoft = Color(0xFFF6D5CB),
        secondary = Color(0xFF81B29A),
        secondarySoft = Color(0xFFDCEEE5),
        tertiary = Color(0xFFF2CC8F),
        tertiarySoft = Color(0xFFFDF0D5),
        textPrimary = Color(0xFF3D405B),
        textSecondary = Color(0xFF6B6E87),
        goldCoin = Color(0xFFD99126)
    )

    HomeScreenTheme.MATCHA_LATTE -> CozyPalette(
        isDark = false,
        background = Color(0xFFF3F7EE),
        cardSurface = Color(0xFFFAFDF6),
        softSand = Color(0xFFE5EEDB),
        border = Color(0xFFCDE0BE),
        primary = Color(0xFF5F8D6B),
        primarySoft = Color(0xFFD9EAD9),
        secondary = Color(0xFFD48C5A),
        secondarySoft = Color(0xFFF7E4D4),
        tertiary = Color(0xFFE5C478),
        tertiarySoft = Color(0xFFFAF0D4),
        textPrimary = Color(0xFF2B3A2E),
        textSecondary = Color(0xFF5D7060),
        goldCoin = Color(0xFFD48C26)
    )

    HomeScreenTheme.LAVENDER_DUSK -> CozyPalette(
        isDark = false,
        background = Color(0xFFF5F1FA),
        cardSurface = Color(0xFFFCF9FF),
        softSand = Color(0xFFE8DFF5),
        border = Color(0xFFD5C6EA),
        primary = Color(0xFF8B6FC9),
        primarySoft = Color(0xFFE6DCF7),
        secondary = Color(0xFF6BA69E),
        secondarySoft = Color(0xFFD8EFEA),
        tertiary = Color(0xFFF0B775),
        tertiarySoft = Color(0xFFFCEBD6),
        textPrimary = Color(0xFF34294A),
        textSecondary = Color(0xFF695D82),
        goldCoin = Color(0xFFD88F27)
    )

    HomeScreenTheme.ESPRESSO_DARK -> CozyPalette(
        isDark = true,
        background = Color(0xFF1F1D2B),
        cardSurface = Color(0xFF2A2738),
        softSand = Color(0xFF353147),
        border = Color(0xFF47425E),
        primary = Color(0xFFE09F5A),
        primarySoft = Color(0xFF49382C),
        secondary = Color(0xFF7CB69D),
        secondarySoft = Color(0xFF283E37),
        tertiary = Color(0xFFF2CC8F),
        tertiarySoft = Color(0xFF423A2E),
        textPrimary = Color(0xFFF7EFE5),
        textSecondary = Color(0xFFBDB4C7),
        goldCoin = Color(0xFFF4B942)
    )

    HomeScreenTheme.SAKURA_BLOSSOM -> CozyPalette(
        isDark = false,
        background = Color(0xFFFDF2F5),
        cardSurface = Color(0xFFFFF9FA),
        softSand = Color(0xFFF7E1E8),
        border = Color(0xFFECC7D3),
        primary = Color(0xFFD96B8A),
        primarySoft = Color(0xFFFADCE5),
        secondary = Color(0xFF7DAE94),
        secondarySoft = Color(0xFFDDF0E6),
        tertiary = Color(0xFFF2C08A),
        tertiarySoft = Color(0xFFFDF0DF),
        textPrimary = Color(0xFF4A2E39),
        textSecondary = Color(0xFF7C5A67),
        goldCoin = Color(0xFFD99126)
    )

    HomeScreenTheme.OCEAN_MIST -> CozyPalette(
        isDark = false,
        background = Color(0xFFEEF6F9),
        cardSurface = Color(0xFFF9FCFD),
        softSand = Color(0xFFDFEDF3),
        border = Color(0xFFC4DDE8),
        primary = Color(0xFF3A8CA3),
        primarySoft = Color(0xFFD5ECF3),
        secondary = Color(0xFFE08B67),
        secondarySoft = Color(0xFFF9E2D8),
        tertiary = Color(0xFFF0C674),
        tertiarySoft = Color(0xFFFBF0D9),
        textPrimary = Color(0xFF243B46),
        textSecondary = Color(0xFF56717E),
        goldCoin = Color(0xFFD99126)
    )
}

val CozyCream = Color(0xFFFDF6E3)
val CozyCardSurface = Color(0xFFFFFBF0)
val CozySoftSand = Color(0xFFF4EBD3)
val CozyBorder = Color(0xFFE6D7BC)
val CozyTerracotta = Color(0xFFE07A5F)
val CozySage = Color(0xFF81B29A)
val CozyEspresso = Color(0xFF3D405B)
val CozyAmber = Color(0xFFF2CC8F)

val CozyNightSkyTop = Color(0xFF232946)
val CozyNightSkyBottom = Color(0xFF393E63)
val CozyRainSkyTop = Color(0xFF7D93A1)
val CozyRainSkyBottom = Color(0xFFA9BCC6)
val CozySunSkyTop = Color(0xFF9ED5EA)
val CozySunSkyBottom = Color(0xFFFBE7B2)
val CozySunsetSkyTop = Color(0xFFE07A5F)
val CozySunsetSkyBottom = Color(0xFFF2CC8F)
val CozySnowSkyTop = Color(0xFF9CB2C9)
val CozySnowSkyBottom = Color(0xFFE6EEF5)
val CozySakuraSkyTop = Color(0xFFF4B6C2)
val CozySakuraSkyBottom = Color(0xFFFDE8EF)
