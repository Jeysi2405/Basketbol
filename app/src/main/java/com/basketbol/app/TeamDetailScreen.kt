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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.RosterListSkeleton
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    team: NbaTeamInfo,
    roster: List<RosterAthlete>,
    events: List<NbaEvent> = emptyList(),
    timeZone: TimeZone = PH_TIME_ZONE,
    isLoading: Boolean,
    errorMessage: String? = null,
    onRefresh: () -> Unit,
    onOpenSeasonStats: (() -> Unit)? = null,
    onGameClick: (NbaEvent) -> Unit = {},
    onBack: () -> Unit
) {
    val achievement = remember(team.abbreviation) {
        getTeamAchievement(team.abbreviation)
    }
    val teamSchedule = remember(team.id, team.abbreviation, events) {
        partitionTeamSchedule(team.id, team.abbreviation, events)
    }
    val logoHistory = remember(team.abbreviation, team.logos) {
        getTeamLogoHistory(
            abbreviation = team.abbreviation,
            currentLogoUrl = team.logos.firstOrNull()?.href.orEmpty()
        )
    }
    val jerseys = remember(team.abbreviation) {
        getTeamJerseys(team.abbreviation)
    }
    val currentJerseys = remember(jerseys) {
        jerseys.filter { it.category == JerseyCategory.CURRENT }
    }
    val classicAlternateJerseys = remember(jerseys) {
        jerseys.filter { it.category == JerseyCategory.CLASSIC_ALTERNATE }
    }
    val eraJerseys = remember(jerseys) {
        jerseys.filter { it.category == JerseyCategory.ERA }
    }
    var selectedSection by remember(team.id) { mutableIntStateOf(0) } // 0 = Players, 1 = Schedule, 2 = Jerseys, 3 = Logos
    var expandedLogoEra by remember { mutableStateOf<TeamLogoEra?>(null) }
    var expandedJersey by remember { mutableStateOf<TeamJersey?>(null) }
    var selectedPlayer by remember { mutableStateOf<RosterAthlete?>(null) }
    val isRefreshing = isLoading && roster.isNotEmpty()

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
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
            ) {
                item(key = "team_hero") {
                    TeamHeroCard(
                        team = team,
                        achievement = achievement,
                        onOpenSeasonStats = onOpenSeasonStats
                    )
                }

                item(key = "team_achievements") {
                    TeamAchievementsSection(achievement = achievement)
                }

                item(key = "team_section_tabs") {
                    Spacer(modifier = Modifier.height(8.dp))
                    TeamSectionSegmentedBar(
                        selectedSection = selectedSection,
                        onSelect = { selectedSection = it }
                    )
                }

                if (selectedSection == 1) {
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
                                TeamDetailSectionHeader("UPCOMING & LIVE")
                            }
                            item(key = "schedule_upcoming_card") {
                                TeamScheduleCard(
                                    teamId = team.id,
                                    teamAbbr = team.abbreviation,
                                    games = teamSchedule.upcomingOrLive.take(10),
                                    timeZone = timeZone,
                                    onGameClick = onGameClick
                                )
                            }
                        }
                        if (teamSchedule.recentCompleted.isNotEmpty()) {
                            item(key = "schedule_recent_header") {
                                TeamDetailSectionHeader("RECENT RESULTS")
                            }
                            item(key = "schedule_recent_card") {
                                TeamScheduleCard(
                                    teamId = team.id,
                                    teamAbbr = team.abbreviation,
                                    games = teamSchedule.recentCompleted.take(10),
                                    timeZone = timeZone,
                                    onGameClick = onGameClick
                                )
                            }
                        }
                    }
                } else if (selectedSection == 2) {
                    if (currentJerseys.isNotEmpty()) {
                        item(key = "jerseys_current_header") {
                            TeamDetailSectionHeader("CURRENT & ALTERNATE JERSEYS")
                        }
                        items(
                            currentJerseys.chunked(2),
                            key = { pair -> "cur_${pair.first().name}_${pair.first().years}" }
                        ) { pair ->
                            TeamJerseyGridRow(
                                jerseys = pair,
                                onSelect = { expandedJersey = it }
                            )
                        }
                    }

                    if (classicAlternateJerseys.isNotEmpty()) {
                        item(key = "jerseys_alt_header") {
                            TeamDetailSectionHeader("CLASSIC ALTERNATES")
                        }
                        items(
                            classicAlternateJerseys.chunked(2),
                            key = { pair -> "alt_${pair.first().name}_${pair.first().years}_${pair.first().imageUrl.hashCode()}" }
                        ) { pair ->
                            TeamJerseyGridRow(
                                jerseys = pair,
                                onSelect = { expandedJersey = it }
                            )
                        }
                    }

                    if (eraJerseys.isNotEmpty()) {
                        item(key = "jerseys_era_header") {
                            TeamDetailSectionHeader("ERA JERSEYS (OLD TO MODERN)")
                        }
                        items(
                            eraJerseys.chunked(2),
                            key = { pair -> "era_${pair.first().name}_${pair.first().years}_${pair.first().imageUrl.hashCode()}" }
                        ) { pair ->
                            TeamJerseyGridRow(
                                jerseys = pair,
                                onSelect = { expandedJersey = it }
                            )
                        }
                    }
                } else if (selectedSection == 3) {
                    item(key = "logo_history_header") {
                        TeamDetailSectionHeader("LOGO EVOLUTION (OLD TO CURRENT)")
                    }
                    items(logoHistory, key = { "${it.years}_${it.label}" }) { era ->
                        TeamLogoEraCard(
                            era = era,
                            onClick = { expandedLogoEra = era }
                        )
                    }
                } else {
                    item(key = "roster_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CURRENT ROSTER",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.5.sp
                            )
                            if (roster.isNotEmpty()) {
                                Text(
                                    text = "${roster.size} players",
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
                        roster.isEmpty() -> {
                            item(key = "roster_empty") {
                                StateMessage(
                                    message = "No roster available right now",
                                    icon = PhosphorIcons.User,
                                    actionLabel = "Refresh",
                                    onAction = onRefresh,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp)
                                )
                            }
                        }
                        else -> {
                            item(key = "roster_card") {
                                val cardShape = RoundedCornerShape(18.dp)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .clip(cardShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                                ) {
                                    roster.forEachIndexed { index, player ->
                                        RosterPlayerRow(
                                            player = player,
                                            onClick = { selectedPlayer = player }
                                        )
                                        if (index < roster.lastIndex) {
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

    val activePlayer = selectedPlayer
    if (activePlayer != null) {
        PlayerProfileBottomSheet(
            player = activePlayer,
            team = team,
            onDismiss = { selectedPlayer = null }
        )
    }
}

@Composable
private fun TeamSectionSegmentedBar(
    selectedSection: Int,
    onSelect: (Int) -> Unit
) {
    val tabs = listOf("Players", "Schedule", "Jerseys", "Logos")
    val trackShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, trackShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedSection == index
            val pillShape = RoundedCornerShape(10.dp)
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
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TeamHeroCard(
    team: NbaTeamInfo,
    achievement: TeamAchievement,
    onOpenSeasonStats: (() -> Unit)?
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val logo = team.logos.firstOrNull()?.href.orEmpty()
            if (logo.isNotEmpty()) {
                AsyncImage(
                    model = logo,
                    contentDescription = team.displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(58.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = team.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${team.abbreviation} • Est. ${achievement.foundedYear}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (onOpenSeasonStats != null) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        .clickable(onClick = onOpenSeasonStats)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Season Stats",
                        style = MaterialTheme.typography.labelSmall,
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
}

@Composable
private fun TeamAchievementsSection(achievement: TeamAchievement) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "FRANCHISE ACHIEVEMENTS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                value = "${achievement.nbaCupTitles}",
                label = "NBA Cup",
                modifier = Modifier.weight(1f)
            )
        }

        if (achievement.championshipYears != "None") {
            val shape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "CHAMPIONSHIP YEARS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.4.sp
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

@Composable
private fun AchievementStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(vertical = 11.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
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
    val avatarUrl = player.headshot?.href?.ifBlank { null }
        ?: if (player.id.isNotBlank()) {
            "https://a.espncdn.com/i/headshots/nba/players/full/${player.id}.png"
        } else {
            ""
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (avatarUrl.isNotEmpty()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = player.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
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
            Text(
                text = player.displayName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = listOfNotNull(
                player.position?.abbreviation?.takeIf { it.isNotBlank() },
                player.displayHeight.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
    val cardShape = RoundedCornerShape(18.dp)
    val dateFormatter = remember(timeZone.id) {
        SimpleDateFormat("MMM d", Locale.US).apply { this.timeZone = timeZone }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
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
                        else -> listOf(dateLabel, timeLabel).filter { it.isNotBlank() }.joinToString(" • ")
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
                        val badgeColor = if (won) Color(0xFF22C55E) else MaterialTheme.colorScheme.onSurfaceVariant
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${selfComp?.score ?: "-"}-${oppComp?.score ?: "-"}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (won) "W" else "L",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(badgeColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    isLive -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${selfComp?.score ?: "0"}-${oppComp?.score ?: "0"}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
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
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(
            start = 18.dp,
            end = 18.dp,
            top = 14.dp,
            bottom = 6.dp
        )
    )
}

@Composable
private fun TeamLogoEraCard(
    era: TeamLogoEra,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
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
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (era.years == "Current") {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = era.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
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
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = era.years,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = era.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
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
                    .padding(8.dp)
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
            .padding(horizontal = 16.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
    val cardShape = RoundedCornerShape(18.dp)
    val isAlternate = jersey.edition.equals("Alternate", ignoreCase = true) ||
        jersey.edition.equals("Throwback", ignoreCase = true)

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = jersey.edition,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isAlternate) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = jersey.years,
                style = MaterialTheme.typography.labelSmall,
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
            fontWeight = FontWeight.SemiBold,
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
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${jersey.edition} • ${jersey.years}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = jersey.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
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
                    .padding(8.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerProfileBottomSheet(
    player: RosterAthlete,
    team: NbaTeamInfo,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val avatarUrl = player.headshot?.href?.ifBlank { null }
        ?: if (player.id.isNotBlank()) {
            "https://a.espncdn.com/i/headshots/nba/players/full/${player.id}.png"
        } else {
            ""
        }
    val expText = when (val years = player.experience?.years) {
        null -> "-"
        0 -> "Rookie"
        1 -> "1 yr"
        else -> "$years yrs"
    }
    val birthPlaceText = listOfNotNull(
        player.birthPlace?.city?.takeIf { it.isNotBlank() },
        player.birthPlace?.state?.takeIf { it.isNotBlank() },
        player.birthPlace?.country?.takeIf { it.isNotBlank() && it != "USA" }
    ).joinToString(", ").ifBlank { "-" }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (avatarUrl.isNotEmpty()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = player.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.User,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = player.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                val posLabel = player.position?.displayName?.ifBlank {
                    player.position.abbreviation
                }.orEmpty().ifBlank { "-" }
                Text(
                    text = "${team.displayName} • #${player.jersey.ifBlank { "-" }} • $posLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            val cardShape = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    ProfileStatItem("HEIGHT", player.displayHeight.ifBlank { "-" }, Modifier.weight(1f))
                    ProfileStatItem("WEIGHT", player.displayWeight.ifBlank { "-" }, Modifier.weight(1f))
                    ProfileStatItem("AGE", player.age?.toString() ?: "-", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    ProfileStatItem("EXPERIENCE", expText, Modifier.weight(1f))
                    ProfileStatItem("COLLEGE", player.college?.name?.ifBlank { "-" } ?: "-", Modifier.weight(1f))
                    ProfileStatItem("STATUS", player.status?.name?.ifBlank { "Active" } ?: "Active", Modifier.weight(1f))
                }
                if (birthPlaceText != "-") {
                    ProfileStatItem("BIRTHPLACE", birthPlaceText, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
