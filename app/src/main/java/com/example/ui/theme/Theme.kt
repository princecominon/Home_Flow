package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = IndigoAccent300,
    secondary = IndigoAccent500,
    tertiary = EmeraldAccent400,
    background = ElegantDarkBg,
    surface = ElegantDarkCard,
    error = RoseAccent500,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = TextNeutral100,
    onSurface = TextNeutral100,
    surfaceVariant = ElegantDarkRow,
    onSurfaceVariant = TextNeutral400
  )

private val LightColorScheme =
  lightColorScheme(
    primary = IndigoAccent500,
    secondary = IndigoAccent300,
    tertiary = EmeraldAccent400,
    background = ElegantLightBg,
    surface = ElegantLightCard,
    error = RoseAccent500,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = TextLightDark,
    onSurface = TextLightDark,
    surfaceVariant = Color(0xFFE5E7EB),
    onSurfaceVariant = Color(0xFF4B5563)
  )

@Composable
fun MyApplicationTheme(
  // Default to true dark theme so we get the beautiful Elegant Dark theme instantly!
  darkTheme: Boolean = true,
  // Disable dynamic color by default so our gorgeous hand-crafted premium color palette is always rendered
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
