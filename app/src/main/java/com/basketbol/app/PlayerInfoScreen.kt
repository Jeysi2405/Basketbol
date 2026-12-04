package com.basketbol.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
    isLoading: Boolean,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit
) {
    var selectedTeamIndex by remember(teamPlayers.size) { mutableIntStateOf(0) }
    var activeSort by remember { mutableStateOf<BoxScoreSort?>(null) }

    val safeTeamIndex = if (teamPlayers.isNotEmpty()) {
        selectedTeamIndex.coerceIn(0, teamPlayers.lastIndex)
    } else {
        0
    }
    val selectedTeam = teamPlayers.getOrNull(safeTeamIndex)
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

    val isRefreshing = isLoading && teamPlayers.isNotEmpty()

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
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            if (teamPlayers.size > 1) {
                val teamIndices = remember(teamPlayers.size) { teamPlayers.indices.toList() }
                FilterTabRow(
                    items = teamIndices,
                    selectedItem = safeTeamIndex,
                    label = { idx ->
                        val team = teamPlayers[idx].team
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
                    isLoading && teamPlayers.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    errorMessage != null && teamPlayers.isEmpty() -> {
                        StateMessage(
                            message = errorMessage,
                            icon = Icons.Outlined.ErrorOutline,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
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
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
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
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant
                                        )
                                    }

                                    PlayerStatRow(
                                        athleteStat = athleteStat,
                                        statNames = statNames,
                                        activeSort = activeSort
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

@Composable
private fun PlayerStatRow(
    athleteStat: AthleteStat,
    statNames: List<String>,
    activeSort: BoxScoreSort?
) {
    fun getStat(label: String): String {
        val index = statNames.indexOf(label)
        return if (index != -1 && index < athleteStat.stats.size) athleteStat.stats[index] else "-"
    }

    val jersey = athleteStat.athlete.jersey.ifEmpty { "-" }
    val pos = athleteStat.athlete.position?.abbreviation ?: "-"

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
            Text(
                text = athleteStat.athlete.displayName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "#$jersey · $pos",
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
}
