package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CyberCyanPrimary,
    onPrimary = TacticalDarkBg,
    secondary = CyberPurpleSecondary,
    onSecondary = TextWhiteHigh,
    tertiary = AlarmAmberTertiary,
    onTertiary = TacticalDarkBg,
    error = CriticalCrimsonError,
    onError = TextWhiteHigh,
    background = TacticalDarkBg,
    onBackground = TextWhiteHigh,
    surface = TacticalDarkSurface,
    onSurface = TextWhiteHigh,
    surfaceVariant = TacticalDarkSurfaceVariant,
    onSurfaceVariant = TextMutedGray
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
