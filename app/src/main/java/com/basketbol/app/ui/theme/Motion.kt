package com.basketbol.app.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntSize

/**
 * Material Design 3 motion tokens: snappy, calm-settling curves without bouncy overshoot.
 */
object BasketbolMotion {
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val StandardEmphasized = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    const val DURATION_MICRO = 150
    const val DURATION_ENTER = 180
    const val DURATION_EXIT = 130

    fun expandEnter(): EnterTransition =
        expandVertically(
            animationSpec = tween(
                durationMillis = DURATION_ENTER,
                easing = EmphasizedDecelerate
            )
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = DURATION_ENTER,
                easing = EmphasizedDecelerate
            )
        )

    fun collapseExit(): ExitTransition =
        shrinkVertically(
            animationSpec = tween(
                durationMillis = DURATION_EXIT,
                easing = EmphasizedAccelerate
            )
        ) + fadeOut(
            animationSpec = tween(
                durationMillis = DURATION_EXIT,
                easing = EmphasizedAccelerate
            )
        )

    fun screenTransition(): ContentTransform =
        (fadeIn(
            animationSpec = tween(
                durationMillis = DURATION_ENTER,
                easing = EmphasizedDecelerate
            )
        ) + slideInVertically(
            animationSpec = tween(
                durationMillis = DURATION_ENTER,
                easing = EmphasizedDecelerate
            ),
            initialOffsetY = { fullHeight -> (fullHeight * 0.02f).toInt().coerceAtMost(24) }
        )) togetherWith fadeOut(
            animationSpec = tween(
                durationMillis = DURATION_EXIT,
                easing = EmphasizedAccelerate
            )
        )
}
