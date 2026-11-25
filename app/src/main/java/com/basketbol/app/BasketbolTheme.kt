package com.basketbol.app

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BasketbolDarkColors = darkColorScheme(
    primary = Color(0xFFFF6B35),           // Broadcast Court Orange
    onPrimary = Color(0xFF0A0C10),
    primaryContainer = Color(0xFF2B1810),
    onPrimaryContainer = Color(0xFFFFB499),
    secondary = Color(0xFF38BDF8),         // Broadcast Info Cyan
    onSecondary = Color(0xFF0A0C10),
    tertiary = Color(0xFF22C55E),          // Live Indicator Green
    background = Color(0xFF0A0C10),        // Deep Obsidian Canvas
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF12161F),           // Elevated Broadcast Card
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1A202C),    // Secondary Surface / Chip
    onSurfaceVariant = Color(0xFF94A3B8),  // Muted Slate Text
    outline = Color(0xFF262E3D),           // Crisp Hairline Divider
    error = Color(0xFFEF4444)
)

private val BasketbolTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    )
)

private val BasketbolShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun BasketbolDarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BasketbolDarkColors,
        typography = BasketbolTypography,
        shapes = BasketbolShapes,
        content = content
    )
}