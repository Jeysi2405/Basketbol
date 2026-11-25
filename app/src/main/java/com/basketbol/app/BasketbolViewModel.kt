package com.basketbol.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BasketbolViewModel : ViewModel() {

    var events by mutableStateOf<List<NbaEvent>>(emptyList())
        private set

    var isScoreboardLoading by mutableStateOf(false)
        private set

    var scoreboardMessage by mutableStateOf<String?>(null)
        private set

    var lastUpdatedMillis by mutableStateOf<Long?>(null)
        private set

    var selectedEvent by mutableStateOf<NbaEvent?>(null)
        private set

    var teamPlayers by mutableStateOf<List<TeamPlayerStats>>(emptyList())
        private set

    var isPlayerLoading by mutableStateOf(false)
        private set

    var playerErrorMessage by mutableStateOf<String?>(null)
        private set

    var playerLastUpdatedMillis by mutableStateOf<Long?>(null)
        private set

    init {
        startLiveScorePolling()
    }

    private fun startLiveScorePolling() {
        viewModelScope.launch {
            while (isActive) {
                fetchScoreboard()
                delay(20_000L)
            }
        }
    }

    fun fetchScoreboard() {
        viewModelScope.launch {
            if (events.isEmpty()) isScoreboardLoading = true
            try {
                val response = RetrofitClient.api.getScoreboard()
                events = response.events
                lastUpdatedMillis = System.currentTimeMillis()
                scoreboardMessage = if (response.events.isEmpty()) {
                    "No games available right now"
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (events.isEmpty()) {
                    scoreboardMessage = "Unable to load live scores right now"
                }
            } finally {
                isScoreboardLoading = false
            }
        }
    }

    fun openGame(event: NbaEvent) {
        selectedEvent = event
        teamPlayers = emptyList()
        playerLastUpdatedMillis = null
        fetchPlayerInfo(event.id)
    }

    fun refreshPlayerInfo() {
        val currentId = selectedEvent?.id ?: return
        fetchPlayerInfo(currentId)
    }

    fun closeGame() {
        selectedEvent = null
        teamPlayers = emptyList()
        playerLastUpdatedMillis = null
    }

    private fun fetchPlayerInfo(eventId: String) {
        viewModelScope.launch {
            isPlayerLoading = true
            playerErrorMessage = null
            try {
                val response = RetrofitClient.api.getGameSummary(eventId)
                teamPlayers = response.boxscore?.players.orEmpty()
                playerLastUpdatedMillis = System.currentTimeMillis()
            } catch (e: Exception) {
                e.printStackTrace()
                if (teamPlayers.isEmpty()) {
                    playerErrorMessage = "Unable to load player stats right now"
                }
            } finally {
                isPlayerLoading = false
            }
        }
    }
}