package com.basketbol.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

enum class PlayerTeamFilter(val label: String) {
    ALL("All"),
    AWAY("Away"),
    HOME("Home")
}

enum class PlayerRoleFilter(val label: String) {
    ALL("All"),
    STARTERS("Starters"),
    BENCH("Bench")
}

enum class PlayerStatSort(val label: String, val statKey: String?) {
    DEFAULT("Default", null),
    PTS("Pts", "PTS"),
    REB("Reb", "REB"),
    AST("Ast", "AST")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerInfoScreen(
    gameTitle: String,
    statusLabel: String = "",
    isGameLive: Boolean = false,
    scoreSummary: String = "",
    awayTeamId: String = "",
    homeTeamId: String = "",
    teamPlayers: List<TeamPlayerStats>,
    isLoading: Boolean,
    errorMessage: String? = null,
    lastUpdatedMillis: Long? = null,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit
) {
    var selectedTeamFilter by remember { mutableStateOf(PlayerTeamFilter.ALL) }
    var selectedRoleFilter by remember { mutableStateOf(PlayerRoleFilter.ALL) }
    var selectedStatSort by remember { mutableStateOf(PlayerStatSort.DEFAULT) }
    var isCompact by remember { mutableStateOf(false) }

    val hasActiveFilter = selectedTeamFilter != PlayerTeamFilter.ALL ||
            selectedRoleFilter != PlayerRoleFilter.ALL ||
            selectedStatSort != PlayerStatSort.DEFAULT

    val activeFilterSummary = remember(selectedTeamFilter, selectedRoleFilter, selectedStatSort) {
        val parts = mutableListOf<String>()
        if (selectedTeamFilter != PlayerTeamFilter.ALL) {
            parts.add(selectedTeamFilter.label)
        }
        if (selectedRoleFilter != PlayerRoleFilter.ALL) {
            parts.add(selectedRoleFilter.label)
        }
        if (selectedStatSort != PlayerStatSort.DEFAULT) {
            parts.add("Sorted by ${selectedStatSort.label}")
        }
        if (parts.isEmpty()) "Showing all players" else "Showing ${parts.joinToString(" · ")}"
    }

    val filteredTeams = remember(teamPlayers, selectedTeamFilter, awayTeamId, homeTeamId) {
        when (selectedTeamFilter) {
            PlayerTeamFilter.ALL -> teamPlayers
            PlayerTeamFilter.AWAY -> teamPlayers.filterIndexed { index, group ->
                when {
                    awayTeamId.isNotEmpty() && group.team.id.isNotEmpty() -> group.team.id == awayTeamId
                    else -> index == 0
                }
            }
            PlayerTeamFilter.HOME -> teamPlayers.filterIndexed { index, group ->
                when {
                    homeTeamId.isNotEmpty() && group.team.id.isNotEmpty() -> group.team.id == homeTeamId
                    else -> index == 1
                }
            }
        }
    }

    var isRefreshPressed by remember { mutableStateOf(false) }
    val refreshScale by animateFloatAsState(
        targetValue = if (isRefreshPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "player_refresh_press_scale"
    )

    var isDensityPressed by remember { mutableStateOf(false) }
    val densityScale by animateFloatAsState(
        targetValue = if (isDensityPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "player_density_press_scale"
    )

    var isResetPressed by remember { mutableStateOf(false) }
    val resetScale by animateFloatAsState(
        targetValue = if (isResetPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "player_reset_press_scale"
    )

    val cardPadding by animateDpAsState(
        targetValue = if (isCompact) 12.dp else 16.dp,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "player_card_padding_anim"
    )

    val listSpacing by animateDpAsState(
        targetValue = if (isCompact) 8.dp else 12.dp,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "player_list_spacing_anim"
    )

    val liveHeaderLine = listOf(statusLabel, scoreSummary)
        .filter { it.isNotEmpty() }
        .joinToString(" · ")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Text(
                        text = gameTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(
                            text = "Back",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    Text(
                        text = "Refresh",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .graphicsLayer {
                                scaleX = refreshScale
                                scaleY = refreshScale
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isRefreshPressed = true
                                        val released = tryAwaitRelease()
                                        isRefreshPressed = false
                                        if (released) {
                                            onRefresh()
                                        }
                                    }
                                )
                            }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (liveHeaderLine.isNotEmpty()) {
                Text(
                    text = liveHeaderLine,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isGameLive) FontWeight.Medium else FontWeight.Normal,
                    color = if (isGameLive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerTeamFilter.entries.forEach { filter ->
                        val isSelected = selectedTeamFilter == filter
                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                            label = "player_team_filter_color"
                        )

                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                            color = labelColor,
                            modifier = Modifier
                                .clickable { selectedTeamFilter = filter }
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = if (isCompact) "Compact" else "Standard",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (isCompact) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = densityScale
                            scaleY = densityScale
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isDensityPressed = true
                                    val released = tryAwaitRelease()
                                    isDensityPressed = false
                                    if (released) {
                                        isCompact = !isCompact
                                    }
                                }
                            )
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerRoleFilter.entries.forEach { roleFilter ->
                    val isSelected = selectedRoleFilter == roleFilter
                    val roleColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                        label = "player_role_filter_color"
                    )

                    Text(
                        text = roleFilter.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = roleColor,
                        modifier = Modifier
                            .clickable { selectedRoleFilter = roleFilter }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerStatSort.entries.forEach { statSort ->
                    val isSelected = selectedStatSort == statSort
                    val statLabelColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                        label = "player_stat_sort_color"
                    )

                    Text(
                        text = statSort.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = statLabelColor,
                        modifier = Modifier
                            .clickable { selectedStatSort = statSort }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeFilterSummary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                if (hasActiveFilter) {
                    Text(
                        text = "Reset filters",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = resetScale
                                scaleY = resetScale
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isResetPressed = true
                                        val released = tryAwaitRelease()
                                        isResetPressed = false
                                        if (released) {
                                            selectedTeamFilter = PlayerTeamFilter.ALL
                                            selectedRoleFilter = PlayerRoleFilter.ALL
                                            selectedStatSort = PlayerStatSort.DEFAULT
                                        }
                                    }
                                )
                            }
                            .padding(start = 12.dp, top = 2.dp, bottom = 2.dp)
                    )
                }
            }

            PlayerLastUpdatedLabel(lastUpdatedMillis = lastUpdatedMillis)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (isLoading && teamPlayers.isEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (filteredTeams.isEmpty()) {
                    Text(
                        text = "Player stats not available yet",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(listSpacing)
                    ) {
                        filteredTeams.forEachIndexed { index, teamGroup ->
                            val sideLabel = when {
                                awayTeamId.isNotEmpty() && teamGroup.team.id == awayTeamId -> "Away"
                                homeTeamId.isNotEmpty() && teamGroup.team.id == homeTeamId -> "Home"
                                index == 0 -> "Away"
                                index == 1 -> "Home"
                                else -> ""
                            }

                            val statGroup = teamGroup.statistics.firstOrNull()
                            val statNames = statGroup?.names.orEmpty()
                            val sortKey = selectedStatSort.statKey
                            val sortIndex = if (sortKey != null) statNames.indexOf(sortKey) else -1

                            val roleFiltered = statGroup?.athletes.orEmpty().filter { athleteStat ->
                                when (selectedRoleFilter) {
                                    PlayerRoleFilter.ALL -> true
                                    PlayerRoleFilter.STARTERS -> athleteStat.starter
                                    PlayerRoleFilter.BENCH -> !athleteStat.starter
                                }
                            }

                            val athletes = if (sortIndex != -1) {
                                roleFiltered.sortedByDescending { athleteStat ->
                                    athleteStat.stats.getOrNull(sortIndex)?.toIntOrNull() ?: Int.MIN_VALUE
                                }
                            } else {
                                roleFiltered
                            }

                            val playerCountText = if (athletes.size == 1) {
                                "1 player"
                            } else {
                                "${athletes.size} players"
                            }
                            val headerSubline = listOf(sideLabel, playerCountText)
                                .filter { it.isNotEmpty() }
                                .joinToString(" · ")

                            item(key = "header_${teamGroup.team.id.ifEmpty { index.toString() }}") {
                                Column(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                                    Text(
                                        text = teamGroup.team.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = headerSubline,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            items(athletes, key = { "${teamGroup.team.id}_${it.athlete.id}" }) { athleteStat ->
                                PlayerStatCard(
                                    athleteStat = athleteStat,
                                    statNames = statNames,
                                    focusedStatKey = sortKey,
                                    cardPadding = cardPadding
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerStatCard(
    athleteStat: AthleteStat,
    statNames: List<String>,
    focusedStatKey: String? = null,
    cardPadding: Dp = 16.dp
) {
    fun getStat(label: String): String {
        val index = statNames.indexOf(label)
        return if (index != -1 && index < athleteStat.stats.size) athleteStat.stats[index] else "-"
    }

    val jersey = athleteStat.athlete.jersey.ifEmpty { "-" }
    val pos = athleteStat.athlete.position?.abbreviation ?: "-"
    val metaLine = if (athleteStat.starter) {
        "#$jersey · $pos · Starter"
    } else {
        "#$jersey · $pos"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(cardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = athleteStat.athlete.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatItem(label = "Min", value = getStat("MIN"))
                StatItem(
                    label = "Pts",
                    value = getStat("PTS"),
                    isFocused = focusedStatKey == "PTS"
                )
                StatItem(
                    label = "Reb",
                    value = getStat("REB"),
                    isFocused = focusedStatKey == "REB"
                )
                StatItem(
                    label = "Ast",
                    value = getStat("AST"),
                    isFocused = focusedStatKey == "AST"
                )
            }
        }
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    isFocused: Boolean = false
) {
    var highlighted by remember { mutableStateOf(false) }
    var previousValue by remember { mutableStateOf(value) }

    LaunchedEffect(value) {
        if (value != previousValue) {
            previousValue = value
            highlighted = true
            delay(150L)
            highlighted = false
        }
    }

    val valueColor by animateColorAsState(
        targetValue = if (highlighted || isFocused) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "stat_value_color"
    )

    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Normal,
            color = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlayerLastUpdatedLabel(lastUpdatedMillis: Long?) {
    if (lastUpdatedMillis == null) return
    var nowMillis by remember(lastUpdatedMillis) { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(lastUpdatedMillis) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(5_000L)
        }
    }

    val elapsedSec = ((nowMillis - lastUpdatedMillis) / 1000L).coerceAtLeast(0L)
    val label = if (elapsedSec < 5L) "Updated just now" else "Updated ${elapsedSec}s ago"

    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
    )
}
