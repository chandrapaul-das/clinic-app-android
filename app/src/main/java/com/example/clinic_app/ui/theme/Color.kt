package com.example.clinic_app.ui.theme

import androidx.compose.ui.graphics.Color

val DefaultPrimaryTeal = Color(0xFF0D9488)
val DefaultSecondaryCyan = Color(0xFF0284C7)
val DefaultBackgroundSlate = Color(0xFFF8FAFC)
val DefaultSurfaceWhite = Color(0xFFFFFFFF)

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
