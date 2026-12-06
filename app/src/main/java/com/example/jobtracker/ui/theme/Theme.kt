package com.jobtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PrototypeLightColors = lightColorScheme(
    primary = BrandBlueLight,
    onPrimary = OnBrandBlue,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E40AF),
    secondary = LavenderTextLight,
    onSecondary = OnBrandBlue,
    secondaryContainer = LavenderSurfaceLight,
    onSecondaryContainer = LavenderTextLight,
    tertiary = FollowUpAccentLight,
    onTertiary = OnBrandBlue,
    tertiaryContainer = FollowUpSurfaceLight,
    onTertiaryContainer = FollowUpAccentLight,
    error = StaleAccentLight,
    onError = OnBrandBlue,
    errorContainer = StaleSurfaceLight,
    onErrorContainer = StaleAccentLight,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightPillBg,
    onSurfaceVariant = LightTextSecondary,
    outlineVariant = LightBorder
)

private val PrototypeDarkColors = darkColorScheme(
    primary = BrandBlueDark,
    onPrimary = OnBrandBlue,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = Color(0xFF2E1065),
    onSecondaryContainer = Color(0xFFEDE9FE),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF422006),
    onTertiaryContainer = Color(0xFFFEF08A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFECACA),
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkPillBg,
    onSurfaceVariant = DarkTextSecondary,
    outlineVariant = DarkBorder
)

@Composable
fun JobTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) PrototypeDarkColors else PrototypeLightColors
    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}