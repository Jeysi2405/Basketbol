package com.basketbol.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Standardized 4dp spacing scale used across all HoopLive screens and components.
 */
object BasketbolSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

/**
 * Consistent 3-tier corner radius scale with soft, modern rounded cards.
 */
object BasketbolRadii {
    val small = 10.dp
    val medium = 14.dp
    val large = 20.dp

    val smallShape = RoundedCornerShape(small)
    val mediumShape = RoundedCornerShape(medium)
    val largeShape = RoundedCornerShape(large)
}

/**
 * Layout constraints for consistent horizontal rhythm and comfortable prose line lengths.
 */
object BasketbolLayout {
    val screenHorizontal = BasketbolSpacing.lg
    val cardHorizontal = BasketbolSpacing.lg
    val cardVertical = BasketbolSpacing.lg
    val sectionGap = BasketbolSpacing.lg
    val itemGap = BasketbolSpacing.md
    val maxReadingWidth = 580.dp
    val maxContentWidth = 680.dp
}

/**
 * Monospace tabular text styles reserved strictly for numerical tables, game clocks,
 * scoreboard scores, and aligned stat columns.
 */
object BasketbolNumericStyles {
    val tableHeader = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum"
    )

    val tableCell = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    )

    val tableCellEmphasis = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    )

    val statValue = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum"
    )

    val scoreMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum"
    )

    val scoreLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        fontFeatureSettings = "tnum"
    )
}
