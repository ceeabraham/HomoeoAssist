package com.homeoassist.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFB42318),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF9D7D5),
    onPrimaryContainer = Color(0xFF5F0F0F),
    secondary = Color(0xFF173A6B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE6F5),
    onSecondaryContainer = Color(0xFF102A4C)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF5F0F0F),
    primaryContainer = Color(0xFF7F1D1D),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFF9DB9E8),
    onSecondary = Color(0xFF102A4C),
    secondaryContainer = Color(0xFF274C77),
    onSecondaryContainer = Color(0xFFDCE6F5)
)

@Composable
fun HomoeoAssistTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
