package com.basketbol.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(filteredEvents, key = { it.id }) { event ->
                                GameRow(
                                    event = event,
                                    favoriteTeamId = favoriteTeamId,
                                    hideScores = hideScores,
                                    onClick = { onGameClick(event) }
                                )
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameRow(
    event: NbaEvent,
    favoriteTeamId: String,
    hideScores: Boolean,
    onClick: () -> Unit
) {
    val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
    val awayTeam = competitors.find { it.homeAway == "away" }
    val homeTeam = competitors.find { it.homeAway == "home" }

    val state = event.status?.type?.state.orEmpty()
    val statusText = event.status?.type?.shortDetail ?: "Scheduled"
    val isLive = state == "in"
    val hasScores = state == "in" || state == "post"

    val awayScoreNum = awayTeam?.score?.toIntOrNull() ?: 0
    val homeScoreNum = homeTeam?.score?.toIntOrNull() ?: 0
    val awayLeading = !hideScores && hasScores && awayScoreNum > homeScoreNum
    val homeLeading = !hideScores && hasScores && homeScoreNum > awayScoreNum

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isLive) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = CircleShape
                        )
                )
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isLive) FontWeight.Medium else FontWeight.Normal,
                color = if (isLive) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TeamScoreRow(
            teamName = awayTeam?.team?.displayName ?: "Away",
            record = awayTeam?.records?.firstOrNull()?.summary.orEmpty(),
            logoUrl = awayTeam?.team?.logo.orEmpty(),
            score = when {
                !hasScores -> ""
                hideScores -> "—"
                else -> awayTeam?.score ?: "0"
            },
            isLeading = awayLeading,
            isFavorite = favoriteTeamId.isNotEmpty() && awayTeam?.team?.id == favoriteTeamId,
            isHiddenScore = hideScores && hasScores
        )

        Spacer(modifier = Modifier.height(10.dp))

        TeamScoreRow(
            teamName = homeTeam?.team?.displayName ?: "Home",
            record = homeTeam?.records?.firstOrNull()?.summary.orEmpty(),
            logoUrl = homeTeam?.team?.logo.orEmpty(),
            score = when {
                !hasScores -> ""
                hideScores -> "—"
                else -> homeTeam?.score ?: "0"
            },
            isLeading = homeLeading,
            isFavorite = favoriteTeamId.isNotEmpty() && homeTeam?.team?.id == favoriteTeamId,
            isHiddenScore = hideScores && hasScores
        )
    }
}

@Composable
private fun TeamScoreRow(
    teamName: String,
    record: String,
    logoUrl: String,
    score: String,
    isLeading: Boolean,
    isFavorite: Boolean,
    isHiddenScore: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (logoUrl.isNotEmpty()) {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = teamName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = teamName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isLeading || isFavorite) FontWeight.Medium else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (score.isNotEmpty()) {
            Text(
                text = score,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (isLeading) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isLeading && !isHiddenScore) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
