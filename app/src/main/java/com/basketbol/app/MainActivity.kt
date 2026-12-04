package com.basketbol.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.basketbol.app.ui.theme.BasketbolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val viewModel: BasketbolViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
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
                    val favoriteTeamId = uiState.userProfile?.favoriteTeamId.orEmpty()
                    val context = LocalContext.current

                    if (currentEvent != null) {
                        BackHandler { viewModel.closeGame() }
                    }

                    AnimatedContent(
                        targetState = currentEvent,
                        transitionSpec = {
                            fadeIn(
                                animationSpec = tween(
                                    durationMillis = 120,
                                    easing = FastOutSlowInEasing
                                )
                            ) togetherWith fadeOut(
                                animationSpec = tween(
                                    durationMillis = 120,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        },
                        label = "screen_transition"
                    ) { event ->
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
                                isLoading = uiState.isPlayerLoading,
                                errorMessage = uiState.playerErrorMessage,
                                onRefresh = { viewModel.refreshPlayerInfo() },
                                onBack = { viewModel.closeGame() }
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
                                        BasketbolTab.entries.forEach { tab ->
                                            val tabIcon = when (tab) {
                                                BasketbolTab.GAMES -> Icons.Outlined.SportsBasketball
                                                BasketbolTab.STANDINGS -> Icons.Outlined.Leaderboard
                                                BasketbolTab.TEAMS -> Icons.Outlined.Shield
                                                BasketbolTab.PROFILE -> Icons.Outlined.Person
                                                BasketbolTab.SETTINGS -> Icons.Outlined.Settings
                                            }
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == tab,
                                                onClick = { viewModel.selectTab(tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = tabIcon,
                                                        contentDescription = tab.label
                                                    )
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
                                        transitionSpec = {
                                            fadeIn(
                                                animationSpec = tween(
                                                    durationMillis = 120,
                                                    easing = FastOutSlowInEasing
                                                )
                                            ) togetherWith fadeOut(
                                                animationSpec = tween(
                                                    durationMillis = 120,
                                                    easing = FastOutSlowInEasing
                                                )
                                            )
                                        },
                                        label = "tab_transition"
                                    ) { tab ->
                                        when (tab) {
                                            BasketbolTab.GAMES -> ScoreboardScreen(
                                                events = uiState.events,
                                                isLoading = uiState.isScoreboardLoading,
                                                isRefreshing = uiState.isScoreboardRefreshing,
                                                statusMessage = uiState.scoreboardMessage,
                                                favoriteTeamId = favoriteTeamId,
                                                hideScores = uiState.settings.hideScores,
                                                onRefresh = { viewModel.fetchScoreboard(isManualRefresh = true) },
                                                onGameClick = { selected -> viewModel.openGame(selected) }
                                            )
                                            BasketbolTab.STANDINGS -> StandingsScreen(
                                                conferences = uiState.conferences,
                                                nbaCupConferences = uiState.nbaCupConferences,
                                                isLoading = uiState.isStandingsLoading,
                                                errorMessage = uiState.standingsErrorMessage,
                                                favoriteTeamId = favoriteTeamId,
                                                onRefresh = { viewModel.fetchStandings() }
                                            )
                                            BasketbolTab.TEAMS -> TeamsScreen(
                                                teams = uiState.teams,
                                                isLoading = uiState.isTeamsLoading,
                                                errorMessage = uiState.teamsErrorMessage,
                                                onRefresh = { viewModel.fetchTeams() }
                                            )
                                            BasketbolTab.PROFILE -> ProfileScreen(
                                                userProfile = uiState.userProfile,
                                                teams = uiState.teams,
                                                isTeamsLoading = uiState.isTeamsLoading,
                                                profileMessage = uiState.profileMessage,
                                                onCreateProfile = { name, team ->
                                                    viewModel.createLocalProfile(name, team)
                                                },
                                                onUpdateDisplayName = { name ->
                                                    viewModel.updateDisplayName(name)
                                                },
                                                onSelectFavoriteTeam = { team ->
                                                    viewModel.updateFavoriteTeam(team)
                                                },
                                                onRetryTeams = { viewModel.fetchTeams() },
                                                onBuildBackupJson = { viewModel.buildBackupJson() },
                                                onImportBackup = { json ->
                                                    viewModel.importBackupJson(json)
                                                },
                                                onProfileMessage = { msg ->
                                                    viewModel.setProfileMessage(msg)
                                                },
                                                onDeleteProfile = { viewModel.deleteLocalProfile() }
                                            )
                                            BasketbolTab.SETTINGS -> SettingsScreen(
                                                settings = uiState.settings,
                                                updateState = uiState.updateState,
                                                onSelectTheme = { viewModel.updateTheme(it) },
                                                onSelectRefreshInterval = { viewModel.updateRefreshInterval(it) },
                                                onSelectDefaultStartTab = { viewModel.updateDefaultStartTab(it) },
                                                onToggleHideScores = { viewModel.updateHideScores(it) },
                                                onCheckForUpdates = { viewModel.checkForUpdates() },
                                                onDownloadUpdate = { release -> viewModel.downloadUpdate(release) },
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

                    val whatsNew = uiState.whatsNewNotes
                    if (whatsNew != null) {
                        AlertDialog(
                            onDismissRequest = { viewModel.dismissWhatsNew() },
                            containerColor = MaterialTheme.colorScheme.background,
                            title = {
                                Text(
                                    text = "What's new in v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    whatsNew.forEach { item ->
                                        Text(
                                            text = "• $item",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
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
