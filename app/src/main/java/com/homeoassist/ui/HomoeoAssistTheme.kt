package com.homeoassist.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF00A9CE),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF6FC),
    onPrimaryContainer = Color(0xFF073B4C),
    secondary = Color(0xFF12304A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F2F7),
    onSecondaryContainer = Color(0xFF12304A),
    background = Color(0xFFF2FAFD),
    onBackground = Color(0xFF12304A),
    surface = Color.White,
    onSurface = Color(0xFF12304A),
    surfaceVariant = Color(0xFFE6F4F8),
    onSurfaceVariant = Color(0xFF526777)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF65D8F2),
    onPrimary = Color(0xFF003544),
    primaryContainer = Color(0xFF075E73),
    onPrimaryContainer = Color(0xFFDDF6FC),
    secondary = Color(0xFF9FC5D8),
    onSecondary = Color(0xFF102A3A),
    secondaryContainer = Color(0xFF274C60),
    onSecondaryContainer = Color(0xFFE3F2F7),
    background = Color(0xFF0D1B26),
    onBackground = Color(0xFFE6F4F8),
    surface = Color(0xFF142733),
    onSurface = Color(0xFFE6F4F8),
    surfaceVariant = Color(0xFF274C60),
    onSurfaceVariant = Color(0xFF9FC5D8)
)

@Composable
fun HomoeoAssistTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
