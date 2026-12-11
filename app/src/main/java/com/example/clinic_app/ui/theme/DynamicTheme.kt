package com.example.clinic_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun DynamicDentalTheme(
    primaryHex: String? = "#0D9488",
    secondaryHex: String? = "#0284C7",
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val primaryColor = parseHexColor(primaryHex, DefaultPrimaryTeal)
    val secondaryColor = parseHexColor(secondaryHex, DefaultSecondaryCyan)

    val lightColors = lightColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = DefaultBackgroundSlate,
        surface = DefaultSurfaceWhite,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color(0xFF0F172A),
        onSurface = Color(0xFF0F172A)
    )

    val darkColors = darkColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = Color(0xFF0F172A),
        surface = Color(0xFF1E293B),
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    )

    val colorScheme = if (darkTheme) darkColors else lightColors

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
