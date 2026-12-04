package com.basketbol.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.FilterTabRow
import com.basketbol.app.ui.components.StateMessage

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
    isRefreshing: Boolean = false,
    statusMessage: String? = null,
    favoriteTeamId: String = "",
    hideScores: Boolean = false,
    onRefresh: () -> Unit = {},
    onGameClick: (NbaEvent) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(GameFilter.ALL) }

    val liveCount = remember(events) {
        events.count { it.status?.type?.state == "in" }
    }

    val finalCount = remember(events) {
        events.count { it.status?.type?.state == "post" }
    }

    val filteredEvents = remember(events, selectedFilter, favoriteTeamId) {
        val base = when (selectedFilter) {
            GameFilter.ALL -> events
            GameFilter.LIVE -> events.filter { it.status?.type?.state == "in" }
            GameFilter.FINAL -> events.filter { it.status?.type?.state == "post" }
        }
        if (favoriteTeamId.isEmpty()) {
            base
        } else {
            val (pinned, rest) = base.partition { event ->
                event.competitions.firstOrNull()?.competitors
                    ?.any { it.team.id == favoriteTeamId } == true
            }
            pinned + rest
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(title = "Games")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            FilterTabRow(
                items = GameFilter.entries,
                selectedItem = selectedFilter,
                label = { filter ->
                    val count = when (filter) {
                        GameFilter.LIVE -> liveCount
                        GameFilter.FINAL -> finalCount
                        GameFilter.ALL -> 0
                    }
                    if (count > 0) "${filter.baseLabel} ($count)" else filter.baseLabel
                },
                onSelect = { selectedFilter = it }
            )

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading && events.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    filteredEvents.isEmpty() -> {
                        val isEmptyAll = events.isEmpty()
                        val emptyText = if (isEmptyAll && statusMessage != null) {
                            statusMessage
                        } else {
                            "No ${selectedFilter.baseLabel.lowercase()} games"
                        }

                        StateMessage(
                            message = emptyText,
                            icon = Icons.Outlined.SportsBasketball,
                            actionLabel = when {
                                isEmptyAll -> "Retry"
                                selectedFilter != GameFilter.ALL -> "Show all games"
                                else -> null
                            },
                            onAction = when {
                                isEmptyAll -> onRefresh
                                selectedFilter != GameFilter.ALL -> {
                                    { selectedFilter = GameFilter.ALL }
                                }
                                else -> null
                            },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredEvents, key = { it.id }) { event ->
                                ScoreboardTile(
                                    event = event,
                                    favoriteTeamId = favoriteTeamId,
                                    hideScores = hideScores,
                                    onClick = { onGameClick(event) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatQuarterClock(status: GameStatus?): String {
    if (status == null) return ""
    val detail = status.type.shortDetail.trim()
    if (detail.contains("Halftime", ignoreCase = true) ||
        detail.contains("End", ignoreCase = true)
    ) {
        return detail
    }
    val quarter = when {
        status.period in 1..4 -> "Q${status.period}"
        status.period == 5 -> "OT"
        status.period > 5 -> "${status.period - 4}OT"
        else -> ""
    }
    val clock = status.displayClock.trim()
    return when {
        quarter.isNotEmpty() && clock.isNotEmpty() -> "$quarter · $clock"
        quarter.isNotEmpty() -> quarter
        clock.isNotEmpty() -> clock
        else -> detail
    }
}

@Composable
private fun ScoreboardTile(
    event: NbaEvent,
    favoriteTeamId: String,
    hideScores: Boolean,
    onClick: () -> Unit
) {
    val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
    val awayTeam = competitors.find { it.homeAway == "away" }
    val homeTeam = competitors.find { it.homeAway == "home" }

    val state = event.status?.type?.state.orEmpty()
    val isLive = state == "in"
    val isFinal = state == "post"
    val hasScores = isLive || isFinal

    val awayScoreNum = awayTeam?.score?.toIntOrNull() ?: 0
    val homeScoreNum = homeTeam?.score?.toIntOrNull() ?: 0
    val awayLeading = !hideScores && hasScores && awayScoreNum > homeScoreNum
    val homeLeading = !hideScores && hasScores && homeScoreNum > awayScoreNum

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Top status bar: Quarter + Clock on left when live, LIVE/FINAL/time on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isLive) Arrangement.SpaceBetween else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLive) {
                Text(
                    text = formatQuarterClock(event.status),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = MaterialTheme.colorScheme.tertiary,
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            } else {
                val finalLabel = event.status?.type?.shortDetail?.trim()?.uppercase()?.ifEmpty { "FINAL" }
                    ?: "FINAL"
                Text(
                    text = if (isFinal) finalLabel else (event.status?.type?.shortDetail ?: "Scheduled"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Left vs Right Scoreboard
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScoreboardTeamColumn(
                teamName = awayTeam?.team?.displayName ?: "Away",
                record = awayTeam?.records?.firstOrNull()?.summary.orEmpty(),
                logoUrl = awayTeam?.team?.logo.orEmpty(),
                score = when {
                    !hasScores -> "–"
                    hideScores -> "—"
                    else -> awayTeam?.score ?: "0"
                },
                isLeading = awayLeading,
                isDimmedScore = !hasScores || hideScores,
                isFavorite = favoriteTeamId.isNotEmpty() && awayTeam?.team?.id == favoriteTeamId,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "@",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            ScoreboardTeamColumn(
                teamName = homeTeam?.team?.displayName ?: "Home",
                record = homeTeam?.records?.firstOrNull()?.summary.orEmpty(),
                logoUrl = homeTeam?.team?.logo.orEmpty(),
                score = when {
                    !hasScores -> "–"
                    hideScores -> "—"
                    else -> homeTeam?.score ?: "0"
                },
                isLeading = homeLeading,
                isDimmedScore = !hasScores || hideScores,
                isFavorite = favoriteTeamId.isNotEmpty() && homeTeam?.team?.id == favoriteTeamId,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ScoreboardTeamColumn(
    teamName: String,
    record: String,
    logoUrl: String,
    score: String,
    isLeading: Boolean,
    isDimmedScore: Boolean,
    isFavorite: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (logoUrl.isNotEmpty()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = teamName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = teamName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Favorite team",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        if (record.isNotEmpty()) {
            Text(
                text = record,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = score,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 36.sp,
                lineHeight = 40.sp
            ),
            fontWeight = if (isLeading) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isLeading && !isDimmedScore) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}
