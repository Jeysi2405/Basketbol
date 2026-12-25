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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.EastConferenceIcon
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.components.WestConferenceIcon
import com.basketbol.app.ui.theme.BasketbolMotion

private enum class TeamConferenceFilter(val label: String) {
    ALL("All"),
    EAST("East"),
    WEST("West")
}

private val EAST_TEAM_ABBRS = setOf(
    "ATL", "BOS", "BKN", "BRK", "CHA", "CHI", "CLE", "DET",
    "IND", "MIA", "MIL", "NYK", "NY", "ORL", "PHI", "TOR", "WAS", "WSH"
)

private val WEST_TEAM_ABBRS = setOf(
    "DAL", "DEN", "GSW", "GS", "HOU", "LAC", "LAL", "MEM",
    "MIN", "NOP", "NO", "OKC", "PHX", "PHO", "POR", "SAC", "SAS", "SA", "UTA", "UTAH"
)

private fun teamConferenceOf(abbreviation: String): TeamConferenceFilter? {
    val norm = abbreviation.trim().uppercase()
    return when (norm) {
        in EAST_TEAM_ABBRS -> TeamConferenceFilter.EAST
        in WEST_TEAM_ABBRS -> TeamConferenceFilter.WEST
        else -> null
    }
}

private fun teamNickname(team: NbaTeamInfo): String {
    val display = team.displayName.trim()
    val loc = team.location.trim()
    if (display.isEmpty()) return team.abbreviation
    if (loc.isNotEmpty() && display.startsWith(loc, ignoreCase = true)) {
        val stripped = display.substring(loc.length).trim()
        if (stripped.isNotEmpty()) return stripped
    }
    return display
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamsScreen(
    teams: List<NbaTeamInfo>,
    isLoading: Boolean,
    errorMessage: String? = null,
    favoriteTeamId: String = "",
    onRefresh: () -> Unit,
    onTeamClick: (NbaTeamInfo) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedConference by remember { mutableStateOf(TeamConferenceFilter.ALL) }

    val favoriteTeam = remember(teams, favoriteTeamId) {
        if (favoriteTeamId.isEmpty()) null else teams.find { it.id == favoriteTeamId }
    }

    val filteredTeams = remember(teams, searchQuery, selectedConference) {
        val query = searchQuery.trim()
        teams
            .filter { team ->
                selectedConference == TeamConferenceFilter.ALL ||
                    teamConferenceOf(team.abbreviation) == selectedConference
            }
            .filter { team ->
                if (query.isEmpty()) {
                    true
                } else {
                    team.displayName.contains(query, ignoreCase = true) ||
                        team.abbreviation.contains(query, ignoreCase = true) ||
                        team.location.contains(query, ignoreCase = true)
                }
            }
            .sortedBy { teamNickname(it) }
    }

    val isSearching = searchQuery.isNotBlank()
    val showFavoriteSpotlight = favoriteTeam != null && !isSearching && (
        selectedConference == TeamConferenceFilter.ALL ||
            teamConferenceOf(favoriteTeam.abbreviation) == selectedConference
        )
    val gridTeams = remember(filteredTeams, showFavoriteSpotlight, favoriteTeamId) {
        if (showFavoriteSpotlight) {
            filteredTeams.filter { it.id != favoriteTeamId }
        } else {
            filteredTeams
        }
    }
    val teamRows = remember(gridTeams) { gridTeams.chunked(2) }
    val isRefreshing = isLoading && teams.isNotEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(title = "Teams")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (teams.isNotEmpty() || searchQuery.isNotEmpty()) {
                TeamSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
                ConferenceFilterBar(
                    selected = selectedConference,
                    onSelect = { selectedConference = it }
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
                    isLoading && teams.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    teams.isEmpty() -> {
                        StateMessage(
                            message = errorMessage ?: "No teams available",
                            icon = Icons.Outlined.FavoriteBorder,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    filteredTeams.isEmpty() -> {
                        StateMessage(
                            message = if (isSearching) {
                                "No teams matching \"${searchQuery.trim()}\""
                            } else {
                                "No teams in this conference"
                            },
                            icon = Icons.Outlined.Search,
                            actionLabel = if (isSearching) "Clear search" else "Show all teams",
                            onAction = {
                                searchQuery = ""
                                selectedConference = TeamConferenceFilter.ALL
                            },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        val navBottomPadding = LocalFloatingNavBarBottomPadding.current
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = 6.dp,
                                bottom = navBottomPadding + 16.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (showFavoriteSpotlight && favoriteTeam != null) {
                                item(key = "favorite_team_spotlight") {
                                    FavoriteTeamCard(
                                        team = favoriteTeam,
                                        onClick = { onTeamClick(favoriteTeam) }
                                    )
                                }
                            }

                            item(key = "teams_section_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            start = 18.dp,
                                            end = 18.dp,
                                            top = if (showFavoriteSpotlight) 4.dp else 2.dp,
                                            bottom = 2.dp
                                        ),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            isSearching -> "RESULTS"
                                            selectedConference == TeamConferenceFilter.EAST -> "EASTERN CONFERENCE"
                                            selectedConference == TeamConferenceFilter.WEST -> "WESTERN CONFERENCE"
                                            else -> "ALL FRANCHISES"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        letterSpacing = 0.6.sp
                                    )
                                    val count = filteredTeams.size
                                    Text(
                                        text = if (count == 1) "1 team" else "$count teams",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            items(
                                items = teamRows,
                                key = { pair -> pair.joinToString("_") { it.id } }
                            ) { pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { team ->
                                        TeamGridCard(
                                            team = team,
                                            isFavorite = favoriteTeamId.isNotEmpty() && team.id == favoriteTeamId,
                                            onClick = { onTeamClick(team) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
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
private fun TeamSearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val fieldShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .height(46.dp)
            .clip(fieldShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, fieldShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search teams or cities",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun ConferenceFilterBar(
    selected: TeamConferenceFilter,
    onSelect: (TeamConferenceFilter) -> Unit
) {
    val trackShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, trackShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TeamConferenceFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            val pillShape = RoundedCornerShape(10.dp)
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(
                    durationMillis = BasketbolMotion.DURATION_MICRO,
                    easing = BasketbolMotion.StandardEmphasized
                ),
                label = "teams_conf_bg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(pillBg)
                    .clickable { onSelect(filter) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                when (filter) {
                    TeamConferenceFilter.EAST -> EastConferenceIcon(modifier = Modifier.size(16.dp))
                    TeamConferenceFilter.WEST -> WestConferenceIcon(modifier = Modifier.size(16.dp))
                    TeamConferenceFilter.ALL -> Unit
                }
                Text(
                    text = filter.label,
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
private fun FavoriteTeamCard(
    team: NbaTeamInfo,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "FAVORITE TEAM",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.6.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = team.logos.firstOrNull()?.href,
                contentDescription = team.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = team.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Roster • Jerseys • Logo History",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TeamGridCard(
    team: NbaTeamInfo,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(18.dp)
    val nickname = remember(team) { teamNickname(team) }
    val subtitle = remember(team) {
        val loc = team.location.trim()
        val abbr = team.abbreviation.trim()
        when {
            loc.isNotEmpty() && !loc.equals(nickname, ignoreCase = true) -> loc
            abbr.isNotEmpty() -> abbr
            else -> ""
        }
    }

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (isFavorite) {
                    MaterialTheme.colorScheme.outline
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        if (team.abbreviation.isNotEmpty()) {
            Text(
                text = team.abbreviation,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        if (isFavorite) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Favorite team",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(13.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AsyncImage(
                model = team.logos.firstOrNull()?.href,
                contentDescription = team.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = nickname,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
