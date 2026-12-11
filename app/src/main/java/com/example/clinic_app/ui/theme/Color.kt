package com.example.clinic_app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// maft.ai Signature Base Colors
val MaftLightYellow = Color(0xFFFFF7ED)
val MaftLightOrange = Color(0xFFFED7AA)
val MaftSoftPink = Color(0xFFFFE4E6)
val MaftElectricBlue = Color(0xFF38BDF8)

val MaftDarkGrey = Color(0xFF1E293B)
val MaftDeepSlate = Color(0xFF0F172A)
val MaftWhiteAccent = Color(0xFFFFFFFF)

// Default 4-Color Gradient
val Default4ColorGradient = listOf(
    MaftLightYellow,
    MaftLightOrange,
    MaftSoftPink,
    MaftElectricBlue
)

fun get4ColorGradientBrush(colorHexList: List<String>?): Brush {
    if (colorHexList.isNullOrEmpty() || colorHexList.size < 2) {
        return Brush.linearGradient(Default4ColorGradient)
    }
    val composeColors = colorHexList.map { parseHexColor(it, Color.White) }
    return Brush.linearGradient(composeColors)
}

fun parseHexColor(hexString: String?, defaultColor: Color): Color {
    if (hexString == null || hexString.trim().isEmpty()) return defaultColor
    return try {
        val cleanHex = hexString.removePrefix("#").trim()
        val colorInt = when (cleanHex.length) {
            6 -> "FF$cleanHex".toLong(16).toInt()
            8 -> cleanHex.toLong(16).toInt()
            else -> return defaultColor
        }
        Color(colorInt)
    } catch (e: Exception) {
        defaultColor
    }
}
