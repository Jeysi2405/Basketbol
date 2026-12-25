package com.basketbol.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.GamesListSkeleton
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolNumericStyles
import com.basketbol.app.ui.theme.BasketbolRadii
import com.basketbol.app.ui.theme.BasketbolSpacing
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

private enum class GameStatusFilter(val label: String) {
    ALL("All"),
    LIVE("Live"),
    UPCOMING("Upcoming"),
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
    favoriteTeamIds: Set<String> = emptySet(),
    userProfile: UserProfile? = null,
    timeZone: TimeZone = PH_TIME_ZONE,
    onOpenProfile: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onGameClick: (NbaEvent) -> Unit,
    onTeamClick: (TeamInfo) -> Unit = {}
) {
    val todayKey = remember(timeZone.id) { todayDayKey(timeZone = timeZone) }
    var selectedDayKey by remember(timeZone.id) { mutableStateOf(todayKey) }
    var selectedFilter by remember(selectedDayKey) { mutableStateOf(GameStatusFilter.ALL) }

    val calendarDays = remember(events, todayKey, timeZone.id) {
        buildCalendarDays(events, timeZone = timeZone)
    }
    val todayIndex = remember(calendarDays) {
        calendarDays.indexOfFirst { it.isToday }.coerceAtLeast(0)
    }
    val selectedDayIndex = remember(calendarDays, selectedDayKey, todayIndex) {
        calendarDays.indexOfFirst { it.dayKey == selectedDayKey }.takeIf { it >= 0 } ?: todayIndex
    }
    val calendarListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (todayIndex - 2).coerceAtLeast(0)
    )

    LaunchedEffect(selectedDayIndex) {
        if (calendarDays.isNotEmpty()) {
            calendarListState.animateScrollToItem((selectedDayIndex - 2).coerceAtLeast(0))
        }
    }

    val lastGameLeaderIndex = remember(events) {
        buildLastGameLeaderIndex(events)
    }

    val selectedDay = remember(calendarDays, selectedDayIndex) {
        calendarDays.getOrNull(selectedDayIndex)
    }

    val eventsByDayKey = remember(events, timeZone.id) {
        events.groupBy { formatDayKey(it.date, timeZone) }
    }

    val liveDayKeys = remember(eventsByDayKey) {
        eventsByDayKey.filterValues { list ->
            list.any { it.status?.type?.state == "in" }
        }.keys
    }

    val effectiveFavoriteIds = remember(favoriteTeamId, favoriteTeamIds) {
        buildSet {
            if (favoriteTeamId.isNotBlank()) add(favoriteTeamId)
            addAll(favoriteTeamIds)
        }
    }

    val dayEvents = remember(eventsByDayKey, selectedDayKey, effectiveFavoriteIds) {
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
        if (effectiveFavoriteIds.isEmpty()) {
            forDay
        } else {
            val (pinned, rest) = forDay.partition { event ->
                event.competitions.firstOrNull()?.competitors
                    ?.any { it.team.id in effectiveFavoriteIds } == true
            }
            pinned + rest
        }
    }

    val liveEvents = remember(dayEvents) { dayEvents.filter { it.status?.type?.state == "in" } }
    val upcomingEvents = remember(dayEvents) { dayEvents.filter { it.status?.type?.state == "pre" } }
    val finalEvents = remember(dayEvents) { dayEvents.filter { it.status?.type?.state == "post" } }

    val activeStateBuckets = remember(liveEvents.size, upcomingEvents.size, finalEvents.size) {
        listOf(liveEvents.isNotEmpty(), upcomingEvents.isNotEmpty(), finalEvents.isNotEmpty()).count { it }
    }

    val availableFilters = remember(liveEvents.size, upcomingEvents.size, finalEvents.size) {
        buildList {
            add(GameStatusFilter.ALL)
            if (liveEvents.isNotEmpty()) add(GameStatusFilter.LIVE)
            if (upcomingEvents.isNotEmpty()) add(GameStatusFilter.UPCOMING)
            if (finalEvents.isNotEmpty()) add(GameStatusFilter.FINAL)
        }
    }

    val safeFilter = if (selectedFilter in availableFilters) selectedFilter else GameStatusFilter.ALL

    val filteredEvents = remember(safeFilter, dayEvents, liveEvents, upcomingEvents, finalEvents) {
        when (safeFilter) {
            GameStatusFilter.ALL -> dayEvents
            GameStatusFilter.LIVE -> liveEvents
            GameStatusFilter.UPCOMING -> upcomingEvents
            GameStatusFilter.FINAL -> finalEvents
        }
    }

    val nearestGameDay = remember(calendarDays, selectedDayIndex, eventsByDayKey) {
        val candidates = calendarDays.withIndex().filter { (_, day) ->
            !eventsByDayKey[day.dayKey].isNullOrEmpty()
        }
        candidates
            .filter { it.index > selectedDayIndex }
            .minByOrNull { it.index - selectedDayIndex }
            ?.value
            ?: candidates
                .minByOrNull { abs(it.index - selectedDayIndex) }
                ?.value
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(
                title = "HoopLive",
                actions = {
                    IconButton(onClick = onOpenSearch) {
                        Icon(
                            imageVector = PhosphorIcons.MagnifyingGlass,
                            contentDescription = "Search players and teams",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (userProfile != null) {
                        Row(
                            modifier = Modifier
                                .padding(end = BasketbolSpacing.md)
                                .widthIn(max = 156.dp)
                                .clip(BasketbolRadii.mediumShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = BasketbolRadii.mediumShape
                                )
                                .clickable(onClick = onOpenProfile)
                                .padding(horizontal = BasketbolSpacing.sm, vertical = BasketbolSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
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
                                    imageVector = PhosphorIcons.User,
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
                                imageVector = PhosphorIcons.User,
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
            // Selected Day Header + Inline Today + Prev/Next Day Navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatReadableDayTitle(selectedDay?.primaryLabel ?: "Games"),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
                    ) {
                        val dateText = selectedDay?.dateLabel.orEmpty()
                        if (dateText.isNotEmpty()) {
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (dayEvents.isNotEmpty()) {
                            val countText = if (dayEvents.size == 1) "1 game" else "${dayEvents.size} games"
                            Text(
                                text = "× $countText",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (liveEvents.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                                )
                                Text(
                                    text = "${liveEvents.size} Live",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimatedVisibility(
                        visible = selectedDayKey != todayKey,
                        enter = fadeIn(tween(BasketbolMotion.DURATION_MICRO)),
                        exit = fadeOut(tween(BasketbolMotion.DURATION_MICRO))
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(BasketbolRadii.smallShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { selectedDayKey = todayKey }
                                .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.xs)
                        ) {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    DayStepButton(
                        icon = PhosphorIcons.CaretLeft,
                        contentDescription = "Previous day",
                        enabled = selectedDayIndex > 0,
                        onClick = {
                            calendarDays.getOrNull(selectedDayIndex - 1)?.let {
                                selectedDayKey = it.dayKey
                            }
                        }
                    )
                    DayStepButton(
                        icon = PhosphorIcons.CaretRight,
                        contentDescription = "Next day",
                        enabled = selectedDayIndex < calendarDays.lastIndex,
                        onClick = {
                            calendarDays.getOrNull(selectedDayIndex + 1)?.let {
                                selectedDayKey = it.dayKey
                            }
                        }
                    )
                }
            }

            // Minimal Calendar Day Strip with Game/Live Activity Dots
            LazyRow(
                state = calendarListState,
                contentPadding = PaddingValues(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
            ) {
                items(calendarDays, key = { it.dayKey }, contentType = { "day_pill" }) { day ->
                    val isSelected = day.dayKey == selectedDayKey
                    val hasGames = !eventsByDayKey[day.dayKey].isNullOrEmpty()
                    val hasLive = day.dayKey in liveDayKeys
                    val pillShape = BasketbolRadii.mediumShape

                    val bgColor by animateColorAsState(
                        targetValue = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            day.isToday -> MaterialTheme.colorScheme.surface
                            else -> Color.Transparent
                        },
                        animationSpec = tween(
                            durationMillis = BasketbolMotion.DURATION_MICRO,
                            easing = BasketbolMotion.StandardEmphasized
                        ),
                        label = "day_pill_bg"
                    )

                    Column(
                        modifier = Modifier
                            .width(52.dp)
                            .clip(pillShape)
                            .background(bgColor)
                            .border(
                                width = if (day.isToday && !isSelected) 1.dp else 0.dp,
                                color = if (day.isToday && !isSelected) {
                                    MaterialTheme.colorScheme.outline
                                } else {
                                    Color.Transparent
                                },
                                shape = pillShape
                            )
                            .clickable { selectedDayKey = day.dayKey }
                            .padding(vertical = BasketbolSpacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs / 2)
                    ) {
                        Text(
                            text = day.weekdayShort,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected || day.isToday) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                day.isToday -> MaterialTheme.colorScheme.onBackground
                                hasGames -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            },
                            maxLines = 1
                        )
                        Text(
                            text = day.dayNumber,
                            style = BasketbolNumericStyles.statValue,
                            fontWeight = if (isSelected || hasGames || day.isToday) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                hasGames || day.isToday -> MaterialTheme.colorScheme.onBackground
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            }
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        hasLive -> MaterialTheme.colorScheme.tertiary
                                        hasGames && isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                                        hasGames -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }

            // Contextual Quick Filter Bar (only when a day has multiple game states)
            if (activeStateBuckets >= 2) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableFilters, key = { it.name }) { filter ->
                        val isSelected = filter == safeFilter
                        val count = when (filter) {
                            GameStatusFilter.ALL -> dayEvents.size
                            GameStatusFilter.LIVE -> liveEvents.size
                            GameStatusFilter.UPCOMING -> upcomingEvents.size
                            GameStatusFilter.FINAL -> finalEvents.size
                        }
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            animationSpec = tween(
                                durationMillis = BasketbolMotion.DURATION_MICRO,
                                easing = BasketbolMotion.StandardEmphasized
                            ),
                            label = "game_filter_bg"
                        )
                        Row(
                            modifier = Modifier
                                .clip(BasketbolRadii.smallShape)
                                .background(chipBg)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = BasketbolRadii.smallShape
                                )
                                .clickable { selectedFilter = filter }
                                .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
                        ) {
                            if (filter == GameStatusFilter.LIVE) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.tertiary
                                            },
                                            shape = CircleShape
                                        )
                                )
                            }
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                }
                            )
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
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
                            GamesListSkeleton()
                        }
                        filteredEvents.isEmpty() -> {
                            val isEmptyAll = events.isEmpty()
                            val emptyText = when {
                                isEmptyAll && statusMessage != null -> statusMessage
                                selectedDay != null -> "No games scheduled for ${selectedDay.dateLabel}"
                                else -> "No games scheduled for this day"
                            }
                            val jumpTarget = if (!isEmptyAll) nearestGameDay else null

                            StateMessage(
                                message = emptyText,
                                icon = PhosphorIcons.Basketball,
                                actionLabel = when {
                                    isEmptyAll -> "Retry"
                                    jumpTarget != null -> "Go to ${jumpTarget.dateLabel}"
                                    selectedDayKey != todayKey -> "Back to Today"
                                    else -> null
                                },
                                onAction = when {
                                    isEmptyAll -> onRefresh
                                    jumpTarget != null -> {
                                        { selectedDayKey = jumpTarget.dayKey }
                                    }
                                    selectedDayKey != todayKey -> {
                                        { selectedDayKey = todayKey }
                                    }
                                    else -> null
                                },
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        else -> {
                            val navBottomPadding = LocalFloatingNavBarBottomPadding.current
                            val showSectionHeaders = safeFilter == GameStatusFilter.ALL && activeStateBuckets >= 2
                            val groupedSections = remember(filteredEvents, showSectionHeaders) {
                                if (!showSectionHeaders) {
                                    listOf<Pair<String?, List<NbaEvent>>>(null to filteredEvents)
                                } else {
                                    buildList<Pair<String?, List<NbaEvent>>> {
                                        val live = filteredEvents.filter { it.status?.type?.state == "in" }
                                        val upcoming = filteredEvents.filter { it.status?.type?.state == "pre" }
                                        val completed = filteredEvents.filter { it.status?.type?.state == "post" }
                                        if (live.isNotEmpty()) add("LIVE NOW" to live)
                                        if (upcoming.isNotEmpty()) add("UPCOMING" to upcoming)
                                        if (completed.isNotEmpty()) add("FINAL" to completed)
                                    }
                                }
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    top = 4.dp,
                                    bottom = navBottomPadding + 16.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                groupedSections.forEach { (sectionTitle, sectionEvents) ->
                                    if (sectionTitle != null) {
                                        item(key = "section_$sectionTitle", contentType = "section_header") {
                                            GameSectionLabel(
                                                title = sectionTitle,
                                                isLive = sectionTitle == "LIVE NOW"
                                            )
                                        }
                                    }
                                    items(
                                        items = sectionEvents,
                                        key = { it.id },
                                        contentType = { "game_card" }
                                    ) { event ->
                                        GameScoreCard(
                                            event = event,
                                            favoriteTeamId = favoriteTeamId,
                                            timeZone = timeZone,
                                            lastGameLeaderIndex = lastGameLeaderIndex,
                                            onClick = { onGameClick(event) },
                                            onTeamClick = onTeamClick
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatReadableDayTitle(raw: String): String {
    val lower = raw.lowercase(Locale.US)
    return lower.replaceFirstChar { it.titlecase(Locale.US) }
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
private fun DayStepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(BasketbolRadii.smallShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.smallShape)
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun GameSectionLabel(
    title: String,
    isLive: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = BasketbolSpacing.lg,
                end = BasketbolSpacing.lg,
                top = BasketbolSpacing.sm,
                bottom = BasketbolSpacing.xs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
    ) {
        if (isLive) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = if (isLive) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun GameScoreCard(
    event: NbaEvent,
    favoriteTeamId: String,
    timeZone: TimeZone,
    lastGameLeaderIndex: Map<String, List<CompletedGameLeader>>,
    onClick: () -> Unit,
    onTeamClick: (TeamInfo) -> Unit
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

    val isAwayFavorite = favoriteTeamId.isNotEmpty() && awayTeam?.team?.id == favoriteTeamId
    val isHomeFavorite = favoriteTeamId.isNotEmpty() && homeTeam?.team?.id == favoriteTeamId
    val hasFavorite = isAwayFavorite || isHomeFavorite

    val scheduledTime = formatScheduleTime(event.date, timeZone)
    val venueOrContext = remember(competition, homeTeam) {
        val seriesSummary = competition?.series?.summary?.trim().orEmpty()
        val venueName = competition?.venue?.fullName?.trim().orEmpty()
        when {
            seriesSummary.isNotEmpty() -> seriesSummary
            venueName.isNotEmpty() -> venueName
            else -> formatCourtLabel(competition, homeTeam)
        }
    }
    val awayPlayer = resolvePlayerToWatch(event, awayTeam, lastGameLeaderIndex)
    val homePlayer = resolvePlayerToWatch(event, homeTeam, lastGameLeaderIndex)

    val cardShape = BasketbolRadii.largeShape
    val borderColor = when {
        isLive -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.48f)
        hasFavorite -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, borderColor, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.md)
    ) {
        // Clean Status & Venue Meta Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
            ) {
                when {
                    isLive -> {
                        Row(
                            modifier = Modifier
                                .clip(BasketbolRadii.smallShape)
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f))
                                .padding(horizontal = BasketbolSpacing.sm, vertical = BasketbolSpacing.xs / 2),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                            )
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        val clockText = formatQuarterClock(event.status)
                        if (clockText.isNotEmpty()) {
                            Text(
                                text = clockText,
                                style = BasketbolNumericStyles.tableCellEmphasis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    isFinal -> {
                        val finalLabel = event.status?.type?.shortDetail?.trim()?.uppercase()
                            ?.ifEmpty { "FINAL" } ?: "FINAL"
                        Text(
                            text = finalLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        val timeText = scheduledTime
                            .ifEmpty { event.status?.type?.shortDetail ?: "Scheduled" }
                        Text(
                            text = timeText,
                            style = BasketbolNumericStyles.tableCellEmphasis,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            if (venueOrContext.isNotEmpty()) {
                Text(
                    text = venueOrContext,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(start = BasketbolSpacing.md)
                )
            }
        }

        Spacer(modifier = Modifier.height(BasketbolSpacing.md))

        // Away Team Row
        TeamScoreRow(
            competitor = awayTeam,
            fallbackName = "Away",
            roleTag = "AWAY",
            isFavorite = isAwayFavorite,
            showScore = hasScores,
            isLeading = awayLeading,
            isTrailing = hasScores && homeLeading,
            onTeamLogoClick = { awayTeam?.team?.let(onTeamClick) }
        )

        Spacer(modifier = Modifier.height(BasketbolSpacing.sm))

        // Home Team Row
        TeamScoreRow(
            competitor = homeTeam,
            fallbackName = "Home",
            roleTag = "HOME",
            isFavorite = isHomeFavorite,
            showScore = hasScores,
            isLeading = homeLeading,
            isTrailing = hasScores && awayLeading,
            onTeamLogoClick = { homeTeam?.team?.let(onTeamClick) }
        )

        // Compact Top Performers / Players to Watch Strip
        if (awayPlayer != null || homePlayer != null) {
            Spacer(modifier = Modifier.height(BasketbolSpacing.md))
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.height(BasketbolSpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
            ) {
                if (awayPlayer != null) {
                    CompactPlayerStripItem(
                        player = awayPlayer,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (homePlayer != null) {
                    CompactPlayerStripItem(
                        player = homePlayer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamScoreRow(
    competitor: Competitor?,
    fallbackName: String,
    roleTag: String,
    isFavorite: Boolean,
    showScore: Boolean,
    isLeading: Boolean,
    isTrailing: Boolean,
    onTeamLogoClick: () -> Unit
) {
    val contentAlpha = if (isTrailing) 0.62f else 1f
    val canTapTeam = !competitor?.team?.id.isNullOrBlank() || !competitor?.team?.abbreviation.isNullOrBlank()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val logo = competitor?.team?.logo.orEmpty()
        Box(
            modifier = Modifier
                .size(34.dp)
                .then(
                    if (canTapTeam) Modifier.clickable(onClick = onTeamLogoClick) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (logo.isNotEmpty()) {
                AsyncImage(
                    model = logo,
                    contentDescription = competitor?.team?.displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(30.dp)
                        .alpha(if (isTrailing) 0.78f else 1f)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = competitor?.team?.displayName?.ifEmpty {
                        competitor.team.abbreviation
                    } ?: fallbackName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isLeading || !showScore) FontWeight.SemiBold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = contentAlpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isFavorite) {
                    Icon(
                        imageVector = PhosphorIcons.StarFill,
                        contentDescription = "Favorite team",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            val record = competitor?.records?.firstOrNull()?.summary.orEmpty()
            if (record.isNotEmpty()) {
                Text(
                    text = record,
                    style = BasketbolNumericStyles.tableCell,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(BasketbolSpacing.md))

        if (showScore) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isLeading) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                )
                Text(
                    text = competitor?.score ?: "0",
                    style = BasketbolNumericStyles.scoreLarge,
                    fontWeight = if (isLeading) FontWeight.Bold else FontWeight.Normal,
                    color = if (isLeading) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        } else {
            Text(
                text = roleTag,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompactPlayerStripItem(
    player: PlayerToWatch,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (player.headshot.isNotEmpty()) {
            AsyncImage(
                model = player.headshot,
                contentDescription = player.playerName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = player.playerName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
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
