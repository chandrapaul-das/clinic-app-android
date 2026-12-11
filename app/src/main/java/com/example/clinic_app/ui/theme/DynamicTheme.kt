package com.example.clinic_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun DynamicDentalTheme(
    primaryHex: String? = "#10B981",
    secondaryHex: String? = "#06B6D4",
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val primaryColor = parseHexColor(primaryHex, NeonEmerald)
    val secondaryColor = parseHexColor(secondaryHex, NeonCyan)

    val darkColors = darkColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = DarkBackground,
        surface = DarkSurfaceCard,
        surfaceVariant = DarkSurfaceVariant,
        onPrimary = Color.Black,
        onSecondary = Color.Black,
        onBackground = TextWhite,
        onSurface = TextWhite,
        onSurfaceVariant = TextGray,
        error = NeonRed
    )

    val lightColors = lightColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = Color(0xFFF8FAFC),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE2E8F0),
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color(0xFF0F172A),
        onSurface = Color(0xFF0F172A),
        onSurfaceVariant = Color(0xFF64748B),
        error = NeonRed
    )

    val colorScheme = if (darkTheme) darkColors else lightColors

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
