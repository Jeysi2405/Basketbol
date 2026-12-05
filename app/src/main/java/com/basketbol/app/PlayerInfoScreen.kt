package com.basketbol.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.FilterTabRow
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolMotion

private enum class BoxScoreSort(val label: String, val statKey: String, val width: Dp) {
    MIN("MIN", "MIN", 40.dp),
    PTS("PTS", "PTS", 42.dp),
    REB("REB", "REB", 42.dp),
    AST("AST", "AST", 42.dp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerInfoScreen(
    gameTitle: String,
    statusLabel: String = "",
    isGameLive: Boolean = false,
    isUpcoming: Boolean = false,
    hasScores: Boolean = false,
    awayTeamId: String = "",
    awayTeamAbbr: String = "",
    awayTeamLogo: String = "",
    awayScore: String = "0",
    homeTeamId: String = "",
    homeTeamAbbr: String = "",
    homeTeamLogo: String = "",
    homeScore: String = "0",
    teamPlayers: List<TeamPlayerStats>,
    gamePreview: UpcomingGamePreview? = null,
    isLoading: Boolean,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit
) {
    val orderedTeams = remember(teamPlayers, awayTeamId, homeTeamId) {
        if (teamPlayers.size <= 1 || (awayTeamId.isEmpty() && homeTeamId.isEmpty())) {
            teamPlayers
        } else {
            val away = teamPlayers.find { it.team.id == awayTeamId }
            val home = teamPlayers.find { it.team.id == homeTeamId }
            val rest = teamPlayers.filter { it != away && it != home }
            listOfNotNull(away, home) + rest
        }
    }

    var selectedTeamIndex by remember(orderedTeams.size) { mutableIntStateOf(0) }
    var activeSort by remember { mutableStateOf<BoxScoreSort?>(null) }

    val safeTeamIndex = if (orderedTeams.isNotEmpty()) {
        selectedTeamIndex.coerceIn(0, orderedTeams.lastIndex)
    } else {
        0
    }
    var expandedPlayerKey by remember(safeTeamIndex) { mutableStateOf<String?>(null) }
    val selectedTeam = orderedTeams.getOrNull(safeTeamIndex)
    val statGroup = selectedTeam?.statistics?.firstOrNull()
    val statNames = statGroup?.names.orEmpty()
    val rawAthletes = statGroup?.athletes.orEmpty()

    val athletes = remember(rawAthletes, statNames, activeSort) {
        val sortCol = activeSort
        if (sortCol == null) {
            rawAthletes
        } else {
            val sortIndex = statNames.indexOf(sortCol.statKey)
            if (sortIndex == -1) {
                rawAthletes
            } else {
                rawAthletes.sortedByDescending { athlete ->
                    athlete.stats.getOrNull(sortIndex)
                        ?.substringBefore(":")
                        ?.toIntOrNull()
                        ?: Int.MIN_VALUE
                }
            }
        }
    }

    val firstBenchIndex = remember(athletes, activeSort) {
        if (activeSort != null) {
            -1
        } else {
            val hasStarter = athletes.any { it.starter }
            if (hasStarter) athletes.indexOfFirst { !it.starter } else -1
        }
    }

    val isRefreshing = isLoading && (teamPlayers.isNotEmpty() || gamePreview != null)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BasketbolTopBar(
                title = gameTitle,
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (awayTeamAbbr.isNotEmpty() || homeTeamAbbr.isNotEmpty()) {
                MatchupStrip(
                    awayAbbr = awayTeamAbbr.ifEmpty { "AWY" },
                    awayLogo = awayTeamLogo,
                    awayScore = awayScore,
                    homeAbbr = homeTeamAbbr.ifEmpty { "HME" },
                    homeLogo = homeTeamLogo,
                    homeScore = homeScore,
                    statusLabel = statusLabel,
                    isGameLive = isGameLive,
                    hasScores = hasScores
                )
            }

            if (orderedTeams.size > 1 && !(isUpcoming && teamPlayers.isEmpty())) {
                val teamIndices = remember(orderedTeams.size) { orderedTeams.indices.toList() }
                FilterTabRow(
                    items = teamIndices,
                    selectedItem = safeTeamIndex,
                    label = { idx ->
                        val team = orderedTeams[idx].team
                        team.abbreviation.ifEmpty {
                            team.displayName.ifEmpty { if (idx == 0) "Away" else "Home" }
                        }
                    },
                    onSelect = { selectedTeamIndex = it }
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
                    isLoading && teamPlayers.isEmpty() && gamePreview == null -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    errorMessage != null && teamPlayers.isEmpty() && gamePreview == null -> {
                        StateMessage(
                            message = errorMessage,
                            icon = Icons.Outlined.ErrorOutline,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    athletes.isEmpty() && isUpcoming && gamePreview != null -> {
                        UpcomingGamePreviewContent(
                            awayTeamId = awayTeamId,
                            awayTeamAbbr = awayTeamAbbr.ifEmpty { "AWY" },
                            homeTeamId = homeTeamId,
                            homeTeamAbbr = homeTeamAbbr.ifEmpty { "HME" },
                            preview = gamePreview
                        )
                    }
                    athletes.isEmpty() -> {
                        StateMessage(
                            message = "Player stats not available yet",
                            actionLabel = "Refresh",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            BoxScoreHeader(
                                activeSort = activeSort,
                                onToggleSort = { col ->
                                    activeSort = if (activeSort == col) null else col
                                }
                            )

                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(
                                    athletes,
                                    key = { index, item ->
                                        "${selectedTeam?.team?.id ?: safeTeamIndex}_${item.athlete.id.ifEmpty { index.toString() }}"
                                    }
                                ) { index, athleteStat ->
                                    if (index == firstBenchIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.surface)
                                                .padding(horizontal = 20.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = "BENCH",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    val playerKey = "${selectedTeam?.team?.id ?: safeTeamIndex}_${athleteStat.athlete.id.ifEmpty { index.toString() }}"
                                    val isExpanded = expandedPlayerKey == playerKey
                                    PlayerStatRow(
                                        athleteStat = athleteStat,
                                        statNames = statNames,
                                        activeSort = activeSort,
                                        isExpanded = isExpanded,
                                        onToggleExpand = {
                                            expandedPlayerKey = if (isExpanded) null else playerKey
                                        }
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

@Composable
private fun MatchupStrip(
    awayAbbr: String,
    awayLogo: String,
    awayScore: String,
    homeAbbr: String,
    homeLogo: String,
    homeScore: String,
    statusLabel: String,
    isGameLive: Boolean,
    hasScores: Boolean
) {
    val awayScoreNum = awayScore.toIntOrNull() ?: 0
    val homeScoreNum = homeScore.toIntOrNull() ?: 0
    val awayLeading = hasScores && awayScoreNum > homeScoreNum
    val homeLeading = hasScores && homeScoreNum > awayScoreNum

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (awayLogo.isNotEmpty()) {
                AsyncImage(
                    model = awayLogo,
                    contentDescription = awayAbbr,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = awayAbbr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (awayLeading) FontWeight.SemiBold else FontWeight.Medium,
                color = if (awayLeading) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            if (hasScores) {
                Text(
                    text = awayScore,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = if (awayLeading) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (awayLeading) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isGameLive) {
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
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isGameLive) FontWeight.Medium else FontWeight.Normal,
                color = if (isGameLive) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hasScores) {
                Text(
                    text = homeScore,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = if (homeLeading) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (homeLeading) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Text(
                text = homeAbbr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (homeLeading) FontWeight.SemiBold else FontWeight.Medium,
                color = if (homeLeading) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            if (homeLogo.isNotEmpty()) {
                AsyncImage(
                    model = homeLogo,
                    contentDescription = homeAbbr,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun BoxScoreHeader(
    activeSort: BoxScoreSort?,
    onToggleSort: (BoxScoreSort) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "PLAYER",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        BoxScoreSort.entries.forEach { col ->
            val isSelected = activeSort == col
            Text(
                text = if (isSelected) "${col.label}↓" else col.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.End,
                modifier = Modifier
                    .width(col.width)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onToggleSort(col) }
                    )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerStatRow(
    athleteStat: AthleteStat,
    statNames: List<String>,
    activeSort: BoxScoreSort?,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    fun getStat(label: String): String {
        val index = statNames.indexOf(label)
        return if (index != -1 && index < athleteStat.stats.size) athleteStat.stats[index] else "-"
    }

    val jersey = athleteStat.athlete.jersey.ifEmpty { "-" }
    val pos = athleteStat.athlete.position?.abbreviation ?: "-"

    val ptsInt = getStat("PTS").toIntOrNull() ?: 0
    val rebInt = getStat("REB").toIntOrNull() ?: 0
    val astInt = getStat("AST").toIntOrNull() ?: 0
    val stlInt = getStat("STL").toIntOrNull() ?: 0
    val blkInt = getStat("BLK").toIntOrNull() ?: 0
    val threePm = getStat("3PT").substringBefore("-").toIntOrNull() ?: 0
    val doubleDigitCats = listOf(ptsInt, rebInt, astInt, stlInt, blkInt).count { it >= 10 }

    val highlightBadges = buildList {
        if (doubleDigitCats >= 3) {
            add("TRIPLE-DOUBLE")
        } else if (doubleDigitCats == 2) {
            add("DOUBLE-DOUBLE")
        }
        if (ptsInt >= 30) add("30+ PTS")
        if (threePm >= 5) add("5+ 3PM")
        if (blkInt >= 3) add("3+ BLK")
        if (stlInt >= 3) add("3+ STL")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = athleteStat.athlete.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (isExpanded) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    val arrowRotation by animateFloatAsState(
                        targetValue = if (isExpanded) 180f else 0f,
                        animationSpec = tween(
                            durationMillis = BasketbolMotion.DURATION_MICRO,
                            easing = BasketbolMotion.StandardEmphasized
                        ),
                        label = "player_row_chevron"
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(arrowRotation)
                    )
                }
                Text(
                    text = "#$jersey $pos",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            BoxScoreSort.entries.forEach { col ->
                val isFocused = activeSort == col
                Text(
                    text = getStat(col.statKey),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (col == BoxScoreSort.MIN && !isFocused) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(col.width)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = BasketbolMotion.expandEnter(),
            exit = BasketbolMotion.collapseExit()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val avatarUrl = athleteStat.athlete.avatarUrl()
                    if (avatarUrl.isNotEmpty()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = athleteStat.athlete.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = athleteStat.athlete.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "#$jersey $pos (${if (athleteStat.starter) "Starter" else "Bench"})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (highlightBadges.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                highlightBadges.forEach { badge ->
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                val detailColumns = listOf("FG", "3PT", "FT", "STL", "BLK")
                val extraColumns = listOf("OREB", "DREB", "TO", "PF", "+/-")

                Row(modifier = Modifier.fillMaxWidth()) {
                    detailColumns.forEach { label ->
                        HighlightStatCell(
                            label = label,
                            value = getStat(label),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    extraColumns.forEach { label ->
                        HighlightStatCell(
                            label = label,
                            value = getStat(label),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightStatCell(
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

@Composable
private fun UpcomingGamePreviewContent(
    awayTeamId: String,
    awayTeamAbbr: String,
    homeTeamId: String,
    homeTeamAbbr: String,
    preview: UpcomingGamePreview
) {
    var selectedSide by remember { mutableIntStateOf(0) } // 0 = Away, 1 = Home

    val awayLeaders = preview.leaders.find { it.team.id == awayTeamId }?.leaders.orEmpty()
    val homeLeaders = preview.leaders.find { it.team.id == homeTeamId }?.leaders.orEmpty()

    val activeTeamId = if (selectedSide == 0) awayTeamId else homeTeamId
    val activeRoster = if (selectedSide == 0) preview.awayRoster else preview.homeRoster
    val activeInjuries = preview.injuries.find { it.team.id == activeTeamId }?.injuries.orEmpty()
    val activeLeaderIds = remember(selectedSide, awayLeaders, homeLeaders) {
        val cats = if (selectedSide == 0) awayLeaders else homeLeaders
        cats.flatMap { it.leaders }.mapNotNull { it.athlete?.id }.toSet()
    }
    val (starters, bench) = remember(activeRoster, activeInjuries, activeLeaderIds) {
        partitionStartersAndBench(activeRoster, activeInjuries, activeLeaderIds)
    }

    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Win Probability Card (uses each team's main color, never duplicate colors)
        val predictor = preview.predictor
        val awayPct = predictor?.awayTeam?.gameProjection?.toFloatOrNull()
        val homePct = predictor?.homeTeam?.gameProjection?.toFloatOrNull()
        if (awayPct != null && homePct != null) {
            val total = (awayPct + homePct).coerceAtLeast(1f)
            val awayFraction = (awayPct / total).coerceIn(0.05f, 0.95f)
            val homeFraction = (1f - awayFraction).coerceIn(0.05f, 0.95f)
            val favoredTeam = if (homePct >= awayPct) homeTeamAbbr else awayTeamAbbr
            val favoredPct = maxOf(awayPct, homePct)
            val (awayBarColor, homeBarColor) = remember(awayTeamAbbr, homeTeamAbbr) {
                resolveMatchupColors(awayTeamAbbr, homeTeamAbbr)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WIN PROBABILITY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$favoredTeam favored (${favoredPct}%)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (homePct >= awayPct) homeBarColor else awayBarColor
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(awayBarColor)
                        )
                        Text(
                            text = "$awayTeamAbbr ${awayPct}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (awayPct > homePct) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$homeTeamAbbr ${homePct}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (homePct >= awayPct) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(homeBarColor)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(awayFraction)
                            .fillMaxSize()
                            .background(awayBarColor)
                    )
                    Box(
                        modifier = Modifier
                            .weight(homeFraction)
                            .fillMaxSize()
                            .background(homeBarColor)
                    )
                }
            }
        }

        // 2. Game Odds Card
        val odds = preview.pickcenter.firstOrNull()
        if (odds != null) {
            fun formatMl(ml: Int?): String = when {
                ml == null -> "-"
                ml > 0 -> "+$ml"
                else -> ml.toString()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GAME ODDS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!odds.provider?.name.isNullOrBlank()) {
                        Text(
                            text = odds.provider?.name.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    HighlightStatCell(
                        label = "SPREAD",
                        value = odds.details.ifBlank { "-" },
                        modifier = Modifier.weight(1f)
                    )
                    HighlightStatCell(
                        label = "O/U",
                        value = odds.overUnder?.toString() ?: "-",
                        modifier = Modifier.weight(1f)
                    )
                    HighlightStatCell(
                        label = "$awayTeamAbbr ML",
                        value = formatMl(odds.awayTeamOdds?.moneyLine),
                        modifier = Modifier.weight(1f)
                    )
                    HighlightStatCell(
                        label = "$homeTeamAbbr ML",
                        value = formatMl(odds.homeTeamOdds?.moneyLine),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Players to Watch (Season Leaders)
        val watchPlayers = listOfNotNull(
            awayLeaders.firstOrNull()?.leaders?.firstOrNull()?.let { awayTeamAbbr to it },
            homeLeaders.firstOrNull()?.leaders?.firstOrNull()?.let { homeTeamAbbr to it }
        )
        if (watchPlayers.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "PLAYERS TO WATCH",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                watchPlayers.forEach { (abbr, entry) ->
                    val athlete = entry.athlete
                    if (athlete != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PreviewAvatar(
                                url = athlete.avatarUrl(),
                                name = athlete.displayName,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$abbr ${athlete.displayName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (entry.summary.isNotBlank()) {
                                    Text(
                                        text = entry.summary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = "${entry.displayValue} PPG",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 4. Away / Home Team Lineups & Injury Report
        FilterTabRow(
            items = listOf(0, 1),
            selectedItem = selectedSide,
            label = { if (it == 0) awayTeamAbbr else homeTeamAbbr },
            onSelect = { selectedSide = it }
        )

        // Injuries Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "INJURY REPORT",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (activeInjuries.isEmpty()) {
                Text(
                    text = "No injuries reported",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                activeInjuries.forEach { inj ->
                    val athlete = inj.athlete
                    if (athlete != null) {
                        val reason = listOfNotNull(
                            inj.details?.side?.takeIf { it.isNotBlank() },
                            inj.details?.type?.takeIf { it.isNotBlank() },
                            inj.details?.detail?.takeIf { it.isNotBlank() }
                        ).joinToString(" ")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PreviewAvatar(
                                url = athlete.avatarUrl(),
                                name = athlete.displayName,
                                size = 34.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = athlete.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (reason.isNotBlank()) {
                                    Text(
                                        text = reason,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = inj.status.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (inj.status.equals("Out", ignoreCase = true)) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // Projected Starters Section
        if (starters.isNotEmpty()) {
            RosterGroupCard(
                title = "PROJECTED STARTERS",
                players = starters,
                cardShape = cardShape
            )
        }

        // Bench Section
        if (bench.isNotEmpty()) {
            RosterGroupCard(
                title = "BENCH",
                players = bench,
                cardShape = cardShape
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun RosterGroupCard(
    title: String,
    players: List<RosterAthlete>,
    cardShape: RoundedCornerShape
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
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        players.forEach { player ->
            val url = player.headshot?.href?.ifBlank { null }
                ?: if (player.id.isNotBlank()) {
                    "https://a.espncdn.com/i/headshots/nba/players/full/${player.id}.png"
                } else {
                    ""
                }
            val pos = player.position?.abbreviation?.ifBlank { "-" } ?: "-"
            val jersey = player.jersey.ifBlank { "-" }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PreviewAvatar(
                    url = url,
                    name = player.displayName,
                    size = 36.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = player.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            "#$jersey $pos",
                            player.displayHeight.takeIf { it.isNotBlank() }
                        ).joinToString(" | "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewAvatar(
    url: String,
    name: String,
    size: Dp
) {
    if (url.isNotEmpty()) {
        AsyncImage(
            model = url,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}
