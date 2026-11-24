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

    var selectedEvent by mutableStateOf<NbaEvent?>(null)
        private set

    var teamPlayers by mutableStateOf<List<TeamPlayerStats>>(emptyList())
        private set

    var isPlayerLoading by mutableStateOf(false)
        private set

    init {
        startLiveScorePolling()
    }

    private fun startLiveScorePolling() {
        viewModelScope.launch {
            while (isActive) {
                fetchScoreboard()
                delay(20_000L) // Mag-a-update every 20 seconds
            }
        }
    }

    fun fetchScoreboard() {
        viewModelScope.launch {
            if (events.isEmpty()) isScoreboardLoading = true
            try {
                val response = RetrofitClient.api.getScoreboard()
                events = response.events
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isScoreboardLoading = false
            }
        }
    }

    fun openGame(event: NbaEvent) {
        selectedEvent = event
        teamPlayers = emptyList()
        fetchPlayerInfo(event.id)
    }

    fun closeGame() {
        selectedEvent = null
        teamPlayers = emptyList()
    }

    private fun fetchPlayerInfo(eventId: String) {
        viewModelScope.launch {
            isPlayerLoading = true
            try {
                val response = RetrofitClient.api.getGameSummary(eventId)
                teamPlayers = response.boxscore?.players.orEmpty()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isPlayerLoading = false
            }
        }
    }
}