package com.basketbol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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
    extraSmall = BasketbolRadii.smallShape,
    small = BasketbolRadii.smallShape,
    medium = BasketbolRadii.mediumShape,
    large = BasketbolRadii.largeShape,
    extraLarge = BasketbolRadii.largeShape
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
