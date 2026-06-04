package com.example.canchapp_kmp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary          = GreenPrimary,
    onPrimary        = androidx.compose.ui.graphics.Color.White,
    secondary        = GreenDark,
    onSecondary      = androidx.compose.ui.graphics.Color.White,
    background       = WhiteBg,
    surface          = CardBackground,
    onBackground     = TextDark,
    onSurface        = TextDark,
)

@Composable
fun CanchAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content     = content
    )
}
