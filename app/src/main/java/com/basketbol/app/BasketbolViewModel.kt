package com.basketbol.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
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
    TEAMS("Teams"),
    PROFILE("Profile"),
    SETTINGS("Settings")
}

data class BasketbolUiState(
    val selectedTab: BasketbolTab = BasketbolTab.GAMES,
    val events: List<NbaEvent> = emptyList(),
    val isScoreboardLoading: Boolean = false,
    val isScoreboardRefreshing: Boolean = false,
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
    val isTeamsLoading: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val isFirebaseConfigured: Boolean = false,
    val userProfile: UserProfile? = null,
    val isAuthLoading: Boolean = false,
    val authErrorMessage: String? = null,
    val updateState: UpdateState = UpdateState.Idle
)

class BasketbolViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val profileRepository = UserProfileRepository(application)
    val updater = GitHubUpdater(application)

    private val initialSettings = settingsRepository.load()

    private val _uiState = MutableStateFlow(
        BasketbolUiState(
            selectedTab = initialSettings.defaultStartTab.tab,
            settings = initialSettings,
            isFirebaseConfigured = profileRepository.isFirebaseConfigured
        )
    )
    val uiState: StateFlow<BasketbolUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null

    init {
        restartScorePolling(initialSettings.refreshInterval.millis)
        when (initialSettings.defaultStartTab.tab) {
            BasketbolTab.STANDINGS -> fetchStandings()
            BasketbolTab.TEAMS -> fetchTeams()
            else -> Unit
        }
        loadInitialProfile()
    }

    private fun loadInitialProfile() {
        if (!profileRepository.isFirebaseConfigured) return
        viewModelScope.launch {
            val profile = profileRepository.getCurrentProfile()
            _uiState.update { it.copy(userProfile = profile) }
        }
    }

    private fun restartScorePolling(intervalMillis: Long?) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            if (intervalMillis == null) {
                if (_uiState.value.events.isEmpty()) {
                    fetchScoreboard()
                }
                return@launch
            }
            while (isActive) {
                fetchScoreboard()
                delay(intervalMillis)
            }
        }
    }

    fun fetchScoreboard(isManualRefresh: Boolean = false) {
        viewModelScope.launch {
            if (_uiState.value.events.isEmpty()) {
                _uiState.update { it.copy(isScoreboardLoading = true) }
            } else if (isManualRefresh) {
                _uiState.update { it.copy(isScoreboardRefreshing = true) }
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
                _uiState.update {
                    it.copy(
                        isScoreboardLoading = false,
                        isScoreboardRefreshing = false
                    )
                }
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
            BasketbolTab.TEAMS, BasketbolTab.PROFILE -> if (_uiState.value.teams.isEmpty()) fetchTeams()
            BasketbolTab.GAMES, BasketbolTab.SETTINGS -> Unit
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

    // Settings actions

    fun updateTheme(theme: ThemePreference) {
        updateSettings { it.copy(theme = theme) }
    }

    fun updateRefreshInterval(interval: RefreshInterval) {
        updateSettings { it.copy(refreshInterval = interval) }
        restartScorePolling(interval.millis)
    }

    fun updateDefaultStartTab(startTab: StartTabOption) {
        updateSettings { it.copy(defaultStartTab = startTab) }
    }

    fun updateHideScores(hideScores: Boolean) {
        updateSettings { it.copy(hideScores = hideScores) }
    }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_uiState.value.settings)
        settingsRepository.save(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    // Auth & Profile actions

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            profileRepository.signInWithEmail(email, password)
                .onSuccess { profile ->
                    _uiState.update { it.copy(userProfile = profile, isAuthLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = err.message ?: "Unable to sign in"
                        )
                    }
                }
        }
    }

    fun signUpWithEmail(displayName: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            profileRepository.signUpWithEmail(displayName, email, password)
                .onSuccess { profile ->
                    _uiState.update { it.copy(userProfile = profile, isAuthLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = err.message ?: "Unable to create account"
                        )
                    }
                }
        }
    }

    fun signInWithGoogleIdToken(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            profileRepository.signInWithGoogleIdToken(idToken)
                .onSuccess { profile ->
                    _uiState.update { it.copy(userProfile = profile, isAuthLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = err.message ?: "Google sign-in failed"
                        )
                    }
                }
        }
    }

    fun reportAuthError(message: String) {
        _uiState.update { it.copy(authErrorMessage = message, isAuthLoading = false) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authErrorMessage = null) }
    }

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            profileRepository.updateDisplayName(newName)
                .onSuccess { profile ->
                    _uiState.update { it.copy(userProfile = profile, isAuthLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = err.message ?: "Unable to update name"
                        )
                    }
                }
        }
    }

    fun updateFavoriteTeam(team: NbaTeamInfo?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            profileRepository.updateFavoriteTeam(team)
                .onSuccess { profile ->
                    _uiState.update { it.copy(userProfile = profile, isAuthLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = err.message ?: "Unable to save favorite team"
                        )
                    }
                }
        }
    }

    fun signOut() {
        profileRepository.signOut()
        _uiState.update { it.copy(userProfile = null, authErrorMessage = null) }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            profileRepository.deleteAccount()
                .onSuccess {
                    _uiState.update { it.copy(userProfile = null, isAuthLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = err.message ?: "Unable to delete account"
                        )
                    }
                }
        }
    }

    // GitHub Releases Updater actions

    fun checkForUpdates() {
        viewModelScope.launch {
            _uiState.update { it.copy(updateState = UpdateState.Checking) }
            val result = updater.checkForUpdate(
                repo = BuildConfig.GITHUB_REPO,
                currentVersion = BuildConfig.VERSION_NAME
            )
            _uiState.update { it.copy(updateState = result) }
        }
    }

    fun downloadUpdate(release: ReleaseInfo) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    updateState = UpdateState.Downloading(
                        release = release,
                        downloadedBytes = 0L,
                        totalBytes = release.apkSizeBytes,
                        speedBytesPerSec = 0L
                    )
                )
            }
            updater.downloadApkFast(release) { downloaded, total, speed ->
                _uiState.update {
                    it.copy(
                        updateState = UpdateState.Downloading(
                            release = release,
                            downloadedBytes = downloaded,
                            totalBytes = total,
                            speedBytesPerSec = speed
                        )
                    )
                }
            }.onSuccess { apkFile ->
                _uiState.update {
                    it.copy(
                        updateState = UpdateState.ReadyToInstall(
                            apkFile = apkFile,
                            versionName = release.versionName
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updateState = UpdateState.Error(
                            err.message ?: "Download failed"
                        )
                    )
                }
            }
        }
    }

    fun resetUpdateState() {
        _uiState.update { it.copy(updateState = UpdateState.Idle) }
    }
}
