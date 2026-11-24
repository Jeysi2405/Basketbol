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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BasketbolDarkTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val viewModel: BasketbolViewModel = viewModel()
                    val currentEvent = viewModel.selectedEvent

                    if (currentEvent != null) {
                        BackHandler { viewModel.closeGame() }
                    }

                    ScoreboardScreen(
                        events = viewModel.events,
                        isLoading = viewModel.isScoreboardLoading,
                        statusMessage = viewModel.scoreboardMessage,
                        lastUpdatedMillis = viewModel.lastUpdatedMillis,
                        onRefresh = { viewModel.fetchScoreboard() },
                        onGameClick = { selected -> viewModel.openGame(selected) }
                    )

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
                            PlayerInfoScreen(
                                gameTitle = event.shortName.ifEmpty { event.name },
                                teamPlayers = viewModel.teamPlayers,
                                isLoading = viewModel.isPlayerLoading,
                                onBack = { viewModel.closeGame() }
                            )
                        } else {
                            ScoreboardScreen(
                                events = viewModel.events,
                                isLoading = viewModel.isScoreboardLoading,
                                onGameClick = { selected -> viewModel.openGame(selected) }
                            )
                        }
                    }
                }
            }
        }
    }
}