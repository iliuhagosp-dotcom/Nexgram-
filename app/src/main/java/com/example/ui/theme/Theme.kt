package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NexgramPalette(
  val isDark: Boolean,
  val background: Color,
  val surface: Color,
  val surfaceElevated: Color,
  val surfaceCard: Color,
  val divider: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val keypadKey: Color,
  val accent: Color,
  val accentDeep: Color,
  val accentGlow: Color,
  val accentSoft: Color,
  val blueVerified: Color,
  val danger: Color,
  val onlineGreen: Color,
)

val DarkNexgramPalette = NexgramPalette(
  isDark = true,
  background = NexVoidBg,
  surface = NexSurface,
  surfaceElevated = NexSurfaceElevated,
  surfaceCard = NexSurfaceCard,
  divider = NexDividerDark,
  textPrimary = NexTextPrimaryDark,
  textSecondary = NexTextSecondaryDark,
  textMuted = NexTextMutedDark,
  keypadKey = NexKeypadKeyBg,
  accent = NexViolet,
  accentDeep = NexVioletDeep,
  accentGlow = NexVioletGlow,
  accentSoft = NexVioletSoft,
  blueVerified = NexBlueVerified,
  danger = NexRedDanger,
  onlineGreen = NexGreenOnline,
)

val LightNexgramPalette = NexgramPalette(
  isDark = false,
  background = NexLightBg,
  surface = NexLightSurface,
  surfaceElevated = NexLightSurfaceElevated,
  surfaceCard = NexLightSurfaceCard,
  divider = NexLightDivider,
  textPrimary = NexLightTextPrimary,
  textSecondary = NexLightTextSecondary,
  textMuted = NexLightTextMuted,
  keypadKey = Color(0xFFE7E3F8),
  accent = NexViolet,
  accentDeep = NexVioletDeep,
  accentGlow = NexVioletGlow,
  accentSoft = Color(0xFFEAE4FF),
  blueVerified = NexBlueVerified,
  danger = NexRedDanger,
  onlineGreen = NexGreenOnline,
)

val LocalNexgramPalette = staticCompositionLocalOf { DarkNexgramPalette }

private val DarkColorScheme = darkColorScheme(
  primary = NexViolet,
  onPrimary = Color.White,
  primaryContainer = NexVioletSoft,
  onPrimaryContainer = NexTextPrimaryDark,
  secondary = NexVioletGlow,
  onSecondary = Color.White,
  background = NexVoidBg,
  onBackground = NexTextPrimaryDark,
  surface = NexSurface,
  onSurface = NexTextPrimaryDark,
  surfaceVariant = NexSurfaceElevated,
  onSurfaceVariant = NexTextSecondaryDark,
  outline = NexDividerDark,
  error = NexRedDanger,
  onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
  primary = NexViolet,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFEAE4FF),
  onPrimaryContainer = NexLightTextPrimary,
  secondary = NexVioletDeep,
  onSecondary = Color.White,
  background = NexLightBg,
  onBackground = NexLightTextPrimary,
  surface = NexLightSurface,
  onSurface = NexLightTextPrimary,
  surfaceVariant = NexLightSurfaceElevated,
  onSurfaceVariant = NexLightTextSecondary,
  outline = NexLightDivider,
  error = NexRedDanger,
  onError = Color.White,
)

@Composable
fun NexgramTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val palette = if (darkTheme) DarkNexgramPalette else LightNexgramPalette
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  CompositionLocalProvider(LocalNexgramPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = NexgramTypography,
      content = content,
    )
  }
}
