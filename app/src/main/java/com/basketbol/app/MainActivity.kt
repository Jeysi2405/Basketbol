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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolTheme

class MainActivity : ComponentActivity() {
    private val openSettingsTrigger = mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(UpdateNotificationHelper.EXTRA_OPEN_SETTINGS, false)) {
            intent.removeExtra(UpdateNotificationHelper.EXTRA_OPEN_SETTINGS)
            openSettingsTrigger.intValue++
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.getBooleanExtra(UpdateNotificationHelper.EXTRA_OPEN_SETTINGS, false) == true) {
            intent.removeExtra(UpdateNotificationHelper.EXTRA_OPEN_SETTINGS)
            openSettingsTrigger.intValue++
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val viewModel: BasketbolViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            val lifecycleOwner = LocalLifecycleOwner.current
            val openSettingsCount by openSettingsTrigger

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
                    val currentEvent = uiState.selectedEvent
                    val currentTeam = uiState.selectedTeam
                    val currentStandingsTeam = uiState.selectedStandingsTeam
                    val isProfileOpen = uiState.isProfileOpen
                    val favoriteTeamId = uiState.userProfile?.favoriteTeamId.orEmpty()
                    val context = LocalContext.current

                    if (currentEvent != null) {
                        BackHandler { viewModel.closeGame() }
                    } else if (currentStandingsTeam != null) {
                        BackHandler { viewModel.closeStandingsTeam() }
                    } else if (currentTeam != null) {
                        BackHandler { viewModel.closeTeam() }
                    } else if (isProfileOpen) {
                        BackHandler { viewModel.closeProfile() }
                    }

                    val screenKey = when {
                        currentEvent != null -> "game_${currentEvent.id}"
                        currentStandingsTeam != null -> "standings_team_${currentStandingsTeam.id}"
                        currentTeam != null -> "team_${currentTeam.id}"
                        isProfileOpen -> "profile"
                        else -> "main"
                    }

                    AnimatedContent(
                        targetState = screenKey,
                        transitionSpec = { BasketbolMotion.screenTransition() },
                        label = "screen_transition"
                    ) { key ->
                        val event = if (key.startsWith("game_")) currentEvent else null
                        val standingsTeam = if (key.startsWith("standings_team_")) currentStandingsTeam else null
                        val team = if (key.startsWith("team_")) currentTeam else null
                        if (event != null) {
                            val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
                            val awayCompetitor = competitors.find { it.homeAway == "away" }
                            val homeCompetitor = competitors.find { it.homeAway == "home" }
                            val eventState = event.status?.type?.state.orEmpty()
                            val detailStatus = if (eventState == "pre") {
                                formatPhScheduleTime(event.date)
                                    .ifEmpty { event.status?.type?.shortDetail ?: "Scheduled" }
                            } else {
                                event.status?.type?.shortDetail ?: "Scheduled"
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
                                awayScore = awayCompetitor?.score ?: "0",
                                homeTeamId = homeCompetitor?.team?.id.orEmpty(),
                                homeTeamAbbr = homeCompetitor?.team?.abbreviation.orEmpty(),
                                homeTeamLogo = homeCompetitor?.team?.logo.orEmpty(),
                                homeScore = homeCompetitor?.score ?: "0",
                                teamPlayers = uiState.teamPlayers,
                                gamePreview = uiState.gamePreview,
                                isLoading = uiState.isPlayerLoading,
                                errorMessage = uiState.playerErrorMessage,
                                onRefresh = { viewModel.refreshPlayerInfo() },
                                onBack = { viewModel.closeGame() }
                            )
                        } else if (standingsTeam != null) {
                            TeamSeasonStatsScreen(
                                baseTeam = standingsTeam,
                                selectedSeason = uiState.selectedStandingsSeason,
                                seasonEntry = uiState.selectedSeasonTeamStats,
                                isLoading = uiState.isSeasonStatsLoading,
                                errorMessage = uiState.seasonStatsError,
                                onSelectSeason = { yr -> viewModel.selectStandingsSeason(yr) },
                                onRetry = { viewModel.selectStandingsSeason(uiState.selectedStandingsSeason) },
                                onBack = { viewModel.closeStandingsTeam() }
                            )
                        } else if (team != null) {
                            TeamDetailScreen(
                                team = team,
                                roster = uiState.selectedTeamRoster,
                                isLoading = uiState.isRosterLoading,
                                errorMessage = uiState.rosterErrorMessage,
                                onRefresh = { viewModel.refreshTeamRoster() },
                                onBack = { viewModel.closeTeam() }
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
                                onToggleNotifyOnGame = { enabled ->
                                    viewModel.updateNotifyOnGame(enabled)
                                },
                                onLoadTeamRoster = { teamId ->
                                    viewModel.loadProfilePickerRoster(teamId)
                                },
                                onRetryTeams = { viewModel.fetchTeams() },
                                onProfileMessage = { msg ->
                                    viewModel.setProfileMessage(msg)
                                },
                                onDeleteProfile = { viewModel.deleteLocalProfile() },
                                onBack = { viewModel.closeProfile() }
                            )
                        } else {
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.background,
                                        contentColor = MaterialTheme.colorScheme.onBackground,
                                        tonalElevation = 0.dp
                                    ) {
                                        val hasAvailableUpdate =
                                            uiState.updateState is UpdateState.Available ||
                                                uiState.updateState is UpdateState.ReadyToInstall
                                        BasketbolTab.entries.forEach { tab ->
                                            val tabIcon = when (tab) {
                                                BasketbolTab.GAMES -> Icons.Outlined.SportsBasketball
                                                BasketbolTab.STANDINGS -> Icons.Outlined.Leaderboard
                                                BasketbolTab.TEAMS -> Icons.Outlined.Shield
                                                BasketbolTab.SETTINGS -> Icons.Outlined.Settings
                                            }
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == tab,
                                                onClick = { viewModel.selectTab(tab) },
                                                icon = {
                                                    if (tab == BasketbolTab.SETTINGS && hasAvailableUpdate) {
                                                        BadgedBox(
                                                            badge = {
                                                                Badge(
                                                                    containerColor = MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = tabIcon,
                                                                contentDescription = tab.label
                                                            )
                                                        }
                                                    } else {
                                                        Icon(
                                                            imageVector = tabIcon,
                                                            contentDescription = tab.label
                                                        )
                                                    }
                                                },
                                                label = {
                                                    Text(
                                                        text = tab.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    indicatorColor = ComposeColor.Transparent
                                                )
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = innerPadding.calculateBottomPadding())
                                ) {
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
                                                userProfile = uiState.userProfile,
                                                onOpenProfile = { viewModel.openProfile() },
                                                onRefresh = { viewModel.fetchScoreboard(isManualRefresh = true) },
                                                onGameClick = { selected -> viewModel.openGame(selected) }
                                            )
                                            BasketbolTab.STANDINGS -> StandingsScreen(
                                                conferences = uiState.conferences,
                                                nbaCupConferences = uiState.nbaCupConferences,
                                                events = uiState.events,
                                                isLoading = uiState.isStandingsLoading,
                                                errorMessage = uiState.standingsErrorMessage,
                                                favoriteTeamId = favoriteTeamId,
                                                onRefresh = { viewModel.fetchStandings() },
                                                onTeamClick = { entry -> viewModel.openStandingsTeam(entry) }
                                            )
                                            BasketbolTab.TEAMS -> TeamsScreen(
                                                teams = uiState.teams,
                                                isLoading = uiState.isTeamsLoading,
                                                errorMessage = uiState.teamsErrorMessage,
                                                onRefresh = { viewModel.fetchTeams() },
                                                onTeamClick = { selectedTeam -> viewModel.openTeam(selectedTeam) }
                                            )
                                            BasketbolTab.SETTINGS -> SettingsScreen(
                                                settings = uiState.settings,
                                                updateState = uiState.updateState,
                                                promptedUpdateVersion = uiState.promptedUpdateVersion,
                                                onSelectTheme = { viewModel.updateTheme(it) },
                                                onSelectRefreshInterval = { viewModel.updateRefreshInterval(it) },
                                                onSelectDefaultStartTab = { viewModel.updateDefaultStartTab(it) },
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
