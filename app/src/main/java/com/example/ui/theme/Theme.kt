package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlockBlastColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = NightBgTop,
    primaryContainer = CardGlassElevated,
    onPrimaryContainer = TextPrimary,
    secondary = GoldenAmber,
    onSecondary = NightBgTop,
    secondaryContainer = CardGlass,
    onSecondaryContainer = GoldenAmber,
    tertiary = CoralFlame,
    onTertiary = TextPrimary,
    background = NightBgTop,
    onBackground = TextPrimary,
    surface = SurfaceBoard,
    onSurface = TextPrimary,
    surfaceVariant = CardGlass,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBoardBorder,
    error = CoralFlame,
    onError = TextPrimary,
  )

private val BlockBlastShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun BlockBlastTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = BlockBlastColorScheme,
    typography = Typography,
    shapes = BlockBlastShapes,
    content = content,
  )
}
