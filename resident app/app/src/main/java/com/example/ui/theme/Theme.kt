package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LinearBlueAccent,
    secondary = LinearTextSecondary,
    tertiary = Color(0xFF27AE60),
    background = LinearDarkBg,
    surface = LinearDarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = LinearTextPrimary,
    onSurface = LinearTextPrimary,
    surfaceVariant = Color(0xFF1E1E24)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark-mode by default for premium SaaS look
    dynamicColor: Boolean = false, // Keep colors customized and deterministic
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
