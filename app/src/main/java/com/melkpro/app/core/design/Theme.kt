package com.melkpro.app.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MelkProColors {
    val PrimaryGreen = Color(0xFF365E47)
    val PrimaryDark = Color(0xFF2C4F3B)
    val PrimaryLight = Color(0xFFE1ECE4)
    val Background = Color(0xFFE9EFEA)
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF111613)
    val TextSecondary = Color(0xFF8A948E)
    val HeartRed = Color(0xFFFF3B30)
}

private val LightColorScheme = lightColorScheme(
    primary = MelkProColors.PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = MelkProColors.PrimaryLight,
    background = MelkProColors.Background,
    surface = MelkProColors.Surface,
    onBackground = MelkProColors.TextPrimary,
    onSurface = MelkProColors.TextPrimary
)

@Composable
fun MelkProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
