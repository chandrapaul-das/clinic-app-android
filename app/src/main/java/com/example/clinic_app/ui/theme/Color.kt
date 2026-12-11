package com.example.clinic_app.ui.theme

import androidx.compose.ui.graphics.Color

// CRED / GPay Premium Dark Slate & Neon Emerald Colors
val DarkBackground = Color(0xFF0B0F17)
val DarkSurfaceCard = Color(0xFF1E293B)
val DarkSurfaceVariant = Color(0xFF334155)

val NeonEmerald = Color(0xFF10B981)
val NeonCyan = Color(0xFF06B6D4)
val NeonPurple = Color(0xFF8B5CF6)
val NeonAmber = Color(0xFFF59E0B)
val NeonRed = Color(0xFFEF4444)

val TextWhite = Color(0xFFF8FAFC)
val TextGray = Color(0xFF94A3B8)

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
