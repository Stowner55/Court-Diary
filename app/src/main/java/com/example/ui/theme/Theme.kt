package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = JudiciaryGold,
    secondary = CourtroomSlate,
    tertiary = LegalGoldYellow,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = CourtroomCharcoal,
    onSecondary = Color.White,
    onBackground = LightBackground,
    onSurface = LightBackground
  )

private val LightColorScheme =
  lightColorScheme(
    primary = JudiciaryNavy,
    secondary = CourtroomSlate,
    tertiary = JudiciaryGold,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = CourtroomCharcoal,
    onSurface = CourtroomCharcoal
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to enforce the prestigious High Court branding
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
