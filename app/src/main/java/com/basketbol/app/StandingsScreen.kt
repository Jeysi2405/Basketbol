package com.basketbol.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.EastConferenceIcon
import com.basketbol.app.ui.components.NbaCupBracketSection
import com.basketbol.app.ui.components.NbaCupTrophyIcon
import com.basketbol.app.ui.components.PlayoffBracketSection
import com.basketbol.app.ui.components.PlayoffsBadgeIcon
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.components.WestConferenceIcon
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolTheme

private enum class StandingsMode(val label: String) {
    EAST("East"),
    WEST("West"),
    NBA_CUP("NBA Cup"),
    PLAYOFFS("Playoffs")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(
    conferences: List<ConferenceStandings>,
    nbaCupConferences: List<ConferenceStandings> = emptyList(),
    events: List<NbaEvent> = emptyList(),
    isLoading: Boolean,
    errorMessage: String? = null,
    favoriteTeamId: String = "",
    onRefresh: () -> Unit,
    onTeamClick: (StandingsEntry) -> Unit = {}
) {
    var selectedMode by remember { mutableStateOf(StandingsMode.EAST) }

    val availableModes = remember(nbaCupConferences.size, conferences.size) {
        buildList {
            add(StandingsMode.EAST)
            add(StandingsMode.WEST)
            if (nbaCupConferences.isNotEmpty()) add(StandingsMode.NBA_CUP)
            if (conferences.isNotEmpty()) add(StandingsMode.PLAYOFFS)
        }
    }

    val safeMode = if (selectedMode in availableModes) selectedMode else StandingsMode.EAST

    val activeConferenceIndex = when (safeMode) {
        StandingsMode.EAST -> 0
        StandingsMode.WEST -> 1
        StandingsMode.NBA_CUP, StandingsMode.PLAYOFFS -> 0
    }

    val entries = remember(conferences, activeConferenceIndex) {
        sortStandingsEntries(
            conferences.getOrNull(activeConferenceIndex)?.standings?.entries.orEmpty()
        )
    }

    val previewCupConference = remember(nbaCupConferences, safeMode) {
        when (safeMode) {
            StandingsMode.EAST -> nbaCupConferences.find {
                it.name.contains("East", ignoreCase = true)
            } ?: nbaCupConferences.getOrNull(0)
            StandingsMode.WEST -> nbaCupConferences.find {
                it.name.contains("West", ignoreCase = true)
            } ?: nbaCupConferences.getOrNull(1)
            StandingsMode.NBA_CUP, StandingsMode.PLAYOFFS -> null
        }
    }

    val isRefreshing = isLoading && (entries.isNotEmpty() || nbaCupConferences.isNotEmpty())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(title = "Standings")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (conferences.isNotEmpty() || nbaCupConferences.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableModes) { mode ->
                        val isSelected = mode == safeMode
                        val chipShape = RoundedCornerShape(16.dp)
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
                            label = "standings_chip_bg"
                        )
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(chipBg)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = chipShape
                                )
                                .clickable { selectedMode = mode }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            when (mode) {
                                StandingsMode.EAST -> EastConferenceIcon(modifier = Modifier.size(22.dp))
                                StandingsMode.WEST -> WestConferenceIcon(modifier = Modifier.size(22.dp))
                                StandingsMode.NBA_CUP -> NbaCupTrophyIcon(modifier = Modifier.size(width = 15.dp, height = 22.dp))
                                StandingsMode.PLAYOFFS -> PlayoffsBadgeIcon(modifier = Modifier.size(width = 15.dp, height = 22.dp))
                            }
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                }
                            )
                        }
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading && entries.isEmpty() && nbaCupConferences.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    safeMode == StandingsMode.NBA_CUP -> {
                        if (nbaCupConferences.isEmpty()) {
                            StateMessage(
                                message = "NBA Cup standings not available",
                                icon = Icons.Outlined.Leaderboard,
                                actionLabel = "Retry",
                                onAction = onRefresh,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            NbaCupStandingsList(
                                cupConferences = nbaCupConferences,
                                events = events,
                                favoriteTeamId = favoriteTeamId,
                                onTeamClick = onTeamClick
                            )
                        }
                    }
                    safeMode == StandingsMode.PLAYOFFS -> {
                        if (conferences.isEmpty()) {
                            StateMessage(
                                message = errorMessage ?: "No standings available",
                                icon = Icons.Outlined.Leaderboard,
                                actionLabel = "Retry",
                                onAction = onRefresh,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            val navBottomPadding = LocalFloatingNavBarBottomPadding.current
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                PlayoffBracketSection(
                                    conferences = conferences,
                                    events = events
                                )
                                Spacer(modifier = Modifier.height(navBottomPadding))
                            }
                        }
                    }
                    entries.isEmpty() -> {
                        StateMessage(
                            message = errorMessage ?: "No standings available",
                            icon = Icons.Outlined.Leaderboard,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        val navBottomPadding = LocalFloatingNavBarBottomPadding.current
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = navBottomPadding)
                        ) {
                            if (previewCupConference != null && previewCupConference.children.isNotEmpty()) {
                                item(key = "nba_cup_preview_${previewCupConference.name}") {
                                    NbaCupPreviewCard(
                                        conference = previewCupConference,
                                        onViewAll = { selectedMode = StandingsMode.NBA_CUP },
                                        modifier = Modifier.padding(
                                            horizontal = 20.dp,
                                            vertical = 8.dp
                                        )
                                    )
                                }
                            }

                            item(key = "standings_table_header") {
                                StandingsTableHeader()
                            }

                            itemsIndexed(
                                entries,
                                key = { idx, item -> item.team.id.ifEmpty { idx.toString() } }
                            ) { index, entry ->
                                when (index) {
                                    0 -> TierLabel("PLAYOFFS")
                                    6 -> {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.padding(
                                                horizontal = 20.dp,
                                                vertical = 6.dp
                                            )
                                        )
                                        TierLabel("PLAY-IN")
                                    }
                                    10 -> {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.padding(
                                                horizontal = 20.dp,
                                                vertical = 6.dp
                                            )
                                        )
                                        TierLabel("NON-PLAYOFFS")
                                    }
                                }

                                val wins = entry.stats.find { it.name == "wins" }?.displayValue ?: "-"
                                val losses = entry.stats.find { it.name == "losses" }?.displayValue ?: "-"
                                val pct = entry.stats.find { it.name == "winPercent" }?.displayValue ?: "-"
                                val gb = entry.stats.find { it.name == "gamesBehind" }?.displayValue ?: "-"
                                val isFavorite = favoriteTeamId.isNotEmpty() && entry.team.id == favoriteTeamId

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onTeamClick(entry) }
                                        .then(
                                            if (isFavorite) {
                                                Modifier.background(MaterialTheme.colorScheme.surface)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .padding(horizontal = 20.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    AsyncImage(
                                        model = entry.team.logos.firstOrNull()?.href,
                                        contentDescription = entry.team.displayName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = entry.team.displayName.ifEmpty { entry.team.abbreviation },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isFavorite) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$wins-$losses",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(52.dp)
                                    )
                                    Text(
                                        text = pct,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(46.dp)
                                    )
                                    Text(
                                        text = gb,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(38.dp)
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
private fun StandingsTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(24.dp)
        )
        Text(
            text = "TEAM",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "W-L",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(52.dp)
        )
        Text(
            text = "PCT",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(46.dp)
        )
        Text(
            text = "GB",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(38.dp)
        )
    }
}

