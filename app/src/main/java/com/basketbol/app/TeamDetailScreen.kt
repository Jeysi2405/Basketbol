package com.basketbol.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.RosterListSkeleton
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolLayout
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolNumericStyles
import com.basketbol.app.ui.theme.BasketbolRadii
import com.basketbol.app.ui.theme.BasketbolSpacing
import com.basketbol.app.ui.theme.statusNegativeColor
import com.basketbol.app.ui.theme.statusPositiveColor
import com.basketbol.app.ui.theme.statusWarningColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    team: NbaTeamInfo,
    roster: List<RosterAthlete>,
    liveExtras: TeamLiveProfileExtras = TeamLiveProfileExtras(),
    franchiseHistory: FranchiseHistory? = null,
    events: List<NbaEvent> = emptyList(),
    timeZone: TimeZone = PH_TIME_ZONE,
    isLoading: Boolean,
    errorMessage: String? = null,
    onRefresh: () -> Unit,
    onOpenSeasonStats: (seasonYear: Int?) -> Unit = {},
    onPlayerClick: (PlayerProfileTarget) -> Unit = {},
    onGameClick: (NbaEvent) -> Unit = {},
    onBack: () -> Unit
) {
    val achievement = remember(team.abbreviation) {
        getTeamAchievement(team.abbreviation)
    }
    val teamAccent = remember(team.abbreviation) {
        getTeamColorPalette(team.abbreviation).primary
    }
    val scheduleSource = remember(liveExtras.scheduleEvents, events) {
        liveExtras.scheduleEvents.ifEmpty { events }
    }
    val teamSchedule = remember(team.id, team.abbreviation, scheduleSource) {
        partitionTeamSchedule(team.id, team.abbreviation, scheduleSource)
    }
    val logoHistory = remember(team.abbreviation, team.logos) {
        getTeamLogoHistory(
            abbreviation = team.abbreviation,
            currentLogoUrl = team.logos.firstOrNull()?.href.orEmpty()
        )
    }
    val context = LocalContext.current
    val jerseys = remember(team.abbreviation) {
        getTeamJerseys(context, team.abbreviation)
    }
    val currentJerseys = remember(jerseys) {
        jerseys.filter { it.category == JerseyCategory.CURRENT }
    }
    val recentNikeJerseys = remember(jerseys) {
        jerseys.filter { it.category == JerseyCategory.RECENT_NIKE }
    }
    val specialAltJerseys = remember(jerseys) {
        jerseys.filter { it.category == JerseyCategory.SPECIAL_ALT }
    }
    val eraJerseys = remember(jerseys) {
        jerseys.filter { it.category == JerseyCategory.ERA }
    }

    var selectedSection by remember(team.id) { mutableIntStateOf(0) } // 0=Overview, 1=Roster, 2=Schedule, 3=History, 4=Media
    var historySubTab by remember(team.id) { mutableIntStateOf(0) } // 0=Seasons, 1=Leaders & Awards, 2=Lineage & #s
    var mediaSubTab by remember(team.id) { mutableIntStateOf(0) } // 0=Jerseys, 1=Logos
    var selectedJerseyFilter by remember(team.id) { mutableStateOf("All") }
    var selectedPositionFilter by remember(team.id) { mutableStateOf("All") }
    var selectedHistoryFilter by remember(team.id) { mutableStateOf("All") }
    var selectedLeaderCategory by remember(team.id) { mutableStateOf("PTS") }
    var expandedLogoEra by remember { mutableStateOf<TeamLogoEra?>(null) }
    var expandedJersey by remember { mutableStateOf<TeamJersey?>(null) }

    val filteredRoster = remember(roster, selectedPositionFilter) {
        if (selectedPositionFilter == "All") {
            roster
        } else {
            roster.filter { player ->
                val pos = player.position?.abbreviation.orEmpty().uppercase(Locale.US)
                when (selectedPositionFilter) {
                    "G" -> pos.contains("G")
                    "F" -> pos.contains("F")
                    "C" -> pos.contains("C")
                    else -> true
                }
            }
        }
    }

    val historyFilters = remember(franchiseHistory) {
        val seasons = franchiseHistory?.seasons.orEmpty()
        buildList {
            add("All")
            if (seasons.any { it.isChampion }) add("Titles")
            if (seasons.any { it.madePlayoffs }) add("Playoffs")
            val decades = listOf(
                "2020s" to (2020..2029),
                "2010s" to (2010..2019),
                "2000s" to (2000..2009),
                "1990s" to (1990..1999),
                "1980s" to (1980..1989),
                "1970s" to (1970..1979),
                "1960s" to (1960..1969),
                "1946-59" to (1947..1959)
            )
            decades.forEach { (label, range) ->
                if (seasons.any { it.season in range }) add(label)
            }
        }
    }

    val filteredHistoricalSeasons = remember(franchiseHistory, selectedHistoryFilter) {
        val all = franchiseHistory?.seasons.orEmpty()
        when (selectedHistoryFilter) {
            "Titles" -> all.filter { it.isChampion }
            "Playoffs" -> all.filter { it.madePlayoffs }
            "2020s" -> all.filter { it.season in 2020..2029 }
            "2010s" -> all.filter { it.season in 2010..2019 }
            "2000s" -> all.filter { it.season in 2000..2009 }
            "1990s" -> all.filter { it.season in 1990..1999 }
            "1980s" -> all.filter { it.season in 1980..1989 }
            "1970s" -> all.filter { it.season in 1970..1979 }
            "1960s" -> all.filter { it.season in 1960..1969 }
            "1946-59" -> all.filter { it.season in 1947..1959 }
            else -> all
        }
    }

    val isRefreshing = isLoading && (roster.isNotEmpty() || liveExtras.overallRecord.isNotBlank())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(
                title = team.displayName.ifEmpty { team.abbreviation },
                onBack = onBack
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
            ) {
                item(key = "team_hero") {
                    TeamHeroCard(
                        team = team,
                        achievement = achievement,
                        liveExtras = liveExtras,
                        onOpenSeasonStats = { onOpenSeasonStats(null) }
                    )
                }

                item(key = "team_section_tabs") {
                    Spacer(modifier = Modifier.height(6.dp))
                    TeamSegmentedPillBar(
                        tabs = listOf("Overview", "Roster", "Schedule", "History", "Media"),
                        selectedIndex = selectedSection,
                        onSelect = { selectedSection = it }
                    )
                }

                when (selectedSection) {
                    // 0 = OVERVIEW
                    0 -> {
                        if (liveExtras.shootingMetrics.isNotEmpty() || liveExtras.offenseMetrics.isNotEmpty()) {
                            item(key = "team_live_stats_card") {
                                Spacer(modifier = Modifier.height(8.dp))
                                TeamCurrentSeasonStatsCard(
                                    liveExtras = liveExtras,
                                    accentColor = teamAccent
                                )
                            }
                        }

                        item(key = "team_achievements") {
                            Spacer(modifier = Modifier.height(8.dp))
                            TeamFranchiseSnapshotCard(
                                achievement = achievement,
                                history = franchiseHistory
                            )
                        }

                        if (franchiseHistory != null && franchiseHistory.leaders.isNotEmpty()) {
                            item(key = "team_leaders_preview") {
                                Spacer(modifier = Modifier.height(10.dp))
                                TeamQuickLeadersPreviewCard(
                                    history = franchiseHistory,
                                    onSeeFullHistory = {
                                        selectedSection = 3
                                        historySubTab = 1
                                    }
                                )
                            }
                        }
                    }

                    // 1 = ROSTER
                    1 -> {
                        if (liveExtras.headCoach.isNotBlank()) {
                            item(key = "team_coach_card") {
                                Spacer(modifier = Modifier.height(8.dp))
                                TeamCoachCard(coachName = liveExtras.headCoach)
                            }
                        }

                        item(key = "roster_filters") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("All", "G", "F", "C").forEach { pos ->
                                        TeamFilterChip(
                                            label = pos,
                                            selected = selectedPositionFilter == pos,
                                            onClick = { selectedPositionFilter = pos }
                                        )
                                    }
                                }
                                if (roster.isNotEmpty()) {
                                    Text(
                                        text = "${filteredRoster.size} players",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        when {
                            isLoading && roster.isEmpty() -> {
                                item(key = "roster_loading") {
                                    RosterListSkeleton()
                                }
                            }
                            errorMessage != null && roster.isEmpty() -> {
                                item(key = "roster_error") {
                                    StateMessage(
                                        message = errorMessage,
                                        icon = PhosphorIcons.WarningCircle,
                                        actionLabel = "Retry",
                                        onAction = onRefresh,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp)
                                    )
                                }
                            }
                            filteredRoster.isEmpty() -> {
                                item(key = "roster_empty") {
                                    StateMessage(
                                        message = "No players match this filter",
                                        icon = PhosphorIcons.User,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp)
                                    )
                                }
                            }
                            else -> {
                                item(key = "roster_card") {
                                    val cardShape = BasketbolRadii.largeShape
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                            .clip(cardShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                                    ) {
                                        filteredRoster.forEachIndexed { index, player ->
                                            RosterPlayerRow(
                                                player = player,
                                                onClick = {
                                                    onPlayerClick(
                                                        PlayerProfileTarget(
                                                            id = player.id,
                                                            displayName = player.displayName,
                                                            jersey = player.jersey,
                                                            position = player.position?.abbreviation.orEmpty(),
                                                            headshotUrl = player.resolvedAvatarUrl(),
                                                            teamId = team.id,
                                                            teamName = team.displayName,
                                                            teamAbbr = team.abbreviation,
                                                            teamLogo = team.logos.firstOrNull()?.href.orEmpty(),
                                                            salaryDisplay = player.formattedSalary(),
                                                            careerEarningsDisplay = player.careerEarningsFormatted()
                                                        )
                                                    )
                                                }
                                            )
                                            if (index < filteredRoster.lastIndex) {
                                                HorizontalDivider(
                                                    thickness = 1.dp,
                                                    color = MaterialTheme.colorScheme.outlineVariant,
                                                    modifier = Modifier.padding(start = 66.dp, end = 14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2 = SCHEDULE
                    2 -> {
                        if (teamSchedule.upcomingOrLive.isEmpty() && teamSchedule.recentCompleted.isEmpty()) {
                            item(key = "schedule_empty") {
                                StateMessage(
                                    message = "No recent or upcoming games available",
                                    icon = PhosphorIcons.Basketball,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp)
                                )
                            }
                        } else {
                            if (teamSchedule.upcomingOrLive.isNotEmpty()) {
                                item(key = "schedule_upcoming_header") {
                                    TeamDetailSectionHeader("UPCOMING & LIVE (${teamSchedule.upcomingOrLive.size})")
                                }
                                item(key = "schedule_upcoming_card") {
                                    TeamScheduleCard(
                                        teamId = team.id,
                                        teamAbbr = team.abbreviation,
                                        games = teamSchedule.upcomingOrLive.take(15),
                                        timeZone = timeZone,
                                        onGameClick = onGameClick
                                    )
                                }
                            }
                            if (teamSchedule.recentCompleted.isNotEmpty()) {
                                item(key = "schedule_recent_header") {
                                    TeamDetailSectionHeader("RECENT RESULTS (${teamSchedule.recentCompleted.size})")
                                }
                                item(key = "schedule_recent_card") {
                                    TeamScheduleCard(
                                        teamId = team.id,
                                        teamAbbr = team.abbreviation,
                                        games = teamSchedule.recentCompleted.take(15),
                                        timeZone = timeZone,
                                        onGameClick = onGameClick
                                    )
                                }
                            }
                        }
                    }

                    // 3 = COMPLETE FRANCHISE HISTORY (1946-2027)
                    3 -> {
                        if (franchiseHistory == null) {
                            item(key = "history_empty") {
                                StateMessage(
                                    message = "Franchise history data unavailable",
                                    icon = PhosphorIcons.Ranking,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp)
                                )
                            }
                        } else {
                            item(key = "history_subtabs") {
                                Spacer(modifier = Modifier.height(6.dp))
                                TeamSegmentedPillBar(
                                    tabs = listOf("Seasons", "Leaders & Awards", "Lineage & #s"),
                                    selectedIndex = historySubTab,
                                    onSelect = { historySubTab = it }
                                )
                            }

                            when (historySubTab) {
                                0 -> {
                                    item(key = "history_alltime_banner") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FranchiseAllTimeBannerCard(history = franchiseHistory)
                                    }

                                    item(key = "history_win_trend_chart") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FranchiseWinTrendChartCard(
                                            seasons = franchiseHistory.seasons,
                                            accentColor = teamAccent
                                        )
                                    }

                                    item(key = "history_decade_filters") {
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            items(historyFilters, key = { it }) { filter ->
                                                TeamFilterChip(
                                                    label = filter,
                                                    selected = selectedHistoryFilter == filter,
                                                    onClick = { selectedHistoryFilter = filter }
                                                )
                                            }
                                        }
                                    }

                                    item(key = "history_seasons_count") {
                                        Text(
                                            text = "${filteredHistoricalSeasons.size} SEASONS × TAP ANY SEASON FOR FULL STATS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs)
                                        )
                                    }

                                    items(
                                        filteredHistoricalSeasons,
                                        key = { "${it.season}_${it.league}_${it.abbr}" }
                                    ) { seasonStats ->
                                        HistoricalSeasonRowCard(
                                            season = seasonStats,
                                            currentTeamName = team.displayName,
                                            onClick = { onOpenSeasonStats(seasonStats.season) }
                                        )
                                    }
                                }

                                1 -> {
                                    item(key = "history_records") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FranchiseRecordsCard(records = franchiseHistory.records)
                                    }

                                    item(key = "history_leaders") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        FranchiseLeadersCard(
                                            leadersMap = franchiseHistory.leaders,
                                            selectedCategory = selectedLeaderCategory,
                                            onSelectCategory = { selectedLeaderCategory = it }
                                        )
                                    }

                                    if (franchiseHistory.awards.isNotEmpty()) {
                                        item(key = "history_awards") {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            FranchiseAwardsCard(awards = franchiseHistory.awards)
                                        }
                                    }

                                    if (franchiseHistory.allStars.isNotEmpty()) {
                                        item(key = "history_allstars") {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            FranchiseAllStarsCard(allStars = franchiseHistory.allStars)
                                        }
                                    }
                                }

                                else -> {
                                    if (franchiseHistory.eras.isNotEmpty()) {
                                        item(key = "history_lineage") {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            FranchiseLineageCard(eras = franchiseHistory.eras)
                                        }
                                    }

                                    item(key = "history_retired") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        FranchiseRetiredNumbersCard(
                                            retired = franchiseHistory.retiredNumbers,
                                            accentColor = teamAccent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4 = MEDIA (JERSEYS & LOGOS)
                    else -> {
                        item(key = "media_subtabs") {
                            Spacer(modifier = Modifier.height(6.dp))
                            TeamSegmentedPillBar(
                                tabs = listOf("Jerseys", "Logo Evolution"),
                                selectedIndex = mediaSubTab,
                                onSelect = { mediaSubTab = it }
                            )
                        }

                        if (mediaSubTab == 0) {
                            item(key = "jersey_category_filters") {
                                val filterOptions = remember(
                                    jerseys.size,
                                    currentJerseys.size,
                                    recentNikeJerseys.size,
                                    specialAltJerseys.size,
                                    eraJerseys.size
                                ) {
                                    buildList {
                                        add("All" to "All (${jerseys.size})")
                                        if (currentJerseys.isNotEmpty()) add("CURRENT" to "2026–27 (${currentJerseys.size})")
                                        if (recentNikeJerseys.isNotEmpty()) add("RECENT_NIKE" to "2023–26 (${recentNikeJerseys.size})")
                                        if (specialAltJerseys.isNotEmpty()) add("SPECIAL_ALT" to "Specials (${specialAltJerseys.size})")
                                        if (eraJerseys.isNotEmpty()) add("ERA" to "Classic Eras (${eraJerseys.size})")
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(filterOptions, key = { it.first }) { (key, label) ->
                                        TeamFilterChip(
                                            label = label,
                                            selected = selectedJerseyFilter == key,
                                            onClick = { selectedJerseyFilter = key }
                                        )
                                    }
                                }
                            }

                            val showCurrent = selectedJerseyFilter == "All" || selectedJerseyFilter == "CURRENT"
                            val showRecent = selectedJerseyFilter == "All" || selectedJerseyFilter == "RECENT_NIKE"
                            val showSpecial = selectedJerseyFilter == "All" || selectedJerseyFilter == "SPECIAL_ALT"
                            val showEra = selectedJerseyFilter == "All" || selectedJerseyFilter == "ERA"

                            if (showCurrent && currentJerseys.isNotEmpty()) {
                                item(key = "jerseys_current_header") {
                                    TeamDetailSectionHeader("2026–27 LATEST UNIFORMS (${currentJerseys.size})")
                                }
                                items(
                                    currentJerseys.chunked(2),
                                    key = { pair -> "cur_${pair.first().imageUrl.hashCode()}_${pair.first().name}" }
                                ) { pair ->
                                    TeamJerseyGridRow(
                                        jerseys = pair,
                                        onSelect = { expandedJersey = it }
                                    )
                                }
                            }

                            if (showRecent && recentNikeJerseys.isNotEmpty()) {
                                item(key = "jerseys_recent_header") {
                                    TeamDetailSectionHeader("2023–26 NIKE ERA (${recentNikeJerseys.size})")
                                }
                                items(
                                    recentNikeJerseys.chunked(2),
                                    key = { pair -> "rec_${pair.first().imageUrl.hashCode()}_${pair.first().name}" }
                                ) { pair ->
                                    TeamJerseyGridRow(
                                        jerseys = pair,
                                        onSelect = { expandedJersey = it }
                                    )
                                }
                            }

                            if (showSpecial && specialAltJerseys.isNotEmpty()) {
                                item(key = "jerseys_special_header") {
                                    TeamDetailSectionHeader("SPECIAL, HOLIDAY & ALTERNATE JERSEYS (${specialAltJerseys.size})")
                                }
                                items(
                                    specialAltJerseys.chunked(2),
                                    key = { pair -> "spc_${pair.first().imageUrl.hashCode()}_${pair.first().name}" }
                                ) { pair ->
                                    TeamJerseyGridRow(
                                        jerseys = pair,
                                        onSelect = { expandedJersey = it }
                                    )
                                }
                            }

                            if (showEra && eraJerseys.isNotEmpty()) {
                                item(key = "jerseys_era_header") {
                                    TeamDetailSectionHeader("ALL HISTORICAL ERAS (${eraJerseys.size})")
                                }
                                items(
                                    eraJerseys.chunked(2),
                                    key = { pair -> "era_${pair.first().imageUrl.hashCode()}_${pair.first().name}" }
                                ) { pair ->
                                    TeamJerseyGridRow(
                                        jerseys = pair,
                                        onSelect = { expandedJersey = it }
                                    )
                                }
                            }
                        } else {
                            item(key = "logo_history_header") {
                                TeamDetailSectionHeader("LOGO EVOLUTION (OLD TO CURRENT)")
                            }
                            items(logoHistory, key = { "${it.years}_${it.label}" }) { era ->
                                TeamLogoEraCard(
                                    era = era,
                                    onClick = { expandedLogoEra = era }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val previewEra = expandedLogoEra
    if (previewEra != null) {
        LogoPreviewDialog(
            era = previewEra,
            onDismiss = { expandedLogoEra = null }
        )
    }

    val previewJersey = expandedJersey
    if (previewJersey != null) {
        JerseyPreviewDialog(
            jersey = previewJersey,
            onDismiss = { expandedJersey = null }
        )
    }
}

@Composable
private fun TeamSegmentedPillBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val trackShape = BasketbolRadii.mediumShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, trackShape)
            .padding(BasketbolSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedIndex == index
            val pillShape = BasketbolRadii.smallShape
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(
                    durationMillis = BasketbolMotion.DURATION_MICRO,
                    easing = BasketbolMotion.StandardEmphasized
                ),
                label = "team_detail_tab_bg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(pillBg)
                    .clickable { onSelect(index) }
                    .padding(vertical = BasketbolSpacing.sm, horizontal = BasketbolSpacing.xs),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = if (tabs.size >= 5) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TeamFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(BasketbolRadii.smallShape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = BasketbolRadii.smallShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.xs)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun TeamHeroCard(
    team: NbaTeamInfo,
    achievement: TeamAchievement,
    liveExtras: TeamLiveProfileExtras,
    onOpenSeasonStats: () -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
        ) {
            val logo = team.logos.firstOrNull()?.href.orEmpty()
            if (logo.isNotEmpty()) {
                AsyncImage(
                    model = logo,
                    contentDescription = team.displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(56.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs / 2)
            ) {
                Text(
                    text = team.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val standingOrFounded = liveExtras.standingSummary.ifBlank {
                    "${team.abbreviation} × Est. ${achievement.foundedYear}"
                }
                Text(
                    text = standingOrFounded,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val metaParts = listOfNotNull(
                    liveExtras.arenaName.takeIf { it.isNotBlank() },
                    liveExtras.headCoach.takeIf { it.isNotBlank() }?.let { "Coach: $it" },
                    "Est. ${achievement.foundedYear}"
                )
                Text(
                    text = metaParts.joinToString(" × "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (liveExtras.overallRecord.isNotBlank()) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
                ) {
                    Text(
                        text = liveExtras.overallRecord,
                        style = BasketbolNumericStyles.scoreMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (liveExtras.streak.isNotBlank()) {
                        val isWinStreak = liveExtras.streak.startsWith("W")
                        val stColor = if (isWinStreak) statusPositiveColor() else MaterialTheme.colorScheme.onSurfaceVariant
                        Text(
                            text = liveExtras.streak,
                            style = BasketbolNumericStyles.tableHeader,
                            fontWeight = FontWeight.SemiBold,
                            color = stColor,
                            modifier = Modifier
                                .clip(BasketbolRadii.smallShape)
                                .background(stColor.copy(alpha = 0.14f))
                                .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Quick current-season stat strip (PPG / OPP / DIFF / HOME / ROAD)
        if (liveExtras.ppg.isNotBlank() || liveExtras.homeRecord.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(BasketbolRadii.mediumShape)
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.mediumShape)
                    .padding(vertical = BasketbolSpacing.sm, horizontal = BasketbolSpacing.xs),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val quickTiles = listOfNotNull(
                    liveExtras.ppg.takeIf { it.isNotBlank() }?.let { "PPG" to it },
                    liveExtras.oppPpg.takeIf { it.isNotBlank() }?.let { "OPP" to it },
                    liveExtras.pointDiff.takeIf { it.isNotBlank() }?.let { "DIFF" to it },
                    liveExtras.homeRecord.takeIf { it.isNotBlank() }?.let { "HOME" to it },
                    liveExtras.roadRecord.takeIf { it.isNotBlank() }?.let { "ROAD" to it }
                )
                quickTiles.forEach { (label, value) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = value,
                            style = BasketbolNumericStyles.tableCellEmphasis,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(BasketbolRadii.smallShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                    .padding(horizontal = BasketbolSpacing.sm, vertical = BasketbolSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
            ) {
                Icon(
                    imageVector = PhosphorIcons.TrophyFill,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = achievement.highlightBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(BasketbolSpacing.sm))

            Row(
                modifier = Modifier
                    .clip(BasketbolRadii.smallShape)
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, MaterialTheme.colorScheme.outline, BasketbolRadii.smallShape)
                    .clickable(onClick = onOpenSeasonStats)
                    .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
            ) {
                Text(
                    text = "Season Stats",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Icon(
                    imageVector = PhosphorIcons.CaretRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun TeamCurrentSeasonStatsCard(
    liveExtras: TeamLiveProfileExtras,
    accentColor: Color
) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
    ) {
        Text(
            text = "2026–27 TEAM STATS & NBA RANKS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (liveExtras.shootingMetrics.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)) {
                liveExtras.shootingMetrics.forEach { m ->
                    val pct = m.value.removeSuffix("%").toFloatOrNull()?.coerceIn(0f, 100f) ?: 0f
                    Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = m.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
                            ) {
                                Text(
                                    text = m.value,
                                    style = BasketbolNumericStyles.tableCellEmphasis,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (m.rank.isNotBlank()) {
                                    Text(
                                        text = m.rank,
                                        style = BasketbolNumericStyles.tableHeader,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(BasketbolRadii.smallShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((pct / 100f).coerceIn(0.03f, 1f))
                                    .fillMaxHeight()
                                    .clip(BasketbolRadii.smallShape)
                                    .background(accentColor)
                            )
                        }
                    }
                }
            }
        }

        val combined = liveExtras.offenseMetrics + liveExtras.defenseMetrics
        if (combined.isNotEmpty()) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            combined.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
                ) {
                    rowItems.forEach { m ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(BasketbolRadii.mediumShape)
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.mediumShape)
                                .padding(vertical = BasketbolSpacing.sm, horizontal = BasketbolSpacing.xs),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = m.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = m.value,
                                style = BasketbolNumericStyles.statValue,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                            if (m.rank.isNotBlank()) {
                                Text(
                                    text = m.rank,
                                    style = BasketbolNumericStyles.tableHeader,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamFranchiseSnapshotCard(
    achievement: TeamAchievement,
    history: FranchiseHistory?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Text(
            text = "FRANCHISE LEGACY",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
        ) {
            AchievementStatCard(
                value = "${achievement.championships}",
                label = "NBA Titles",
                modifier = Modifier.weight(1f)
            )
            AchievementStatCard(
                value = "${achievement.conferenceTitles}",
                label = "Conf Titles",
                modifier = Modifier.weight(1f)
            )
            AchievementStatCard(
                value = history?.playoffAppearances?.toString() ?: "${achievement.nbaCupTitles}",
                label = if (history != null) "Playoffs" else "NBA Cup",
                modifier = Modifier.weight(1f)
            )
            AchievementStatCard(
                value = history?.allTimeWinPct ?: "-",
                label = "All-Time %",
                modifier = Modifier.weight(1f)
            )
        }

        val shape = BasketbolRadii.largeShape
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.md),
            verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
        ) {
            if (history != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ALL-TIME RECORD",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatCommaNumber(history.totalWins.toString())}-${formatCommaNumber(history.totalLosses.toString())} (${history.totalSeasons} seasons)",
                        style = BasketbolNumericStyles.tableCellEmphasis,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            if (achievement.championshipYears != "None") {
                if (history != null) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
                Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
                    Text(
                        text = "CHAMPIONSHIP YEARS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = achievement.championshipYears,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamQuickLeadersPreviewCard(
    history: FranchiseHistory,
    onSeeFullHistory: () -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    val categories = listOf("PTS" to "Points", "REB" to "Rebounds", "AST" to "Assists", "STL" to "Steals", "BLK" to "Blocks", "3PM" to "3-Pointers")
    val topEntries = categories.mapNotNull { (key, label) ->
        history.leaders[key]?.firstOrNull()?.let { leader -> Triple(key, label, leader) }
    }
    if (topEntries.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ALL-TIME FRANCHISE LEADERS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Full History →",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onSeeFullHistory)
            )
        }

        topEntries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
            ) {
                pair.forEach { (_, label, leader) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(BasketbolRadii.mediumShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.mediumShape)
                            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = label.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = leader.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatCommaNumber(leader.value.toString()),
                            style = BasketbolNumericStyles.tableCellEmphasis,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TeamCoachCard(coachName: String) {
    val shape = BasketbolRadii.largeShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "HEAD COACH",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = coachName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun FranchiseAllTimeBannerCard(history: FranchiseHistory) {
    val shape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Text(
            text = "FRANCHISE HISTORY (${history.firstSeason - 1}–2027)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HistoryBannerStat("ALL-TIME", "${formatCommaNumber(history.totalWins.toString())}-${formatCommaNumber(history.totalLosses.toString())}", Modifier.weight(1.3f), highlight = true)
            HistoryBannerStat("WIN %", history.allTimeWinPct, Modifier.weight(0.8f))
            HistoryBannerStat("SEASONS", "${history.totalSeasons}", Modifier.weight(0.8f))
            HistoryBannerStat("PLAYOFFS", "${history.playoffAppearances}", Modifier.weight(0.9f))
        }
    }
}

@Composable
private fun HistoryBannerStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = BasketbolNumericStyles.statValue,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

@Composable
private fun HistoricalSeasonRowCard(
    season: HistoricalSeasonStats,
    currentTeamName: String,
    onClick: () -> Unit
) {
    val shape = BasketbolRadii.largeShape
    val goldColor = statusWarningColor()
    val borderColor = if (season.isChampion) goldColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = season.seasonLabel,
                    style = BasketbolNumericStyles.statValue,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (season.league != "NBA") {
                    Text(
                        text = season.league,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(BasketbolRadii.smallShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = BasketbolSpacing.xs, vertical = 2.dp)
                    )
                }
                if (season.isChampion) {
                    Row(
                        modifier = Modifier
                            .clip(BasketbolRadii.smallShape)
                            .background(goldColor.copy(alpha = 0.14f))
                            .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.TrophyFill,
                            contentDescription = null,
                            tint = goldColor,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = season.championshipLabel.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = goldColor
                        )
                    }
                } else if (season.madePlayoffs) {
                    Text(
                        text = "PLAYOFFS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(BasketbolRadii.smallShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
            ) {
                Text(
                    text = season.recordText,
                    style = BasketbolNumericStyles.tableCellEmphasis,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = season.winPctText,
                    style = BasketbolNumericStyles.tableCell,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = PhosphorIcons.CaretRight,
                    contentDescription = "Season details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        if (season.teamName.isNotBlank() && !season.teamName.equals(currentTeamName, ignoreCase = true)) {
            Text(
                text = season.teamName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        val statChips = listOfNotNull(
            season.ppg?.let { "PPG $it" },
            season.oppPpg?.let { "OPP $it" },
            season.netRtg?.let { nr ->
                val sign = if (nr > 0) "+" else ""
                "NRtg $sign$nr"
            },
            season.fgPct?.let { "FG $it%" },
            season.threePct?.let { "3P $it%" },
            season.pace?.let { "Pace $it" }
        )
        if (statChips.isNotEmpty()) {
            Text(
                text = statChips.joinToString(" × "),
                style = BasketbolNumericStyles.tableHeader,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FranchiseRecordsCard(records: FranchiseRecords) {
    val cardShape = BasketbolRadii.largeShape
    val itemsList = listOfNotNull(
        records.bestSeason.takeIf { it.isNotBlank() }?.let { "Best Record" to it },
        records.highestPpg.takeIf { it.isNotBlank() }?.let { "Highest Scoring" to it },
        records.bestDefense.takeIf { it.isNotBlank() }?.let { "Best Defense" to it },
        records.bestNetRating.takeIf { it.isNotBlank() }?.let { "Best Net Rating" to it }
    )
    if (itemsList.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Text(
            text = "SINGLE-SEASON FRANCHISE RECORDS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        itemsList.forEachIndexed { idx, (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = BasketbolSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = BasketbolNumericStyles.tableCellEmphasis,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (idx < itemsList.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun FranchiseLeadersCard(
    leadersMap: Map<String, List<FranchiseLeader>>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    val categories = listOf("PTS", "REB", "AST", "STL", "BLK", "3PM", "GP")
    val activeLeaders = leadersMap[selectedCategory].orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Text(
            text = "ALL-TIME FRANCHISE LEADERS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
            items(categories, key = { it }) { cat ->
                TeamFilterChip(
                    label = cat,
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) }
                )
            }
        }

        if (activeLeaders.isEmpty()) {
            Text(
                text = "No leaders recorded in this category",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            activeLeaders.forEachIndexed { idx, leader ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = BasketbolSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = BasketbolNumericStyles.tableCellEmphasis,
                        color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(22.dp)
                    )
                    Spacer(modifier = Modifier.width(BasketbolSpacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = leader.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (leader.years.isNotBlank()) {
                            Text(
                                text = leader.years,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = formatCommaNumber(leader.value.toString()),
                        style = BasketbolNumericStyles.statValue,
                        color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.End
                    )
                }
                if (idx < activeLeaders.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun FranchiseAwardsCard(awards: List<FranchiseAward>) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
        ) {
            Icon(
                imageVector = PhosphorIcons.TrophyFill,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "FRANCHISE AWARD WINNERS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        awards.forEachIndexed { idx, aw ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = BasketbolSpacing.xs),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = aw.player,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${aw.award} × ${aw.years}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (aw.count > 1) {
                    Text(
                        text = "${aw.count}x",
                        style = BasketbolNumericStyles.tableHeader,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = BasketbolSpacing.sm)
                            .clip(BasketbolRadii.smallShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp)
                    )
                }
            }
            if (idx < awards.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun FranchiseAllStarsCard(allStars: List<FranchiseAllStar>) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
        ) {
            Icon(
                imageVector = PhosphorIcons.StarFill,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "MOST ALL-STAR SELECTIONS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        allStars.forEachIndexed { idx, star ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = BasketbolSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = star.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${star.count}x All-Star",
                    style = BasketbolNumericStyles.tableCellEmphasis,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (idx < allStars.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun FranchiseLineageCard(eras: List<FranchiseEra>) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Text(
            text = "FRANCHISE TIMELINE & ERAS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        eras.forEachIndexed { idx, era ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = era.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${era.years} (${era.league})",
                        style = BasketbolNumericStyles.tableHeader,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Record: ${formatCommaNumber(era.wins.toString())}-${formatCommaNumber(era.losses.toString())}" +
                        if (era.arenas.isNotEmpty()) " × ${era.arenas.joinToString(", ")}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (idx < eras.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun FranchiseRetiredNumbersCard(
    retired: List<RetiredNumber>,
    accentColor: Color
) {
    val cardShape = BasketbolRadii.largeShape
    val hofColor = statusWarningColor()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Text(
            text = "RETIRED JERSEY NUMBERS (${retired.size})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (retired.isEmpty()) {
            Text(
                text = "No jersey numbers retired by this franchise yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            retired.forEachIndexed { idx, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = BasketbolSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(BasketbolRadii.mediumShape)
                            .background(accentColor.copy(alpha = 0.14f))
                            .border(1.dp, accentColor.copy(alpha = 0.35f), BasketbolRadii.mediumShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.number,
                            style = BasketbolNumericStyles.statValue,
                            color = accentColor,
                            maxLines = 1
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (item.hof) {
                                Text(
                                    text = "HOF",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = hofColor,
                                    modifier = Modifier
                                        .clip(BasketbolRadii.smallShape)
                                        .background(hofColor.copy(alpha = 0.14f))
                                        .padding(horizontal = BasketbolSpacing.xs, vertical = 2.dp)
                                )
                            }
                        }
                        val meta = listOfNotNull(
                            item.position.takeIf { it.isNotBlank() },
                            item.years.takeIf { it.isNotBlank() }
                        ).joinToString(" × ")
                        if (meta.isNotEmpty()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (idx < retired.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun AchievementStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val shape = BasketbolRadii.largeShape
    Column(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(vertical = BasketbolSpacing.sm, horizontal = BasketbolSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = BasketbolNumericStyles.statValue,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun RosterPlayerRow(
    player: RosterAthlete,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val avatarUrl = remember(player.id, player.headshot?.href) { player.resolvedAvatarUrl() }
    val injury = player.injuries.firstOrNull()
    val salaryText = remember(player.contracts) { player.formattedSalary() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (avatarUrl.isNotEmpty()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = player.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.User,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = player.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (injury != null && injury.status.isNotBlank()) {
                    val injColor = statusNegativeColor()
                    Text(
                        text = injury.status.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = injColor,
                        modifier = Modifier
                            .clip(BasketbolRadii.smallShape)
                            .background(injColor.copy(alpha = 0.14f))
                            .padding(horizontal = BasketbolSpacing.xs, vertical = 2.dp)
                    )
                }
            }
            val expLabel = when (val yrs = player.experience?.years) {
                null -> null
                0 -> "Rookie"
                1 -> "1 yr"
                else -> "$yrs yrs"
            }
            val meta = listOfNotNull(
                player.position?.abbreviation?.takeIf { it.isNotBlank() },
                player.displayHeight.takeIf { it.isNotBlank() },
                player.age?.let { "Age $it" },
                expLabel,
                salaryText.takeIf { it.isNotBlank() }
            ).joinToString(" × ")
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (player.jersey.isNotBlank()) {
            Text(
                text = "#${player.jersey}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Icon(
            imageVector = PhosphorIcons.CaretRight,
            contentDescription = "View player profile",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun TeamScheduleCard(
    teamId: String,
    teamAbbr: String,
    games: List<NbaEvent>,
    timeZone: TimeZone,
    onGameClick: (NbaEvent) -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    val dateFormatter = remember(timeZone.id) {
        SimpleDateFormat("MMM d", Locale.US).apply { this.timeZone = timeZone }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
    ) {
        games.forEachIndexed { index, event ->
            val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
            val selfComp = competitors.find {
                (teamId.isNotBlank() && it.team.id == teamId) ||
                    (teamAbbr.isNotBlank() && it.team.abbreviation.equals(teamAbbr, ignoreCase = true))
            }
            val oppComp = competitors.firstOrNull { it != selfComp }
            val isHome = selfComp?.homeAway == "home"
            val state = event.status?.type?.state.orEmpty()
            val isLive = state == "in"
            val isFinal = state == "post"

            val selfScore = selfComp?.score?.toIntOrNull()
            val oppScore = oppComp?.score?.toIntOrNull()
            val won = isFinal && (selfComp?.winner == true || (selfScore != null && oppScore != null && selfScore > oppScore))

            val dateLabel = remember(event.date, dateFormatter) {
                parseEspnIsoDateMillis(event.date)?.let { dateFormatter.format(Date(it)) }.orEmpty()
            }
            val timeLabel = remember(event.date, timeZone.id) {
                formatScheduleTime(event.date, timeZone)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGameClick(event) }
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val oppLogo = oppComp?.team?.logo.orEmpty()
                if (oppLogo.isNotEmpty()) {
                    AsyncImage(
                        model = oppLogo,
                        contentDescription = oppComp?.team?.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    val prefix = if (isHome) "vs" else "@"
                    val oppName = oppComp?.team?.displayName?.ifBlank { oppComp.team.abbreviation } ?: "Opponent"
                    Text(
                        text = "$prefix $oppName",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = when {
                        isLive -> event.status?.type?.shortDetail?.ifBlank { "Live" } ?: "Live"
                        isFinal -> dateLabel
                        else -> listOf(dateLabel, timeLabel).filter { it.isNotBlank() }.joinToString(" × ")
                    }
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                when {
                    isFinal -> {
                        val badgeColor = if (won) statusPositiveColor() else MaterialTheme.colorScheme.onSurfaceVariant
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
                        ) {
                            Text(
                                text = "${selfComp?.score ?: "-"}-${oppComp?.score ?: "-"}",
                                style = BasketbolNumericStyles.tableCellEmphasis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (won) "W" else "L",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeColor,
                                modifier = Modifier
                                    .clip(BasketbolRadii.smallShape)
                                    .background(badgeColor.copy(alpha = 0.14f))
                                    .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp)
                            )
                        }
                    }
                    isLive -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
                        ) {
                            Text(
                                text = "${selfComp?.score ?: "0"}-${oppComp?.score ?: "0"}",
                                style = BasketbolNumericStyles.tableCellEmphasis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .clip(BasketbolRadii.smallShape)
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f))
                                    .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp)
                            )
                        }
                    }
                    else -> {
                        Icon(
                            imageVector = PhosphorIcons.CaretRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (index < games.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 52.dp, end = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun TeamDetailSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            start = BasketbolSpacing.lg,
            end = BasketbolSpacing.lg,
            top = BasketbolSpacing.md,
            bottom = BasketbolSpacing.xs
        )
    )
}

@Composable
private fun TeamLogoEraCard(
    era: TeamLogoEra,
    onClick: () -> Unit
) {
    val cardShape = BasketbolRadii.largeShape

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
    ) {
        AsyncImage(
            model = era.logoUrl,
            contentDescription = era.label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(60.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = era.years,
                style = BasketbolNumericStyles.tableHeader,
                fontWeight = FontWeight.SemiBold,
                color = if (era.years == "Current") {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = era.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Icon(
            imageVector = PhosphorIcons.CaretRight,
            contentDescription = "Expand",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun LogoPreviewDialog(
    era: TeamLogoEra,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BasketbolRadii.largeShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.largeShape)
                .padding(BasketbolSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = era.years,
                        style = BasketbolNumericStyles.tableHeader,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = era.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = PhosphorIcons.X,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AsyncImage(
                model = era.logoUrl,
                contentDescription = era.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(240.dp)
                    .padding(BasketbolSpacing.sm)
            )
        }
    }
}

@Composable
private fun TeamJerseyGridRow(
    jerseys: List<TeamJersey>,
    onSelect: (TeamJersey) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        jerseys.forEach { jersey ->
            TeamJerseyCard(
                jersey = jersey,
                onClick = { onSelect(jersey) },
                modifier = Modifier.weight(1f)
            )
        }
        if (jerseys.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TeamJerseyCard(
    jersey: TeamJersey,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = BasketbolRadii.largeShape
    val isHighlightedEdition = jersey.category == JerseyCategory.CURRENT ||
        jersey.edition.equals("Specter", ignoreCase = true) ||
        jersey.edition.equals("City", ignoreCase = true) ||
        jersey.edition.equals("Classic", ignoreCase = true) ||
        jersey.edition.equals("Alternate", ignoreCase = true) ||
        jersey.edition.equals("Throwback", ignoreCase = true) ||
        jersey.edition.equals("Christmas", ignoreCase = true)

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(onClick = onClick)
            .padding(BasketbolSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = jersey.edition,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isHighlightedEdition) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isHighlightedEdition) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = jersey.years,
                style = BasketbolNumericStyles.tableHeader,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        AsyncImage(
            model = jersey.imageUrl,
            contentDescription = jersey.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
        )

        Text(
            text = jersey.name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun JerseyPreviewDialog(
    jersey: TeamJersey,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BasketbolRadii.largeShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.largeShape)
                .padding(BasketbolSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${jersey.edition} × ${jersey.years}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = jersey.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = PhosphorIcons.X,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AsyncImage(
                model = jersey.imageUrl,
                contentDescription = jersey.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(260.dp)
                    .padding(BasketbolSpacing.sm)
            )

            if (jersey.description.isNotBlank()) {
                Text(
                    text = jersey.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .widthIn(max = BasketbolLayout.maxReadingWidth)
                        .fillMaxWidth()
                )
            }
        }
    }
}
