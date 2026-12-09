package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = Navy80,
    onPrimary = Color(0xFF0A1D36),
    primaryContainer = CampusNavyLight,
    onPrimaryContainer = Color(0xFFDCE6F7),
    secondary = Amber80,
    onSecondary = Color(0xFF382100),
    secondaryContainer = Color(0xFF53370B),
    onSecondaryContainer = CampusAmberContainer,
    tertiary = Green80,
    onTertiary = Color(0xFF003824),
    tertiaryContainer = Color(0xFF16523A),
    onTertiaryContainer = QuadGreenContainer,
    background = NightBackground,
    onBackground = InkDarkPrimary,
    surface = NightSurface,
    onSurface = InkDarkPrimary,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = InkDarkSecondary,
    outline = NightOutline,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CampusNavy,
    onPrimary = Color.White,
    primaryContainer = CampusNavyContainer,
    onPrimaryContainer = CampusNavy,
    secondary = CampusAmberDark,
    onSecondary = Color.White,
    secondaryContainer = CampusAmberContainer,
    onSecondaryContainer = Color(0xFF422700),
    tertiary = QuadGreen,
    onTertiary = Color.White,
    tertiaryContainer = QuadGreenContainer,
    onTertiaryContainer = Color(0xFF0F3B28),
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = WarmOutline,
  )

val CampusShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun CampusStoreTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = CampusTypography,
    shapes = CampusShapes,
    content = content,
  )
}
