package com.basketbol.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
    val selectedEvent: NbaEvent? = null,
    val teamPlayers: List<TeamPlayerStats> = emptyList(),
    val isPlayerLoading: Boolean = false,
    val playerErrorMessage: String? = null,
    val conferences: List<ConferenceStandings> = emptyList(),
    val nbaCupConferences: List<ConferenceStandings> = emptyList(),
    val isStandingsLoading: Boolean = false,
    val standingsErrorMessage: String? = null,
    val teams: List<NbaTeamInfo> = emptyList(),
    val isTeamsLoading: Boolean = false,
    val teamsErrorMessage: String? = null,
    val settings: AppSettings = AppSettings(),
    val userProfile: UserProfile? = null,
    val profileMessage: String? = null,
    val updateState: UpdateState = UpdateState.Idle,
    val whatsNewNotes: List<String>? = null
)

class BasketbolViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val profileRepository = UserProfileRepository(application)
    val updater = GitHubUpdater(application)

    private val initialSettings = settingsRepository.load()
    private val initialProfile = profileRepository.load()
    private val initialWhatsNew: List<String>? = run {
        val lastSeen = settingsRepository.getLastSeenVersionCode()
        when {
            lastSeen == 0 -> {
                settingsRepository.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
                null
            }
            BuildConfig.VERSION_CODE > lastSeen -> CURRENT_VERSION_HIGHLIGHTS
            else -> null
        }
    }

    private val _uiState = MutableStateFlow(
        BasketbolUiState(
            selectedTab = initialSettings.defaultStartTab.tab,
            settings = initialSettings,
            userProfile = initialProfile,
            whatsNewNotes = initialWhatsNew
        )
    )
    val uiState: StateFlow<BasketbolUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null
    private var isScoreboardFetchInFlight = false

    init {
        restartScorePolling(initialSettings.refreshInterval.millis)
        when (initialSettings.defaultStartTab.tab) {
            BasketbolTab.STANDINGS -> fetchStandings()
            BasketbolTab.TEAMS -> fetchTeams()
            else -> Unit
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
        if (isScoreboardFetchInFlight) return
        isScoreboardFetchInFlight = true
        viewModelScope.launch {
            if (_uiState.value.events.isEmpty()) {
                _uiState.update { it.copy(isScoreboardLoading = true) }
            } else if (isManualRefresh) {
                _uiState.update { it.copy(isScoreboardRefreshing = true) }
            }
            try {
                val (months, startOfTodayEt, endWindowMillis) = upcomingMonthWindow()
                val fetchedEvents = coroutineScope {
                    months.map { monthParam ->
                        async {
                            runCatching {
                                RetrofitClient.api.getScoreboard(
                                    dates = monthParam,
                                    limit = 500
                                ).events
                            }.getOrDefault(emptyList())
                        }
                    }.awaitAll().flatten()
                }

                val deduped = fetchedEvents.distinctBy { it.id }
                val windowEvents = deduped.filter { event ->
                    val state = event.status?.type?.state
                    if (state == "in") return@filter true
                    val eventMillis = parseEspnIsoDateMillis(event.date)
                    eventMillis != null && eventMillis in startOfTodayEt..endWindowMillis
                }

                val rawEvents = windowEvents.ifEmpty {
                    RetrofitClient.api.getScoreboard(dates = null).events
                }

                val sortedEvents = rawEvents.sortedWith(
                    compareBy<NbaEvent>(
                        {
                            when (it.status?.type?.state) {
                                "in" -> 0
                                "pre" -> 1
                                else -> 2
                            }
                        },
                        { event ->
                            val millis = parseEspnIsoDateMillis(event.date) ?: Long.MAX_VALUE
                            if (event.status?.type?.state == "post") -millis else millis
                        }
                    )
                )
                _uiState.update { current ->
                    val updatedSelected = current.selectedEvent?.let { sel ->
                        sortedEvents.find { it.id == sel.id } ?: sel
                    }
                    current.copy(
                        events = sortedEvents,
                        selectedEvent = updatedSelected,
                        scoreboardMessage = if (sortedEvents.isEmpty()) {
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
                isScoreboardFetchInFlight = false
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
                playerErrorMessage = null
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
                playerErrorMessage = null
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
            _uiState.update { it.copy(isStandingsLoading = true, standingsErrorMessage = null) }
            try {
                coroutineScope {
                    val regularDeferred = async { RetrofitClient.api.getStandings() }
                    val cupDeferred = async {
                        runCatching { RetrofitClient.api.getNbaCupStandings() }.getOrNull()
                    }
                    val regularResponse = regularDeferred.await()
                    val cupResponse = cupDeferred.await()
                    _uiState.update {
                        it.copy(
                            conferences = regularResponse.children,
                            nbaCupConferences = cupResponse?.children ?: it.nbaCupConferences,
                            standingsErrorMessage = null
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_uiState.value.conferences.isEmpty()) {
                    _uiState.update {
                        it.copy(standingsErrorMessage = "Unable to load standings right now")
                    }
                }
            } finally {
                _uiState.update { it.copy(isStandingsLoading = false) }
            }
        }
    }

    fun fetchTeams() {
        viewModelScope.launch {
            _uiState.update { it.copy(isTeamsLoading = true, teamsErrorMessage = null) }
            try {
                val response = RetrofitClient.api.getTeams()
                val loadedTeams = response.sports
                    .firstOrNull()
                    ?.leagues
                    ?.firstOrNull()
                    ?.teams
                    ?.map { it.team }
                    .orEmpty()
                _uiState.update {
                    it.copy(
                        teams = loadedTeams,
                        teamsErrorMessage = null
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_uiState.value.teams.isEmpty()) {
                    _uiState.update {
                        it.copy(teamsErrorMessage = "Unable to load teams right now")
                    }
                }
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
                    it.copy(teamPlayers = response.boxscore?.players.orEmpty())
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

    // Local Profile & Backup actions

    fun createLocalProfile(displayName: String, favoriteTeam: NbaTeamInfo?) {
        val trimmed = displayName.trim()
        if (trimmed.isEmpty()) return
        val profile = UserProfile(
            displayName = trimmed,
            favoriteTeamId = favoriteTeam?.id.orEmpty(),
            favoriteTeamName = favoriteTeam?.displayName.orEmpty(),
            favoriteTeamAbbr = favoriteTeam?.abbreviation.orEmpty(),
            favoriteTeamLogo = favoriteTeam?.logos?.firstOrNull()?.href.orEmpty()
        )
        profileRepository.save(profile)
        _uiState.update { it.copy(userProfile = profile, profileMessage = null) }
    }

    fun updateDisplayName(newName: String) {
        val current = _uiState.value.userProfile ?: return
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val updated = current.copy(displayName = trimmed)
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
    }

    fun updateFavoriteTeam(team: NbaTeamInfo?) {
        val current = _uiState.value.userProfile ?: return
        val updated = current.copy(
            favoriteTeamId = team?.id.orEmpty(),
            favoriteTeamName = team?.displayName.orEmpty(),
            favoriteTeamAbbr = team?.abbreviation.orEmpty(),
            favoriteTeamLogo = team?.logos?.firstOrNull()?.href.orEmpty()
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
    }

    fun deleteLocalProfile() {
        profileRepository.clear()
        _uiState.update { it.copy(userProfile = null, profileMessage = null) }
    }

    fun buildBackupJson(): String? {
        val profile = _uiState.value.userProfile ?: return null
        return serializeProfileBackup(profile, _uiState.value.settings)
    }

    fun importBackupJson(json: String) {
        deserializeProfileBackup(json)
            .onSuccess { backup ->
                val previousInterval = _uiState.value.settings.refreshInterval
                profileRepository.save(backup.profile)
                settingsRepository.save(backup.settings)
                if (backup.settings.refreshInterval != previousInterval) {
                    restartScorePolling(backup.settings.refreshInterval.millis)
                }
                _uiState.update {
                    it.copy(
                        userProfile = backup.profile,
                        settings = backup.settings,
                        profileMessage = "Profile and settings restored"
                    )
                }
            }
            .onFailure { err ->
                _uiState.update {
                    it.copy(profileMessage = err.message ?: "Unable to read backup file")
                }
            }
    }

    fun setProfileMessage(message: String?) {
        _uiState.update { it.copy(profileMessage = message) }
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

    fun dismissWhatsNew() {
        settingsRepository.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
        _uiState.update { it.copy(whatsNewNotes = null) }
    }

    private fun upcomingMonthWindow(): Triple<List<String>, Long, Long> {
        val etZone = TimeZone.getTimeZone("America/New_York")
        val monthFormatter = SimpleDateFormat("yyyyMM", Locale.US).apply {
            timeZone = etZone
        }
        val cal = Calendar.getInstance(etZone).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfTodayEt = cal.timeInMillis
        val firstMonth = monthFormatter.format(cal.time)

        cal.add(Calendar.DAY_OF_YEAR, 30)
        val secondMonth = monthFormatter.format(cal.time)
        val endWindowMillis = startOfTodayEt + 31L * 24 * 60 * 60 * 1000

        val months = listOf(firstMonth, secondMonth).distinct()
        return Triple(months, startOfTodayEt, endWindowMillis)
    }

    companion object {
        private val CURRENT_VERSION_HIGHLIGHTS = listOf(
            "Games screen now displays incoming NBA games up to 1 month grouped by date",
            "Added NBA Cup standings (East & West Groups A–C) and an NBA Cup Leaders preview",
            "Replaced Games and Standings tabs with theme-styled selection boxes"
        )
    }
}
