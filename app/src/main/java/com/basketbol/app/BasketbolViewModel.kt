package com.basketbol.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class BasketbolTab(val label: String) {
    GAMES("Games"),
    STANDINGS("Standings"),
    EXPLORE("Explore"),
    TEAMS("Teams"),
    SETTINGS("Settings")
}

data class ReleaseChangelog(
    val version: String,
    val date: String,
    val added: List<String>,
    val changed: List<String>
)

val APP_CHANGELOGS = listOf(
    ReleaseChangelog(
        version = "6.9",
        date = "Dec 2026",
        added = emptyList(),
        changed = listOf(
            "Made cards softer and more rounded across the entire app",
            "Cleaned up the Games screen with a simpler date bar, segmented status filters, and roomier score cards without bottom clutter",
            "Cleaned up the Standings screen with simpler tabs, aligned in-card headers, and more breathing room between rows and tiers"
        )
    ),
    ReleaseChangelog(
        version = "6.7",
        date = "Dec 2026",
        added = listOf(
            "Standardized design tokens for spacing, typography, border radii, and high-contrast status colors across the entire app"
        ),
        changed = listOf(
            "Established a cleaner, restrained typography scale with balanced weights instead of bold text everywhere",
            "Removed oversized headings and tiny sub-11sp text so typography scales cleanly across screen sizes",
            "Aligned numerical columns with tabular monospace digits in standings, box scores, quarter tables, and career stats",
            "Replaced overly rounded bubbles and arbitrary padding with crisp, consistent corner radii and spacing",
            "Improved text contrast and line widths for easier reading in both light and dark modes"
        )
    ),
    ReleaseChangelog(
        version = "6.4",
        date = "Dec 2026",
        added = listOf(
            "Open-source NBA roster data fallback backed by community GitHub Basketball-Reference datasets",
            "Complete NBA jersey archive covering 2,000+ jerseys across all 30 teams, including the latest 2026–27 Association, Icon, Statement, City, Classic, and Specter Editions plus every historical and once-worn jersey",
            "Live 2026–27 player salary, contract years, and career earnings inside Player Profiles"
        ),
        changed = listOf(
            "Fixed viewing team rosters so all 30 current 2026–27 rosters and head coaches load reliably",
            "Refreshed player profile data and upgraded player avatars to the latest 2026–27 HD portraits across the app",
            "Removed outline borders around team logos for a cleaner look",
            "Cleaned up unused code and improved overall app stability"
        )
    ),
    ReleaseChangelog(
        version = "6.0.4",
        date = "Dec 2026",
        added = emptyList(),
        changed = listOf(
            "Replaced dot separators (•) with cross separators (×) across all screens and shared cards"
        )
    ),
    ReleaseChangelog(
        version = "6.0",
        date = "Dec 2026",
        added = listOf(
            "Explore tab with Global Search for any NBA player or team, plus a quick search button in Games",
            "League Leaders tab showing top NBA players across PPG, RPG, APG, SPG, BPG, 3PM, shooting splits, and PER",
            "NBA News and League-Wide Injury Report hubs with status filters and tappable player profiles",
            "Player and Team Comparison tool to compare any two players or two teams side by side across current stats, career averages, and all-time history",
            "Multi-favorite teams and players plus custom alert controls for tipoff, live start, close 4th quarter games, and final scores",
            "Game Flow lead-change chart inside Game Details and All-Time Win % trend chart inside Team History",
            "One-tap Share Stat Cards to export game scores and player stat lines as clean images"
        ),
        changed = emptyList()
    ),
    ReleaseChangelog(
        version = "5.0",
        date = "Dec 2026",
        added = listOf(
            "Full Player Profile and Stats screen with live season stats and NBA ranks, shooting splits, career regular season and playoff tables, full game log, bio, and awards",
            "Complete NBA franchise history from 1946 to present for all 30 teams, including every season's record and stats, all-time stat leaders, award winners, All-Stars, relocation eras, and retired jersey numbers",
            "Live team stats with NBA league ranks, head coach, arena info, and full season schedule on every Team Profile"
        ),
        changed = listOf(
            "Redesigned Team Profile, Player Profile, and Team Season Stats screens to support browsing any historical season back to a franchise's first year",
            "Tapping any player in a team roster, game box score, game preview, or your favorites now opens their full stats profile"
        )
    ),
    ReleaseChangelog(
        version = "4.6",
        date = "Dec 2026",
        added = listOf(
            "Quarter-by-quarter scores, team stat comparison bars, live play-by-play feed, and live auto-refresh inside Game Details",
            "Team Schedule tab showing upcoming games and recent win/loss results inside Team Details",
            "Background favorite team and player game alerts with WorkManager that deep-link straight to the game when tapped",
            "Offline cache for games, standings, and teams so HoopLive opens instantly and works without internet",
            "Compact Home Screen Widget showing live scores or your favorite team's next tipoff"
        ),
        changed = emptyList()
    ),
    ReleaseChangelog(
        version = "4.0",
        date = "Dec 2026",
        added = listOf(
            "Tap team logos in Games, Game Details, and Brackets to jump straight to team profiles and season stats",
            "Time zone setting in Settings to switch between Device Time, PHT, and ET",
            "Animated shimmer skeleton loaders across Games, Standings, Teams, Roster, Profile pickers, and Game Details"
        ),
        changed = listOf(
            "Unified Game Detail, Team Detail, and Profile screens with grouped cards, segmented pill tabs, and compact search bars"
        )
    ),
    ReleaseChangelog(
        version = "3.7",
        date = "Dec 2026",
        added = emptyList(),
        changed = listOf(
            "Replaced all app icons with Phosphor Regular and Filled icons, with Filled active tab icons in the bottom navigation bar"
        )
    ),
    ReleaseChangelog(
        version = "3.6.4",
        date = "Dec 2026",
        added = emptyList(),
        changed = listOf(
            "Switched the app font across all screens to Google Sans"
        )
    ),
    ReleaseChangelog(
        version = "3.6",
        date = "Dec 2026",
        added = listOf(
            "Conference filter bar (All, East, West) and a pinned Favorite Team card at the top of Teams",
            "Quick Profile card at the top of Settings for one-tap access to your profile and team alerts"
        ),
        changed = listOf(
            "Redesigned Teams with a sleek search bar and a clean 2-column team logo grid",
            "Grouped Settings into clean Preferences, Updates, and About cards with animated pill selectors and a compact update check button"
        )
    ),
    ReleaseChangelog(
        version = "3.2",
        date = "Dec 2026",
        added = listOf(
            "Day step arrows, activity dots on the calendar strip, and quick status filters (All, Live, Upcoming, Final) in Games",
            "Separate Bracket, East, and West sub-tabs for NBA Cup and Playoffs so every round is easier to browse"
        ),
        changed = listOf(
            "Redesigned game cards with clean stacked team rows, aligned scores, and compact top-player highlights",
            "Grouped Standings into clear Playoff, Play-In, and Outside cards with a pinned table header and full-width tab switcher",
            "Switched release builds to a permanent signing key for smooth future in-app updates"
        )
    ),
    ReleaseChangelog(
        version = "2.8",
        date = "Dec 2026",
        added = emptyList(),
        changed = listOf(
            "Replaced the liquid glass navigation bar with a clean, high-contrast solid pill navigation bar"
        )
    ),
    ReleaseChangelog(
        version = "2.4",
        date = "Dec 2026",
        added = emptyList(),
        changed = listOf(
            "Fixed floating glass navigation bar tap/drag state so tapping Games (or any initial tab) reliably switches back from Standings, Teams, and Settings"
        )
    ),
    ReleaseChangelog(
        version = "2.3",
        date = "Dec 2026",
        added = listOf(
            "Season dropdown selector in Standings team season stats (2000 to present)"
        ),
        changed = listOf(
            "Updated Standings icon to Social Leaderboard and Teams icon to Heart",
            "Removed the NBA Cup Leaders preview card from the East and West standings tabs"
        )
    ),
    ReleaseChangelog(
        version = "2.2",
        date = "Dec 2026",
        added = listOf(
            "Floating Liquid Glass pill navigation bar with live AGSL backdrop refraction, chromatic bezel optics, and diagonal specular rim highlights",
            "Interactive travelling glass lens that swells, magnifies, and tracks taps or horizontal drag scrubbing across tabs with haptic feedback"
        ),
        changed = listOf(
            "All main tab screens now scroll edge-to-edge behind the floating glass navigation pill with automatic bottom clearance"
        )
    ),
    ReleaseChangelog(
        version = "2.1",
        date = "Dec 2026",
        added = listOf(
            "App update reminder notifications when a new GitHub release is available, opening directly to Settings when tapped",
            "Update reminders toggle and Settings tab badge dot when an update is ready",
            "Jerseys tab in Teams featuring current, alternate (Association, Icon, Statement, City, Classic), classic alternate, and historical era jerseys for all 30 NBA teams with full-size preview"
        ),
        changed = listOf(
            "Settings now always displays a prominent Update button and automatically checks for updates on app launch"
        )
    ),
    ReleaseChangelog(
        version = "2.0",
        date = "Dec 2026",
        added = listOf(
            "Clickable teams in Standings with full current season stats and historical seasons back to 2000",
            "Team-colored Win Probability bar using each team's main color with automatic clash prevention",
            "Expandable full-size logo preview in Team Logo History",
            "Player profile bottom sheet when tapping players in Teams roster"
        ),
        changed = listOf(
            "Replaced historical team logos with crisp, natively transparent PNGs across all 30 franchises",
            "Cleaner Teams roster list showing avatar and player name until tapped for full profile"
        )
    ),
    ReleaseChangelog(
        version = "1.9",
        date = "Dec 2026",
        added = listOf(
            "Material Design 3 micro-transitions across tabs, chips, and expandable rows",
            "Real official Eastern and Western Conference logos bundled offline",
            "App Credits and Terms & Legal dialogs in Settings",
            "Shared Coil memory and disk image cache for smoother scrolling"
        ),
        changed = listOf(
            "Major performance boost: lightweight 5s live-day polling, lifecycle-aware background pause, and cached date parsing",
            "NBA Cup and Playoffs tabs now display clean trophy icons without wordmark text",
            "Data source in Settings is now expandable and hidden by default"
        )
    ),
    ReleaseChangelog(
        version = "1.8",
        date = "Dec 2026",
        added = listOf(
            "Live-advancing NBA Cup and NBA Playoffs brackets with Play-In, scores, and winners",
            "Upcoming game previews with odds, win probability, players to watch, injuries, starters, and bench",
            "Team details with live current rosters, franchise achievements, and old-to-current logo history",
            "Expandable player box-score rows with avatars, highlight badges, and full game stats",
            "Favorite player picker and game-day & live notifications in Profile",
            "Floating bottom-center Today button when browsing other dates"
        ),
        changed = listOf(
            "Default auto-refresh interval set to 5s and removed Hide scores toggle",
            "Removed Profile import/export backup section",
            "Cleaner Games screen with no dividers, no middle dots, curved corners, and opposite-end Today/Date",
            "What's New and update prompts now show strictly once per update",
            "Added Basketball-Reference as data source for franchise history and classic logos"
        )
    ),
    ReleaseChangelog(
        version = "1.7",
        date = "Dec 2026",
        added = listOf(
            "Calendar day picker in Games",
            "Home court and best players from last game on game cards",
            "Changelog view in Settings",
            "App name and Profile button in Games header",
            "Custom icons for East, West, NBA Cup, and Playoffs"
        ),
        changed = listOf(
            "New Urbanist font across the whole app",
            "Cleaner game cards with centered logos and no dashes",
            "Fixed NBA Cup and Playoffs brackets with custom trophies",
            "Moved Profile out of the bottom bar"
        )
    ),
    ReleaseChangelog(
        version = "1.6",
        date = "Dec 2026",
        added = listOf(
            "NBA Cup bracket and projected Playoff bracket",
            "Past 1 month and upcoming games in PH time",
            "Multi-source failover using ESPN Mirror and TheSportsDB"
        ),
        changed = listOf(
            "Updated Standings & Teams icons and minimal app icon"
        )
    ),
    ReleaseChangelog(
        version = "1.5",
        date = "Nov 2026",
        added = listOf(
            "NBA Cup standings and theme selection boxes"
        ),
        changed = listOf(
            "1-month upcoming games schedule"
        )
    ),
    ReleaseChangelog(
        version = "1.4",
        date = "Oct 2026",
        added = listOf(
            "Local user profile with favorite team and JSON backup",
            "Hide scores toggle and What's New dialog"
        ),
        changed = listOf(
            "Fixed GitHub updater 403 error"
        )
    )
)

