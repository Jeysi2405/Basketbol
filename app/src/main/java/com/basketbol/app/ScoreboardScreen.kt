package com.basketbol.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

enum class GameFilter(val baseLabel: String) {
    ALL("All"),
    LIVE("Live"),
    FINAL("Final")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardScreen(
    events: List<NbaEvent>,
    isLoading: Boolean,
    statusMessage: String? = null,
    onRefresh: () -> Unit = {},
    onGameClick: (NbaEvent) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(GameFilter.ALL) }

    val liveCount = remember(events) {
        events.count { it.status?.type?.state == "in" }
    }

    val filteredEvents = remember(events, selectedFilter) {
        when (selectedFilter) {
            GameFilter.ALL -> events
            GameFilter.LIVE -> events.filter { it.status?.type?.state == "in" }
            GameFilter.FINAL -> events.filter { it.status?.type?.state == "post" }
        }
    }

    var isRefreshPressed by remember { mutableStateOf(false) }
    val refreshScale by animateFloatAsState(
        targetValue = if (isRefreshPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "refresh_press_scale"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Text(
                        text = "Basketbol",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                actions = {
                    Text(
                        text = "Refresh",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .graphicsLayer {
                                scaleX = refreshScale
                                scaleY = refreshScale
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isRefreshPressed = true
                                        val released = tryAwaitRelease()
                                        isRefreshPressed = false
                                        if (released) {
                                            onRefresh()
                                        }
                                    }
                                )
                            }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GameFilter.entries.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                        label = "filter_label_color"
                    )

                    val filterText = if (filter == GameFilter.LIVE && liveCount > 0) {
                        "${filter.baseLabel} ($liveCount)"
                    } else {
                        filter.baseLabel
                    }

                    Text(
                        text = filterText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = labelColor,
                        modifier = Modifier
                            .clickable { selectedFilter = filter }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (isLoading && events.isEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (filteredEvents.isEmpty()) {
                    val emptyText = if (events.isEmpty() && statusMessage != null) {
                        statusMessage
                    } else {
                        "No ${selectedFilter.baseLabel.lowercase()} games"
                    }
                    Text(
                        text = emptyText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredEvents, key = { it.id }) { event ->
                            GameScoreCard(
                                event = event,
                                onClick = { onGameClick(event) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameScoreCard(
    event: NbaEvent,
    onClick: () -> Unit
) {
    val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
    val awayTeam = competitors.find { it.homeAway == "away" }
    val homeTeam = competitors.find { it.homeAway == "home" }

    val state = event.status?.type?.state.orEmpty()
    val statusText = event.status?.type?.shortDetail ?: "Scheduled"
    val isLive = state == "in"
    val hasScores = state == "in" || state == "post"
    val statusLabel = if (isLive) "Live · $statusText" else statusText

    val awayScoreNum = awayTeam?.score?.toIntOrNull() ?: 0
    val homeScoreNum = homeTeam?.score?.toIntOrNull() ?: 0

    val awayLeading = hasScores && awayScoreNum > homeScoreNum
    val homeLeading = hasScores && homeScoreNum > awayScoreNum

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "card_press_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(event.id) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        val released = tryAwaitRelease()
                        isPressed = false
                        if (released) {
                            onClick()
                        }
                    }
                )
            },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = if (isLive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            TeamScoreRow(
                teamName = awayTeam?.team?.displayName ?: "Away",
                metaText = buildTeamMeta(
                    abbreviation = awayTeam?.team?.abbreviation.orEmpty(),
                    record = awayTeam?.records?.firstOrNull()?.summary.orEmpty(),
                    sideLabel = "Away"
                ),
                logoUrl = awayTeam?.team?.logo.orEmpty(),
                score = awayTeam?.score ?: "0",
                isLeading = awayLeading
            )

            Spacer(modifier = Modifier.height(10.dp))

            TeamScoreRow(
                teamName = homeTeam?.team?.displayName ?: "Home",
                metaText = buildTeamMeta(
                    abbreviation = homeTeam?.team?.abbreviation.orEmpty(),
                    record = homeTeam?.records?.firstOrNull()?.summary.orEmpty(),
                    sideLabel = "Home"
                ),
                logoUrl = homeTeam?.team?.logo.orEmpty(),
                score = homeTeam?.score ?: "0",
                isLeading = homeLeading
            )
        }
    }
}

private fun buildTeamMeta(
    abbreviation: String,
    record: String,
    sideLabel: String
): String {
    return listOf(abbreviation, record, sideLabel)
        .filter { it.isNotEmpty() }
        .joinToString(" · ")
}

@Composable
fun TeamScoreRow(
    teamName: String,
    metaText: String,
    logoUrl: String,
    score: String,
    isLeading: Boolean
) {
    var highlighted by remember { mutableStateOf(false) }
    var previousScore by remember { mutableStateOf(score) }

    LaunchedEffect(score) {
        if (score != previousScore) {
            previousScore = score
            highlighted = true
            delay(150L)
            highlighted = false
        }
    }

    val targetScoreColor = when {
        highlighted -> MaterialTheme.colorScheme.primary
        isLeading -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val scoreColor by animateColorAsState(
        targetValue = targetScoreColor,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "score_update_color"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (logoUrl.isNotEmpty()) {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = teamName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column {
                Text(
                    text = teamName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isLeading) FontWeight.Medium else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (metaText.isNotEmpty()) {
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Text(
            text = score,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = if (isLeading) FontWeight.Medium else FontWeight.Normal,
            color = scoreColor
        )
    }
}