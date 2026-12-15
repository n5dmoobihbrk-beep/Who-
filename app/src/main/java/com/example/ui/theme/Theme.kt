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

private val DarkColorScheme = darkColorScheme(
    primary = ChalkboardMintDark,
    onPrimary = Color(0xFF06291A),
    primaryContainer = ChalkboardGreenLight,
    onPrimaryContainer = ChalkboardMint,
    secondary = OakWarmLight,
    onSecondary = Color(0xFF3E1907),
    secondaryContainer = Color(0xFF5D2A11),
    onSecondaryContainer = OakWarmContainer,
    tertiary = ChalkGoldBright,
    onTertiary = Color(0xFF3B2700),
    tertiaryContainer = Color(0xFF5A3D00),
    onTertiaryContainer = ChalkGoldContainer,
    background = NightChalkboardBg,
    onBackground = NightCreamText,
    surface = NightChalkboardSurface,
    onSurface = NightCreamText,
    surfaceVariant = NightChalkboardCard,
    onSurfaceVariant = NightMutedText,
    outline = NightBorder,
    error = Color(0xFFFF897D),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = MischiefRedContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = ChalkboardGreen,
    onPrimary = Color.White,
    primaryContainer = ChalkboardMint,
    onPrimaryContainer = ChalkboardGreen,
    secondary = OakTerracotta,
    onSecondary = Color.White,
    secondaryContainer = OakWarmContainer,
    onSecondaryContainer = Color(0xFF4A200A),
    tertiary = ChalkGold,
    onTertiary = Color.White,
    tertiaryContainer = ChalkGoldContainer,
    onTertiaryContainer = Color(0xFF432C00),
    background = PaperCream,
    onBackground = InkDark,
    surface = PaperCard,
    onSurface = InkDark,
    surfaceVariant = PaperParchment,
    onSurfaceVariant = InkMuted,
    outline = PaperBorder,
    error = MischiefRed,
    onError = Color.White,
    errorContainer = MischiefRedContainer,
    onErrorContainer = Color(0xFF410002),
)

val ClassroomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ClassroomDetectiveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ClassroomShapes,
        content = content,
    )
}
