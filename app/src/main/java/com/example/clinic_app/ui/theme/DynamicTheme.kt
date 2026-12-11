package com.example.clinic_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun DynamicDentalTheme(
    primaryHex: String? = "#38BDF8",
    secondaryHex: String? = "#FED7AA",
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val primaryColor = parseHexColor(primaryHex, MaftElectricBlue)
    val secondaryColor = parseHexColor(secondaryHex, MaftLightOrange)

    val lightColors = lightColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = MaftLightYellow,
        surface = MaftWhiteAccent,
        surfaceVariant = Color(0xFFF1F5F9),
        onPrimary = Color.Black,
        onSecondary = Color.Black,
        onBackground = MaftDarkGrey,
        onSurface = MaftDarkGrey,
        onSurfaceVariant = Color(0xFF64748B)
    )

    val darkColors = darkColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = MaftDeepSlate,
        surface = MaftDarkGrey,
        surfaceVariant = Color(0xFF334155),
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