data class BasketbolUiState(
    val selectedTab: BasketbolTab = BasketbolTab.GAMES,
    val events: List<NbaEvent> = emptyList(),
    val isScoreboardLoading: Boolean = false,
    val isScoreboardRefreshing: Boolean = false,
    val scoreboardMessage: String? = null,
    val selectedEvent: NbaEvent? = null,
    val isProfileOpen: Boolean = false,
    val teamPlayers: List<TeamPlayerStats> = emptyList(),
    val gameDetailExtras: GameDetailExtras = GameDetailExtras(),
    val gamePreview: UpcomingGamePreview? = null,
    val isPlayerLoading: Boolean = false,
    val playerErrorMessage: String? = null,
    val conferences: List<ConferenceStandings> = emptyList(),
    val nbaCupConferences: List<ConferenceStandings> = emptyList(),
    val isStandingsLoading: Boolean = false,
    val standingsErrorMessage: String? = null,
    val selectedStandingsTeam: StandingsTeam? = null,
    val selectedStandingsSeason: Int = CURRENT_NBA_SEASON_YEAR,
    val selectedSeasonTeamStats: StandingsEntry? = null,
    val selectedSeasonLiveStats: Map<String, TeamStatItem> = emptyMap(),
    val selectedStandingsTeamHistory: FranchiseHistory? = null,
    val isSeasonStatsLoading: Boolean = false,
    val seasonStatsError: String? = null,
    val teams: List<NbaTeamInfo> = emptyList(),
    val isTeamsLoading: Boolean = false,
    val teamsErrorMessage: String? = null,
    val selectedTeam: NbaTeamInfo? = null,
    val selectedTeamRoster: List<RosterAthlete> = emptyList(),
    val selectedTeamLiveExtras: TeamLiveProfileExtras = TeamLiveProfileExtras(),
    val selectedTeamHistory: FranchiseHistory? = null,
    val isRosterLoading: Boolean = false,
    val rosterErrorMessage: String? = null,
    val selectedPlayerTarget: PlayerProfileTarget? = null,
    val selectedPlayerDetails: PlayerProfileDetails? = null,
    val isPlayerProfileLoading: Boolean = false,
    val playerProfileError: String? = null,
    val leaders: List<NbaLeaderCategory> = emptyList(),
    val isLeadersLoading: Boolean = false,
    val newsArticles: List<NbaNewsArticle> = emptyList(),
    val isNewsLoading: Boolean = false,
    val injuryGroups: List<TeamInjuryGroup> = emptyList(),
    val isInjuriesLoading: Boolean = false,
    val globalSearchQuery: String = "",
    val globalSearchPlayers: List<PlayerProfileTarget> = emptyList(),
    val isGlobalSearching: Boolean = false,
    val compareLeftPlayer: PlayerProfileDetails? = null,
    val compareRightPlayer: PlayerProfileDetails? = null,
    val isComparePlayerLoading: Boolean = false,
    val compareLeftTeam: NbaTeamInfo? = null,
    val compareRightTeam: NbaTeamInfo? = null,
    val compareLeftTeamLive: TeamLiveProfileExtras = TeamLiveProfileExtras(),
    val compareRightTeamLive: TeamLiveProfileExtras = TeamLiveProfileExtras(),
    val compareLeftTeamHistory: FranchiseHistory? = null,
    val compareRightTeamHistory: FranchiseHistory? = null,
    val isCompareTeamLoading: Boolean = false,
    val comparePickerResults: List<PlayerProfileTarget> = emptyList(),
    val isComparePickerSearching: Boolean = false,
    val profilePickerRoster: List<RosterAthlete> = emptyList(),
    val isProfileRosterLoading: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val userProfile: UserProfile? = null,
    val profileMessage: String? = null,
    val updateState: UpdateState = UpdateState.Idle,
    val promptedUpdateVersion: String? = null,
    val whatsNewChangelog: ReleaseChangelog? = null
)

class BasketbolViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val profileRepository = UserProfileRepository(application)
    private val offlineCache = OfflineCacheRepository(application)
    val updater = GitHubUpdater(application)

    private val initialSettings = settingsRepository.load()
    private val initialProfile = profileRepository.load()
    private val initialCachedEvents = offlineCache.loadEvents()
    private val initialCachedStandings = offlineCache.loadStandings()
    private val initialCachedTeams = offlineCache.loadTeams()
    private val initialWhatsNew: ReleaseChangelog? = run {
        val lastSeen = settingsRepository.getLastSeenVersionCode()
        when {
            lastSeen == 0 -> {
                settingsRepository.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
                null
            }
            BuildConfig.VERSION_CODE > lastSeen -> {
                settingsRepository.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
                APP_CHANGELOGS.firstOrNull()
            }
            else -> null
        }
    }

    private val _uiState = MutableStateFlow(
        BasketbolUiState(
            selectedTab = initialSettings.defaultStartTab.tab,
            events = initialCachedEvents,
            conferences = initialCachedStandings.conferences,
            nbaCupConferences = initialCachedStandings.nbaCupConferences,
            teams = initialCachedTeams,
            settings = initialSettings,
            userProfile = initialProfile,
            whatsNewChangelog = initialWhatsNew
        )
    )
    val uiState: StateFlow<BasketbolUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null
    private var gameDetailPollingJob: Job? = null
    private var globalSearchJob: Job? = null
    private var compareSearchJob: Job? = null
    private var isScoreboardFetchInFlight = false
    private var hasLoadedFullWindow = false
    private var isAppInForeground = true
    private val historicalStandingsCache = mutableMapOf<Int, List<ConferenceStandings>>()
    private val playerProfileCache = mutableMapOf<String, PlayerProfileDetails>()
    private val teamLiveExtrasCache = mutableMapOf<String, TeamLiveProfileExtras>()
    private val teamSeasonLiveStatsCache = mutableMapOf<Pair<String, Int>, Map<String, TeamStatItem>>()

    init {
        restartScorePolling(initialSettings.refreshInterval.millis)
        when (initialSettings.defaultStartTab.tab) {
            BasketbolTab.STANDINGS -> fetchStandings()
            BasketbolTab.TEAMS -> fetchTeams()
            else -> Unit
        }
        checkForUpdates(silent = true)
    }

    fun setAppForeground(inForeground: Boolean) {
        if (isAppInForeground == inForeground) return
        isAppInForeground = inForeground
        if (inForeground) {
            restartScorePolling(_uiState.value.settings.refreshInterval.millis)
            restartGameDetailPolling()
        } else {
            pollingJob?.cancel()
            pollingJob = null
            gameDetailPollingJob?.cancel()
            gameDetailPollingJob = null
        }
    }

    private fun restartScorePolling(intervalMillis: Long?) {
        pollingJob?.cancel()
        if (!isAppInForeground) return
        pollingJob = viewModelScope.launch {
            if (intervalMillis == null) {
                if (_uiState.value.events.isEmpty()) {
                    fetchScoreboard()
                }
                return@launch
            }
            while (isActive) {
                fetchScoreboard(isManualRefresh = false)
                delay(intervalMillis)
            }
        }
    }

    fun fetchScoreboard(isManualRefresh: Boolean = false) {
        if (isScoreboardFetchInFlight) return
        isScoreboardFetchInFlight = true
        val needsFullWindow = !hasLoadedFullWindow || isManualRefresh || _uiState.value.events.isEmpty()

        viewModelScope.launch {
            if (_uiState.value.events.isEmpty()) {
                _uiState.update { it.copy(isScoreboardLoading = true) }
            } else if (isManualRefresh) {
                _uiState.update { it.copy(isScoreboardRefreshing = true) }
            }
            try {
                val sortedEvents = withContext(Dispatchers.Default) {
                    if (needsFullWindow) {
                        val (months, startWindowMillis, endWindowMillis) = twoMonthGameWindow()
                        val fetchedEvents = coroutineScope {
                            months.map { monthParam ->
                                async {
                                    runCatching {
                                        RetrofitClient.withEspnFallback { service ->
                                            service.getScoreboard(
                                                dates = monthParam,
                                                limit = 500
                                            ).events
                                        }
                                    }.getOrDefault(emptyList())
                                }
                            }.awaitAll().flatten()
                        }

                        val deduped = fetchedEvents.distinctBy { it.id }
                        val windowEvents = deduped.filter { event ->
                            val state = event.status?.type?.state
                            if (state == "in") return@filter true
                            val eventMillis = parseEspnIsoDateMillis(event.date)
                            eventMillis != null && eventMillis in startWindowMillis..endWindowMillis
                        }

                        val rawEvents = if (windowEvents.isNotEmpty()) {
                            hasLoadedFullWindow = true
                            windowEvents
                        } else {
                            runCatching {
                                RetrofitClient.withEspnFallback { it.getScoreboard(dates = null).events }
                            }.getOrDefault(emptyList()).ifEmpty {
                                fetchTheSportsDbFallback()
                            }
                        }
                        sortEvents(rawEvents)
                    } else {
                        // Lightweight live-day poll (~5-12 games) merged into existing cached window
                        val liveUpdates = runCatching {
                            RetrofitClient.withEspnFallback { it.getScoreboard(dates = null).events }
                        }.getOrDefault(emptyList())

                        val existing = _uiState.value.events
                        if (liveUpdates.isEmpty()) {
                            existing
                        } else {
                            val byId = LinkedHashMap<String, NbaEvent>(existing.size + liveUpdates.size)
                            existing.forEach { byId[it.id] = it }
                            liveUpdates.forEach { byId[it.id] = it }
                            sortEvents(byId.values.toList())
                        }
                    }
                }

                val currentEvents = _uiState.value.events
                if (sortedEvents != currentEvents || _uiState.value.scoreboardMessage != null) {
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
                    if (sortedEvents.isNotEmpty()) {
                        withContext(Dispatchers.IO) {
                            offlineCache.saveEvents(sortedEvents)
                        }
                        HoopLiveWidgetProvider.updateAllWidgets(getApplication())
                    }
                }
                GameNotificationHelper.checkAndNotify(
                    context = getApplication(),
                    profile = _uiState.value.userProfile,
                    events = sortedEvents,
                    timeZone = _uiState.value.settings.timezone.resolveTimeZone()
                )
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

    private fun sortEvents(rawEvents: List<NbaEvent>): List<NbaEvent> {
        return rawEvents.sortedWith(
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
    }

    fun openGame(event: NbaEvent) {
        _uiState.update {
            it.copy(
                selectedEvent = event,
                teamPlayers = emptyList(),
                gameDetailExtras = GameDetailExtras(),
                gamePreview = null,
                playerErrorMessage = null
            )
        }
        fetchPlayerInfo(event, silent = false)
        restartGameDetailPolling()
    }

    fun openGameFromTeam(event: NbaEvent) {
        _uiState.update {
            it.copy(
                selectedTeam = null,
                selectedTeamRoster = emptyList(),
                rosterErrorMessage = null,
                selectedStandingsTeam = null,
                selectedSeasonTeamStats = null
            )
        }
        openGame(event)
    }

    fun openGameById(gameId: String) {
        if (gameId.isBlank()) return
        val existing = _uiState.value.events.find { it.id == gameId }
        if (existing != null) {
            _uiState.update {
                it.copy(
                    selectedTab = BasketbolTab.GAMES,
                    selectedPlayerTarget = null,
                    selectedTeam = null,
                    selectedStandingsTeam = null,
                    isProfileOpen = false
                )
            }
            openGame(existing)
            return
        }

        viewModelScope.launch {
            val todayEvents = runCatching {
                RetrofitClient.withEspnFallback { it.getScoreboard(dates = null).events }
            }.getOrDefault(emptyList())
            val found = todayEvents.find { it.id == gameId }
            if (found != null) {
                _uiState.update {
                    it.copy(
                        selectedTab = BasketbolTab.GAMES,
                        selectedPlayerTarget = null,
                        selectedTeam = null,
                        selectedStandingsTeam = null,
                        isProfileOpen = false
                    )
                }
                openGame(found)
            } else {
                val summary = runCatching {
                    RetrofitClient.withEspnFallback { it.getGameSummary(gameId) }
                }.getOrNull()
                val headerComp = summary?.header?.competitions?.firstOrNull()
                val away = headerComp?.competitors?.find { it.homeAway == "away" }
                val home = headerComp?.competitors?.find { it.homeAway == "home" }
                if (headerComp != null && away != null && home != null) {
                    val syntheticEvent = NbaEvent(
                        id = gameId,
                        date = headerComp.date,
                        name = "${away.team.displayName} at ${home.team.displayName}",
                        shortName = "${away.team.abbreviation} @ ${home.team.abbreviation}",
                        competitions = listOf(
                            Competition(
                                competitors = listOf(
                                    Competitor(
                                        homeAway = "away",
                                        score = away.score,
                                        winner = away.winner,
                                        team = away.team
                                    ),
                                    Competitor(
                                        homeAway = "home",
                                        score = home.score,
                                        winner = home.winner,
                                        team = home.team
                                    )
                                )
                            )
                        ),
                        status = headerComp.status
                    )
                    openGame(syntheticEvent)
                }
            }
        }
    }

    fun refreshPlayerInfo() {
        val currentEvent = _uiState.value.selectedEvent ?: return
        fetchPlayerInfo(currentEvent, silent = false)
    }

    fun closeGame() {
        gameDetailPollingJob?.cancel()
        gameDetailPollingJob = null
        _uiState.update {
            it.copy(
                selectedEvent = null,
                teamPlayers = emptyList(),
                gameDetailExtras = GameDetailExtras(),
                gamePreview = null,
                playerErrorMessage = null
            )
        }
    }

    private fun restartGameDetailPolling() {
        gameDetailPollingJob?.cancel()
        gameDetailPollingJob = null
        if (!isAppInForeground) return
        val intervalMillis = _uiState.value.settings.refreshInterval.millis ?: return
        val selected = _uiState.value.selectedEvent ?: return
        if (selected.status?.type?.state != "in") return

        val effectiveDelay = intervalMillis.coerceAtLeast(5_000L)
        gameDetailPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(effectiveDelay)
                val current = _uiState.value.selectedEvent ?: break
                val effectiveState = _uiState.value.gameDetailExtras.updatedStatus?.type?.state
                    ?: current.status?.type?.state
                if (effectiveState != "in") break
                fetchPlayerInfo(current, silent = true)
            }
        }
    }

    fun openProfile() {
        _uiState.update { it.copy(isProfileOpen = true) }
        if (_uiState.value.teams.isEmpty()) {
            fetchTeams()
        }
    }

    fun closeProfile() {
        _uiState.update { it.copy(isProfileOpen = false) }
    }

    fun openTeam(team: NbaTeamInfo) {
        val cachedExtras = teamLiveExtrasCache[team.id] ?: TeamLiveProfileExtras()
        _uiState.update {
            it.copy(
                selectedTeam = team,
                selectedTeamRoster = emptyList(),
                selectedTeamLiveExtras = cachedExtras,
                selectedTeamHistory = null,
                rosterErrorMessage = null
            )
        }
        viewModelScope.launch {
            val history = withContext(Dispatchers.IO) {
                TeamHistoryRepository.getForTeam(getApplication(), team.abbreviation)
            }
            if (_uiState.value.selectedTeam?.id == team.id) {
                _uiState.update { it.copy(selectedTeamHistory = history) }
            }
        }
        fetchTeamDetailsAndRoster(team.id)
    }

    fun openTeamByReference(
        teamId: String,
        displayName: String,
        abbreviation: String,
        logoUrl: String
    ) {
        if (teamId.isBlank() && abbreviation.isBlank()) return
        val existing = _uiState.value.teams.find {
            (teamId.isNotBlank() && it.id == teamId) ||
                (abbreviation.isNotBlank() && it.abbreviation.equals(abbreviation, ignoreCase = true))
        }
        val resolved = existing ?: NbaTeamInfo(
            id = teamId,
            displayName = displayName.ifBlank { abbreviation },
            abbreviation = abbreviation,
            logos = if (logoUrl.isNotBlank()) listOf(TeamLogo(logoUrl)) else emptyList()
        )
        openTeam(resolved)
    }

    fun openPlayerProfile(target: PlayerProfileTarget) {
        if (target.id.isBlank()) return
        val cached = playerProfileCache[target.id]
        _uiState.update {
            it.copy(
                selectedPlayerTarget = target,
                selectedPlayerDetails = cached,
                isPlayerProfileLoading = cached == null,
                playerProfileError = null
            )
        }
        fetchPlayerProfileDetails(target, silent = cached != null)
    }

    fun refreshPlayerProfile() {
        val target = _uiState.value.selectedPlayerTarget ?: return
        fetchPlayerProfileDetails(target, silent = false)
    }

    fun closePlayerProfile() {
        _uiState.update {
            it.copy(
                selectedPlayerTarget = null,
                selectedPlayerDetails = null,
                isPlayerProfileLoading = false,
                playerProfileError = null
            )
        }
    }

    fun openTeamFromPlayerProfile(
        teamId: String,
        teamName: String,
        teamAbbr: String,
        teamLogo: String
    ) {
        closePlayerProfile()
        openTeamByReference(teamId, teamName, teamAbbr, teamLogo)
    }

    fun openGameFromPlayerProfile(eventId: String) {
        if (eventId.isBlank()) return
        closePlayerProfile()
        openGameById(eventId)
    }

    private fun fetchPlayerProfileDetails(target: PlayerProfileTarget, silent: Boolean = false) {
        val rawTargetId = target.id
        if (rawTargetId.isBlank()) return
        val rosterMatch = _uiState.value.selectedTeamRoster.find {
            it.id == rawTargetId || it.displayName.equals(target.displayName, ignoreCase = true)
        }
        val enrichedTarget = target.copy(
            headshotUrl = resolvePlayerAvatarUrl(rawTargetId, target.headshotUrl.ifBlank { rosterMatch?.headshot?.href }),
            salaryDisplay = target.salaryDisplay.ifBlank { rosterMatch?.formattedSalary().orEmpty() },
            careerEarningsDisplay = target.careerEarningsDisplay.ifBlank { rosterMatch?.careerEarningsFormatted().orEmpty() }
        )
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isPlayerProfileLoading = true, playerProfileError = null) }
            }
            try {
                val details = withContext(Dispatchers.IO) {
                    val espnId = if (rawTargetId.all { it.isDigit() }) {
                        rawTargetId
                    } else {
                        runCatching {
                            RetrofitClient.espnWebApi.searchNbaPlayers(target.displayName, limit = 5)
                                .items
                                .firstOrNull { it.displayName.equals(target.displayName, ignoreCase = true) }
                                ?.id
                                ?: RetrofitClient.espnWebApi.searchNbaPlayers(target.displayName, limit = 3)
                                    .items
                                    .firstOrNull()
                                    ?.id
                        }.getOrNull().orEmpty()
                    }

                    if (espnId.isBlank()) return@withContext null

                    coroutineScope {
                        val bioDef = async {
                            runCatching { RetrofitClient.espnWebApi.getAthleteBio(espnId).athlete }.getOrNull()
                        }
                        val coreDef = async {
                            runCatching { RetrofitClient.espnCoreApi.getCoreAthlete(espnId) }.getOrNull()
                        }
                        val overviewDef = async {
                            runCatching { RetrofitClient.espnWebApi.getAthleteOverview(espnId) }.getOrNull()
                        }
                        val regStatsDef = async {
                            runCatching { RetrofitClient.espnWebApi.getAthleteStats(espnId) }.getOrNull()
                        }
                        val playoffStatsDef = async {
                            runCatching { RetrofitClient.espnWebApi.getAthleteStats(espnId, seasonType = 3) }.getOrNull()
                        }
                        val gameLogDef = async {
                            runCatching { RetrofitClient.espnWebApi.getAthleteGameLog(espnId) }.getOrNull()
                        }

                        val bio = bioDef.await()
                        val core = coreDef.await()
                        val overview = overviewDef.await()
                        val regStats = regStatsDef.await()
                        val poStats = playoffStatsDef.await()
                        val gameLog = gameLogDef.await()

                        if (bio == null && core == null && overview == null && regStats == null && gameLog == null) {
                            null
                        } else {
                            buildPlayerProfileDetails(
                                target = enrichedTarget,
                                bio = bio,
                                overview = overview,
                                regularStats = regStats,
                                playoffStats = poStats,
                                gameLog = gameLog,
                                coreAthlete = core
                            )
                        }
                    }
                }
                if (details != null) {
                    playerProfileCache[rawTargetId] = details
                    if (details.id.isNotBlank()) playerProfileCache[details.id] = details
                    syncFavoritePlayerProfileIfFollowed(details)
                    if (_uiState.value.selectedPlayerTarget?.id == rawTargetId) {
                        _uiState.update {
                            it.copy(
                                selectedPlayerDetails = details,
                                playerProfileError = null
                            )
                        }
                    }
                } else if (_uiState.value.selectedPlayerTarget?.id == rawTargetId &&
                    _uiState.value.selectedPlayerDetails == null
                ) {
                    _uiState.update {
                        it.copy(playerProfileError = "Unable to load player stats right now")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_uiState.value.selectedPlayerTarget?.id == rawTargetId &&
                    _uiState.value.selectedPlayerDetails == null
                ) {
                    _uiState.update {
                        it.copy(playerProfileError = "Unable to load player stats right now")
                    }
                }
            } finally {
                if (_uiState.value.selectedPlayerTarget?.id == rawTargetId) {
                    _uiState.update { it.copy(isPlayerProfileLoading = false) }
                }
            }
        }
    }

    private fun syncFavoritePlayerProfileIfFollowed(details: PlayerProfileDetails) {
        val profile = _uiState.value.userProfile ?: return
        val currentFavs = profile.resolvedFavoritePlayers()
        val matchIdx = currentFavs.indexOfFirst {
            it.id == details.id || it.name.equals(details.displayName, ignoreCase = true)
        }
        if (matchIdx == -1) return
        val existing = currentFavs[matchIdx]
        val updatedItem = existing.copy(
            id = details.id.ifBlank { existing.id },
            name = details.displayName.ifBlank { existing.name },
            teamId = details.teamId.ifBlank { existing.teamId },
            teamAbbr = details.teamAbbr.ifBlank { existing.teamAbbr },
            avatar = details.headshotUrl.ifBlank { existing.avatar }
        )
        if (updatedItem == existing) return
        val nextList = currentFavs.toMutableList().apply { set(matchIdx, updatedItem) }
        val primary = nextList.first()
        val updatedProfile = profile.copy(
            favoritePlayerId = primary.id,
            favoritePlayerName = primary.name,
            favoritePlayerTeamId = primary.teamId,
            favoritePlayerTeamAbbr = primary.teamAbbr,
            favoritePlayerAvatar = primary.avatar,
            favoritePlayers = nextList
        )
        profileRepository.save(updatedProfile)
        _uiState.update { it.copy(userProfile = updatedProfile) }
    }

    fun openStandingsTeamByReference(
        teamId: String,
        displayName: String,
        abbreviation: String,
        logoUrl: String,
        initialSeason: Int? = null
    ) {
        if (teamId.isBlank() && abbreviation.isBlank()) return
        val baseTeam = StandingsTeam(
            id = teamId,
            displayName = displayName.ifBlank { abbreviation },
            abbreviation = abbreviation,
            logos = if (logoUrl.isNotBlank()) listOf(TeamLogo(logoUrl)) else emptyList()
        )
        val targetSeason = initialSeason ?: CURRENT_NBA_SEASON_YEAR
        val currentMatch = if (targetSeason == CURRENT_NBA_SEASON_YEAR) {
            findTeamInConferences(_uiState.value.conferences, baseTeam)
        } else {
            null
        }
        _uiState.update {
            it.copy(
                selectedStandingsTeam = currentMatch?.team ?: baseTeam,
                selectedStandingsSeason = targetSeason,
                selectedSeasonTeamStats = currentMatch,
                selectedSeasonLiveStats = teamSeasonLiveStatsCache[teamId to targetSeason].orEmpty(),
                selectedStandingsTeamHistory = null,
                isSeasonStatsLoading = currentMatch == null && targetSeason >= 2000,
                seasonStatsError = null
            )
        }
        loadStandingsTeamHistory(abbreviation)
        selectStandingsSeason(targetSeason)
    }

    fun refreshTeamRoster() {
        val teamId = _uiState.value.selectedTeam?.id ?: return
        fetchTeamDetailsAndRoster(teamId)
    }

    fun closeTeam() {
        _uiState.update {
            it.copy(
                selectedTeam = null,
                selectedTeamRoster = emptyList(),
                selectedTeamLiveExtras = TeamLiveProfileExtras(),
                selectedTeamHistory = null,
                rosterErrorMessage = null
            )
        }
    }

    fun openStandingsTeam(entry: StandingsEntry) {
        val currentSeasonEntry = findTeamInConferences(_uiState.value.conferences, entry.team) ?: entry
        val teamId = currentSeasonEntry.team.id
        _uiState.update {
            it.copy(
                selectedStandingsTeam = currentSeasonEntry.team,
                selectedStandingsSeason = CURRENT_NBA_SEASON_YEAR,
                selectedSeasonTeamStats = currentSeasonEntry,
                selectedSeasonLiveStats = teamSeasonLiveStatsCache[teamId to CURRENT_NBA_SEASON_YEAR].orEmpty(),
                selectedStandingsTeamHistory = null,
                isSeasonStatsLoading = false,
                seasonStatsError = null
            )
        }
        loadStandingsTeamHistory(currentSeasonEntry.team.abbreviation)
        selectStandingsSeason(CURRENT_NBA_SEASON_YEAR)
    }

    fun openTeamFromSeasonStats() {
        val st = _uiState.value.selectedStandingsTeam ?: return
        closeStandingsTeam()
        openTeamByReference(
            teamId = st.id,
            displayName = st.displayName,
            abbreviation = st.abbreviation,
            logoUrl = st.logos.firstOrNull()?.href.orEmpty()
        )
    }

    private fun loadStandingsTeamHistory(abbreviation: String) {
        viewModelScope.launch {
            val history = withContext(Dispatchers.IO) {
                TeamHistoryRepository.getForTeam(getApplication(), abbreviation)
            }
            if (_uiState.value.selectedStandingsTeam?.abbreviation.equals(abbreviation, ignoreCase = true)) {
                _uiState.update { it.copy(selectedStandingsTeamHistory = history) }
            }
        }
    }

    fun closeStandingsTeam() {
        _uiState.update {
            it.copy(
                selectedStandingsTeam = null,
                selectedSeasonTeamStats = null,
                selectedSeasonLiveStats = emptyMap(),
                selectedStandingsTeamHistory = null,
                isSeasonStatsLoading = false,
                seasonStatsError = null
            )
        }
    }

    fun selectStandingsSeason(seasonYear: Int) {
        val team = _uiState.value.selectedStandingsTeam ?: return
        val cachedLiveStats = teamSeasonLiveStatsCache[team.id to seasonYear].orEmpty()
        val cachedStandingsMatch = when {
            seasonYear == CURRENT_NBA_SEASON_YEAR -> findTeamInConferences(_uiState.value.conferences, team)
            else -> historicalStandingsCache[seasonYear]?.let { findTeamInConferences(it, team) }
        }

        _uiState.update {
            it.copy(
                selectedStandingsSeason = seasonYear,
                selectedSeasonTeamStats = cachedStandingsMatch,
                selectedSeasonLiveStats = cachedLiveStats,
                seasonStatsError = null,
                isSeasonStatsLoading = cachedStandingsMatch == null &&
                    seasonYear >= 2000 &&
                    it.selectedStandingsTeamHistory?.seasons?.none { s -> s.season == seasonYear } == true
            )
        }

        viewModelScope.launch {
            try {
                coroutineScope {
                    val standingsDef = async {
                        if (cachedStandingsMatch != null) {
                            cachedStandingsMatch
                        } else if (seasonYear >= 2000) {
                            runCatching {
                                val resp = RetrofitClient.withEspnFallback { it.getStandings(season = seasonYear) }
                                if (resp.children.isNotEmpty()) {
                                    historicalStandingsCache[seasonYear] = resp.children
                                    findTeamInConferences(resp.children, team)
                                } else {
                                    resp.standings?.entries?.find {
                                        (it.team.id.isNotBlank() && it.team.id == team.id) ||
                                            it.team.abbreviation.equals(team.abbreviation, ignoreCase = true)
                                    }
                                }
                            }.getOrNull()
                        } else {
                            null
                        }
                    }

                    val liveStatsDef = async {
                        if (cachedLiveStats.isNotEmpty() || team.id.isBlank() || seasonYear < 1995) {
                            cachedLiveStats
                        } else {
                            val site = runCatching {
                                RetrofitClient.withEspnFallback { it.getTeamStatistics(team.id, season = seasonYear) }
                            }.getOrNull()
                            val core = if (seasonYear == CURRENT_NBA_SEASON_YEAR) {
                                runCatching {
                                    RetrofitClient.espnCoreApi.getCoreTeamStatistics(seasonYear, team.id)
                                }.getOrNull()
                            } else {
                                null
                            }
                            buildTeamLiveMetricsMap(site, core).also { map ->
                                if (map.isNotEmpty()) teamSeasonLiveStatsCache[team.id to seasonYear] = map
                            }
                        }
                    }

                    val match = standingsDef.await()
                    val liveStats = liveStatsDef.await()
                    if (_uiState.value.selectedStandingsSeason == seasonYear &&
                        _uiState.value.selectedStandingsTeam?.id == team.id
                    ) {
                        _uiState.update {
                            it.copy(
                                selectedSeasonTeamStats = match ?: it.selectedSeasonTeamStats,
                                selectedSeasonLiveStats = liveStats.ifEmpty { it.selectedSeasonLiveStats },
                                isSeasonStatsLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_uiState.value.selectedStandingsSeason == seasonYear) {
                    _uiState.update {
                        it.copy(
                            isSeasonStatsLoading = false,
                            seasonStatsError = if (it.selectedStandingsTeamHistory?.seasons?.any { s -> s.season == seasonYear } == true) {
                                null
                            } else {
                                "Unable to load ${formatNbaSeasonLabel(seasonYear)} season stats"
                            }
                        )
                    }
                }
            }
        }
    }

    private fun findTeamInConferences(
        conferences: List<ConferenceStandings>,
        target: StandingsTeam
    ): StandingsEntry? {
        val allEntries = conferences.flatMap { it.standings?.entries.orEmpty() }
        return allEntries.find { it.team.id.isNotBlank() && it.team.id == target.id }
            ?: allEntries.find {
                it.team.abbreviation.equals(target.abbreviation, ignoreCase = true)
            }
    }

    private fun fetchTeamDetailsAndRoster(teamId: String) {
        if (teamId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRosterLoading = true, rosterErrorMessage = null) }
            try {
                coroutineScope {
                    val rosterDef = async {
                        runCatching {
                            RetrofitClient.withEspnFallback { it.getTeamRoster(teamId) }
                        }.getOrNull()
                    }
                    val detailDef = async {
                        runCatching {
                            RetrofitClient.withEspnFallback { it.getTeamDetail(teamId) }.team
                        }.getOrNull()
                    }
                    val siteStatsDef = async {
                        runCatching {
                            RetrofitClient.withEspnFallback { it.getTeamStatistics(teamId) }
                        }.getOrNull()
                    }
                    val coreStatsDef = async {
                        runCatching {
                            RetrofitClient.espnCoreApi.getCoreTeamStatistics(CURRENT_NBA_SEASON_YEAR, teamId)
                        }.getOrNull()
                    }
                    val scheduleDef = async {
                        runCatching {
                            RetrofitClient.withEspnFallback { it.getTeamSchedule(teamId) }
                                .events
                                .map { it.toNbaEvent() }
                        }.getOrDefault(emptyList())
                    }

                    val rosterResp = rosterDef.await()
                    val detail = detailDef.await()
                    val siteStats = siteStatsDef.await()
                    val coreStats = coreStatsDef.await()
                    val scheduleEvents = scheduleDef.await()

                    val teamAbbr = detail?.abbreviation?.ifBlank { null }
                        ?: _uiState.value.selectedTeam?.abbreviation
                        ?: _uiState.value.teams.find { it.id == teamId }?.abbreviation.orEmpty()

                    val resolvedRoster = rosterResp?.athletes
                        ?.takeIf { it.isNotEmpty() }
                        ?: withContext(Dispatchers.IO) {
                            if (teamAbbr.isNotBlank()) {
                                OpenSourceNbaDataService.fetchOpenSourceTeamRoster(teamAbbr)
                            } else {
                                emptyList()
                            }
                        }

                    val extras = buildTeamLiveProfileExtras(
                        detail = detail,
                        coach = rosterResp?.headCoach,
                        siteStats = siteStats,
                        coreStats = coreStats,
                        scheduleEvents = scheduleEvents
                    )
                    teamLiveExtrasCache[teamId] = extras

                    val liveMap = buildTeamLiveMetricsMap(siteStats, coreStats)
                    if (liveMap.isNotEmpty()) {
                        teamSeasonLiveStatsCache[teamId to CURRENT_NBA_SEASON_YEAR] = liveMap
                    }

                    if (_uiState.value.selectedTeam?.id == teamId) {
                        _uiState.update { current ->
                            current.copy(
                                selectedTeamRoster = resolvedRoster.ifEmpty { current.selectedTeamRoster },
                                selectedTeamLiveExtras = extras,
                                rosterErrorMessage = if (resolvedRoster.isEmpty() && current.selectedTeamRoster.isEmpty()) {
                                    "Unable to load team roster right now"
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_uiState.value.selectedTeam?.id == teamId && _uiState.value.selectedTeamRoster.isEmpty()) {
                    _uiState.update {
                        it.copy(rosterErrorMessage = "Unable to load team roster right now")
                    }
                }
            } finally {
                if (_uiState.value.selectedTeam?.id == teamId) {
                    _uiState.update { it.copy(isRosterLoading = false) }
                }
            }
        }
    }

    fun selectTab(tab: BasketbolTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        when (tab) {
            BasketbolTab.STANDINGS -> if (_uiState.value.conferences.isEmpty()) fetchStandings()
            BasketbolTab.EXPLORE -> fetchExploreHub(force = false)
            BasketbolTab.TEAMS -> if (_uiState.value.teams.isEmpty()) fetchTeams()
            BasketbolTab.GAMES, BasketbolTab.SETTINGS -> Unit
        }
    }

    fun openGlobalSearch() {
        _uiState.update {
            it.copy(
                selectedTab = BasketbolTab.EXPLORE,
                selectedPlayerTarget = null,
                selectedEvent = null,
                selectedTeam = null,
                selectedStandingsTeam = null,
                isProfileOpen = false
            )
        }
        fetchExploreHub(force = false)
    }

    fun fetchExploreHub(force: Boolean = false) {
        if (_uiState.value.teams.isEmpty()) fetchTeams()
        val needLeaders = force || _uiState.value.leaders.isEmpty()
        val needNews = force || _uiState.value.newsArticles.isEmpty()
        val needInjuries = force || _uiState.value.injuryGroups.isEmpty()
        if (!needLeaders && !needNews && !needInjuries) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLeadersLoading = needLeaders || it.isLeadersLoading,
                    isNewsLoading = needNews || it.isNewsLoading,
                    isInjuriesLoading = needInjuries || it.isInjuriesLoading
                )
            }
            coroutineScope {
                if (needLeaders) {
                    launch {
                        val cats = runCatching {
                            RetrofitClient.espnWebApi.getLeagueLeaders().leaders?.categories.orEmpty()
                        }.getOrDefault(emptyList())
                        _uiState.update {
                            it.copy(
                                leaders = cats.ifEmpty { it.leaders },
                                isLeadersLoading = false
                            )
                        }
                    }
                }
                if (needNews) {
                    launch {
                        val articles = runCatching {
                            RetrofitClient.withEspnFallback { it.getNbaNews(limit = 30) }.articles
                        }.getOrDefault(emptyList())
                        _uiState.update {
                            it.copy(
                                newsArticles = articles.ifEmpty { it.newsArticles },
                                isNewsLoading = false
                            )
                        }
                    }
                }
                if (needInjuries) {
                    launch {
                        val groups = runCatching {
                            RetrofitClient.withEspnFallback { it.getLeagueInjuries() }.injuries
                        }.getOrDefault(emptyList())
                        _uiState.update {
                            it.copy(
                                injuryGroups = groups.ifEmpty { it.injuryGroups },
                                isInjuriesLoading = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun updateGlobalSearchQuery(query: String) {
        _uiState.update { it.copy(globalSearchQuery = query) }
        globalSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(globalSearchPlayers = emptyList(), isGlobalSearching = false) }
            return
        }
        globalSearchJob = viewModelScope.launch {
            _uiState.update { it.copy(isGlobalSearching = true) }
            delay(250)
            val players = withContext(Dispatchers.IO) {
                runCatching {
                    RetrofitClient.espnWebApi.searchNbaPlayers(trimmed, limit = 15)
                        .items
                        .filter { it.id.isNotBlank() && it.displayName.isNotBlank() }
                        .map { it.toPlayerProfileTarget() }
                }.getOrDefault(emptyList())
            }
            if (_uiState.value.globalSearchQuery.trim() == trimmed) {
                _uiState.update {
                    it.copy(
                        globalSearchPlayers = players,
                        isGlobalSearching = false
                    )
                }
            }
        }
    }

    fun searchComparePlayers(query: String) {
        compareSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(comparePickerResults = emptyList(), isComparePickerSearching = false) }
            return
        }
        compareSearchJob = viewModelScope.launch {
            _uiState.update { it.copy(isComparePickerSearching = true) }
            val results = withContext(Dispatchers.IO) {
                runCatching {
                    RetrofitClient.espnWebApi.searchNbaPlayers(trimmed, limit = 12)
                        .items
                        .filter { it.id.isNotBlank() && it.displayName.isNotBlank() }
                        .map { it.toPlayerProfileTarget() }
                }.getOrDefault(emptyList())
            }
            _uiState.update {
                it.copy(
                    comparePickerResults = results,
                    isComparePickerSearching = false
                )
            }
        }
    }

    fun selectComparePlayer(slot: Int, target: PlayerProfileTarget) {
        val cached = playerProfileCache[target.id]
        if (cached != null) {
            _uiState.update {
                if (slot == 0) it.copy(compareLeftPlayer = cached) else it.copy(compareRightPlayer = cached)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isComparePlayerLoading = true) }
            val loaded = withContext(Dispatchers.IO) {
                coroutineScope {
                    val bioDef = async {
                        runCatching { RetrofitClient.espnWebApi.getAthleteBio(target.id).athlete }.getOrNull()
                    }
                    val coreDef = async {
                        runCatching { RetrofitClient.espnCoreApi.getCoreAthlete(target.id) }.getOrNull()
                    }
                    val overviewDef = async {
                        runCatching { RetrofitClient.espnWebApi.getAthleteOverview(target.id) }.getOrNull()
                    }
                    val regStatsDef = async {
                        runCatching { RetrofitClient.espnWebApi.getAthleteStats(target.id) }.getOrNull()
                    }
                    buildPlayerProfileDetails(
                        target = target,
                        bio = bioDef.await(),
                        overview = overviewDef.await(),
                        regularStats = regStatsDef.await(),
                        playoffStats = null,
                        gameLog = null,
                        coreAthlete = coreDef.await()
                    )
                }
            }
            playerProfileCache[target.id] = loaded
            _uiState.update {
                if (slot == 0) {
                    it.copy(compareLeftPlayer = loaded, isComparePlayerLoading = false)
                } else {
                    it.copy(compareRightPlayer = loaded, isComparePlayerLoading = false)
                }
            }
        }
    }

    fun swapComparePlayers() {
        _uiState.update {
            it.copy(
                compareLeftPlayer = it.compareRightPlayer,
                compareRightPlayer = it.compareLeftPlayer
            )
        }
    }

    fun selectCompareTeam(slot: Int, team: NbaTeamInfo) {
        _uiState.update {
            if (slot == 0) {
                it.copy(compareLeftTeam = team, isCompareTeamLoading = true)
            } else {
                it.copy(compareRightTeam = team, isCompareTeamLoading = true)
            }
        }
        viewModelScope.launch {
            val history = withContext(Dispatchers.IO) {
                TeamHistoryRepository.getForTeam(getApplication(), team.abbreviation)
            }
            val live = teamLiveExtrasCache[team.id] ?: withContext(Dispatchers.IO) {
                coroutineScope {
                    val detailDef = async {
                        runCatching { RetrofitClient.withEspnFallback { it.getTeamDetail(team.id) }.team }.getOrNull()
                    }
                    val siteStatsDef = async {
                        runCatching { RetrofitClient.withEspnFallback { it.getTeamStatistics(team.id) } }.getOrNull()
                    }
                    val coreStatsDef = async {
                        runCatching { RetrofitClient.espnCoreApi.getCoreTeamStatistics(CURRENT_NBA_SEASON_YEAR, team.id) }.getOrNull()
                    }
                    buildTeamLiveProfileExtras(
                        detail = detailDef.await(),
                        coach = null,
                        siteStats = siteStatsDef.await(),
                        coreStats = coreStatsDef.await(),
                        scheduleEvents = emptyList()
                    ).also { teamLiveExtrasCache[team.id] = it }
                }
            }
            _uiState.update {
                if (slot == 0) {
                    it.copy(
                        compareLeftTeamLive = live,
                        compareLeftTeamHistory = history,
                        isCompareTeamLoading = false
                    )
                } else {
                    it.copy(
                        compareRightTeamLive = live,
                        compareRightTeamHistory = history,
                        isCompareTeamLoading = false
                    )
                }
            }
        }
    }

    fun swapCompareTeams() {
        _uiState.update {
            it.copy(
                compareLeftTeam = it.compareRightTeam,
                compareRightTeam = it.compareLeftTeam,
                compareLeftTeamLive = it.compareRightTeamLive,
                compareRightTeamLive = it.compareLeftTeamLive,
                compareLeftTeamHistory = it.compareRightTeamHistory,
                compareRightTeamHistory = it.compareLeftTeamHistory
            )
        }
    }

    fun fetchStandings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isStandingsLoading = true, standingsErrorMessage = null) }
            try {
                coroutineScope {
                    val regularDeferred = async {
                        RetrofitClient.withEspnFallback { it.getStandings() }
                    }
                    val cupDeferred = async {
                        runCatching {
                            RetrofitClient.withEspnFallback { it.getNbaCupStandings() }
                        }.getOrNull()
                    }
                    val regularResponse = regularDeferred.await()
                    val cupResponse = cupDeferred.await()
                    val nextCup = cupResponse?.children ?: _uiState.value.nbaCupConferences
                    _uiState.update {
                        it.copy(
                            conferences = regularResponse.children,
                            nbaCupConferences = nextCup,
                            standingsErrorMessage = null
                        )
                    }
                    withContext(Dispatchers.IO) {
                        offlineCache.saveStandings(regularResponse.children, nextCup)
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
                val response = RetrofitClient.withEspnFallback { it.getTeams() }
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
                withContext(Dispatchers.IO) {
                    offlineCache.saveTeams(loadedTeams)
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

    private fun fetchPlayerInfo(event: NbaEvent, silent: Boolean = false) {
        val eventId = event.id
        val isUpcoming = event.status?.type?.state == "pre"
        val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
        val awayComp = competitors.find { it.homeAway == "away" }
        val homeComp = competitors.find { it.homeAway == "home" }
        val awayId = awayComp?.team?.id.orEmpty()
        val homeId = homeComp?.team?.id.orEmpty()
        val awayAbbr = awayComp?.team?.abbreviation.orEmpty()
        val homeAbbr = homeComp?.team?.abbreviation.orEmpty()

        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isPlayerLoading = true, playerErrorMessage = null) }
            }
            try {
                coroutineScope {
                    val summaryDeferred = async {
                        RetrofitClient.withEspnFallback { it.getGameSummary(eventId) }
                    }
                    val awayRosterDeferred = async {
                        if (isUpcoming && (awayId.isNotBlank() || awayAbbr.isNotBlank()) && !silent) {
                            runCatching {
                                if (awayId.isNotBlank()) RetrofitClient.withEspnFallback { it.getTeamRoster(awayId) }.athletes else emptyList()
                            }.getOrDefault(emptyList()).ifEmpty {
                                if (awayAbbr.isNotBlank()) withContext(Dispatchers.IO) { OpenSourceNbaDataService.fetchOpenSourceTeamRoster(awayAbbr) } else emptyList()
                            }
                        } else {
                            emptyList()
                        }
                    }
                    val homeRosterDeferred = async {
                        if (isUpcoming && (homeId.isNotBlank() || homeAbbr.isNotBlank()) && !silent) {
                            runCatching {
                                if (homeId.isNotBlank()) RetrofitClient.withEspnFallback { it.getTeamRoster(homeId) }.athletes else emptyList()
                            }.getOrDefault(emptyList()).ifEmpty {
                                if (homeAbbr.isNotBlank()) withContext(Dispatchers.IO) { OpenSourceNbaDataService.fetchOpenSourceTeamRoster(homeAbbr) } else emptyList()
                            }
                        } else {
                            emptyList()
                        }
                    }

                    val response = summaryDeferred.await()
                    val awayRoster = awayRosterDeferred.await()
                    val homeRoster = homeRosterDeferred.await()

                    val preview = if (isUpcoming) {
                        val existingPreview = _uiState.value.gamePreview
                        UpcomingGamePreview(
                            pickcenter = response.pickcenter,
                            predictor = response.predictor,
                            leaders = response.leaders,
                            injuries = response.injuries,
                            awayRoster = awayRoster.ifEmpty { existingPreview?.awayRoster.orEmpty() },
                            homeRoster = homeRoster.ifEmpty { existingPreview?.homeRoster.orEmpty() }
                        )
                    } else {
                        null
                    }

                    val headerComp = response.header?.competitions?.firstOrNull()
                    val headerAway = headerComp?.competitors?.find { it.homeAway == "away" }
                    val headerHome = headerComp?.competitors?.find { it.homeAway == "home" }

                    val extras = GameDetailExtras(
                        quarterScores = extractQuarterScores(response.header),
                        teamComparisons = buildTeamStatComparisons(
                            teams = response.boxscore?.teams.orEmpty(),
                            awayTeamId = awayId,
                            homeTeamId = homeId
                        ),
                        plays = response.plays,
                        updatedAwayScore = headerAway?.score?.takeIf { it.isNotBlank() },
                        updatedHomeScore = headerHome?.score?.takeIf { it.isNotBlank() },
                        updatedStatus = headerComp?.status
                    )

                    if (_uiState.value.selectedEvent?.id == eventId) {
                        _uiState.update {
                            it.copy(
                                teamPlayers = response.boxscore?.players.orEmpty(),
                                gameDetailExtras = extras,
                                gamePreview = preview,
                                playerErrorMessage = null
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (!silent && _uiState.value.teamPlayers.isEmpty() && _uiState.value.gamePreview == null) {
                    _uiState.update {
                        it.copy(playerErrorMessage = "Unable to load player stats right now")
                    }
                }
            } finally {
                if (!silent) {
                    _uiState.update { it.copy(isPlayerLoading = false) }
                }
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
        restartGameDetailPolling()
    }

    fun updateDefaultStartTab(startTab: StartTabOption) {
        updateSettings { it.copy(defaultStartTab = startTab) }
    }

    fun updateTimezone(timezone: TimezonePreference) {
        updateSettings { it.copy(timezone = timezone) }
        HoopLiveWidgetProvider.updateAllWidgets(getApplication())
    }

    fun updateNotifyOnUpdate(enabled: Boolean) {
        updateSettings { it.copy(notifyOnUpdate = enabled) }
        if (enabled) {
            val currentUpdate = _uiState.value.updateState
            if (currentUpdate is UpdateState.Available) {
                UpdateNotificationHelper.notifyIfNewUpdate(
                    context = getApplication(),
                    release = currentUpdate.release,
                    enabled = true
                )
            }
        } else {
            UpdateNotificationHelper.clearNotification(getApplication())
        }
    }

    fun hasRequestedNotificationPermission(): Boolean =
        settingsRepository.hasRequestedNotificationPermission()

    fun markNotificationPermissionRequested() {
        settingsRepository.markNotificationPermissionRequested()
    }

    fun onNotificationPermissionGranted() {
        val currentState = _uiState.value
        val currentUpdate = currentState.updateState
        if (currentState.settings.notifyOnUpdate && currentUpdate is UpdateState.Available) {
            UpdateNotificationHelper.notifyIfNewUpdate(
                context = getApplication(),
                release = currentUpdate.release,
                enabled = true
            )
        }
    }

    fun openSettingsFromNotification() {
        _uiState.update {
            it.copy(
                selectedTab = BasketbolTab.SETTINGS,
                selectedPlayerTarget = null,
                selectedEvent = null,
                selectedTeam = null,
                selectedStandingsTeam = null,
                isProfileOpen = false
            )
        }
    }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_uiState.value.settings)
        settingsRepository.save(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    // Local Profile actions

    fun createLocalProfile(
        displayName: String,
        favoriteTeam: NbaTeamInfo?,
        favoritePlayer: RosterAthlete? = null,
        favoritePlayerTeam: NbaTeamInfo? = null,
        notifyOnGame: Boolean = true
    ) {
        val trimmed = displayName.trim()
        if (trimmed.isEmpty()) return
        val avatar = favoritePlayer?.resolvedAvatarUrl().orEmpty()
        val initialTeams = if (favoriteTeam != null) {
            listOf(
                FavoriteTeamItem(
                    id = favoriteTeam.id,
                    name = favoriteTeam.displayName,
                    abbr = favoriteTeam.abbreviation,
                    logo = favoriteTeam.logos.firstOrNull()?.href.orEmpty()
                )
            )
        } else {
            emptyList()
        }
        val initialPlayers = if (favoritePlayer != null) {
            listOf(
                FavoritePlayerItem(
                    id = favoritePlayer.id,
                    name = favoritePlayer.displayName,
                    teamId = favoritePlayerTeam?.id.orEmpty(),
                    teamAbbr = favoritePlayerTeam?.abbreviation.orEmpty(),
                    avatar = avatar
                )
            )
        } else {
            emptyList()
        }
        val profile = UserProfile(
            displayName = trimmed,
            favoriteTeamId = favoriteTeam?.id.orEmpty(),
            favoriteTeamName = favoriteTeam?.displayName.orEmpty(),
            favoriteTeamAbbr = favoriteTeam?.abbreviation.orEmpty(),
            favoriteTeamLogo = favoriteTeam?.logos?.firstOrNull()?.href.orEmpty(),
            favoritePlayerId = favoritePlayer?.id.orEmpty(),
            favoritePlayerName = favoritePlayer?.displayName.orEmpty(),
            favoritePlayerTeamId = favoritePlayerTeam?.id.orEmpty(),
            favoritePlayerTeamAbbr = favoritePlayerTeam?.abbreviation.orEmpty(),
            favoritePlayerAvatar = avatar,
            favoriteTeams = initialTeams,
            favoritePlayers = initialPlayers,
            notifyOnGame = notifyOnGame
        )
        profileRepository.save(profile)
        _uiState.update { it.copy(userProfile = profile, profileMessage = null) }
        if (notifyOnGame) GameAlertScheduler.ensureScheduled(getApplication())
        HoopLiveWidgetProvider.updateAllWidgets(getApplication())
        GameNotificationHelper.checkAndNotify(
            getApplication(),
            profile,
            _uiState.value.events,
            _uiState.value.settings.timezone.resolveTimeZone()
        )
    }

    fun updateDisplayName(newName: String) {
        val current = _uiState.value.userProfile ?: return
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val updated = current.copy(displayName = trimmed)
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
    }

    fun addFavoriteTeam(team: NbaTeamInfo) {
        val current = _uiState.value.userProfile ?: return
        val existing = current.resolvedFavoriteTeams()
        if (existing.any { it.id == team.id }) return
        val nextList = existing + FavoriteTeamItem(
            id = team.id,
            name = team.displayName,
            abbr = team.abbreviation,
            logo = team.logos.firstOrNull()?.href.orEmpty()
        )
        val primary = nextList.first()
        val updated = current.copy(
            favoriteTeamId = primary.id,
            favoriteTeamName = primary.name,
            favoriteTeamAbbr = primary.abbr,
            favoriteTeamLogo = primary.logo,
            favoriteTeams = nextList
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
        HoopLiveWidgetProvider.updateAllWidgets(getApplication())
        GameNotificationHelper.checkAndNotify(
            getApplication(),
            updated,
            _uiState.value.events,
            _uiState.value.settings.timezone.resolveTimeZone()
        )
    }

    fun removeFavoriteTeam(teamId: String) {
        val current = _uiState.value.userProfile ?: return
        val nextList = current.resolvedFavoriteTeams().filterNot { it.id == teamId }
        val primary = nextList.firstOrNull()
        val updated = current.copy(
            favoriteTeamId = primary?.id.orEmpty(),
            favoriteTeamName = primary?.name.orEmpty(),
            favoriteTeamAbbr = primary?.abbr.orEmpty(),
            favoriteTeamLogo = primary?.logo.orEmpty(),
            favoriteTeams = nextList
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
        HoopLiveWidgetProvider.updateAllWidgets(getApplication())
    }

    fun addFavoritePlayer(player: RosterAthlete, team: NbaTeamInfo?) {
        val current = _uiState.value.userProfile ?: return
        val existing = current.resolvedFavoritePlayers()
        if (existing.any { it.id == player.id }) return
        val avatar = player.resolvedAvatarUrl()
        val nextList = existing + FavoritePlayerItem(
            id = player.id,
            name = player.displayName,
            teamId = team?.id.orEmpty(),
            teamAbbr = team?.abbreviation.orEmpty(),
            avatar = avatar
        )
        val primary = nextList.first()
        val updated = current.copy(
            favoritePlayerId = primary.id,
            favoritePlayerName = primary.name,
            favoritePlayerTeamId = primary.teamId,
            favoritePlayerTeamAbbr = primary.teamAbbr,
            favoritePlayerAvatar = primary.avatar,
            favoritePlayers = nextList
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
        GameNotificationHelper.checkAndNotify(
            getApplication(),
            updated,
            _uiState.value.events,
            _uiState.value.settings.timezone.resolveTimeZone()
        )
    }

    fun removeFavoritePlayer(playerId: String) {
        val current = _uiState.value.userProfile ?: return
        val nextList = current.resolvedFavoritePlayers().filterNot { it.id == playerId }
        val primary = nextList.firstOrNull()
        val updated = current.copy(
            favoritePlayerId = primary?.id.orEmpty(),
            favoritePlayerName = primary?.name.orEmpty(),
            favoritePlayerTeamId = primary?.teamId.orEmpty(),
            favoritePlayerTeamAbbr = primary?.teamAbbr.orEmpty(),
            favoritePlayerAvatar = primary?.avatar.orEmpty(),
            favoritePlayers = nextList
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
    }

    fun updateAlertPreferences(
        tipoff: Boolean,
        liveStart: Boolean,
        closeFourth: Boolean,
        finalScore: Boolean
    ) {
        val current = _uiState.value.userProfile ?: return
        val updated = current.copy(
            notifyTipoff = tipoff,
            notifyLiveStart = liveStart,
            notifyCloseFourth = closeFourth,
            notifyFinalScore = finalScore
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
        if (updated.notifyOnGame) {
            GameNotificationHelper.checkAndNotify(
                getApplication(),
                updated,
                _uiState.value.events,
                _uiState.value.settings.timezone.resolveTimeZone()
            )
        }
    }

    fun updateFavoriteTeam(team: NbaTeamInfo?) {
        val current = _uiState.value.userProfile ?: return
        val nextList = if (team != null) {
            listOf(
                FavoriteTeamItem(
                    id = team.id,
                    name = team.displayName,
                    abbr = team.abbreviation,
                    logo = team.logos.firstOrNull()?.href.orEmpty()
                )
            )
        } else {
            emptyList()
        }
        val updated = current.copy(
            favoriteTeamId = team?.id.orEmpty(),
            favoriteTeamName = team?.displayName.orEmpty(),
            favoriteTeamAbbr = team?.abbreviation.orEmpty(),
            favoriteTeamLogo = team?.logos?.firstOrNull()?.href.orEmpty(),
            favoriteTeams = nextList
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
        HoopLiveWidgetProvider.updateAllWidgets(getApplication())
        GameNotificationHelper.checkAndNotify(
            getApplication(),
            updated,
            _uiState.value.events,
            _uiState.value.settings.timezone.resolveTimeZone()
        )
    }

    fun updateFavoritePlayer(player: RosterAthlete?, team: NbaTeamInfo?) {
        val current = _uiState.value.userProfile ?: return
        val avatar = player?.resolvedAvatarUrl().orEmpty()
        val nextList = if (player != null) {
            listOf(
                FavoritePlayerItem(
                    id = player.id,
                    name = player.displayName,
                    teamId = team?.id.orEmpty(),
                    teamAbbr = team?.abbreviation.orEmpty(),
                    avatar = avatar
                )
            )
        } else {
            emptyList()
        }
        val updated = current.copy(
            favoritePlayerId = player?.id.orEmpty(),
            favoritePlayerName = player?.displayName.orEmpty(),
            favoritePlayerTeamId = team?.id.orEmpty(),
            favoritePlayerTeamAbbr = team?.abbreviation.orEmpty(),
            favoritePlayerAvatar = avatar,
            favoritePlayers = nextList
        )
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
        GameNotificationHelper.checkAndNotify(
            getApplication(),
            updated,
            _uiState.value.events,
            _uiState.value.settings.timezone.resolveTimeZone()
        )
    }

    fun updateNotifyOnGame(enabled: Boolean) {
        val current = _uiState.value.userProfile ?: return
        val updated = current.copy(notifyOnGame = enabled)
        profileRepository.save(updated)
        _uiState.update { it.copy(userProfile = updated, profileMessage = null) }
        if (enabled) {
            GameAlertScheduler.ensureScheduled(getApplication())
            GameNotificationHelper.checkAndNotify(
                getApplication(),
                updated,
                _uiState.value.events,
                _uiState.value.settings.timezone.resolveTimeZone()
            )
        }
    }

    fun loadProfilePickerRoster(teamId: String) {
        if (teamId.isBlank()) return
        val teamAbbr = _uiState.value.teams.find { it.id == teamId }?.abbreviation.orEmpty()
        viewModelScope.launch {
            _uiState.update { it.copy(isProfileRosterLoading = true) }
            val athletes = runCatching {
                RetrofitClient.withEspnFallback { it.getTeamRoster(teamId) }.athletes
            }.getOrDefault(emptyList()).ifEmpty {
                if (teamAbbr.isNotBlank()) {
                    withContext(Dispatchers.IO) {
                        OpenSourceNbaDataService.fetchOpenSourceTeamRoster(teamAbbr)
                    }
                } else {
                    emptyList()
                }
            }
            _uiState.update {
                it.copy(
                    profilePickerRoster = athletes,
                    isProfileRosterLoading = false
                )
            }
        }
    }

    fun deleteLocalProfile() {
        profileRepository.clear()
        _uiState.update { it.copy(userProfile = null, profileMessage = null) }
    }

    fun setProfileMessage(message: String?) {
        _uiState.update { it.copy(profileMessage = message) }
    }

    // GitHub Releases Updater actions

    fun checkForUpdates(silent: Boolean = false) {
        val currentState = _uiState.value.updateState
        if (currentState is UpdateState.Checking || currentState is UpdateState.Downloading) return
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(updateState = UpdateState.Checking) }
            }
            val result = updater.checkForUpdate(
                repo = BuildConfig.GITHUB_REPO,
                currentVersion = BuildConfig.VERSION_NAME
            )
            when (result) {
                is UpdateState.Available -> {
                    _uiState.update { it.copy(updateState = result) }
                    UpdateNotificationHelper.notifyIfNewUpdate(
                        context = getApplication(),
                        release = result.release,
                        enabled = _uiState.value.settings.notifyOnUpdate
                    )
                }
                is UpdateState.Error -> {
                    if (!silent) {
                        _uiState.update { it.copy(updateState = result) }
                    }
                }
                else -> {
                    _uiState.update { it.copy(updateState = result) }
                }
            }
        }
    }

    fun downloadUpdate(release: ReleaseInfo) {
        UpdateNotificationHelper.clearNotification(getApplication())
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

    fun markUpdatePromptShown(versionName: String) {
        _uiState.update { it.copy(promptedUpdateVersion = versionName) }
    }

    fun dismissWhatsNew() {
        settingsRepository.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
        _uiState.update { it.copy(whatsNewChangelog = null) }
    }

    private suspend fun fetchTheSportsDbFallback(): List<NbaEvent> {
        return coroutineScope {
            val nextDeferred = async {
                runCatching { RetrofitClient.theSportsDbApi.getUpcomingNbaGames().events.orEmpty() }
                    .getOrDefault(emptyList())
            }
            val pastDeferred = async {
                runCatching { RetrofitClient.theSportsDbApi.getPastNbaGames().events.orEmpty() }
                    .getOrDefault(emptyList())
            }
            (nextDeferred.await() + pastDeferred.await())
                .distinctBy { it.idEvent }
                .map { it.toNbaEvent() }
        }
    }

    private fun twoMonthGameWindow(): Triple<List<String>, Long, Long> {
        val etZone = TimeZone.getTimeZone("America/New_York")
        val monthFormatter = SimpleDateFormat("yyyyMM", Locale.US).apply {
            timeZone = etZone
        }
        val baseCal = Calendar.getInstance(etZone).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfTodayEt = baseCal.timeInMillis
        val startWindowMillis = startOfTodayEt - 30L * 24 * 60 * 60 * 1000
        val endWindowMillis = startOfTodayEt + 31L * 24 * 60 * 60 * 1000

        val pastCal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -30) }
        val futureCal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 30) }

        val months = listOf(
            monthFormatter.format(pastCal.time),
            monthFormatter.format(baseCal.time),
            monthFormatter.format(futureCal.time)
        ).distinct()

        return Triple(months, startWindowMillis, endWindowMillis)
    }
}
