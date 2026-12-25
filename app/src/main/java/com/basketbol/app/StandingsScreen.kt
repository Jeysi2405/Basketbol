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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.EastConferenceIcon
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.NbaCupBracketSection
import com.basketbol.app.ui.components.NbaCupTrophyIcon
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.PlayoffBracketSection
import com.basketbol.app.ui.components.PlayoffsBadgeIcon
import com.basketbol.app.ui.components.StandingsListSkeleton
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.components.WestConferenceIcon
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolNumericStyles
import com.basketbol.app.ui.theme.BasketbolRadii
import com.basketbol.app.ui.theme.BasketbolSpacing
import com.basketbol.app.ui.theme.BasketbolTheme
import com.basketbol.app.ui.theme.statusPositiveColor
import com.basketbol.app.ui.theme.statusWarningColor
import java.util.TimeZone

private enum class StandingsMode(val label: String) {
    EAST("East"),
    WEST("West"),
    NBA_CUP("Cup"),
    PLAYOFFS("Playoffs")
}

private enum class NbaCupViewMode(val label: String) {
    BRACKET("Bracket"),
    EAST_GROUPS("East"),
    WEST_GROUPS("West")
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
    timeZone: TimeZone = PH_TIME_ZONE,
    onRefresh: () -> Unit,
    onTeamClick: (StandingsEntry) -> Unit = {},
    onBracketTeamClick: (BracketTeamSlot) -> Unit = {}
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

    val activeConference = remember(conferences, safeMode) {
        when (safeMode) {
            StandingsMode.EAST -> conferences.find { it.name.contains("East", ignoreCase = true) }
                ?: conferences.getOrNull(0)
            StandingsMode.WEST -> conferences.find { it.name.contains("West", ignoreCase = true) }
                ?: conferences.getOrNull(1)
            StandingsMode.NBA_CUP, StandingsMode.PLAYOFFS -> null
        }
    }

