package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val CinematicDarkColorScheme = darkColorScheme(
    primary = Color(0xFFEAB308),       // Amber Yellow primary
    secondary = Color(0xFF121212),     // Deep Charcoal Card
    tertiary = Color(0xFFF59E0B),      // Amber accent
    background = Color(0xFF050505),    // Sophisticated deep black cinema backdrop
    surface = Color(0xFF121212),       // Component deep charcoal grey
    onPrimary = Color(0xFF050505),     // Dark text on bright primary
    onSecondary = Color.White,
    onBackground = Color(0xFFF1F5F9),  // Slate 100 on dark background
    onSurface = Color(0xFFF1F5F9)
)

private val CinematicLightColorScheme = lightColorScheme(
    primary = Color(0xFFEAB308),
    secondary = Color(0xFF121212),
    tertiary = Color(0xFFF59E0B),
    background = Color(0xFF050505),
    surface = Color(0xFF121212),
    onPrimary = Color(0xFF050505),
    onSecondary = Color.White,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9)
)

@Composable
fun EsterahaTheme(
    darkTheme: Boolean = true, // Force Dark Theme for cinema-first feeling, but can toggle
    isArabic: Boolean = true, // Dynamic RTL coordinate
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CinematicDarkColorScheme else CinematicLightColorScheme
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
