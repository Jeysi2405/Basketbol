package com.basketbol.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.GameDetailSkeleton
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolMotion

private enum class BoxScoreSort(val label: String, val statKey: String, val width: Dp) {
    MIN("MIN", "MIN", 38.dp),
    PTS("PTS", "PTS", 40.dp),
    REB("REB", "REB", 40.dp),
    AST("AST", "AST", 40.dp)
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
    onTeamClick: (teamId: String, teamAbbr: String, teamLogo: String) -> Unit = { _, _, _ -> },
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

    val starterAthletes = remember(athletes, activeSort) {
        if (activeSort != null || athletes.none { it.starter }) {
            athletes
        } else {
            athletes.filter { it.starter }
        }
    }
    val benchAthletes = remember(athletes, activeSort) {
        if (activeSort != null || athletes.none { it.starter }) {
            emptyList()
        } else {
            athletes.filter { !it.starter }
        }
    }

    val isRefreshing = isLoading && (teamPlayers.isNotEmpty() || gamePreview != null)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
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
                .navigationBarsPadding()
        ) {
            if (awayTeamAbbr.isNotEmpty() || homeTeamAbbr.isNotEmpty()) {
                MatchupHeroCard(
                    awayTeamId = awayTeamId,
                    awayAbbr = awayTeamAbbr.ifEmpty { "AWY" },
                    awayLogo = awayTeamLogo,
                    awayScore = awayScore,
                    homeTeamId = homeTeamId,
                    homeAbbr = homeTeamAbbr.ifEmpty { "HME" },
                    homeLogo = homeTeamLogo,
                    homeScore = homeScore,
                    statusLabel = statusLabel,
                    isGameLive = isGameLive,
                    hasScores = hasScores,
                    onTeamClick = onTeamClick
                )
            }

            if (orderedTeams.size > 1 && !(isUpcoming && teamPlayers.isEmpty())) {
                GameSegmentedBar(
                    items = orderedTeams.indices.toList(),
                    selectedItem = safeTeamIndex,
                    label = { idx ->
                        val team = orderedTeams[idx].team
                        team.abbreviation.ifEmpty {
                            team.displayName.ifEmpty { if (idx == 0) "Away" else "Home" }
                        }
                    },
                    logo = { idx ->
                        val team = orderedTeams[idx].team
                        when {
                            team.id == awayTeamId && awayTeamLogo.isNotEmpty() -> awayTeamLogo
                            team.id == homeTeamId && homeTeamLogo.isNotEmpty() -> homeTeamLogo
                            else -> team.logo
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
                        GameDetailSkeleton()
                    }
                    errorMessage != null && teamPlayers.isEmpty() && gamePreview == null -> {
                        StateMessage(
                            message = errorMessage,
                            icon = PhosphorIcons.WarningCircle,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    athletes.isEmpty() && isUpcoming && gamePreview != null -> {
                        UpcomingGamePreviewContent(
                            awayTeamId = awayTeamId,
                            awayTeamAbbr = awayTeamAbbr.ifEmpty { "AWY" },
                            awayTeamLogo = awayTeamLogo,
                            homeTeamId = homeTeamId,
                            homeTeamAbbr = homeTeamAbbr.ifEmpty { "HME" },
                            homeTeamLogo = homeTeamLogo,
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

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item(key = "box_starters_card") {
                                    BoxScoreGroupCard(
                                        title = if (benchAthletes.isNotEmpty()) "STARTERS" else "BOX SCORE",
                                        athletes = starterAthletes,
                                        teamKey = selectedTeam?.team?.id ?: safeTeamIndex.toString(),
                                        statNames = statNames,
                                        activeSort = activeSort,
                                        expandedPlayerKey = expandedPlayerKey,
                                        onToggleExpand = { key ->
                                            expandedPlayerKey = if (expandedPlayerKey == key) null else key
                                        }
                                    )
                                }

                                if (benchAthletes.isNotEmpty()) {
                                    item(key = "box_bench_card") {
                                        BoxScoreGroupCard(
                                            title = "BENCH",
                                            athletes = benchAthletes,
                                            teamKey = "${selectedTeam?.team?.id ?: safeTeamIndex}_bench",
                                            statNames = statNames,
                                            activeSort = activeSort,
                                            expandedPlayerKey = expandedPlayerKey,
                                            onToggleExpand = { key ->
                                                expandedPlayerKey = if (expandedPlayerKey == key) null else key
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
}

@Composable
private fun MatchupHeroCard(
    awayTeamId: String,
    awayAbbr: String,
    awayLogo: String,
    awayScore: String,
    homeTeamId: String,
    homeAbbr: String,
    homeLogo: String,
    homeScore: String,
    statusLabel: String,
    isGameLive: Boolean,
    hasScores: Boolean,
    onTeamClick: (teamId: String, teamAbbr: String, teamLogo: String) -> Unit
) {
    val awayScoreNum = awayScore.toIntOrNull() ?: 0
    val homeScoreNum = homeScore.toIntOrNull() ?: 0
    val awayLeading = hasScores && awayScoreNum > homeScoreNum
    val homeLeading = hasScores && homeScoreNum > awayScoreNum

    val cardShape = RoundedCornerShape(18.dp)
    val borderColor = if (isGameLive) {
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.48f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, borderColor, cardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    if (isGameLive) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.background
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isGameLive) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isGameLive) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                )
            }
            Text(
                text = statusLabel.ifBlank { if (isGameLive) "LIVE" else "SCHEDULED" },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isGameLive) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MatchupTeamSlot(
                abbr = awayAbbr,
                role = "AWAY",
                logo = awayLogo,
                score = awayScore,
                hasScores = hasScores,
                isLeading = awayLeading,
                isTrailing = hasScores && homeLeading,
                alignEnd = false,
                onClick = { onTeamClick(awayTeamId, awayAbbr, awayLogo) },
                modifier = Modifier.weight(1f)
            )

            Text(
                text = if (hasScores) "–" else "AT",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            MatchupTeamSlot(
                abbr = homeAbbr,
                role = "HOME",
                logo = homeLogo,
                score = homeScore,
                hasScores = hasScores,
                isLeading = homeLeading,
                isTrailing = hasScores && awayLeading,
                alignEnd = true,
                onClick = { onTeamClick(homeTeamId, homeAbbr, homeLogo) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MatchupTeamSlot(
    abbr: String,
    role: String,
    logo: String,
    score: String,
    hasScores: Boolean,
    isLeading: Boolean,
    isTrailing: Boolean,
    alignEnd: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
    ) {
        if (alignEnd && hasScores) {
            Text(
                text = score,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = if (isLeading) FontWeight.Bold else FontWeight.Medium,
                color = if (isLeading) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (logo.isNotEmpty()) {
                AsyncImage(
                    model = logo,
                    contentDescription = abbr,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(38.dp)
                        .alpha(if (isTrailing) 0.72f else 1f)
                )
            }
            Text(
                text = abbr,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isLeading || !hasScores) FontWeight.Bold else FontWeight.Medium,
                color = if (isTrailing) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onBackground
                }
            )
            Text(
                text = role,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }

        if (!alignEnd && hasScores) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = score,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = if (isLeading) FontWeight.Bold else FontWeight.Medium,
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
private fun <T> GameSegmentedBar(
    items: List<T>,
    selectedItem: T,
    label: (T) -> String,
    logo: (T) -> String = { "" },
    onSelect: (T) -> Unit,
    horizontalPadding: Dp = 16.dp
) {
    val trackShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, trackShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEach { item ->
            val isSelected = item == selectedItem
            val pillShape = RoundedCornerShape(10.dp)
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(
                    durationMillis = BasketbolMotion.DURATION_MICRO,
                    easing = BasketbolMotion.StandardEmphasized
                ),
                label = "game_segment_bg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(pillBg)
                    .clickable { onSelect(item) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                val logoUrl = logo(item)
                if (logoUrl.isNotEmpty()) {
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = label(item),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = label(item),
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
private fun BoxScoreHeader(
    activeSort: BoxScoreSort?,
    onToggleSort: (BoxScoreSort) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 30.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "PLAYER",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        BoxScoreSort.entries.forEach { col ->
            val isSelected = activeSort == col
            Text(
                text = if (isSelected) "${col.label}↓" else col.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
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

@Composable
private fun BoxScoreGroupCard(
    title: String,
    athletes: List<AthleteStat>,
    teamKey: String,
    statNames: List<String>,
    activeSort: BoxScoreSort?,
    expandedPlayerKey: String?,
    onToggleExpand: (String) -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        athletes.forEachIndexed { index, athleteStat ->
            val playerKey = "${teamKey}_${athleteStat.athlete.id.ifEmpty { index.toString() }}"
            PlayerStatRow(
                athleteStat = athleteStat,
                statNames = statNames,
                activeSort = activeSort,
                isExpanded = expandedPlayerKey == playerKey,
                onToggleExpand = { onToggleExpand(playerKey) }
            )
            if (index < athletes.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = athleteStat.athlete.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isExpanded) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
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
                        imageVector = PhosphorIcons.CaretDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(14.dp)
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
                    fontWeight = if (isFocused || col == BoxScoreSort.PTS) FontWeight.SemiBold else FontWeight.Normal,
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
                    .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(14.dp)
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
                    PreviewAvatar(
                        url = avatarUrl,
                        name = athleteStat.athlete.displayName,
                        size = 48.dp
                    )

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
                            text = "#$jersey $pos • ${if (athleteStat.starter) "Starter" else "Bench"}",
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
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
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
    awayTeamLogo: String,
    homeTeamId: String,
    homeTeamAbbr: String,
    homeTeamLogo: String,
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Win Probability Card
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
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
                        .clip(CircleShape),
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                watchPlayers.forEachIndexed { idx, (abbr, entry) ->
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
                                size = 38.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$abbr • ${athlete.displayName}",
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
                        if (idx < watchPlayers.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }

        // 4. Away / Home Segmented Switcher for Lineups & Injuries
        GameSegmentedBar(
            items = listOf(0, 1),
            selectedItem = selectedSide,
            label = { if (it == 0) awayTeamAbbr else homeTeamAbbr },
            logo = { if (it == 0) awayTeamLogo else homeTeamLogo },
            onSelect = { selectedSide = it },
            horizontalPadding = 0.dp
        )

        // Injuries Section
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
                text = "INJURY REPORT",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
            if (activeInjuries.isEmpty()) {
                Text(
                    text = "No injuries reported",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                activeInjuries.forEachIndexed { idx, inj ->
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
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = if (inj.status.equals("Out", ignoreCase = true)) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.background)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (idx < activeInjuries.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }

        if (starters.isNotEmpty()) {
            RosterGroupCard(
                title = "PROJECTED STARTERS",
                players = starters,
                cardShape = cardShape
            )
        }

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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp
        )
        players.forEachIndexed { idx, player ->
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
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (idx < players.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 46.dp)
                )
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
                imageVector = PhosphorIcons.User,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}
