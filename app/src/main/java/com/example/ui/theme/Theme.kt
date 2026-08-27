package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = MiyawaPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = MiyawaPrimaryDark,
    onPrimaryContainer = MiyawaPrimaryContainer,
    secondary = MiyawaSecondary,
    onSecondary = Color.Black,
    secondaryContainer = MiyawaOnSecondaryContainer,
    onSecondaryContainer = MiyawaSecondaryContainer,
    tertiary = MiyawaTertiary,
    onTertiary = Color.Black,
    tertiaryContainer = MiyawaOnTertiaryContainer,
    onTertiaryContainer = MiyawaTertiaryContainer,
    background = MiyawaBackgroundDark,
    onBackground = MiyawaOnBackgroundDark,
    surface = MiyawaSurfaceDark,
    onSurface = MiyawaOnSurfaceDark,
    surfaceVariant = MiyawaSurfaceVariantDark,
    onSurfaceVariant = MiyawaOnSurfaceVariantDark,
    outline = MiyawaOutlineDark,
    outlineVariant = MiyawaOutlineVariantDark,
    error = MiyawaError,
    onError = Color.White,
    errorContainer = MiyawaOnErrorContainer,
    onErrorContainer = MiyawaErrorContainer,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = MiyawaPrimary,
    onPrimary = Color.White,
    primaryContainer = MiyawaPrimaryContainer,
    onPrimaryContainer = MiyawaOnPrimaryContainer,
    secondary = MiyawaSecondary,
    onSecondary = Color.White,
    secondaryContainer = MiyawaSecondaryContainer,
    onSecondaryContainer = MiyawaOnSecondaryContainer,
    tertiary = MiyawaTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MiyawaTertiaryContainer,
    onTertiaryContainer = MiyawaOnTertiaryContainer,
    background = MiyawaBackgroundLight,
    onBackground = MiyawaOnBackgroundLight,
    surface = MiyawaSurfaceLight,
    onSurface = MiyawaOnSurfaceLight,
    surfaceVariant = MiyawaSurfaceVariantLight,
    onSurfaceVariant = MiyawaOnSurfaceVariantLight,
    outline = MiyawaOutlineLight,
    outlineVariant = MiyawaOutlineVariantLight,
    error = MiyawaError,
    onError = Color.White,
    errorContainer = MiyawaErrorContainer,
    onErrorContainer = MiyawaOnErrorContainer,
  )

@Composable
fun MyApplicationTheme(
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

