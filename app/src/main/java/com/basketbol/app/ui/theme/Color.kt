package com.basketbol.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Light palette — WCAG AA+ contrast on white & surface backgrounds
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFF6F6F8)
val LightSurfaceVariant = Color(0xFFECECF0)
val LightInk = Color(0xFF111114)
val LightMuted = Color(0xFF52525B)
val LightOutline = Color(0xFFD4D4DC)
val LightDivider = Color(0xFFEAEAF0)
val LightLiveRed = Color(0xFFC81E1E)

// Dark palette — WCAG AA+ contrast on dark canvas & cards
val DarkBackground = Color(0xFF0A0A0C)
val DarkSurface = Color(0xFF141417)
val DarkSurfaceVariant = Color(0xFF202025)
val DarkInk = Color(0xFFF4F4F6)
val DarkMuted = Color(0xFFA1A1AA)
val DarkOutline = Color(0xFF2E2E34)
val DarkDivider = Color(0xFF1E1E24)
val DarkLiveRed = Color(0xFFF87171)

// Accessible semantic status colors
val StatusPositiveLight = Color(0xFF15803D)
val StatusPositiveDark = Color(0xFF4ADE80)
val StatusWarningLight = Color(0xFFB45309)
val StatusWarningDark = Color(0xFFFBBF24)
val StatusNegativeLight = Color(0xFFB91C1C)
val StatusNegativeDark = Color(0xFFF87171)

@Composable
fun statusPositiveColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) StatusPositiveDark else StatusPositiveLight

@Composable
fun statusWarningColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) StatusWarningDark else StatusWarningLight

@Composable
fun statusNegativeColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) StatusNegativeDark else StatusNegativeLight
