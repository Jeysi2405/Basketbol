package com.basketbol.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class BasketbolTab(val label: String) {
    GAMES("Games"),
    STANDINGS("Standings"),
    TEAMS("Teams")
}

data class BasketbolUiState(
    val selectedTab: BasketbolTab = BasketbolTab.GAMES,
    val events: List<NbaEvent> = emptyList(),
    val isScoreboardLoading: Boolean = false,
    val scoreboardMessage: String? = null,
    val lastUpdatedMillis: Long? = null,
    val selectedEvent: NbaEvent? = null,
    val teamPlayers: List<TeamPlayerStats> = emptyList(),
    val isPlayerLoading: Boolean = false,
    val playerErrorMessage: String? = null,
    val playerLastUpdatedMillis: Long? = null,
    val conferences: List<ConferenceStandings> = emptyList(),
    val isStandingsLoading: Boolean = false,
    val teams: List<NbaTeamInfo> = emptyList(),
    val isTeamsLoading: Boolean = false
)

class BasketbolViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BasketbolUiState())
    val uiState: StateFlow<BasketbolUiState> = _uiState.asStateFlow()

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
            if (_uiState.value.events.isEmpty()) {
                _uiState.update { it.copy(isScoreboardLoading = true) }
            }
            try {
                val response = RetrofitClient.api.getScoreboard()
                _uiState.update {
                    it.copy(
                        events = response.events,
                        lastUpdatedMillis = System.currentTimeMillis(),
                        scoreboardMessage = if (response.events.isEmpty()) {
                            "No games available right now"
                        } else {
                            null
                        }
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_uiState.value.events.isEmpty()) {
                    _uiState.update {
                        it.copy(scoreboardMessage = "Unable to load live scores right now")
                    }
                }
            } finally {
                _uiState.update { it.copy(isScoreboardLoading = false) }
            }
        }
    }

    fun openGame(event: NbaEvent) {
        _uiState.update {
            it.copy(
                selectedEvent = event,
                teamPlayers = emptyList(),
                playerErrorMessage = null,
                playerLastUpdatedMillis = null
            )
        }
        fetchPlayerInfo(event.id)
    }

    fun refreshPlayerInfo() {
        val currentId = _uiState.value.selectedEvent?.id ?: return
        fetchPlayerInfo(currentId)
    }

    fun closeGame() {
        _uiState.update {
            it.copy(
                selectedEvent = null,
                teamPlayers = emptyList(),
                playerErrorMessage = null,
                playerLastUpdatedMillis = null
            )
        }
    }

    fun selectTab(tab: BasketbolTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        when (tab) {
            BasketbolTab.STANDINGS -> if (_uiState.value.conferences.isEmpty()) fetchStandings()
            BasketbolTab.TEAMS -> if (_uiState.value.teams.isEmpty()) fetchTeams()
            BasketbolTab.GAMES -> Unit
        }
    }

    fun fetchStandings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isStandingsLoading = true) }
            try {
                val response = RetrofitClient.api.getStandings()
                _uiState.update { it.copy(conferences = response.children) }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _uiState.update { it.copy(isStandingsLoading = false) }
            }
        }
    }

    fun fetchTeams() {
        viewModelScope.launch {
            _uiState.update { it.copy(isTeamsLoading = true) }
            try {
                val response = RetrofitClient.api.getTeams()
                val loadedTeams = response.sports
                    .firstOrNull()
                    ?.leagues
                    ?.firstOrNull()
                    ?.teams
                    ?.map { it.team }
                    .orEmpty()
                _uiState.update { it.copy(teams = loadedTeams) }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _uiState.update { it.copy(isTeamsLoading = false) }
            }
        }
    }

    private fun fetchPlayerInfo(eventId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isPlayerLoading = true, playerErrorMessage = null) }
            try {
                val response = RetrofitClient.api.getGameSummary(eventId)
                _uiState.update {
                    it.copy(
                        teamPlayers = response.boxscore?.players.orEmpty(),
                        playerLastUpdatedMillis = System.currentTimeMillis()
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_uiState.value.teamPlayers.isEmpty()) {
                    _uiState.update {
                        it.copy(playerErrorMessage = "Unable to load player stats right now")
                    }
                }
            } finally {
                _uiState.update { it.copy(isPlayerLoading = false) }
            }
        }
    }
}