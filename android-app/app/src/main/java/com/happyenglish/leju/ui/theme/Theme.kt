package com.happyenglish.leju.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Primary,
    background = BgTop,
    surface = CardBg,
    onSurface = TextMain,
    onBackground = TextMain
)

private val DarkColors = darkColorScheme(
    primary = Primary,
    background = Color(0xFF121417),
    surface = Color(0xFF1E2127),
    onSurface = Color(0xFFE5E7EB),
    onBackground = Color(0xFFE5E7EB)
)

@Composable
fun LeJuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
