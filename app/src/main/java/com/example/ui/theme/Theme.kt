package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = CinnabarRed,
    onPrimary = Color.White,
    primaryContainer = CinnabarContainer,
    onPrimaryContainer = OnCinnabarContainer,
    secondary = ImperialJade,
    onSecondary = Color.White,
    secondaryContainer = CeladonContainer,
    onSecondaryContainer = OnCeladonContainer,
    tertiary = BambooGold,
    onTertiary = Color.White,
    tertiaryContainer = SilkGoldContainer,
    onTertiaryContainer = OnSilkGoldContainer,
    background = XuanPaper,
    onBackground = InkBlack,
    surface = IvoryCard,
    onSurface = InkBlack,
    surfaceVariant = ParchmentAlt,
    onSurfaceVariant = InkMuted,
    outline = ScrollBorder,
    outlineVariant = Color(0xFFE9DFCE),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = DarkCinnabar,
    onPrimary = Color(0xFF3E0907),
    primaryContainer = Color(0xFF6B221E),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = DarkJade,
    onSecondary = Color(0xFF003828),
    secondaryContainer = Color(0xFF1D4E3D),
    onSecondaryContainer = Color(0xFFC0F0DA),
    tertiary = DarkGold,
    onTertiary = Color(0xFF3E2900),
    tertiaryContainer = Color(0xFF5A400D),
    onTertiaryContainer = Color(0xFFFDE8B3),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF2D3632),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MandarinAdventureTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
