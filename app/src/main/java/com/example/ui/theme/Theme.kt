package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KarmaColorScheme = darkColorScheme(
    primary = KarmaGold,
    onPrimary = Color(0xFF1B1200),
    secondary = KarmaViolet,
    onSecondary = Color(0xFF1A0033),
    tertiary = KarmaEmerald,
    onTertiary = Color(0xFF002112),
    background = KarmaMidnight,
    onBackground = KarmaTextPrimary,
    surface = KarmaDeepPurple,
    onSurface = KarmaTextPrimary,
    surfaceVariant = KarmaSurface,
    onSurfaceVariant = KarmaTextMuted,
    error = KarmaCrimson,
    onError = Color.White,
    outline = KarmaCardBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KarmaColorScheme,
        typography = Typography,
        content = content
    )
}