    val entries = remember(activeConference) {
        sortStandingsEntries(activeConference?.standings?.entries.orEmpty())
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
            // Full-width segmented mode switcher (all tabs visible without horizontal cutoff)
            if (conferences.isNotEmpty() || nbaCupConferences.isNotEmpty()) {
                StandingsSegmentedBar(
                    modes = availableModes,
                    selectedMode = safeMode,
                    onSelect = { selectedMode = it }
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
                    isLoading && entries.isEmpty() && nbaCupConferences.isEmpty() -> {
                        StandingsListSkeleton()
                    }
                    safeMode == StandingsMode.NBA_CUP -> {
                        if (nbaCupConferences.isEmpty()) {
                            StateMessage(
                                message = "NBA Cup standings not available",
                                icon = PhosphorIcons.Ranking,
                                actionLabel = "Retry",
                                onAction = onRefresh,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            NbaCupStandingsContent(
                                cupConferences = nbaCupConferences,
                                events = events,
                                favoriteTeamId = favoriteTeamId,
                                timeZone = timeZone,
                                onTeamClick = onTeamClick,
                                onBracketTeamClick = onBracketTeamClick
                            )
                        }
                    }
                    safeMode == StandingsMode.PLAYOFFS -> {
                        if (conferences.isEmpty()) {
                            StateMessage(
                                message = errorMessage ?: "No standings available",
                                icon = PhosphorIcons.Ranking,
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
                                    events = events,
                                    timeZone = timeZone,
                                    onTeamClick = onBracketTeamClick
                                )
                                Spacer(modifier = Modifier.height(navBottomPadding + 16.dp))
                            }
                        }
                    }
                    entries.isEmpty() -> {
                        StateMessage(
                            message = errorMessage ?: "No standings available",
                            icon = PhosphorIcons.Ranking,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        ConferenceStandingsContent(
                            mode = safeMode,
                            entries = entries,
                            favoriteTeamId = favoriteTeamId,
                            onTeamClick = onTeamClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingsSegmentedBar(
    modes: List<StandingsMode>,
    selectedMode: StandingsMode,
    onSelect: (StandingsMode) -> Unit
) {
    val trackShape = BasketbolRadii.mediumShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.sm)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, trackShape)
            .padding(BasketbolSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
    ) {
        modes.forEach { mode ->
            val isSelected = mode == selectedMode
            val pillShape = BasketbolRadii.smallShape
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(
                    durationMillis = BasketbolMotion.DURATION_MICRO,
                    easing = BasketbolMotion.StandardEmphasized
                ),
                label = "standings_tab_bg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(pillBg)
                    .clickable { onSelect(mode) }
                    .padding(horizontal = BasketbolSpacing.xs, vertical = BasketbolSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs, Alignment.CenterHorizontally)
            ) {
                when (mode) {
                    StandingsMode.EAST -> EastConferenceIcon(modifier = Modifier.size(16.dp))
                    StandingsMode.WEST -> WestConferenceIcon(modifier = Modifier.size(16.dp))
                    StandingsMode.NBA_CUP -> NbaCupTrophyIcon(modifier = Modifier.size(width = 11.dp, height = 16.dp))
                    StandingsMode.PLAYOFFS -> PlayoffsBadgeIcon(modifier = Modifier.size(width = 11.dp, height = 16.dp))
                }
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class StandingsTier(
    val key: String,
    val title: String,
    val dotColor: Color,
    val startRank: Int,
    val entries: List<StandingsEntry>
)

@Composable
private fun ConferenceStandingsContent(
    mode: StandingsMode,
    entries: List<StandingsEntry>,
    favoriteTeamId: String,
    onTeamClick: (StandingsEntry) -> Unit
) {
    val playoffColor = statusPositiveColor()
    val playInColor = statusWarningColor()
    val mutedDot = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val tiers = remember(entries, playoffColor, playInColor, mutedDot) {
        buildList {
            val playoffs = entries.take(6)
            val playIn = entries.drop(6).take(4)
            val outside = entries.drop(10)
            if (playoffs.isNotEmpty()) {
                add(StandingsTier("playoffs", "PLAYOFFS × TOP 6", playoffColor, 1, playoffs))
            }
            if (playIn.isNotEmpty()) {
                add(StandingsTier("play_in", "PLAY-IN × SEEDS 7–10", playInColor, 7, playIn))
            }
            if (outside.isNotEmpty()) {
                add(StandingsTier("outside", "OUTSIDE PLAYOFFS", mutedDot, 11, outside))
            }
        }
    }
    val navBottomPadding = LocalFloatingNavBarBottomPadding.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Compact conference title & pinned column header (always visible while scrolling)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
            ) {
                if (mode == StandingsMode.EAST) {
                    EastConferenceIcon(modifier = Modifier.size(18.dp))
                } else {
                    WestConferenceIcon(modifier = Modifier.size(18.dp))
                }
                Text(
                    text = if (mode == StandingsMode.EAST) "Eastern Conference" else "Western Conference",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Tap team for stats",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PinnedStandingsHeader()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(
                top = BasketbolSpacing.xs,
                bottom = navBottomPadding + BasketbolSpacing.lg
            ),
            verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
        ) {
            items(tiers, key = { it.key }) { tier ->
                StandingsTierCard(
                    tier = tier,
                    favoriteTeamId = favoriteTeamId,
                    onTeamClick = onTeamClick
                )
            }
        }
    }
}

@Composable
private fun PinnedStandingsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg + BasketbolSpacing.md, vertical = BasketbolSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#",
            style = BasketbolNumericStyles.tableHeader,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(22.dp)
        )
        Spacer(modifier = Modifier.width(BasketbolSpacing.sm))
        Text(
            text = "TEAM",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "W-L",
            style = BasketbolNumericStyles.tableHeader,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(50.dp)
        )
        Text(
            text = "PCT",
            style = BasketbolNumericStyles.tableHeader,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(46.dp)
        )
        Text(
            text = "GB",
            style = BasketbolNumericStyles.tableHeader,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp)
        )
        Spacer(modifier = Modifier.width(18.dp))
    }
}

@Composable
private fun StandingsTierCard(
    tier: StandingsTier,
    favoriteTeamId: String,
    onTeamClick: (StandingsEntry) -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(tier.dotColor, CircleShape)
            )
            Text(
                text = tier.title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        tier.entries.forEachIndexed { localIndex, entry ->
            val rank = tier.startRank + localIndex
            val wins = entry.stats.find { it.name == "wins" }?.displayValue ?: "-"
            val losses = entry.stats.find { it.name == "losses" }?.displayValue ?: "-"
            val pct = entry.stats.find { it.name == "winPercent" }?.displayValue ?: "-"
            val gb = entry.stats.find { it.name == "gamesBehind" }?.displayValue ?: "-"
            val isFavorite = favoriteTeamId.isNotEmpty() && entry.team.id == favoriteTeamId

            StandingsTeamRow(
                rank = rank,
                isTopTier = rank <= 6,
                entry = entry,
                col1 = "$wins-$losses",
                col2 = pct,
                col3 = gb,
                isFavorite = isFavorite,
                onClick = { onTeamClick(entry) }
            )

            if (localIndex < tier.entries.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 52.dp, end = BasketbolSpacing.md)
                )
            }
        }
    }
}

