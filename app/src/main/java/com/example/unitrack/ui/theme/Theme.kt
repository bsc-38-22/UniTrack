package com.example.unitrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4F7CFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4F7CFF).copy(alpha = 0.2f),
    onPrimaryContainer = Color(0xFFF1F5F9),

    secondary = Color(0xFF22D3A5),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF22D3A5).copy(alpha = 0.15f),
    onSecondaryContainer = Color(0xFFF1F5F9),

    tertiary = Color(0xFFFFB020),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFFFFB020).copy(alpha = 0.15f),
    onTertiaryContainer = Color(0xFFF1F5F9),

    error = Color(0xFFFF5C7A),
    onError = Color.White,
    errorContainer = Color(0xFFFF5C7A).copy(alpha = 0.2f),
    onErrorContainer = Color(0xFFF1F5F9),

    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF1F5F9),

    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF1F5F9),

    surfaceVariant = Color(0xFF273449),
    onSurfaceVariant = Color(0xFF94A3B8),

    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3B63E6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B63E6).copy(alpha = 0.15f),
    onPrimaryContainer = Color(0xFF0F172A),

    secondary = Color(0xFF0FA882),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0FA882).copy(alpha = 0.15f),
    onSecondaryContainer = Color(0xFF0F172A),

    tertiary = Color(0xFFE69500),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE69500).copy(alpha = 0.15f),
    onTertiaryContainer = Color(0xFF0F172A),

    error = Color(0xFFE5365A),
    onError = Color.White,
    errorContainer = Color(0xFFE5365A).copy(alpha = 0.15f),
    onErrorContainer = Color(0xFF0F172A),

    background = Color(0xFFF5F7FB),
    onBackground = Color(0xFF0F172A),

    surface = Color.White,
    onSurface = Color(0xFF0F172A),

    surfaceVariant = Color(0xFFEAEFF8),
    onSurfaceVariant = Color(0xFF64748B),

    outline = Color(0xFFD5DCE8),
    outlineVariant = Color(0xFFD5DCE8)
)

@Composable
fun UniTrackTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
