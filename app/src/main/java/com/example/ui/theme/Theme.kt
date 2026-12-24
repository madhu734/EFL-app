package com.example.ui.theme

import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7DE1C1), onPrimary = Color(0xFF00382D),
    primaryContainer = Color(0xFF085548), onPrimaryContainer = Color(0xFFC1FBE7),
    secondary = Color(0xFFC5E88A), secondaryContainer = Color(0xFF16453C),
    onSecondaryContainer = Color(0xFFDBFFF0), background = Color(0xFF091B22),
    surface = Color(0xFF0E232A), surfaceContainer = Color(0xFF19333B),
    surfaceContainerLow = Color(0xFF132C32), surfaceVariant = Color(0xFF233E47),
    onSurfaceVariant = Color(0xFFBDD5D8), outlineVariant = Color(0xFF38555B)
)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF006655), onPrimary = Color.White, secondary = Color(0xFF17536A),
    primaryContainer = Color(0xFFB1F4DB), onPrimaryContainer = Color(0xFF023C34),
    secondaryContainer = Color(0xFFD0F2E5), onSecondaryContainer = Color(0xFF06463E),
    background = Color(0xFFF4F8F8), surface = Color.White, onSurface = Color(0xFF102F3A),
    onBackground = Color(0xFF102F3A), surfaceVariant = Color(0xFFE1F0EF),
    surfaceContainer = Color(0xFFE3F2EF), surfaceContainerLow = Color.White,
    onSurfaceVariant = Color(0xFF3B5C65), outlineVariant = Color(0xFFCCDEDF)
)
@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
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