@Composable
private fun StandingsTeamRow(
    rank: Int,
    isTopTier: Boolean,
    entry: StandingsEntry,
    col1: String,
    col2: String,
    col3: String,
    col2Width: Dp = 46.dp,
    col3Width: Dp = 40.dp,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isFavorite) {
                    Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$rank",
            style = if (isTopTier || isFavorite) BasketbolNumericStyles.tableCellEmphasis else BasketbolNumericStyles.tableCell,
            color = if (isTopTier || isFavorite) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.End,
            modifier = Modifier.width(22.dp)
        )
        Spacer(modifier = Modifier.width(BasketbolSpacing.sm))
        AsyncImage(
            model = entry.team.logos.firstOrNull()?.href,
            contentDescription = entry.team.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(BasketbolSpacing.sm))
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
        ) {
            Text(
                text = entry.team.displayName.ifEmpty { entry.team.abbreviation },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isFavorite) FontWeight.SemiBold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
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
        Text(
            text = col1,
            style = BasketbolNumericStyles.tableCellEmphasis,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
            modifier = Modifier.width(50.dp)
        )
        Text(
            text = col2,
            style = BasketbolNumericStyles.tableCell,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(col2Width)
        )
        Text(
            text = col3,
            style = BasketbolNumericStyles.tableCell,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(col3Width)
        )
        Box(
            modifier = Modifier.width(18.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = PhosphorIcons.CaretRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun NbaCupStandingsContent(
    cupConferences: List<ConferenceStandings>,
    events: List<NbaEvent>,
    favoriteTeamId: String,
    timeZone: TimeZone = PH_TIME_ZONE,
    onTeamClick: (StandingsEntry) -> Unit = {},
    onBracketTeamClick: (BracketTeamSlot) -> Unit = {}
) {
    var selectedView by remember { mutableStateOf(NbaCupViewMode.BRACKET) }
    val eastConf = remember(cupConferences) {
        cupConferences.find { it.name.contains("East", ignoreCase = true) }
            ?: cupConferences.getOrNull(0)
    }
    val westConf = remember(cupConferences) {
        cupConferences.find { it.name.contains("West", ignoreCase = true) }
            ?: cupConferences.getOrNull(1)
    }
    val navBottomPadding = LocalFloatingNavBarBottomPadding.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-navigation: Bracket | East | West
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs)
                .clip(BasketbolRadii.mediumShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.mediumShape)
                .padding(BasketbolSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
        ) {
            NbaCupViewMode.entries.forEach { mode ->
                val isSelected = mode == selectedView
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(
                        durationMillis = BasketbolMotion.DURATION_MICRO,
                        easing = BasketbolMotion.StandardEmphasized
                    ),
                    label = "cup_subtab_bg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(BasketbolRadii.smallShape)
                        .background(pillBg)
                        .clickable { selectedView = mode }
                        .padding(vertical = BasketbolSpacing.sm),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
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

        when (selectedView) {
            NbaCupViewMode.BRACKET -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    NbaCupBracketSection(
                        cupConferences = cupConferences,
                        events = events,
                        timeZone = timeZone,
                        onTeamClick = onBracketTeamClick
                    )
                    Spacer(modifier = Modifier.height(navBottomPadding + 16.dp))
                }
            }
            NbaCupViewMode.EAST_GROUPS, NbaCupViewMode.WEST_GROUPS -> {
                val targetConf = if (selectedView == NbaCupViewMode.EAST_GROUPS) eastConf else westConf
                val groups = targetConf?.children.orEmpty()
                if (groups.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        StateMessage(
                            message = "Group standings not available",
                            icon = PhosphorIcons.Ranking,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = navBottomPadding + 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = groups,
                            key = { "${targetConf?.name}_${it.name}" }
                        ) { group ->
                            NbaCupGroupCard(
                                conferenceName = targetConf?.name.orEmpty(),
                                group = group,
                                favoriteTeamId = favoriteTeamId,
                                onTeamClick = onTeamClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NbaCupGroupCard(
    conferenceName: String,
    group: ConferenceStandings,
    favoriteTeamId: String,
    onTeamClick: (StandingsEntry) -> Unit
) {
    val sortedEntries = remember(group) {
        sortStandingsEntries(group.standings?.entries.orEmpty())
    }
    val confShort = when {
        conferenceName.contains("East", ignoreCase = true) -> "EAST"
        conferenceName.contains("West", ignoreCase = true) -> "WEST"
        else -> conferenceName.uppercase()
    }
    val cardShape = BasketbolRadii.largeShape

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$confShort × ${group.name.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "W-L",
                style = BasketbolNumericStyles.tableHeader,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(50.dp)
            )
            Text(
                text = "DIFF",
                style = BasketbolNumericStyles.tableHeader,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(42.dp)
            )
            Text(
                text = "PCT",
                style = BasketbolNumericStyles.tableHeader,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(46.dp)
            )
            Spacer(modifier = Modifier.width(18.dp))
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        sortedEntries.forEachIndexed { index, entry ->
            val wins = entry.stats.find { it.name == "wins" }?.displayValue ?: "-"
            val losses = entry.stats.find { it.name == "losses" }?.displayValue ?: "-"
            val diff = entry.stats.find { it.name == "pointDifferential" }?.displayValue ?: "-"
            val pct = entry.stats.find { it.name == "winPercent" }?.displayValue ?: "-"
            val isFavorite = favoriteTeamId.isNotEmpty() && entry.team.id == favoriteTeamId

            StandingsTeamRow(
                rank = index + 1,
                isTopTier = index == 0,
                entry = entry,
                col1 = "$wins-$losses",
                col2 = diff,
                col3 = pct,
                col2Width = 42.dp,
                col3Width = 46.dp,
                isFavorite = isFavorite,
                onClick = { onTeamClick(entry) }
            )

            if (index < sortedEntries.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 52.dp, end = BasketbolSpacing.md)
                )
            }
        }
    }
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
            NbaCupStandingsContent(
                cupConferences = sampleCup,
                events = emptyList(),
                favoriteTeamId = "8"
            )
        }
    }
}
