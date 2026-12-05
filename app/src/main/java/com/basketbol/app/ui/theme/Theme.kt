package com.basketbol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BasketbolLightColors = lightColorScheme(
    primary = LightInk,
    onPrimary = LightBackground,
    secondary = LightMuted,
    onSecondary = LightBackground,
    tertiary = LightLiveRed,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightOutline,
    outlineVariant = LightDivider,
    error = LightLiveRed
)

private val BasketbolDarkColors = darkColorScheme(
    primary = DarkInk,
    onPrimary = DarkBackground,
    secondary = DarkMuted,
    onSecondary = DarkBackground,
    tertiary = DarkLiveRed,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    outlineVariant = DarkDivider,
    error = DarkLiveRed
)

private val BasketbolShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun BasketbolTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) BasketbolDarkColors else BasketbolLightColors,
        typography = BasketbolTypography,
        shapes = BasketbolShapes,
        content = content
    )
}
