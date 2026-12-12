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

private val DarkColors =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ElectricCyanInk,
    primaryContainer = Color(0xFF0C2E3E),
    onPrimaryContainer = ElectricCyan,
    secondary = NeonPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3E102C),
    onSecondaryContainer = Color(0xFFFFC2E0),
    tertiary = GaugeAmber,
    onTertiary = ElectricCyanInk,
    background = CyberNightBg,
    onBackground = CyberTextPrimary,
    surface = CyberCardSurface,
    onSurface = CyberTextPrimary,
    surfaceVariant = Color(0xFF1A2136),
    onSurfaceVariant = CyberTextMuted,
    outlineVariant = CyberCardBorder,
    error = CoralAlert,
    onError = ElectricCyanInk,
    errorContainer = Color(0xFF3E1419),
    onErrorContainer = Color(0xFFFFD8D6),
  )

private val LightColors =
  lightColorScheme(
    primary = LightCyanPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF4FF),
    onPrimaryContainer = Color(0xFF00344C),
    secondary = NeonPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4F1),
    onSecondaryContainer = Color(0xFF6B0639),
    tertiary = PhaseFoundationColor,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outlineVariant = Color(0xFFD5D9E2),
    error = Color(0xFFC2261F),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF7F1D1D),
  )

val KineticShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

@Composable
fun KineticTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      AppThemeMode.SYSTEM -> true.also { isSystemInDarkTheme() } // Cyber-athletic dark by default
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
