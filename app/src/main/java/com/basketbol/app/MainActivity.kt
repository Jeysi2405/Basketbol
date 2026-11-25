package com.basketbol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BasketbolDarkTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val viewModel: BasketbolViewModel = viewModel()
                    val uiState by viewModel.uiState.collectAsState()
                    val currentEvent = uiState.selectedEvent

                    if (currentEvent != null) {
                        BackHandler { viewModel.closeGame() }
                    }

                    AnimatedContent(
                        targetState = currentEvent,
                        transitionSpec = {
                            fadeIn(
                                animationSpec = tween(
                                    durationMillis = 200,
                                    easing = FastOutSlowInEasing
                                )
                            ) togetherWith fadeOut(
                                animationSpec = tween(
                                    durationMillis = 200,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        },
                        label = "screen_transition"
                    ) { event ->
                        if (event != null) {
                            val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
                            val awayTeamId = competitors.find { it.homeAway == "away" }?.team?.id.orEmpty()
                            val homeTeamId = competitors.find { it.homeAway == "home" }?.team?.id.orEmpty()

                            PlayerInfoScreen(
                                gameTitle = event.shortName.ifEmpty { event.name },
                                awayTeamId = awayTeamId,
                                homeTeamId = homeTeamId,
                                teamPlayers = uiState.teamPlayers,
                                isLoading = uiState.isPlayerLoading,
                                errorMessage = uiState.playerErrorMessage,
                                lastUpdatedMillis = uiState.playerLastUpdatedMillis,
                                onRefresh = { viewModel.refreshPlayerInfo() },
                                onBack = { viewModel.closeGame() }
                            )
                        } else {
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ) {
                                        BasketbolTab.entries.forEach { tab ->
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == tab,
                                                onClick = { viewModel.selectTab(tab) },
                                                icon = {},
                                                label = {
                                                    Text(
                                                        text = tab.label,
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                                )
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    AnimatedContent(
                                        targetState = uiState.selectedTab,
                                        transitionSpec = {
                                            fadeIn(
                                                animationSpec = tween(
                                                    durationMillis = 150,
                                                    easing = FastOutSlowInEasing
                                                )
                                            ) togetherWith fadeOut(
                                                animationSpec = tween(
                                                    durationMillis = 150,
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
                                                statusMessage = uiState.scoreboardMessage,
                                                lastUpdatedMillis = uiState.lastUpdatedMillis,
                                                onRefresh = { viewModel.fetchScoreboard() },
                                                onGameClick = { selected -> viewModel.openGame(selected) }
                                            )
                                            BasketbolTab.STANDINGS -> StandingsScreen(
                                                conferences = uiState.conferences,
                                                isLoading = uiState.isStandingsLoading,
                                                onRefresh = { viewModel.fetchStandings() }
                                            )
                                            BasketbolTab.TEAMS -> TeamsScreen(
                                                teams = uiState.teams,
                                                isLoading = uiState.isTeamsLoading,
                                                onRefresh = { viewModel.fetchTeams() }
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
}