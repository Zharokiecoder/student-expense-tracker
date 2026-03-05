package com.student.expensetracker.ui.theme

import androidx.compose.ui.graphics.Color

// Primary palette
val Purple80 = Color(0xFFA855F7)
val Purple60 = Color(0xFF7C3AED)
val Purple40 = Color(0xFF6D28D9)
val PurpleGrey80 = Color(0xFFCCC2DC)

// Background & Surface
val DarkBackground = Color(0xFF0D0B1E)
val DarkSurface = Color(0xFF1A1731)
val DarkSurfaceVariant = Color(0xFF252244)
val DarkCard = Color(0xFF1E1B33)

// Text
val TextWhite = Color(0xFFFFFFFF)
val TextGrey = Color(0xFF9E9BB0)
val TextLightGrey = Color(0xFFB8B5C8)

// Category colors
val CategoryFood = Color(0xFFFF9800)
val CategoryTransport = Color(0xFF4CAF50)
val CategorySchool = Color(0xFF2196F3)
val CategoryFun = Color(0xFFF44336)
val CategoryHealth = Color(0xFF00BCD4)

// Status colors
val SuccessGreen = Color(0xFF4CAF50)
val WarningYellow = Color(0xFFFFC107)
val ErrorRed = Color(0xFFF44336)

fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "food" -> CategoryFood
        "transport" -> CategoryTransport
        "school" -> CategorySchool
        "fun" -> CategoryFun
        "health" -> CategoryHealth
        else -> Purple60
    }
}

fun getCategoryEmoji(category: String): String {
    return when (category.lowercase()) {
        "food" -> "🍔"
        "transport" -> "🚌"
        "school" -> "📚"
        "fun" -> "🎮"
        "health" -> "💊"
        else -> "📦"
    }
}
