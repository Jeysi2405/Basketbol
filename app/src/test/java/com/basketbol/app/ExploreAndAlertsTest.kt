package com.basketbol.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreAndAlertsTest {

    @Test
    fun buildGameScoreFlow_tracksMaxLeadsLeadChangesAndTies() {
        val plays = listOf(
            GamePlay(id = "1", awayScore = 2, homeScore = 0, period = PlayPeriod(1)),
            GamePlay(id = "2", awayScore = 2, homeScore = 2, period = PlayPeriod(1)),
            GamePlay(id = "3", awayScore = 2, homeScore = 9, period = PlayPeriod(2)),
            GamePlay(id = "4", awayScore = 15, homeScore = 9, period = PlayPeriod(3)),
            GamePlay(id = "5", awayScore = 15, homeScore = 20, period = PlayPeriod(4))
        )

        val summary = buildGameScoreFlow(plays)
        assertTrue(summary.isAvailable)
        assertEquals(7, summary.maxHomeLead)
        assertEquals(6, summary.maxAwayLead)
        assertEquals(3, summary.leadChanges)
        assertEquals(1, summary.ties)
    }

    @Test
    fun buildPlayerAndTeamComparisons_produceExpectedMetrics() {
        val leftPlayer = PlayerProfileDetails(
            displayName = "Stephen Curry",
            seasonVsCareer = listOf(
                PlayerSplitComparisonRow("PTS", "26.4", "24.8"),
                PlayerSplitComparisonRow("3P%", "41.5", "42.6", isPercent = true)
            )
        )
        val rightPlayer = PlayerProfileDetails(
            displayName = "LeBron James",
            seasonVsCareer = listOf(
                PlayerSplitComparisonRow("PTS", "24.8", "27.0"),
                PlayerSplitComparisonRow("3P%", "39.0", "34.9", isPercent = true)
            )
        )

        val seasonRows = buildPlayerComparisonRows(leftPlayer, rightPlayer, useCareer = false)
        assertEquals("26.4", seasonRows.first { it.label == "PTS" }.leftDisplay)
        assertEquals("41.5%", seasonRows.first { it.label == "3P%" }.leftDisplay)

        val careerRows = buildPlayerComparisonRows(leftPlayer, rightPlayer, useCareer = true)
        assertEquals("27.0", careerRows.first { it.label == "PTS" }.rightDisplay)

        val leftHistory = FranchiseHistory(abbr = "LAL", totalWins = 3669, totalLosses = 2520, nbaTitles = 17, playoffAppearances = 65, totalSeasons = 79)
        val rightHistory = FranchiseHistory(abbr = "BOS", totalWins = 3764, totalLosses = 2535, nbaTitles = 18, playoffAppearances = 62, totalSeasons = 81)
        val allTimeRows = buildTeamComparisonRows(TeamLiveProfileExtras(), TeamLiveProfileExtras(), leftHistory, rightHistory, showAllTime = true)
        assertEquals("17", allTimeRows.first { it.label == "NBA Titles" }.leftDisplay)
        assertEquals("18", allTimeRows.first { it.label == "NBA Titles" }.rightDisplay)
    }

    @Test
    fun extractEspnAthleteIdFromUrl_parsesStandardPlayerLinks() {
        assertEquals(
            "4397183",
            extractEspnAthleteIdFromUrl("https://www.espn.com/nba/player/_/id/4397183/aaron-wiggins")
        )
        assertEquals("", extractEspnAthleteIdFromUrl("https://www.espn.com/nba/"))
    }

    @Test
    fun evaluateGameAlerts_supportsMultiFavoritesAndCustomAlertRules() {
        val profile = UserProfile(
            displayName = "Fan",
            favoriteTeams = listOf(
                FavoriteTeamItem(id = "13", name = "Los Angeles Lakers", abbr = "LAL"),
                FavoriteTeamItem(id = "9", name = "Golden State Warriors", abbr = "GSW")
            ),
            notifyOnGame = true,
            notifyTipoff = false,
            notifyLiveStart = true,
            notifyCloseFourth = true,
            notifyFinalScore = true
        )

        val crunchGame = NbaEvent(
            id = "401888",
            date = "2026-12-25T16:00Z",
            competitions = listOf(
                Competition(
                    competitors = listOf(
                        Competitor(homeAway = "away", score = "108", team = TeamInfo(id = "9", abbreviation = "GSW")),
                        Competitor(homeAway = "home", score = "111", team = TeamInfo(id = "2", abbreviation = "BOS"))
                    )
                )
            ),
            status = GameStatus(period = 4, type = StatusType(state = "in", shortDetail = "Q4 1:42"))
        )

        val alerts = GameNotificationHelper.evaluateGameAlerts(profile, crunchGame, todayKey = "2026-12-26")
        assertTrue(alerts.any { it.dedupeKey == "401888_in" })
        assertTrue(alerts.any { it.dedupeKey == "401888_clutch" && it.title.contains("CRUNCH TIME") })

        val finalGame = crunchGame.copy(
            id = "401889",
            status = GameStatus(period = 4, type = StatusType(state = "post", shortDetail = "Final"))
        )
        val finalAlerts = GameNotificationHelper.evaluateGameAlerts(profile, finalGame, todayKey = "2026-12-26")
        assertTrue(finalAlerts.any { it.dedupeKey == "401889_post" && it.title.startsWith("FINAL:") })
    }
}
