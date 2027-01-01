package com.anonymous.imagetopdf.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val text: Color,
    val background: Color,
    val backgroundElement: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val border: Color,
    val overlay: Color,
    val card: Color,
    val cardElevated: Color,
    val icon: Color
)

private val LightAppColors = AppColors(
    text = Color(0xFF1A1A2E),
    background = Color(0xFFF8F9FB),
    backgroundElement = Color(0xFFEDEEF2),
    textSecondary = Color(0xFF6B7280),
    accent = Color(0xFF6366F1),
    accentSoft = Color(0x1A6366F1),
    danger = Color(0xFFEF4444),
    dangerSoft = Color(0x1AEF4444),
    border = Color(0xFFE5E7EB),
    overlay = Color(0x80000000),
    card = Color(0xFFFFFFFF),
    cardElevated = Color(0xFFFFFFFF),
    icon = Color(0xFF6B7280)
)

private val DarkAppColors = AppColors(
    text = Color(0xFFF1F5F9),
    background = Color(0xFF0F0F14),
    backgroundElement = Color(0xFF1A1A24),
    textSecondary = Color(0xFF94A3B8),
    accent = Color(0xFF818CF8),
    accentSoft = Color(0x1F818CF8),
    danger = Color(0xFFF87171),
    dangerSoft = Color(0x1FF87171),
    border = Color(0xFF2D2D3A),
    overlay = Color(0xB3000000),
    card = Color(0xFF16161F),
    cardElevated = Color(0xFF1E1E2A),
    icon = Color(0xFF94A3B8)
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

object AppTheme {
    val colors: AppColors
        @Composable get() = LocalAppColors.current
}

@Composable
fun ImageToPdfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = appColors.accent,
            background = appColors.background,
            surface = appColors.card,
            onPrimary = Color.White,
            onBackground = appColors.text,
            onSurface = appColors.text,
            error = appColors.danger
        )
    } else {
        lightColorScheme(
            primary = appColors.accent,
            background = appColors.background,
            surface = appColors.card,
            onPrimary = Color.White,
            onBackground = appColors.text,
            onSurface = appColors.text,
            error = appColors.danger
        )
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
