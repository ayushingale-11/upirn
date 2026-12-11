package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val MidnightNeonColorScheme = darkColorScheme(
  primary = NeonPurple,
  onPrimary = TextWhite,
  primaryContainer = UpirnPrimaryContainer,
  onPrimaryContainer = TextWhite,
  secondary = NeonPurpleBright,
  onSecondary = MidnightBlack,
  secondaryContainer = MidnightSurfaceElevated,
  onSecondaryContainer = TextWhite,
  tertiary = NeonMagenta,
  onTertiary = TextWhite,
  background = MidnightBlack,
  onBackground = TextWhite,
  surface = MidnightSurface,
  onSurface = TextWhite,
  surfaceVariant = MidnightSurfaceElevated,
  onSurfaceVariant = TextWhiteSoft,
  outline = MidnightBorder,
  outlineVariant = MidnightBorderSubtle,
  error = UpirnError,
  onError = MidnightBlack
)

val UpirnShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = MidnightNeonColorScheme,
    typography = Typography,
    shapes = UpirnShapes,
    content = content
  )
}
