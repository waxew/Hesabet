package com.waxew.hesabet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = HesabetGreen,
    onPrimary = HesabetSurface,
    secondary = HesabetGreenDark,
    onSecondary = HesabetSurface,
    primaryContainer = HesabetMint,
    onPrimaryContainer = HesabetInk,
    background = HesabetBackground,
    onBackground = HesabetInk,
    surface = HesabetSurface,
    onSurface = HesabetInk,
    surfaceVariant = HesabetMint,
    onSurfaceVariant = HesabetMuted,
    error = HesabetRed
)

private val DarkColors = darkColorScheme(
    primary = HesabetMint,
    secondary = HesabetGreen,
    primaryContainer = HesabetGreenDark,
    background = Color(0xFF101A17),
    surface = Color(0xFF17231F),
    onSurface = Color(0xFFE7F0EC)
)

@Composable
fun HesabetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
