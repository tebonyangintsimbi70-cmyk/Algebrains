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

private val LightColorScheme = lightColorScheme(
    primary = AlgebrainPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = AlgebrainPurpleContainer,
    onPrimaryContainer = AlgebrainOnPurpleContainer,
    secondary = AlgebrainSecondary,
    onSecondary = Color.White,
    secondaryContainer = AlgebrainSecondaryContainer,
    onSecondaryContainer = AlgebrainOnSecondaryContainer,
    tertiary = AlgebrainAccent,
    onTertiary = Color.White,
    background = AlgebrainBackground,
    onBackground = AlgebrainOnSurface,
    surface = AlgebrainSurface,
    onSurface = AlgebrainOnSurface,
    surfaceVariant = AlgebrainSurfaceVariant,
    onSurfaceVariant = AlgebrainOnSurfaceVariant,
    outline = AlgebrainOutline,
    outlineVariant = AlgebrainOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = AlgebrainPurple80,
    onPrimary = AlgebrainPurpleContainerDark,
    primaryContainer = AlgebrainPurpleContainerDark,
    onPrimaryContainer = AlgebrainPurple80,
    secondary = AlgebrainSecondary,
    onSecondary = Color.White,
    secondaryContainer = AlgebrainPurpleContainerDark,
    onSecondaryContainer = AlgebrainPurple80,
    tertiary = AlgebrainAccent,
    onTertiary = Color.White,
    background = AlgebrainBackgroundDark,
    onBackground = AlgebrainOnSurfaceDark,
    surface = AlgebrainSurfaceDark,
    onSurface = AlgebrainOnSurfaceDark,
    surfaceVariant = AlgebrainSurfaceVariantDark,
    onSurfaceVariant = AlgebrainOnSurfaceVariantDark,
    outline = AlgebrainOutlineDark,
    outlineVariant = AlgebrainOutlineDark,
)

@Composable
fun AlgebrainTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep brand purple & white identity prominent
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
