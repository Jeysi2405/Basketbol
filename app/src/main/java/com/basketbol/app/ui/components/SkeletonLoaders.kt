package com.basketbol.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.basketbol.app.ui.theme.BasketbolRadii
import com.basketbol.app.ui.theme.BasketbolSpacing

@Composable
fun rememberSkeletonBrush(): Brush {
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skeleton_offset"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translate - 320f, 0f),
        end = Offset(translate, 220f)
    )
}

@Composable
fun SkeletonBox(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: Shape = BasketbolRadii.smallShape
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun GamesListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 5
) {
    val brush = rememberSkeletonBrush()
    val cardShape = BasketbolRadii.largeShape
    val navBottomPadding = LocalFloatingNavBarBottomPadding.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(top = BasketbolSpacing.sm, bottom = navBottomPadding + BasketbolSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.lg)
    ) {
        items(count) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeletonBox(brush, Modifier.width(74.dp).height(14.dp), CircleShape)
                    SkeletonBox(brush, Modifier.width(104.dp).height(12.dp), CircleShape)
                }
                repeat(2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkeletonBox(brush, Modifier.size(30.dp), CircleShape)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SkeletonBox(brush, Modifier.fillMaxWidth(0.55f).height(14.dp))
                            SkeletonBox(brush, Modifier.width(42.dp).height(10.dp))
                        }
                        SkeletonBox(brush, Modifier.width(34.dp).height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun StandingsListSkeleton(
    modifier: Modifier = Modifier,
    rowCount: Int = 10
) {
    val brush = rememberSkeletonBrush()
    val cardShape = BasketbolRadii.largeShape
    val navBottomPadding = LocalFloatingNavBarBottomPadding.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(top = BasketbolSpacing.sm, bottom = navBottomPadding + BasketbolSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.lg)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeletonBox(brush, Modifier.width(110.dp).height(12.dp), CircleShape)
                }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                repeat(rowCount) { idx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkeletonBox(brush, Modifier.width(16.dp).height(12.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        SkeletonBox(brush, Modifier.size(24.dp), CircleShape)
                        Spacer(modifier = Modifier.width(10.dp))
                        SkeletonBox(brush, Modifier.weight(1f).height(13.dp))
                        Spacer(modifier = Modifier.width(18.dp))
                        SkeletonBox(brush, Modifier.width(38.dp).height(13.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        SkeletonBox(brush, Modifier.width(34.dp).height(11.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        SkeletonBox(brush, Modifier.width(24.dp).height(11.dp))
                    }
                    if (idx < rowCount - 1) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(start = 52.dp, end = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeamsGridSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 5
) {
    val brush = rememberSkeletonBrush()
    val cardShape = BasketbolRadii.largeShape
    val navBottomPadding = LocalFloatingNavBarBottomPadding.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(top = 12.dp, bottom = navBottomPadding + 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(2) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(cardShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                            .padding(horizontal = 12.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkeletonBox(brush, Modifier.size(44.dp), CircleShape)
                        SkeletonBox(brush, Modifier.width(78.dp).height(14.dp))
                        SkeletonBox(brush, Modifier.width(56.dp).height(11.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun RosterListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 7
) {
    val brush = rememberSkeletonBrush()
    val cardShape = BasketbolRadii.largeShape

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
    ) {
        repeat(count) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonBox(brush, Modifier.size(38.dp), CircleShape)
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SkeletonBox(brush, Modifier.fillMaxWidth(0.55f).height(14.dp))
                    SkeletonBox(brush, Modifier.width(64.dp).height(10.dp))
                }
                SkeletonBox(brush, Modifier.width(26.dp).height(12.dp))
            }
            if (idx < count - 1) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 64.dp, end = 14.dp)
                )
            }
        }
    }
}

@Composable
fun GameDetailSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberSkeletonBrush()
    val cardShape = BasketbolRadii.largeShape

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SkeletonBox(brush, Modifier.width(110.dp).height(12.dp), CircleShape)
            SkeletonBox(brush, Modifier.fillMaxWidth().height(10.dp), CircleShape)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SkeletonBox(brush, Modifier.width(80.dp).height(14.dp))
                SkeletonBox(brush, Modifier.width(80.dp).height(14.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
        ) {
            repeat(7) { idx ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SkeletonBox(brush, Modifier.fillMaxWidth(0.55f).height(13.dp))
                        SkeletonBox(brush, Modifier.width(44.dp).height(10.dp))
                    }
                    repeat(4) {
                        Spacer(modifier = Modifier.width(12.dp))
                        SkeletonBox(brush, Modifier.width(24.dp).height(13.dp))
                    }
                }
                if (idx < 6) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SeasonStatsSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberSkeletonBrush()
    val cardShape = BasketbolRadii.largeShape

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkeletonBox(brush, Modifier.width(120.dp).height(12.dp), CircleShape)
                repeat(2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(3) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                SkeletonBox(brush, Modifier.width(42.dp).height(10.dp))
                                SkeletonBox(brush, Modifier.width(54.dp).height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerProfileSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberSkeletonBrush()
    val cardShape = BasketbolRadii.largeShape

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SkeletonBox(brush, Modifier.size(72.dp), CircleShape)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SkeletonBox(brush, Modifier.fillMaxWidth(0.7f).height(18.dp))
                    SkeletonBox(brush, Modifier.fillMaxWidth(0.5f).height(13.dp))
                    SkeletonBox(brush, Modifier.fillMaxWidth(0.6f).height(11.dp))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(4) {
                    SkeletonBox(brush, Modifier.weight(1f).height(52.dp), BasketbolRadii.smallShape)
                }
            }
        }

        SkeletonBox(brush, Modifier.fillMaxWidth().height(40.dp), BasketbolRadii.mediumShape)

        repeat(2) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SkeletonBox(brush, Modifier.width(130.dp).height(12.dp), CircleShape)
                repeat(4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SkeletonBox(brush, Modifier.width(86.dp).height(13.dp))
                        SkeletonBox(brush, Modifier.width(48.dp).height(13.dp))
                        SkeletonBox(brush, Modifier.width(48.dp).height(13.dp))
                    }
                }
            }
        }
    }
}
