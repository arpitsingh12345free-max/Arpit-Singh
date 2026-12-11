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
import com.example.models.AppThemeMode

private val LightColors =
  lightColorScheme(
    primary = CobaltBlue,
    onPrimary = Color.White,
    primaryContainer = CobaltSoft,
    onPrimaryContainer = CobaltDark,
    secondary = SignalYellow,
    onSecondary = LightOnSurface,
    secondaryContainer = SignalYellowSoft,
    onSecondaryContainer = LightOnSurface,
    tertiary = ElectricCyan,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    error = CoralAlert,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = CoralAlert,
  )

private val DarkColors =
  darkColorScheme(
    primary = Color(0xFF5B7BFF),
    onPrimary = Color.White,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = CobaltSoft,
    secondary = SignalYellow,
    onSecondary = LightOnSurface,
    secondaryContainer = Color(0xFF433800),
    onSecondaryContainer = SignalYellowSoft,
    tertiary = ElectricCyan,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    error = Color(0xFFFF6B81),
    onError = DarkBackground,
    errorContainer = Color(0xFF4C0D1C),
    onErrorContainer = Color(0xFFFFD9DF),
  )

val KineticShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

@Composable
fun KineticTheme(
  themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      AppThemeMode.SYSTEM -> isSystemInDarkTheme()
      AppThemeMode.LIGHT -> false
      AppThemeMode.DARK -> true
    }

  MaterialTheme(
    colorScheme = if (useDark) DarkColors else LightColors,
    typography = KineticTypography,
    shapes = KineticShapes,
    content = content,
  )
}
