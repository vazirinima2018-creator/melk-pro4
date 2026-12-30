package com.melkpro.app.core.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.melkpro.app.R

val VazirmatnFontFamily = FontFamily(Font(R.font.vazirmatn))

/**
 * Palette inspired by the MELK PRO reference design:
 * calm off-white canvas, pure white elevated cards, deep emerald brand green,
 * soft mint accents, coral heart, and warm gold for premium tags.
 * All values switch instantly between Day (روز) and Night (شب) modes.
 */
object MelkProColors {
    private val darkModeState = mutableStateOf(false)

    val isDark: Boolean get() = darkModeState.value
    fun setDarkMode(enabled: Boolean) {
        darkModeState.value = enabled
    }

    val PrimaryGreen: Color
        get() = if (isDark) Color(0xFF6BB98B) else Color(0xFF436849)
    val PrimaryDark: Color
        get() = if (isDark) Color(0xFF4C9469) else Color(0xFF315039)
    val PrimaryLight: Color
        get() = if (isDark) Color(0xFF20342A) else Color(0xFFE1ECE4)
    val Background: Color
        get() = if (isDark) Color(0xFF101714) else Color(0xFFEDEFEC)
    val Surface: Color
        get() = if (isDark) Color(0xFF1B2621) else Color(0xFFFFFFFF)
    val SurfaceAlt: Color
        get() = if (isDark) Color(0xFF24332B) else Color(0xFFF4F7F4)
    val TextPrimary: Color
        get() = if (isDark) Color(0xFFEFF5F0) else Color(0xFF111613)
    val TextSecondary: Color
        get() = if (isDark) Color(0xFF9DB1A4) else Color(0xFF75837A)
    val Border: Color
        get() = if (isDark) Color(0xFF304438) else Color(0xFFD9E3DB)
    val HeartRed: Color
        get() = if (isDark) Color(0xFFFF6B60) else Color(0xFFFF3B30)
    val Gold: Color
        get() = if (isDark) Color(0xFFE3B95C) else Color(0xFFB8892E)
    val Success: Color
        get() = if (isDark) Color(0xFF66C693) else Color(0xFF2E7D52)
    val Warning: Color
        get() = if (isDark) Color(0xFFF0B45B) else Color(0xFFC77A15)
    val OnPrimary: Color
        get() = if (isDark) Color(0xFF0E1712) else Color.White

    val LightColorScheme = lightColorScheme(
        primary = Color(0xFF436849),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE1ECE4),
        onPrimaryContainer = Color(0xFF1D3B2B),
        secondary = Color(0xFF527C5B),
        background = Color(0xFFEDEFEC),
        surface = Color.White,
        onBackground = Color(0xFF111613),
        onSurface = Color(0xFF111613),
        onSurfaceVariant = Color(0xFF75837A),
        outline = Color(0xFFD9E3DB),
        error = Color(0xFFFF3B30)
    )

    val DarkColorScheme = darkColorScheme(
        primary = Color(0xFF6BB98B),
        onPrimary = Color(0xFF0E1712),
        primaryContainer = Color(0xFF20342A),
        onPrimaryContainer = Color(0xFFD8EFE0),
        secondary = Color(0xFF8CCBA6),
        background = Color(0xFF101714),
        surface = Color(0xFF1B2621),
        onBackground = Color(0xFFEFF5F0),
        onSurface = Color(0xFFEFF5F0),
        onSurfaceVariant = Color(0xFF9DB1A4),
        outline = Color(0xFF304438),
        error = Color(0xFFFF6B60)
    )
}

private fun persianTextStyle(size: Int, weight: androidx.compose.ui.text.font.FontWeight) =
    TextStyle(fontFamily = VazirmatnFontFamily, fontSize = size.sp, fontWeight = weight, lineHeight = (size * 1.45).sp)

val MelkProTypography = Typography(
    displayLarge = persianTextStyle(32, androidx.compose.ui.text.font.FontWeight.Black),
    displayMedium = persianTextStyle(26, androidx.compose.ui.text.font.FontWeight.ExtraBold),
    headlineLarge = persianTextStyle(22, androidx.compose.ui.text.font.FontWeight.ExtraBold),
    headlineMedium = persianTextStyle(18, androidx.compose.ui.text.font.FontWeight.Bold),
    titleLarge = persianTextStyle(18, androidx.compose.ui.text.font.FontWeight.Bold),
    titleMedium = persianTextStyle(15, androidx.compose.ui.text.font.FontWeight.SemiBold),
    titleSmall = persianTextStyle(13, androidx.compose.ui.text.font.FontWeight.SemiBold),
    bodyLarge = persianTextStyle(15, androidx.compose.ui.text.font.FontWeight.Normal),
    bodyMedium = persianTextStyle(13, androidx.compose.ui.text.font.FontWeight.Normal),
    bodySmall = persianTextStyle(11, androidx.compose.ui.text.font.FontWeight.Light),
    labelLarge = persianTextStyle(14, androidx.compose.ui.text.font.FontWeight.Bold),
    labelMedium = persianTextStyle(12, androidx.compose.ui.text.font.FontWeight.SemiBold),
    labelSmall = persianTextStyle(10, androidx.compose.ui.text.font.FontWeight.Medium)
)

@Composable
fun MelkProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) MelkProColors.DarkColorScheme else MelkProColors.LightColorScheme,
        typography = MelkProTypography,
        content = content
    )
}
