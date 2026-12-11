package com.example.clinic_app.ui.theme

import androidx.compose.ui.graphics.Color

// lync Signature Color Palette
val ElectricCobalt = Color(0xFF2563EB)  // Primary Brand: Buttons, active items, links
val DeepCobalt = Color(0xFF1D4ED8)      // Primary Hover / Pressed State
val CyanPulse = Color(0xFF06B6D4)       // Secondary Accent: Toggles, focus rings, progress
val SolarAmber = Color(0xFFF59E0B)      // Warm Highlight: AI insights, badges, highlights
val WarmCream = Color(0xFFFEF3C7)       // Soft Amber Tint: Background behind amber badges/banners

val LyncBackgroundLight = Color(0xFFF8FAFC)
val LyncSurfaceWhite = Color(0xFFFFFFFF)
val LyncTextDark = Color(0xFF0F172A)
val LyncTextMuted = Color(0xFF64748B)

val LyncBackgroundDark = Color(0xFF0B0F17)
val LyncSurfaceDarkCard = Color(0xFF1E293B)
val LyncBorderDark = Color(0xFF334155)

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
