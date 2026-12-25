package com.basketbol.app

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.RosterListSkeleton
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolMotion
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    teams: List<NbaTeamInfo>,
    events: List<NbaEvent>,
    leaders: List<NbaLeaderCategory>,
    isLeadersLoading: Boolean,
    newsArticles: List<NbaNewsArticle>,
    isNewsLoading: Boolean,
    injuryGroups: List<TeamInjuryGroup>,
    isInjuriesLoading: Boolean,
    searchQuery: String,
    searchPlayers: List<PlayerProfileTarget>,
    isSearching: Boolean,
    compareLeftPlayer: PlayerProfileDetails?,
    compareRightPlayer: PlayerProfileDetails?,
    isComparePlayerLoading: Boolean,
    compareLeftTeam: NbaTeamInfo?,
    compareRightTeam: NbaTeamInfo?,
    compareLeftTeamLive: TeamLiveProfileExtras,
    compareRightTeamLive: TeamLiveProfileExtras,
    compareLeftTeamHistory: FranchiseHistory?,
    compareRightTeamHistory: FranchiseHistory?,
    isCompareTeamLoading: Boolean,
    comparePickerResults: List<PlayerProfileTarget>,
    isComparePickerSearching: Boolean,
    timeZone: TimeZone = PH_TIME_ZONE,
    onSearchQueryChange: (String) -> Unit,
    onRefreshExplore: () -> Unit,
    onTeamClick: (NbaTeamInfo) -> Unit,
    onPlayerClick: (PlayerProfileTarget) -> Unit,
    onGameClick: (NbaEvent) -> Unit,
    onSearchComparePlayers: (String) -> Unit,
    onSelectComparePlayer: (slot: Int, target: PlayerProfileTarget) -> Unit,
    onSwapComparePlayers: () -> Unit,
    onSelectCompareTeam: (slot: Int, team: NbaTeamInfo) -> Unit,
    onSwapCompareTeams: () -> Unit
) {
    val navBottomPadding = LocalFloatingNavBarBottomPadding.current
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Leaders, 1=News, 2=Injuries, 3=Compare
    var selectedLeaderCatName by remember { mutableStateOf("pointsPerGame") }
    var selectedInjuryStatus by remember { mutableStateOf("All") }
    var injuryTeamFilter by remember { mutableStateOf("") }
    var compareMode by remember { mutableIntStateOf(0) } // 0=Players, 1=Teams
    var comparePlayersUseCareer by remember { mutableStateOf(false) }
    var compareTeamsAllTime by remember { mutableStateOf(false) }
    var activePlayerPickerSlot by remember { mutableStateOf<Int?>(null) }
    var activeTeamPickerSlot by remember { mutableStateOf<Int?>(null) }

    val matchingTeams = remember(teams, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            emptyList()
        } else {
            teams.filter {
                it.displayName.contains(q, ignoreCase = true) ||
                    it.abbreviation.contains(q, ignoreCase = true) ||
                    it.location.contains(q, ignoreCase = true)
            }
        }
    }

    val isRefreshing = (selectedTab == 0 && isLeadersLoading && leaders.isNotEmpty()) ||
        (selectedTab == 1 && isNewsLoading && newsArticles.isNotEmpty()) ||
        (selectedTab == 2 && isInjuriesLoading && injuryGroups.isNotEmpty())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(title = "Explore")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Global Search Bar (Players & Teams)
            ExploreSearchField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = "Search any NBA player or team...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (searchQuery.isNotBlank()) {
                // Global Search Results View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        top = 8.dp,
                        bottom = navBottomPadding + 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchingTeams.isNotEmpty()) {
                        item(key = "search_teams_hdr") {
                            ExploreSectionLabel("TEAMS (${matchingTeams.size})")
                        }
                        item(key = "search_teams_card") {
                            val cardShape = RoundedCornerShape(18.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(cardShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                            ) {
                                matchingTeams.forEachIndexed { idx, team ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onTeamClick(team) }
                                            .padding(horizontal = 14.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val logo = team.logos.firstOrNull()?.href.orEmpty()
                                        if (logo.isNotEmpty()) {
                                            AsyncImage(
                                                model = logo,
                                                contentDescription = team.displayName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(30.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = team.displayName,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Text(
                                                text = team.abbreviation,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = PhosphorIcons.CaretRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    if (idx < matchingTeams.lastIndex) {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.padding(start = 56.dp, end = 14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "search_players_hdr") {
                        ExploreSectionLabel(
                            if (isSearching) "SEARCHING NBA PLAYERS..." else "NBA PLAYERS (${searchPlayers.size})"
                        )
                    }

                    when {
                        isSearching && searchPlayers.isEmpty() -> {
                            item(key = "search_loading") {
                                RosterListSkeleton(count = 5)
                            }
                        }
                        searchPlayers.isEmpty() && matchingTeams.isEmpty() -> {
                            item(key = "search_empty") {
                                StateMessage(
                                    message = "No players or teams found for \"$searchQuery\"",
                                    icon = PhosphorIcons.MagnifyingGlass,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp)
                                )
                            }
                        }
                        searchPlayers.isNotEmpty() -> {
                            item(key = "search_players_card") {
                                val cardShape = RoundedCornerShape(18.dp)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .clip(cardShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                                ) {
                                    searchPlayers.forEachIndexed { idx, player ->
                                        SearchPlayerRow(
                                            player = player,
                                            onClick = { onPlayerClick(player) }
                                        )
                                        if (idx < searchPlayers.lastIndex) {
                                            HorizontalDivider(
                                                thickness = 1.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant,
                                                modifier = Modifier.padding(start = 64.dp, end = 14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // 4-Tab Explore Switcher
                Spacer(modifier = Modifier.height(6.dp))
                ExploreSegmentedBar(
                    tabs = listOf("Leaders", "News", "Injuries", "Compare"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefreshExplore,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        // 0 = LEAGUE LEADERS
                        0 -> {
                            val orderedCatMeta = remember {
                                listOf(
                                    "pointsPerGame" to "PPG",
                                    "reboundsPerGame" to "RPG",
                                    "assistsPerGame" to "APG",
                                    "stealsPerGame" to "SPG",
                                    "blocksPerGame" to "BPG",
                                    "3PointsMadePerGame" to "3PM",
                                    "fieldGoalPercentage" to "FG%",
                                    "3PointPct" to "3P%",
                                    "FreeThrowPct" to "FT%",
                                    "PER" to "PER",
                                    "doubleDouble" to "DD2",
                                    "minutesPerGame" to "MIN"
                                )
                            }
                            val availableCats = remember(leaders) {
                                orderedCatMeta.mapNotNull { (key, shortLbl) ->
                                    leaders.find { it.name.equals(key, ignoreCase = true) }?.let { shortLbl to it }
                                }
                            }
                            val activeCategory = remember(availableCats, selectedLeaderCatName) {
                                availableCats.find { it.second.name.equals(selectedLeaderCatName, ignoreCase = true) }?.second
                                    ?: availableCats.firstOrNull()?.second
                            }

                            when {
                                isLeadersLoading && leaders.isEmpty() -> {
                                    RosterListSkeleton(count = 8)
                                }
                                availableCats.isEmpty() -> {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        StateMessage(
                                            message = "Unable to load NBA league leaders",
                                            icon = PhosphorIcons.Ranking,
                                            actionLabel = "Retry",
                                            onAction = onRefreshExplore,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                                else -> {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            top = 6.dp,
                                            bottom = navBottomPadding + 20.dp
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        item(key = "leader_cat_chips") {
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                items(availableCats, key = { it.second.name }) { (shortLbl, cat) ->
                                                    ExploreFilterChip(
                                                        label = shortLbl,
                                                        selected = activeCategory?.name == cat.name,
                                                        onClick = { selectedLeaderCatName = cat.name }
                                                    )
                                                }
                                            }
                                        }

                                        if (activeCategory != null) {
                                            item(key = "leader_cat_title") {
                                                ExploreSectionLabel(
                                                    "${activeCategory.displayName.uppercase(Locale.US)} • TOP ${activeCategory.leaders.size}"
                                                )
                                            }
                                            item(key = "leader_list_${activeCategory.name}") {
                                                val cardShape = RoundedCornerShape(18.dp)
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp)
                                                        .clip(cardShape)
                                                        .background(MaterialTheme.colorScheme.surface)
                                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                                                ) {
                                                    activeCategory.leaders.forEachIndexed { idx, entry ->
                                                        LeaderRowItem(
                                                            rank = idx + 1,
                                                            entry = entry,
                                                            onClick = {
                                                                val ath = entry.athlete ?: return@LeaderRowItem
                                                                if (ath.id.isNotBlank()) {
                                                                    val headshot = ath.headshot?.href?.ifBlank { null }
                                                                        ?: "https://a.espncdn.com/i/headshots/nba/players/full/${ath.id}.png"
                                                                    onPlayerClick(
                                                                        PlayerProfileTarget(
                                                                            id = ath.id,
                                                                            displayName = ath.displayName,
                                                                            jersey = ath.jersey,
                                                                            position = ath.position?.abbreviation.orEmpty(),
                                                                            headshotUrl = headshot,
                                                                            teamId = entry.team?.id.orEmpty(),
                                                                            teamName = entry.team?.displayName.orEmpty(),
                                                                            teamAbbr = entry.team?.abbreviation.orEmpty(),
                                                                            teamLogo = entry.team?.logos?.firstOrNull()?.href.orEmpty()
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                        )
                                                        if (idx < activeCategory.leaders.lastIndex) {
                                                            HorizontalDivider(
                                                                thickness = 1.dp,
                                                                color = MaterialTheme.colorScheme.outlineVariant,
                                                                modifier = Modifier.padding(start = 74.dp, end = 14.dp)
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

                        // 1 = NBA NEWS HUB
                        1 -> {
                            when {
                                isNewsLoading && newsArticles.isEmpty() -> {
                                    RosterListSkeleton(count = 6)
                                }
                                newsArticles.isEmpty() -> {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        StateMessage(
                                            message = "No NBA news available right now",
                                            icon = PhosphorIcons.Newspaper,
                                            actionLabel = "Retry",
                                            onAction = onRefreshExplore,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                                else -> {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            top = 8.dp,
                                            bottom = navBottomPadding + 20.dp
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(
                                            newsArticles,
                                            key = { it.id.ifBlank { it.headline } }
                                        ) { article ->
                                            NewsArticleCard(
                                                article = article,
                                                timeZone = timeZone,
                                                onClick = {
                                                    if (article.webUrl.isNotBlank()) {
                                                        runCatching {
                                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.webUrl))
                                                            context.startActivity(intent)
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2 = LEAGUE-WIDE INJURY HUB
                        2 -> {
                            val filteredGroups = remember(injuryGroups, selectedInjuryStatus, injuryTeamFilter) {
                                val q = injuryTeamFilter.trim()
                                injuryGroups.mapNotNull { grp ->
                                    if (q.isNotBlank() && !grp.displayName.contains(q, ignoreCase = true)) {
                                        return@mapNotNull null
                                    }
                                    val matchingInjuries = grp.injuries.filter { inj ->
                                        when (selectedInjuryStatus) {
                                            "Out" -> inj.status.equals("Out", ignoreCase = true)
                                            "Day-To-Day" -> inj.status.contains("Day", ignoreCase = true) ||
                                                inj.status.contains("Questionable", ignoreCase = true)
                                            else -> true
                                        }
                                    }
                                    if (matchingInjuries.isEmpty()) null else grp.copy(injuries = matchingInjuries)
                                }
                            }

                            when {
                                isInjuriesLoading && injuryGroups.isEmpty() -> {
                                    RosterListSkeleton(count = 7)
                                }
                                injuryGroups.isEmpty() -> {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        StateMessage(
                                            message = "Unable to load NBA injury report",
                                            icon = PhosphorIcons.FirstAid,
                                            actionLabel = "Retry",
                                            onAction = onRefreshExplore,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                                else -> {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            top = 8.dp,
                                            bottom = navBottomPadding + 20.dp
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        item(key = "injury_controls") {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    listOf("All", "Out", "Day-To-Day").forEach { st ->
                                                        ExploreFilterChip(
                                                            label = st,
                                                            selected = selectedInjuryStatus == st,
                                                            onClick = { selectedInjuryStatus = st }
                                                        )
                                                    }
                                                }
                                                ExploreSearchField(
                                                    value = injuryTeamFilter,
                                                    onValueChange = { injuryTeamFilter = it },
                                                    placeholder = "Filter by team name...",
                                                    modifier = Modifier.padding(horizontal = 16.dp)
                                                )
                                            }
                                        }

                                        if (filteredGroups.isEmpty()) {
                                            item(key = "injury_none") {
                                                StateMessage(
                                                    message = "No injuries match this filter",
                                                    icon = PhosphorIcons.FirstAid,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 32.dp)
                                                )
                                            }
                                        } else {
                                            items(filteredGroups, key = { it.id.ifBlank { it.displayName } }) { group ->
                                                TeamInjuryReportCard(
                                                    group = group,
                                                    onPlayerClick = onPlayerClick
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3 = PLAYER & TEAM COMPARE TOOL
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    top = 8.dp,
                                    bottom = navBottomPadding + 24.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item(key = "compare_mode_bar") {
                                    ExploreSegmentedBar(
                                        tabs = listOf("Compare Players", "Compare Teams"),
                                        selectedIndex = compareMode,
                                        onSelect = { compareMode = it }
                                    )
                                }

                                if (compareMode == 0) {
                                    item(key = "compare_player_slots") {
                                        ComparePlayerSelectorsCard(
                                            left = compareLeftPlayer,
                                            right = compareRightPlayer,
                                            onPickLeft = { activePlayerPickerSlot = 0 },
                                            onPickRight = { activePlayerPickerSlot = 1 },
                                            onSwap = onSwapComparePlayers
                                        )
                                    }

                                    if (isComparePlayerLoading) {
                                        item(key = "compare_p_loading") {
                                            RosterListSkeleton(count = 4)
                                        }
                                    } else if (compareLeftPlayer != null && compareRightPlayer != null) {
                                        item(key = "compare_p_scope") {
                                            ExploreSegmentedBar(
                                                tabs = listOf("2026–27 Season", "Career Averages"),
                                                selectedIndex = if (comparePlayersUseCareer) 1 else 0,
                                                onSelect = { comparePlayersUseCareer = it == 1 }
                                            )
                                        }
                                        item(key = "compare_p_bars") {
                                            val rows = remember(compareLeftPlayer, compareRightPlayer, comparePlayersUseCareer) {
                                                buildPlayerComparisonRows(
                                                    compareLeftPlayer,
                                                    compareRightPlayer,
                                                    useCareer = comparePlayersUseCareer
                                                )
                                            }
                                            val (leftColor, rightColor) = remember(compareLeftPlayer.teamAbbr, compareRightPlayer.teamAbbr) {
                                                resolveMatchupColors(
                                                    compareLeftPlayer.teamAbbr.ifBlank { "LAL" },
                                                    compareRightPlayer.teamAbbr.ifBlank { "BOS" }
                                                )
                                            }
                                            DualComparisonBarsCard(
                                                title = if (comparePlayersUseCareer) "CAREER AVERAGES" else "2026–27 SEASON AVERAGES",
                                                leftLabel = compareLeftPlayer.displayName.substringAfterLast(" "),
                                                rightLabel = compareRightPlayer.displayName.substringAfterLast(" "),
                                                leftColor = leftColor,
                                                rightColor = rightColor,
                                                rows = rows
                                            )
                                        }
                                        item(key = "compare_p_awards") {
                                            ComparePlayersBioSummaryCard(
                                                left = compareLeftPlayer,
                                                right = compareRightPlayer
                                            )
                                        }
                                    } else {
                                        item(key = "compare_p_hint") {
                                            StateMessage(
                                                message = "Pick any two NBA players above to compare season stats, career averages, and accolades side by side",
                                                icon = PhosphorIcons.ArrowsLeftRight,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 28.dp)
                                            )
                                        }
                                    }
                                } else {
                                    item(key = "compare_team_slots") {
                                        CompareTeamSelectorsCard(
                                            left = compareLeftTeam,
                                            right = compareRightTeam,
                                            leftRecord = compareLeftTeamLive.overallRecord,
                                            rightRecord = compareRightTeamLive.overallRecord,
                                            onPickLeft = { activeTeamPickerSlot = 0 },
                                            onPickRight = { activeTeamPickerSlot = 1 },
                                            onSwap = onSwapCompareTeams
                                        )
                                    }

                                    if (isCompareTeamLoading) {
                                        item(key = "compare_t_loading") {
                                            RosterListSkeleton(count = 4)
                                        }
                                    } else if (compareLeftTeam != null && compareRightTeam != null) {
                                        item(key = "compare_t_scope") {
                                            ExploreSegmentedBar(
                                                tabs = listOf("2026–27 Season", "All-Time History"),
                                                selectedIndex = if (compareTeamsAllTime) 1 else 0,
                                                onSelect = { compareTeamsAllTime = it == 1 }
                                            )
                                        }
                                        item(key = "compare_t_bars") {
                                            val rows = remember(
                                                compareLeftTeamLive,
                                                compareRightTeamLive,
                                                compareLeftTeamHistory,
                                                compareRightTeamHistory,
                                                compareTeamsAllTime
                                            ) {
                                                buildTeamComparisonRows(
                                                    compareLeftTeamLive,
                                                    compareRightTeamLive,
                                                    compareLeftTeamHistory,
                                                    compareRightTeamHistory,
                                                    showAllTime = compareTeamsAllTime
                                                )
                                            }
                                            val (leftColor, rightColor) = remember(compareLeftTeam.abbreviation, compareRightTeam.abbreviation) {
                                                resolveMatchupColors(compareLeftTeam.abbreviation, compareRightTeam.abbreviation)
                                            }
                                            DualComparisonBarsCard(
                                                title = if (compareTeamsAllTime) "ALL-TIME FRANCHISE COMPARISON" else "2026–27 TEAM STATS",
                                                leftLabel = compareLeftTeam.abbreviation,
                                                rightLabel = compareRightTeam.abbreviation,
                                                leftColor = leftColor,
                                                rightColor = rightColor,
                                                rows = rows
                                            )
                                        }

                                        val h2hGames = events.filter { ev ->
                                            val ids = ev.competitions.firstOrNull()?.competitors?.map { it.team.id }.orEmpty()
                                            compareLeftTeam.id in ids && compareRightTeam.id in ids
                                        }.take(5)
                                        if (h2hGames.isNotEmpty()) {
                                            item(key = "compare_t_h2h") {
                                                CompareHeadToHeadCard(
                                                    games = h2hGames,
                                                    timeZone = timeZone,
                                                    onGameClick = onGameClick
                                                )
                                            }
                                        }
                                    } else {
                                        item(key = "compare_t_hint") {
                                            StateMessage(
                                                message = "Pick any two NBA teams above to compare live season stats, all-time franchise history, and head-to-head games",
                                                icon = PhosphorIcons.ArrowsLeftRight,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 28.dp)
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

    // Player Picker Sheet for Compare
    val playerSlot = activePlayerPickerSlot
    if (playerSlot != null) {
        val quickStars = remember(leaders) {
            leaders.firstOrNull { it.name == "pointsPerGame" }?.leaders.orEmpty().mapNotNull { entry ->
                val ath = entry.athlete ?: return@mapNotNull null
                if (ath.id.isBlank()) return@mapNotNull null
                PlayerProfileTarget(
                    id = ath.id,
                    displayName = ath.displayName,
                    jersey = ath.jersey,
                    position = ath.position?.abbreviation.orEmpty(),
                    headshotUrl = ath.headshot?.href?.ifBlank { null }
                        ?: "https://a.espncdn.com/i/headshots/nba/players/full/${ath.id}.png",
                    teamId = entry.team?.id.orEmpty(),
                    teamName = entry.team?.displayName.orEmpty(),
                    teamAbbr = entry.team?.abbreviation.orEmpty(),
                    teamLogo = entry.team?.logos?.firstOrNull()?.href.orEmpty()
                )
            }
        }
        ComparePlayerPickerSheet(
            quickStars = quickStars,
            searchResults = comparePickerResults,
            isSearching = isComparePickerSearching,
            onSearch = onSearchComparePlayers,
            onSelect = { target ->
                onSelectComparePlayer(playerSlot, target)
                activePlayerPickerSlot = null
            },
            onDismiss = { activePlayerPickerSlot = null }
        )
    }

    // Team Picker Sheet for Compare
    val teamSlot = activeTeamPickerSlot
    if (teamSlot != null) {
        CompareTeamPickerSheet(
            teams = teams,
            onSelect = { team ->
                onSelectCompareTeam(teamSlot, team)
                activeTeamPickerSlot = null
            },
            onDismiss = { activeTeamPickerSlot = null }
        )
    }
}

@Composable
private fun ExploreSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = PhosphorIcons.MagnifyingGlass,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                imageVector = PhosphorIcons.X,
                contentDescription = "Clear search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onValueChange("") }
            )
        }
    }
}

@Composable
private fun ExploreSegmentedBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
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
        tabs.forEachIndexed { idx, title ->
            val isSelected = idx == selectedIndex
            val pillShape = RoundedCornerShape(10.dp)
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(
                    durationMillis = BasketbolMotion.DURATION_MICRO,
                    easing = BasketbolMotion.StandardEmphasized
                ),
                label = "explore_tab_bg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(pillBg)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExploreFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun ExploreSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
    )
}

@Composable
private fun SearchPlayerRow(
    player: PlayerProfileTarget,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (player.headshotUrl.isNotBlank()) {
            AsyncImage(
                model = player.headshotUrl,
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
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = listOfNotNull(
                player.teamName.ifBlank { player.teamAbbr }.takeIf { it.isNotBlank() },
                player.position.takeIf { it.isNotBlank() },
                player.jersey.takeIf { it.isNotBlank() }?.let { "#$it" }
            ).joinToString(" • ")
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
        Icon(
            imageVector = PhosphorIcons.CaretRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun LeaderRowItem(
    rank: Int,
    entry: NbaLeaderEntry,
    onClick: () -> Unit
) {
    val ath = entry.athlete
    val headshot = ath?.headshot?.href?.ifBlank { null }
        ?: ath?.id?.takeIf { it.isNotBlank() }?.let { "https://a.espncdn.com/i/headshots/nba/players/full/$it.png" }
        .orEmpty()
    val rankColor = when (rank) {
        1 -> Color(0xFFD97706)
        2, 3 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$rank",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = rankColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        if (headshot.isNotBlank()) {
            AsyncImage(
                model = headshot,
                contentDescription = ath?.displayName,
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
                text = ath?.displayName.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val sub = listOfNotNull(
                entry.team?.abbreviation?.takeIf { it.isNotBlank() },
                ath?.position?.abbreviation?.takeIf { it.isNotBlank() },
                ath?.jersey?.takeIf { it.isNotBlank() }?.let { "#$it" }
            ).joinToString(" • ")
            if (sub.isNotEmpty()) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = entry.displayValue,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun NewsArticleCard(
    article: NbaNewsArticle,
    timeZone: TimeZone,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    val dateFmt = remember(timeZone.id) {
        SimpleDateFormat("MMM d • h:mm a", Locale.US).apply { this.timeZone = timeZone }
    }
    val publishedLabel = remember(article.published, dateFmt) {
        parseEspnIsoDateMillis(article.published)?.let { dateFmt.format(Date(it)) }.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(onClick = onClick)
    ) {
        if (article.imageUrl.isNotBlank()) {
            AsyncImage(
                model = article.imageUrl,
                contentDescription = article.headline,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (publishedLabel.isNotEmpty()) {
                Text(
                    text = publishedLabel.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = article.headline,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (article.description.isNotBlank()) {
                Text(
                    text = article.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TeamInjuryReportCard(
    group: TeamInjuryGroup,
    onPlayerClick: (PlayerProfileTarget) -> Unit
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = group.displayName.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "${group.injuries.size} listed",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        group.injuries.forEachIndexed { idx, inj ->
            val ath = inj.athlete
            val athId = ath?.resolvedAthleteId().orEmpty()
            val avatar = ath?.headshot?.href?.ifBlank { null }
                ?: athId.takeIf { it.isNotBlank() }?.let { "https://a.espncdn.com/i/headshots/nba/players/full/$it.png" }
                .orEmpty()
            val isOut = inj.status.equals("Out", ignoreCase = true)
            val statusColor = if (isOut) Color(0xFFEF4444) else Color(0xFFF59E0B)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = athId.isNotBlank()) {
                        if (ath != null && athId.isNotBlank()) {
                            onPlayerClick(
                                PlayerProfileTarget(
                                    id = athId,
                                    displayName = ath.displayName,
                                    position = ath.position?.abbreviation.orEmpty(),
                                    headshotUrl = avatar,
                                    teamId = group.id,
                                    teamName = group.displayName,
                                    teamAbbr = ath.team?.abbreviation.orEmpty()
                                )
                            )
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (avatar.isNotBlank()) {
                        AsyncImage(
                            model = avatar,
                            contentDescription = ath?.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ath?.displayName.orEmpty().ifBlank { "Player" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val detailParts = listOfNotNull(
                            ath?.position?.abbreviation?.takeIf { it.isNotBlank() },
                            listOfNotNull(
                                inj.details?.side?.takeIf { it.isNotBlank() },
                                inj.details?.type?.takeIf { it.isNotBlank() },
                                inj.details?.detail?.takeIf { it.isNotBlank() }
                            ).joinToString(" ").takeIf { it.isNotBlank() },
                            inj.details?.returnDate?.takeIf { it.isNotBlank() }?.let { "Est. $it" }
                        ).joinToString(" • ")
                        if (detailParts.isNotEmpty()) {
                            Text(
                                text = detailParts,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = inj.status.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                val note = inj.shortComment.ifBlank { inj.longComment }
                if (note.isNotBlank()) {
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (idx < group.injuries.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun ComparePlayerSelectorsCard(
    left: PlayerProfileDetails?,
    right: PlayerProfileDetails?,
    onPickLeft: () -> Unit,
    onPickRight: () -> Unit,
    onSwap: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ComparePlayerSlotBox(
            player = left,
            placeholder = "Pick Player 1",
            onClick = onPickLeft,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onSwap,
            enabled = left != null || right != null,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        ) {
            Icon(
                imageVector = PhosphorIcons.ArrowsLeftRight,
                contentDescription = "Swap players",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
        ComparePlayerSlotBox(
            player = right,
            placeholder = "Pick Player 2",
            onClick = onPickRight,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ComparePlayerSlotBox(
    player: PlayerProfileDetails?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (player != null && player.headshotUrl.isNotBlank()) {
            AsyncImage(
                model = player.headshotUrl,
                contentDescription = player.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (player == null) PhosphorIcons.Plus else PhosphorIcons.User,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = player?.displayName ?: placeholder,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (player != null) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (player != null) {
                listOfNotNull(
                    player.teamAbbr.takeIf { it.isNotBlank() },
                    player.positionAbbr.takeIf { it.isNotBlank() }
                ).joinToString(" • ").ifBlank { "Tap to change" }
            } else {
                "Tap to search"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun CompareTeamSelectorsCard(
    left: NbaTeamInfo?,
    right: NbaTeamInfo?,
    leftRecord: String,
    rightRecord: String,
    onPickLeft: () -> Unit,
    onPickRight: () -> Unit,
    onSwap: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompareTeamSlotBox(
            team = left,
            record = leftRecord,
            placeholder = "Pick Team 1",
            onClick = onPickLeft,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onSwap,
            enabled = left != null || right != null,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        ) {
            Icon(
                imageVector = PhosphorIcons.ArrowsLeftRight,
                contentDescription = "Swap teams",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
        CompareTeamSlotBox(
            team = right,
            record = rightRecord,
            placeholder = "Pick Team 2",
            onClick = onPickRight,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CompareTeamSlotBox(
    team: NbaTeamInfo?,
    record: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val logo = team?.logos?.firstOrNull()?.href.orEmpty()
    Column(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (logo.isNotBlank()) {
            AsyncImage(
                model = logo,
                contentDescription = team?.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.Plus,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = team?.abbreviation?.ifBlank { team.displayName } ?: placeholder,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (team != null) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary,
            maxLines = 1
        )
        Text(
            text = if (team != null) record.ifBlank { team.displayName } else "Tap to choose",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DualComparisonBarsCard(
    title: String,
    leftLabel: String,
    rightLabel: String,
    leftColor: Color,
    rightColor: Color,
    rows: List<StatComparisonLine>
) {
    if (rows.isEmpty()) return
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = leftColor
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.4.sp
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = rightColor
            )
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        rows.forEach { row ->
            val leftBetter = if (row.lowerIsBetter) {
                row.leftNumeric > 0f && (row.rightNumeric <= 0f || row.leftNumeric < row.rightNumeric)
            } else {
                row.leftNumeric > row.rightNumeric
            }
            val rightBetter = if (row.lowerIsBetter) {
                row.rightNumeric > 0f && (row.leftNumeric <= 0f || row.rightNumeric < row.leftNumeric)
            } else {
                row.rightNumeric > row.leftNumeric
            }
            val total = max(0.01f, row.leftNumeric + row.rightNumeric)
            val leftFrac = (row.leftNumeric / total).coerceIn(0.06f, 0.94f)
            val rightFrac = (1f - leftFrac).coerceIn(0.06f, 0.94f)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.leftDisplay,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (leftBetter) FontWeight.Bold else FontWeight.Medium,
                        color = if (leftBetter) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = row.rightDisplay,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (rightBetter) FontWeight.Bold else FontWeight.Medium,
                        color = if (rightBetter) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(leftFrac)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (leftBetter) leftColor else leftColor.copy(alpha = 0.35f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(rightFrac)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (rightBetter) rightColor else rightColor.copy(alpha = 0.35f))
                    )
                }
            }
        }
    }
}

@Composable
private fun ComparePlayersBioSummaryCard(
    left: PlayerProfileDetails,
    right: PlayerProfileDetails
) {
    val cardShape = RoundedCornerShape(18.dp)
    val rows = listOf(
        Triple("Age", left.age?.toString() ?: "-", right.age?.toString() ?: "-"),
        Triple("Height", left.height.ifBlank { "-" }, right.height.ifBlank { "-" }),
        Triple("Weight", left.weight.ifBlank { "-" }, right.weight.ifBlank { "-" }),
        Triple("Experience", left.experience.ifBlank { "-" }, right.experience.ifBlank { "-" }),
        Triple("Awards", "${left.awards.size}", "${right.awards.size}")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "PROFILE & ACCOLADES",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp
        )
        rows.forEachIndexed { idx, (lbl, lVal, rVal) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lVal,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(84.dp)
                )
                Text(
                    text = rVal,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
            if (idx < rows.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun CompareHeadToHeadCard(
    games: List<NbaEvent>,
    timeZone: TimeZone,
    onGameClick: (NbaEvent) -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    val dateFmt = remember(timeZone.id) {
        SimpleDateFormat("MMM d", Locale.US).apply { this.timeZone = timeZone }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "HEAD-TO-HEAD MEETINGS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp
        )
        games.forEachIndexed { idx, ev ->
            val comps = ev.competitions.firstOrNull()?.competitors.orEmpty()
            val away = comps.find { it.homeAway == "away" }
            val home = comps.find { it.homeAway == "home" }
            val isPre = ev.status?.type?.state == "pre"
            val dateText = parseEspnIsoDateMillis(ev.date)?.let { dateFmt.format(Date(it)) }.orEmpty()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGameClick(ev) }
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${away?.team?.abbreviation ?: "AWY"} @ ${home?.team?.abbreviation ?: "HME"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isPre) {
                            listOf(dateText, formatScheduleTime(ev.date, timeZone)).filter { it.isNotBlank() }.joinToString(" • ")
                        } else {
                            listOf(dateText, ev.status?.type?.shortDetail.orEmpty()).filter { it.isNotBlank() }.joinToString(" • ")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isPre) {
                    Text(
                        text = "${away?.score ?: "0"} - ${home?.score ?: "0"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                } else {
                    Icon(
                        imageVector = PhosphorIcons.CaretRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            if (idx < games.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComparePlayerPickerSheet(
    quickStars: List<PlayerProfileTarget>,
    searchResults: List<PlayerProfileTarget>,
    isSearching: Boolean,
    onSearch: (String) -> Unit,
    onSelect: (PlayerProfileTarget) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    LaunchedEffect(query) {
        if (query.trim().length >= 2) {
            delay(250)
            onSearch(query.trim())
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Select NBA Player",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            ExploreSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search player name (e.g. LeBron, Curry)...",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            val listToShow = if (query.trim().length >= 2) searchResults else quickStars
            if (isSearching && query.trim().length >= 2) {
                RosterListSkeleton(count = 4)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    items(listToShow, key = { it.id }) { player ->
                        SearchPlayerRow(
                            player = player,
                            onClick = { onSelect(player) }
                        )
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompareTeamPickerSheet(
    teams: List<NbaTeamInfo>,
    onSelect: (NbaTeamInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val filtered = remember(teams, query) {
        val q = query.trim()
        if (q.isBlank()) teams else teams.filter {
            it.displayName.contains(q, ignoreCase = true) ||
                it.abbreviation.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Select NBA Team",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            ExploreSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Filter teams...",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
            ) {
                items(filtered, key = { it.id.ifBlank { it.abbreviation } }) { team ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(team) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val logo = team.logos.firstOrNull()?.href.orEmpty()
                        if (logo.isNotBlank()) {
                            AsyncImage(
                                model = logo,
                                contentDescription = team.displayName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = team.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = team.abbreviation,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}
