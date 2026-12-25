package com.basketbol.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.basketbol.app.ui.theme.BasketbolRadii
import com.basketbol.app.ui.theme.BasketbolSpacing
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Bottom clearance required so scrollable tab content can scroll completely above the
 * floating pill navigation bar.
 */
val LocalFloatingNavBarBottomPadding = compositionLocalOf<Dp> { 0.dp }

data class FloatingNavItem<T>(
    val id: T,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val hasBadge: Boolean = false
)

/**
 * Solid pill-shaped floating navigation bar with a high-contrast sliding active capsule
 * and support for both tap and horizontal drag-to-scrub selection.
 */
@Composable
fun <T> FloatingPillNavBar(
    items: List<FloatingNavItem<T>>,
    selectedItem: T,
    onSelect: (T) -> Unit,
    isDark: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val selectedIndex = items.indexOfFirst { it.id == selectedItem }.coerceAtLeast(0)
    val latestItems by rememberUpdatedState(items)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestSelectedIndex by rememberUpdatedState(selectedIndex)

    val indicatorIndex = remember { Animatable(selectedIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticIndex by remember { mutableIntStateOf(selectedIndex) }
    var trackSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(selectedIndex) {
        if (!isDragging) {
            lastHapticIndex = selectedIndex
            indicatorIndex.animateTo(
                targetValue = selectedIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = 380f
                )
            )
        }
    }

    val barShape = BasketbolRadii.largeShape
    val activeIndicatorShape = BasketbolRadii.mediumShape
    val containerColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outline
    val activePillColor = MaterialTheme.colorScheme.primary
    val activeContentColor = MaterialTheme.colorScheme.onPrimary
    val inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.md),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = if (isDark) 12.dp else 8.dp,
                    shape = barShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.12f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.16f)
                )
                .clip(barShape)
                .background(containerColor)
                .border(1.dp, borderColor, barShape)
                .padding(BasketbolSpacing.xs)
                .onSizeChanged { trackSize = it }
                .pointerInput(items.size) {
                    val count = items.size
                    if (count == 0) return@pointerInput

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val slotWidth = width / count
                        val downIndex = (down.position.x / slotWidth)
                            .toInt()
                            .coerceIn(0, count - 1)

                        var dragged = false
                        var latestIndex = downIndex
                        val startPos = down.position
                        val dragSlop = viewConfiguration.touchSlop * 0.55f

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }

                            val pos = change.position
                            if (!dragged && abs(pos.x - startPos.x) > dragSlop) {
                                dragged = true
                                isDragging = true
                            }

                            if (dragged) {
                                change.consume()
                                val continuousIndex = ((pos.x - slotWidth * 0.5f) / slotWidth)
                                    .coerceIn(0f, (count - 1).toFloat())
                                val hoveredIndex = continuousIndex
                                    .roundToInt()
                                    .coerceIn(0, count - 1)

                                if (hoveredIndex != lastHapticIndex) {
                                    lastHapticIndex = hoveredIndex
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                latestIndex = hoveredIndex

                                scope.launch {
                                    indicatorIndex.snapTo(continuousIndex)
                                }
                            }
                        }

                        isDragging = false

                        val targetIdx = if (dragged) latestIndex else downIndex
                        val chosen = latestItems.getOrNull(targetIdx)
                        if (chosen != null) {
                            if (targetIdx != latestSelectedIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                latestOnSelect(chosen.id)
                            }
                            scope.launch {
                                indicatorIndex.animateTo(
                                    targetValue = targetIdx.toFloat(),
                                    animationSpec = spring(
                                        dampingRatio = 0.82f,
                                        stiffness = 380f
                                    )
                                )
                            }
                        }
                    }
                }
        ) {
            val count = items.size
            val slotWidthPx = if (count > 0) trackSize.width.toFloat() / count else 0f
            val trackHeightPx = trackSize.height.toFloat()

            if (slotWidthPx > 1f && trackHeightPx > 1f) {
                val pillWidthDp = with(density) { slotWidthPx.toDp() }
                val pillHeightDp = with(density) { trackHeightPx.toDp() }
                val offsetXPx = (slotWidthPx * indicatorIndex.value).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetXPx, 0) }
                        .width(pillWidthDp)
                        .height(pillHeightDp)
                        .clip(activeIndicatorShape)
                        .background(activePillColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val distanceFromIndicator = abs(indicatorIndex.value - index.toFloat())
                    val activeFraction = (1f - distanceFromIndicator).coerceIn(0f, 1f)
                    val isSelected = index == selectedIndex
                    val itemColor = lerp(
                        inactiveContentColor,
                        activeContentColor,
                        activeFraction
                    )

                    val itemIcon = if (activeFraction > 0.5f) item.selectedIcon else item.icon

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = item.label
                                onClick {
                                    if (index != selectedIndex) {
                                        latestOnSelect(item.id)
                                    }
                                    true
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (item.hasBadge) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(7.dp)
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = itemIcon,
                                    contentDescription = null,
                                    tint = itemColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = itemIcon,
                                contentDescription = null,
                                tint = itemColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (activeFraction > 0.5f) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            color = itemColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = BasketbolSpacing.xs / 2)
                        )
                    }
                }
            }
        }
    }
}
