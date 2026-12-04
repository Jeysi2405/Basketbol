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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolSelectBox
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.StateMessage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasketbolSelectBox(
                    items = GameFilter.entries,
                    selectedItem = selectedFilter,
                    label = { filter ->
                        val count = when (filter) {
                            GameFilter.ALL -> events.size
                            GameFilter.LIVE -> liveCount
                            GameFilter.FINAL -> finalCount
                        }
                        if (count > 0) "${filter.baseLabel} ($count)" else filter.baseLabel
                    },
                    onSelect = { selectedFilter = it }
                )

                Text(
                    text = "Next 30 days",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
                            contentPadding = PaddingValues(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(filteredEvents, key = { _, item -> item.id }) { index, event ->
                                val currentSection = gameSectionLabel(event, selectedFilter)
                                val previousSection = filteredEvents.getOrNull(index - 1)
                                    ?.let { gameSectionLabel(it, selectedFilter) }

                                if (currentSection.isNotEmpty() && currentSection != previousSection) {
                                    Text(
                                        text = currentSection,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(
                                            start = 20.dp,
                                            end = 20.dp,
                                            top = if (index == 0) 4.dp else 12.dp,
                                            bottom = 2.dp
                                        )
                                    )
                                }

                                ScoreboardRow(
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

private fun gameSectionLabel(event: NbaEvent, filter: GameFilter): String {
    if (filter == GameFilter.ALL && event.status?.type?.state == "in") {
        return "LIVE NOW"
    }
    return formatGameDateHeader(event.date)
}

private fun formatGameDateHeader(isoDate: String): String {
    val millis = parseEspnIsoDateMillis(isoDate) ?: return ""
    val eventCal = Calendar.getInstance().apply { timeInMillis = millis }
    val todayCal = Calendar.getInstance()
    val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

    fun Calendar.sameDayAs(other: Calendar): Boolean =
        get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
            get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

    return when {
        eventCal.sameDayAs(todayCal) -> "TODAY"
        eventCal.sameDayAs(tomorrowCal) -> "TOMORROW"
        else -> SimpleDateFormat("EEE, MMM d", Locale.US)
            .format(Date(millis))
            .uppercase(Locale.US)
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
private fun ScoreboardRow(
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
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top status line
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isLive) Arrangement.SpaceBetween else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLive) {
                Text(
                    text = formatQuarterClock(event.status),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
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
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Left (Away) vs Right (Home)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            // Left: Away
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val awayLogo = awayTeam?.team?.logo.orEmpty()
                    if (awayLogo.isNotEmpty()) {
                        AsyncImage(
                            model = awayLogo,
                            contentDescription = awayTeam?.team?.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = awayTeam?.team?.abbreviation?.ifEmpty {
                                    awayTeam.team.displayName
                                } ?: "AWY",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (favoriteTeamId.isNotEmpty() && awayTeam?.team?.id == favoriteTeamId) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Favorite team",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        val awayRecord = awayTeam?.records?.firstOrNull()?.summary.orEmpty()
                        if (awayRecord.isNotEmpty()) {
                            Text(
                                text = awayRecord,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when {
                        !hasScores -> "–"
                        hideScores -> "—"
                        else -> awayTeam?.score ?: "0"
                    },
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 32.sp,
                        lineHeight = 36.sp
                    ),
                    fontWeight = if (awayLeading) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (awayLeading) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            // Right: Home
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (favoriteTeamId.isNotEmpty() && homeTeam?.team?.id == favoriteTeamId) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Favorite team",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                            Text(
                                text = homeTeam?.team?.abbreviation?.ifEmpty {
                                    homeTeam.team.displayName
                                } ?: "HME",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        val homeRecord = homeTeam?.records?.firstOrNull()?.summary.orEmpty()
                        if (homeRecord.isNotEmpty()) {
                            Text(
                                text = homeRecord,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    val homeLogo = homeTeam?.team?.logo.orEmpty()
                    if (homeLogo.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(10.dp))
                        AsyncImage(
                            model = homeLogo,
                            contentDescription = homeTeam?.team?.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when {
                        !hasScores -> "–"
                        hideScores -> "—"
                        else -> homeTeam?.score ?: "0"
                    },
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 32.sp,
                        lineHeight = 36.sp
                    ),
                    fontWeight = if (homeLeading) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (homeLeading) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
