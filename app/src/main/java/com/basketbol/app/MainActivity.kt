package com.basketbol.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.basketbol.app.ui.components.FloatingNavItem
import com.basketbol.app.ui.components.FloatingPillNavBar
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolTheme

class MainActivity : ComponentActivity() {
    private val openSettingsTrigger = mutableIntStateOf(0)
    private val pendingGameIdState = mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeDeepLinkIntent(intent)
    }

    private fun consumeDeepLinkIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(UpdateNotificationHelper.EXTRA_OPEN_SETTINGS, false)) {
            intent.removeExtra(UpdateNotificationHelper.EXTRA_OPEN_SETTINGS)
            openSettingsTrigger.intValue++
        }
        val gameId = intent.getStringExtra(GameNotificationHelper.EXTRA_OPEN_GAME_ID)
        if (!gameId.isNullOrBlank()) {
            intent.removeExtra(GameNotificationHelper.EXTRA_OPEN_GAME_ID)
            pendingGameIdState.value = gameId
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        consumeDeepLinkIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val viewModel: BasketbolViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            val lifecycleOwner = LocalLifecycleOwner.current
            val openSettingsCount by openSettingsTrigger
            val pendingGameId by pendingGameIdState

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    viewModel.onNotificationPermissionGranted()
                }
            }

            LaunchedEffect(openSettingsCount) {
                if (openSettingsCount > 0) {
                    viewModel.openSettingsFromNotification()
                }
            }

            LaunchedEffect(pendingGameId) {
                val targetId = pendingGameId
                if (!targetId.isNullOrBlank()) {
                    pendingGameIdState.value = null
                    viewModel.openGameById(targetId)
                }
            }

            LaunchedEffect(uiState.settings.notifyOnUpdate) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    uiState.settings.notifyOnUpdate &&
                    !viewModel.hasRequestedNotificationPermission()
                ) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    viewModel.markNotificationPermissionRequested()
                    if (!granted) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> viewModel.setAppForeground(true)
                        Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            val darkTheme = when (uiState.settings.theme) {
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            DisposableEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                onDispose {}
            }

            BasketbolTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val currentPlayer = uiState.selectedPlayerTarget
                    val currentEvent = uiState.selectedEvent
                    val currentTeam = uiState.selectedTeam
                    val currentStandingsTeam = uiState.selectedStandingsTeam
                    val isProfileOpen = uiState.isProfileOpen
                    val favoriteTeamId = uiState.userProfile?.favoriteTeamId.orEmpty()
                    val activeTimeZone = uiState.settings.timezone.resolveTimeZone()
                    val context = LocalContext.current

                    if (currentPlayer != null) {
                        BackHandler { viewModel.closePlayerProfile() }
                    } else if (currentStandingsTeam != null) {
                        BackHandler { viewModel.closeStandingsTeam() }
                    } else if (currentTeam != null) {
                        BackHandler { viewModel.closeTeam() }
                    } else if (currentEvent != null) {
                        BackHandler { viewModel.closeGame() }
                    } else if (isProfileOpen) {
                        BackHandler { viewModel.closeProfile() }
                    }

                    val screenKey = when {
                        currentPlayer != null -> "player_${currentPlayer.id}"
                        currentStandingsTeam != null -> "standings_team_${currentStandingsTeam.id}"
                        currentTeam != null -> "team_${currentTeam.id}"
                        currentEvent != null -> "game_${currentEvent.id}"
                        isProfileOpen -> "profile"
                        else -> "main"
                    }

                    AnimatedContent(
                        targetState = screenKey,
                        transitionSpec = { BasketbolMotion.screenTransition() },
                        label = "screen_transition"
                    ) { key ->
                        val playerTarget = if (key.startsWith("player_")) currentPlayer else null
                        val standingsTeam = if (key.startsWith("standings_team_")) currentStandingsTeam else null
                        val team = if (key.startsWith("team_")) currentTeam else null
                        val event = if (key.startsWith("game_")) currentEvent else null
                        if (playerTarget != null) {
                            PlayerProfileScreen(
                                target = playerTarget,
                                details = uiState.selectedPlayerDetails,
                                timeZone = activeTimeZone,
                                isLoading = uiState.isPlayerProfileLoading,
                                errorMessage = uiState.playerProfileError,
                                onRefresh = { viewModel.refreshPlayerProfile() },
                                onTeamClick = { tId, tName, tAbbr, tLogo ->
                                    viewModel.openTeamFromPlayerProfile(tId, tName, tAbbr, tLogo)
                                },
                                onGameClick = { evId ->
                                    viewModel.openGameFromPlayerProfile(evId)
                                },
                                onBack = { viewModel.closePlayerProfile() }
                            )
                        } else if (standingsTeam != null) {
                            TeamSeasonStatsScreen(
                                baseTeam = standingsTeam,
                                selectedSeason = uiState.selectedStandingsSeason,
                                seasonEntry = uiState.selectedSeasonTeamStats,
                                liveSeasonStats = uiState.selectedSeasonLiveStats,
                                franchiseHistory = uiState.selectedStandingsTeamHistory,
                                isLoading = uiState.isSeasonStatsLoading,
                                errorMessage = uiState.seasonStatsError,
                                onSelectSeason = { yr -> viewModel.selectStandingsSeason(yr) },
                                onOpenTeamProfile = { viewModel.openTeamFromSeasonStats() },
                                onRetry = { viewModel.selectStandingsSeason(uiState.selectedStandingsSeason) },
                                onBack = { viewModel.closeStandingsTeam() }
                            )
                        } else if (team != null) {
                            TeamDetailScreen(
                                team = team,
                                roster = uiState.selectedTeamRoster,
                                liveExtras = uiState.selectedTeamLiveExtras,
                                franchiseHistory = uiState.selectedTeamHistory,
                                events = uiState.events,
                                timeZone = activeTimeZone,
                                isLoading = uiState.isRosterLoading,
                                errorMessage = uiState.rosterErrorMessage,
                                onRefresh = { viewModel.refreshTeamRoster() },
                                onOpenSeasonStats = { seasonYr ->
                                    viewModel.openStandingsTeamByReference(
                                        teamId = team.id,
                                        displayName = team.displayName,
                                        abbreviation = team.abbreviation,
                                        logoUrl = team.logos.firstOrNull()?.href.orEmpty(),
                                        initialSeason = seasonYr
                                    )
                                },
                                onPlayerClick = { target ->
                                    viewModel.openPlayerProfile(target)
                                },
                                onGameClick = { clickedEvent ->
                                    viewModel.openGameFromTeam(clickedEvent)
                                },
                                onBack = { viewModel.closeTeam() }
                            )
                        } else if (event != null) {
                            val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
                            val awayCompetitor = competitors.find { it.homeAway == "away" }
                            val homeCompetitor = competitors.find { it.homeAway == "home" }
                            val effectiveStatus = uiState.gameDetailExtras.updatedStatus ?: event.status
                            val eventState = effectiveStatus?.type?.state.orEmpty()
                            val detailStatus = if (eventState == "pre") {
                                formatScheduleTime(event.date, activeTimeZone)
                                    .ifEmpty { effectiveStatus?.type?.shortDetail ?: "Scheduled" }
                            } else {
                                effectiveStatus?.type?.shortDetail ?: "Scheduled"
                            }

                            PlayerInfoScreen(
                                gameTitle = event.shortName.ifEmpty { event.name },
                                statusLabel = detailStatus,
                                isGameLive = eventState == "in",
                                isUpcoming = eventState == "pre",
                                hasScores = eventState == "in" || eventState == "post",
                                awayTeamId = awayCompetitor?.team?.id.orEmpty(),
                                awayTeamAbbr = awayCompetitor?.team?.abbreviation.orEmpty(),
                                awayTeamLogo = awayCompetitor?.team?.logo.orEmpty(),
                                awayScore = uiState.gameDetailExtras.updatedAwayScore
                                    ?: awayCompetitor?.score
                                    ?: "0",
                                homeTeamId = homeCompetitor?.team?.id.orEmpty(),
                                homeTeamAbbr = homeCompetitor?.team?.abbreviation.orEmpty(),
                                homeTeamLogo = homeCompetitor?.team?.logo.orEmpty(),
                                homeScore = uiState.gameDetailExtras.updatedHomeScore
                                    ?: homeCompetitor?.score
                                    ?: "0",
                                teamPlayers = uiState.teamPlayers,
                                gameDetailExtras = uiState.gameDetailExtras,
                                gamePreview = uiState.gamePreview,
                                isLoading = uiState.isPlayerLoading,
                                errorMessage = uiState.playerErrorMessage,
                                onRefresh = { viewModel.refreshPlayerInfo() },
                                onTeamClick = { clickedId, clickedAbbr, clickedLogo ->
                                    val comp = if (clickedId == awayCompetitor?.team?.id) awayCompetitor else homeCompetitor
                                    viewModel.openTeamByReference(
                                        teamId = clickedId,
                                        displayName = comp?.team?.displayName.orEmpty(),
                                        abbreviation = clickedAbbr,
                                        logoUrl = clickedLogo
                                    )
                                },
                                onPlayerClick = { target ->
                                    viewModel.openPlayerProfile(target)
                                },
                                onBack = { viewModel.closeGame() }
                            )
                        } else if (key == "profile") {
                            ProfileScreen(
                                userProfile = uiState.userProfile,
                                teams = uiState.teams,
                                isTeamsLoading = uiState.isTeamsLoading,
                                rosterPlayers = uiState.profilePickerRoster,
                                isRosterLoading = uiState.isProfileRosterLoading,
                                profileMessage = uiState.profileMessage,
                                onCreateProfile = { name, team, player, playerTeam, notify ->
                                    viewModel.createLocalProfile(name, team, player, playerTeam, notify)
                                },
                                onUpdateDisplayName = { name ->
                                    viewModel.updateDisplayName(name)
                                },
                                onSelectFavoriteTeam = { team ->
                                    viewModel.updateFavoriteTeam(team)
                                },
                                onSelectFavoritePlayer = { player, team ->
                                    viewModel.updateFavoritePlayer(player, team)
                                },
                                onAddFavoriteTeam = { team ->
                                    viewModel.addFavoriteTeam(team)
                                },
                                onRemoveFavoriteTeam = { teamId ->
                                    viewModel.removeFavoriteTeam(teamId)
                                },
                                onAddFavoritePlayer = { player, team ->
                                    viewModel.addFavoritePlayer(player, team)
                                },
                                onRemoveFavoritePlayer = { playerId ->
                                    viewModel.removeFavoritePlayer(playerId)
                                },
                                onToggleNotifyOnGame = { enabled ->
                                    viewModel.updateNotifyOnGame(enabled)
                                },
                                onUpdateAlertPreferences = { tipoff, liveStart, closeFourth, finalScore ->
                                    viewModel.updateAlertPreferences(tipoff, liveStart, closeFourth, finalScore)
                                },
                                onLoadTeamRoster = { teamId ->
                                    viewModel.loadProfilePickerRoster(teamId)
                                },
                                onRetryTeams = { viewModel.fetchTeams() },
                                onProfileMessage = { msg ->
                                    viewModel.setProfileMessage(msg)
                                },
                                onDeleteProfile = { viewModel.deleteLocalProfile() },
                                onOpenTeamItem = { favTeam ->
                                    viewModel.openTeamByReference(
                                        teamId = favTeam.id,
                                        displayName = favTeam.name,
                                        abbreviation = favTeam.abbr,
                                        logoUrl = favTeam.logo
                                    )
                                },
                                onOpenPlayerItem = { favPlayer ->
                                    viewModel.openPlayerProfile(
                                        PlayerProfileTarget(
                                            id = favPlayer.id,
                                            displayName = favPlayer.name,
                                            headshotUrl = favPlayer.avatar,
                                            teamId = favPlayer.teamId,
                                            teamAbbr = favPlayer.teamAbbr
                                        )
                                    )
                                },
                                onBack = { viewModel.closeProfile() }
                            )
                        } else {
                            val navBarInset = WindowInsets.navigationBars
                                .asPaddingValues()
                                .calculateBottomPadding()
                            val floatingNavClearance = 96.dp + navBarInset
                            val hasAvailableUpdate =
                                uiState.updateState is UpdateState.Available ||
                                    uiState.updateState is UpdateState.ReadyToInstall
                            val navItems = BasketbolTab.entries.map { tab ->
                                val (regularIcon, filledIcon) = when (tab) {
                                    BasketbolTab.GAMES -> PhosphorIcons.Basketball to PhosphorIcons.BasketballFill
                                    BasketbolTab.STANDINGS -> PhosphorIcons.Ranking to PhosphorIcons.RankingFill
                                    BasketbolTab.EXPLORE -> PhosphorIcons.Compass to PhosphorIcons.CompassFill
                                    BasketbolTab.TEAMS -> PhosphorIcons.Heart to PhosphorIcons.HeartFill
                                    BasketbolTab.SETTINGS -> PhosphorIcons.GearSix to PhosphorIcons.GearSixFill
                                }
                                FloatingNavItem(
                                    id = tab,
                                    label = tab.label,
                                    icon = regularIcon,
                                    selectedIcon = filledIcon,
                                    hasBadge = tab == BasketbolTab.SETTINGS && hasAvailableUpdate
                                )
                            }

                            Box(modifier = Modifier.fillMaxSize()) {
                                CompositionLocalProvider(
                                    LocalFloatingNavBarBottomPadding provides floatingNavClearance
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AnimatedContent(
                                            targetState = uiState.selectedTab,
                                            transitionSpec = { BasketbolMotion.screenTransition() },
                                            label = "tab_transition"
                                        ) { tab ->
                                            when (tab) {
                                                BasketbolTab.GAMES -> ScoreboardScreen(
                                                    events = uiState.events,
                                                    isLoading = uiState.isScoreboardLoading,
                                                    isRefreshing = uiState.isScoreboardRefreshing,
                                                    statusMessage = uiState.scoreboardMessage,
                                                    favoriteTeamId = favoriteTeamId,
                                                    favoriteTeamIds = uiState.userProfile?.allFavoriteTeamIds().orEmpty(),
                                                    userProfile = uiState.userProfile,
                                                    timeZone = activeTimeZone,
                                                    onOpenProfile = { viewModel.openProfile() },
                                                    onOpenSearch = { viewModel.openGlobalSearch() },
                                                    onRefresh = { viewModel.fetchScoreboard(isManualRefresh = true) },
                                                    onGameClick = { selected -> viewModel.openGame(selected) },
                                                    onTeamClick = { clickedTeam ->
                                                        viewModel.openTeamByReference(
                                                            teamId = clickedTeam.id,
                                                            displayName = clickedTeam.displayName,
                                                            abbreviation = clickedTeam.abbreviation,
                                                            logoUrl = clickedTeam.logo
                                                        )
                                                    }
                                                )
                                                BasketbolTab.EXPLORE -> ExploreScreen(
                                                    teams = uiState.teams,
                                                    events = uiState.events,
                                                    leaders = uiState.leaders,
                                                    isLeadersLoading = uiState.isLeadersLoading,
                                                    newsArticles = uiState.newsArticles,
                                                    isNewsLoading = uiState.isNewsLoading,
                                                    injuryGroups = uiState.injuryGroups,
                                                    isInjuriesLoading = uiState.isInjuriesLoading,
                                                    searchQuery = uiState.globalSearchQuery,
                                                    searchPlayers = uiState.globalSearchPlayers,
                                                    isSearching = uiState.isGlobalSearching,
                                                    compareLeftPlayer = uiState.compareLeftPlayer,
                                                    compareRightPlayer = uiState.compareRightPlayer,
                                                    isComparePlayerLoading = uiState.isComparePlayerLoading,
                                                    compareLeftTeam = uiState.compareLeftTeam,
                                                    compareRightTeam = uiState.compareRightTeam,
                                                    compareLeftTeamLive = uiState.compareLeftTeamLive,
                                                    compareRightTeamLive = uiState.compareRightTeamLive,
                                                    compareLeftTeamHistory = uiState.compareLeftTeamHistory,
                                                    compareRightTeamHistory = uiState.compareRightTeamHistory,
                                                    isCompareTeamLoading = uiState.isCompareTeamLoading,
                                                    comparePickerResults = uiState.comparePickerResults,
                                                    isComparePickerSearching = uiState.isComparePickerSearching,
                                                    timeZone = activeTimeZone,
                                                    onSearchQueryChange = { viewModel.updateGlobalSearchQuery(it) },
                                                    onRefreshExplore = { viewModel.fetchExploreHub(force = true) },
                                                    onTeamClick = { team -> viewModel.openTeam(team) },
                                                    onPlayerClick = { target -> viewModel.openPlayerProfile(target) },
                                                    onGameClick = { ev -> viewModel.openGame(ev) },
                                                    onSearchComparePlayers = { q -> viewModel.searchComparePlayers(q) },
                                                    onSelectComparePlayer = { slot, target -> viewModel.selectComparePlayer(slot, target) },
                                                    onSwapComparePlayers = { viewModel.swapComparePlayers() },
                                                    onSelectCompareTeam = { slot, team -> viewModel.selectCompareTeam(slot, team) },
                                                    onSwapCompareTeams = { viewModel.swapCompareTeams() }
                                                )
                                                BasketbolTab.STANDINGS -> StandingsScreen(
                                                    conferences = uiState.conferences,
                                                    nbaCupConferences = uiState.nbaCupConferences,
                                                    events = uiState.events,
                                                    isLoading = uiState.isStandingsLoading,
                                                    errorMessage = uiState.standingsErrorMessage,
                                                    favoriteTeamId = favoriteTeamId,
                                                    timeZone = activeTimeZone,
                                                    onRefresh = { viewModel.fetchStandings() },
                                                    onTeamClick = { entry -> viewModel.openStandingsTeam(entry) },
                                                    onBracketTeamClick = { slot ->
                                                        viewModel.openStandingsTeamByReference(
                                                            teamId = slot.id,
                                                            displayName = slot.displayName,
                                                            abbreviation = slot.abbreviation,
                                                            logoUrl = slot.logo
                                                        )
                                                    }
                                                )
                                                BasketbolTab.TEAMS -> TeamsScreen(
                                                    teams = uiState.teams,
                                                    isLoading = uiState.isTeamsLoading,
                                                    errorMessage = uiState.teamsErrorMessage,
                                                    favoriteTeamId = favoriteTeamId,
                                                    onRefresh = { viewModel.fetchTeams() },
                                                    onTeamClick = { selectedTeam -> viewModel.openTeam(selectedTeam) }
                                                )
                                                BasketbolTab.SETTINGS -> SettingsScreen(
                                                    settings = uiState.settings,
                                                    updateState = uiState.updateState,
                                                    promptedUpdateVersion = uiState.promptedUpdateVersion,
                                                    userProfile = uiState.userProfile,
                                                    onOpenProfile = { viewModel.openProfile() },
                                                    onSelectTheme = { viewModel.updateTheme(it) },
                                                    onSelectRefreshInterval = { viewModel.updateRefreshInterval(it) },
                                                    onSelectDefaultStartTab = { viewModel.updateDefaultStartTab(it) },
                                                    onSelectTimezone = { viewModel.updateTimezone(it) },
                                                    onToggleNotifyOnUpdate = { viewModel.updateNotifyOnUpdate(it) },
                                                    onCheckForUpdates = { viewModel.checkForUpdates() },
                                                    onDownloadUpdate = { release -> viewModel.downloadUpdate(release) },
                                                    onMarkUpdatePromptShown = { ver -> viewModel.markUpdatePromptShown(ver) },
                                                    onInstallApk = { file ->
                                                        viewModel.updater.installApk(context, file)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                FloatingPillNavBar(
                                    items = navItems,
                                    selectedItem = uiState.selectedTab,
                                    onSelect = { viewModel.selectTab(it) },
                                    isDark = darkTheme,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }

                    val whatsNew = uiState.whatsNewChangelog
                    if (whatsNew != null) {
                        AlertDialog(
                            onDismissRequest = { viewModel.dismissWhatsNew() },
                            containerColor = MaterialTheme.colorScheme.background,
                            title = {
                                Text(
                                    text = "What's new in v${whatsNew.version}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (whatsNew.added.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "ADDED",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            whatsNew.added.forEach { item ->
                                                Text(
                                                    text = "+ $item",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    }
                                    if (whatsNew.changed.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "CHANGED",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            whatsNew.changed.forEach { item ->
                                                Text(
                                                    text = "• $item",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { viewModel.dismissWhatsNew() }) {
                                    Text("Got it", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
