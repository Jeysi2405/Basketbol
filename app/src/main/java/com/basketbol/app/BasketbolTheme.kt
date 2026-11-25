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
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum"
    )
)

private val BasketbolShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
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