@Composable
private fun NbaCupPreviewCard(
    conference: ConferenceStandings,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onViewAll)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NBA CUP LEADERS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "View all",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        conference.children.forEach { group ->
            val leader = sortStandingsEntries(group.standings?.entries.orEmpty()).firstOrNull()
            if (leader != null) {
                val wins = leader.stats.find { it.name == "wins" }?.displayValue ?: "-"
                val losses = leader.stats.find { it.name == "losses" }?.displayValue ?: "-"
                val diff = leader.stats.find { it.name == "pointDifferential" }?.displayValue ?: "-"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(64.dp)
                    )
                    AsyncImage(
                        model = leader.team.logos.firstOrNull()?.href,
                        contentDescription = leader.team.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = leader.team.abbreviation.ifEmpty { leader.team.displayName },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$wins-$losses",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(44.dp)
                    )
                    Text(
                        text = diff,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(42.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NbaCupStandingsList(
    cupConferences: List<ConferenceStandings>,
    events: List<NbaEvent>,
    favoriteTeamId: String,
    onTeamClick: (StandingsEntry) -> Unit = {}
) {
    val navBottomPadding = LocalFloatingNavBarBottomPadding.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = navBottomPadding)
    ) {
        item(key = "nba_cup_bracket_section") {
            NbaCupBracketSection(
                cupConferences = cupConferences,
                events = events
            )
        }
        cupConferences.forEach { conference ->
            val confShort = when {
                conference.name.contains("East", ignoreCase = true) -> "EAST"
                conference.name.contains("West", ignoreCase = true) -> "WEST"
                else -> conference.name.uppercase()
            }

            conference.children.forEach { group ->
                val sortedGroupEntries = sortStandingsEntries(group.standings?.entries.orEmpty())

                item(key = "cup_header_${conference.name}_${group.name}") {
                    Column {
                        TierLabel("$confShort - ${group.name.uppercase()}")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = "TEAM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "W-L",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(46.dp)
                            )
                            Text(
                                text = "DIFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(46.dp)
                            )
                            Text(
                                text = "PCT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(46.dp)
                            )
                        }
                    }
                }

                itemsIndexed(
                    sortedGroupEntries,
                    key = { idx, item ->
                        "cup_${conference.name}_${group.name}_${item.team.id.ifEmpty { idx.toString() }}"
                    }
                ) { index, entry ->
                    val wins = entry.stats.find { it.name == "wins" }?.displayValue ?: "-"
                    val losses = entry.stats.find { it.name == "losses" }?.displayValue ?: "-"
                    val diff = entry.stats.find { it.name == "pointDifferential" }?.displayValue ?: "-"
                    val pct = entry.stats.find { it.name == "winPercent" }?.displayValue ?: "-"
                    val isFavorite = favoriteTeamId.isNotEmpty() && entry.team.id == favoriteTeamId

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTeamClick(entry) }
                            .then(
                                if (isFavorite) {
                                    Modifier.background(MaterialTheme.colorScheme.surface)
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(24.dp)
                        )
                        AsyncImage(
                            model = entry.team.logos.firstOrNull()?.href,
                            contentDescription = entry.team.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = entry.team.displayName.ifEmpty { entry.team.abbreviation },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isFavorite) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$wins-$losses",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(46.dp)
                        )
                        Text(
                            text = diff,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(46.dp)
                        )
                        Text(
                            text = pct,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(46.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 4.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun NbaCupStandingsPreview() {
    val sampleGroup = ConferenceStandings(
        name = "Group A",
        standings = StandingsGroup(
            entries = listOf(
                StandingsEntry(
                    team = StandingsTeam(id = "8", displayName = "Detroit Pistons", abbreviation = "DET"),
                    stats = listOf(
                        StandingsStat("playoffSeed", "1", 1.0),
                        StandingsStat("wins", "3", 3.0),
                        StandingsStat("losses", "1", 1.0),
                        StandingsStat("pointDifferential", "+46", 46.0),
                        StandingsStat("winPercent", ".750", 0.75)
                    )
                ),
                StandingsEntry(
                    team = StandingsTeam(id = "28", displayName = "Toronto Raptors", abbreviation = "TOR"),
                    stats = listOf(
                        StandingsStat("playoffSeed", "2", 2.0),
                        StandingsStat("wins", "3", 3.0),
                        StandingsStat("losses", "1", 1.0),
                        StandingsStat("pointDifferential", "+34", 34.0),
                        StandingsStat("winPercent", ".750", 0.75)
                    )
                )
            )
        )
    )
    val sampleCup = listOf(
        ConferenceStandings(
            name = "Eastern Conference",
            children = listOf(sampleGroup)
        )
    )
    BasketbolTheme {
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            NbaCupPreviewCard(
                conference = sampleCup.first(),
                onViewAll = {},
                modifier = Modifier.padding(16.dp)
            )
            NbaCupStandingsList(
                cupConferences = sampleCup,
                events = emptyList(),
                favoriteTeamId = "8"
            )
        }
    }
}
