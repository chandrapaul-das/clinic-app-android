package com.example.clinic_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun DynamicDentalTheme(
    primaryHex: String? = null,
    secondaryHex: String? = null,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Fixed Lync Signature Palette (Per-tenant customization disabled for now)
    val primaryColor = ElectricCobalt
    val secondaryColor = CyanPulse

    val lightColors = lightColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = LyncBackgroundLight,
        surface = LyncSurfaceWhite,
        surfaceVariant = WarmCream,
        onPrimary = Color.White,
        onSecondary = Color.Black,
        onBackground = LyncTextDark,
        onSurface = LyncTextDark,
        onSurfaceVariant = SolarAmber
    )

    val darkColors = darkColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        background = LyncBackgroundDark,
        surface = LyncSurfaceDarkCard,
        surfaceVariant = LyncBorderDark,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White,
        onSurfaceVariant = SolarAmber
    )

    val colorScheme = if (darkTheme) darkColors else lightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LyncTypography,
        content = content
    )
}
