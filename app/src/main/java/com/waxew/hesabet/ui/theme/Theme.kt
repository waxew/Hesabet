package com.waxew.hesabet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = HesabetGreen,
    onPrimary = HesabetBackground,
    secondary = HesabetGreenDark,
    primaryContainer = HesabetMint,
    onPrimaryContainer = HesabetInk,
    background = HesabetBackground,
    surface = HesabetBackground
)

private val DarkColors = darkColorScheme(
    primary = HesabetMint,
    secondary = HesabetGreen,
    primaryContainer = HesabetGreenDark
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
