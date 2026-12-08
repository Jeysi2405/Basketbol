package com.basketbol.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolMotion
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardScreen(
    events: List<NbaEvent>,
    isLoading: Boolean,
    isRefreshing: Boolean = false,
    statusMessage: String? = null,
    favoriteTeamId: String = "",
    userProfile: UserProfile? = null,
    onOpenProfile: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onGameClick: (NbaEvent) -> Unit
) {
    val todayKey = remember { todayPhDayKey() }
    var selectedDayKey by remember { mutableStateOf(todayKey) }

    val calendarDays = remember(events, todayKey) {
        buildCalendarDays(events)
    }
    val todayIndex = remember(calendarDays) {
        calendarDays.indexOfFirst { it.isToday }.coerceAtLeast(0)
    }
    val calendarListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (todayIndex - 2).coerceAtLeast(0)
    )
    val coroutineScope = rememberCoroutineScope()

    val lastGameLeaderIndex = remember(events) {
        buildLastGameLeaderIndex(events)
    }

    val selectedDay = remember(calendarDays, selectedDayKey) {
        calendarDays.find { it.dayKey == selectedDayKey } ?: calendarDays.getOrNull(todayIndex)
    }

    val eventsByDayKey = remember(events) {
        events.groupBy { formatPhDayKey(it.date) }
    }

    val dayEvents = remember(eventsByDayKey, selectedDayKey, favoriteTeamId) {
        val forDay = eventsByDayKey[selectedDayKey].orEmpty()
            .sortedWith(
                compareBy<NbaEvent>(
                    {
                        when (it.status?.type?.state) {
                            "in" -> 0
                            "pre" -> 1
                            else -> 2
                        }
                    },
                    { parseEspnIsoDateMillis(it.date) ?: Long.MAX_VALUE }
                )
            )
        if (favoriteTeamId.isEmpty()) {
            forDay
        } else {
            val (pinned, rest) = forDay.partition { event ->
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
            BasketbolTopBar(
                title = "Basketbol",
                actions = {
                    if (userProfile != null) {
                        Row(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(onClick = onOpenProfile)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (userProfile.favoriteTeamLogo.isNotEmpty()) {
                                AsyncImage(
                                    model = userProfile.favoriteTeamLogo,
                                    contentDescription = userProfile.favoriteTeamName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = userProfile.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        IconButton(onClick = onOpenProfile) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Profile"
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Calendar Day Strip
            LazyRow(
                state = calendarListState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(calendarDays, key = { it.dayKey }, contentType = { "day_pill" }) { day ->
                    val isSelected = day.dayKey == selectedDayKey
                    val pillShape = RoundedCornerShape(16.dp)
                    val bgColor by animateColorAsState(
                        targetValue = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            day.isToday -> MaterialTheme.colorScheme.surfaceVariant
                            else -> MaterialTheme.colorScheme.surface
                        },
                        animationSpec = tween(
                            durationMillis = BasketbolMotion.DURATION_MICRO,
                            easing = BasketbolMotion.StandardEmphasized
                        ),
                        label = "day_pill_bg"
                    )
                    Column(
                        modifier = Modifier
                            .width(56.dp)
                            .clip(pillShape)
                            .background(bgColor)
                            .border(
                                width = if (day.isToday && !isSelected) 1.dp else 0.dp,
                                color = if (day.isToday && !isSelected) {
                                    MaterialTheme.colorScheme.outline
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                shape = pillShape
                            )
                            .clickable { selectedDayKey = day.dayKey }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = day.weekdayShort,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(
                            text = day.dayNumber,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            }
                        )
                    }
                }
            }

            // Selected Date Banner (Today/Day on left, Date on right, no divider, no dot)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedDay?.primaryLabel ?: "GAMES",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!selectedDay?.dateLabel.isNullOrEmpty()) {
                    Text(
                        text = selectedDay?.dateLabel.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        isLoading && events.isEmpty() -> {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp
                            )
                        }
                        dayEvents.isEmpty() -> {
                            val isEmptyAll = events.isEmpty()
                            val emptyText = if (isEmptyAll && statusMessage != null) {
                                statusMessage
                            } else {
                                "No games scheduled for this day"
                            }

                            StateMessage(
                                message = emptyText,
                                actionLabel = when {
                                    isEmptyAll -> "Retry"
                                    else -> null
                                },
                                onAction = when {
                                    isEmptyAll -> onRefresh
                                    else -> null
                                },
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        else -> {
                            val navBottomPadding = LocalFloatingNavBarBottomPadding.current
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 8.dp, bottom = navBottomPadding + 56.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(
                                    dayEvents,
                                    key = { _, item -> item.id },
                                    contentType = { _, _ -> "game_card" }
                                ) { _, event ->
                                    ScoreboardRow(
                                        event = event,
                                        favoriteTeamId = favoriteTeamId,
                                        lastGameLeaderIndex = lastGameLeaderIndex,
                                        onClick = { onGameClick(event) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Today pill button at bottom-center above the floating glass nav bar
                val todayBottomPadding = LocalFloatingNavBarBottomPadding.current + 6.dp
                androidx.compose.animation.AnimatedVisibility(
                    visible = selectedDayKey != todayKey,
                    enter = fadeIn(
                        tween(BasketbolMotion.DURATION_ENTER, easing = BasketbolMotion.EmphasizedDecelerate)
                    ) + slideInVertically(
                        tween(BasketbolMotion.DURATION_ENTER, easing = BasketbolMotion.EmphasizedDecelerate)
                    ) { it / 2 },
                    exit = fadeOut(
                        tween(BasketbolMotion.DURATION_EXIT, easing = BasketbolMotion.EmphasizedAccelerate)
                    ) + slideOutVertically(
                        tween(BasketbolMotion.DURATION_EXIT, easing = BasketbolMotion.EmphasizedAccelerate)
                    ) { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = todayBottomPadding)
                ) {
                    ElevatedButton(
                        onClick = {
                            selectedDayKey = todayKey
                            coroutineScope.launch {
                                calendarListState.animateScrollToItem((todayIndex - 2).coerceAtLeast(0))
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 4.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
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
        quarter.isNotEmpty() && clock.isNotEmpty() -> "$quarter $clock"
        quarter.isNotEmpty() -> quarter
        clock.isNotEmpty() -> clock
        else -> detail
    }
}

@Composable
private fun ScoreboardRow(
    event: NbaEvent,
    favoriteTeamId: String,
    lastGameLeaderIndex: Map<String, List<CompletedGameLeader>>,
    onClick: () -> Unit
) {
    val competition = event.competitions.firstOrNull()
    val competitors = competition?.competitors.orEmpty()
    val awayTeam = competitors.find { it.homeAway == "away" }
    val homeTeam = competitors.find { it.homeAway == "home" }

    val state = event.status?.type?.state.orEmpty()
    val isLive = state == "in"
    val isFinal = state == "post"
    val hasScores = isLive || isFinal

    val awayScoreNum = awayTeam?.score?.toIntOrNull() ?: 0
    val homeScoreNum = homeTeam?.score?.toIntOrNull() ?: 0
    val awayLeading = hasScores && awayScoreNum > homeScoreNum
    val homeLeading = hasScores && homeScoreNum > awayScoreNum

    val scheduledTime = formatPhScheduleTime(event.date)
    val courtLabel = formatCourtLabel(competition, homeTeam)
    val awayPlayer = resolvePlayerToWatch(event, awayTeam, lastGameLeaderIndex)
    val homePlayer = resolvePlayerToWatch(event, homeTeam, lastGameLeaderIndex)

    val cardShape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Center-oriented team logos & matchup info (no corner placement, no score dashes)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamMatchupColumn(
                competitor = awayTeam,
                fallbackAbbr = "AWY",
                isFavorite = favoriteTeamId.isNotEmpty() && awayTeam?.team?.id == favoriteTeamId,
                showScore = hasScores,
                isLeading = awayLeading,
                modifier = Modifier.weight(1f)
            )

            Column(
                modifier = Modifier
                    .widthIn(min = 104.dp, max = 140.dp)
                    .padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                when {
                    isLive -> {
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
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(
                            text = formatQuarterClock(event.status),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        if (scheduledTime.isNotEmpty()) {
                            Text(
                                text = scheduledTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    isFinal -> {
                        val finalLabel = event.status?.type?.shortDetail?.trim()?.uppercase()
                            ?.ifEmpty { "FINAL" } ?: "FINAL"
                        Text(
                            text = finalLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (scheduledTime.isNotEmpty()) {
                            Text(
                                text = scheduledTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    else -> {
                        val timeText = scheduledTime
                            .ifEmpty { event.status?.type?.shortDetail ?: "Scheduled" }
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                if (courtLabel.isNotEmpty()) {
                    Text(
                        text = courtLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            TeamMatchupColumn(
                competitor = homeTeam,
                fallbackAbbr = "HME",
                isFavorite = favoriteTeamId.isNotEmpty() && homeTeam?.team?.id == favoriteTeamId,
                showScore = hasScores,
                isLeading = homeLeading,
                modifier = Modifier.weight(1f)
            )
        }

        // Best players from last game to watch out for
        if (awayPlayer != null || homePlayer != null) {
            Spacer(modifier = Modifier.height(12.dp))

            val headerText = when {
                isFinal -> "TOP PERFORMERS"
                awayPlayer?.isFromLastGame == true || homePlayer?.isFromLastGame == true ->
                    "PLAYERS TO WATCH (LAST GAME)"
                else -> "PLAYERS TO WATCH"
            }
            Text(
                text = headerText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (awayPlayer != null) {
                    PlayerWatchItem(
                        player = awayPlayer,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (homePlayer != null) {
                    PlayerWatchItem(
                        player = homePlayer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamMatchupColumn(
    competitor: Competitor?,
    fallbackAbbr: String,
    isFavorite: Boolean,
    showScore: Boolean,
    isLeading: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val logo = competitor?.team?.logo.orEmpty()
        if (logo.isNotEmpty()) {
            AsyncImage(
                model = logo,
                contentDescription = competitor?.team?.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = competitor?.team?.abbreviation?.ifEmpty {
                    competitor.team.displayName
                } ?: fallbackAbbr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Favorite team",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        val record = competitor?.records?.firstOrNull()?.summary.orEmpty()
        if (record.isNotEmpty()) {
            Text(
                text = record,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (showScore) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = competitor?.score ?: "0",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 28.sp,
                    lineHeight = 32.sp
                ),
                fontWeight = if (isLeading) FontWeight.Bold else FontWeight.Normal,
                color = if (isLeading) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun PlayerWatchItem(
    player: PlayerToWatch,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (player.headshot.isNotEmpty()) {
            AsyncImage(
                model = player.headshot,
                contentDescription = player.playerName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${player.teamAbbr} ${player.playerName}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (player.statLine.isNotEmpty()) {
                Text(
                    text = player.statLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
