package com.basketbol.app

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PlayerAndTeamHistoryTest {

    @Test
    fun buildPlayerProfileDetails_mergesBioStatsMilestonesAwardsAndGameLog() {
        val target = PlayerProfileTarget(
            id = "1966",
            displayName = "LeBron James",
            jersey = "23",
            position = "SF"
        )
        val bio = AthleteBioDetail(
            id = "1966",
            displayName = "LeBron James",
            jersey = "23",
            displayHeight = "6' 9\"",
            displayWeight = "250 lbs",
            age = 41,
            displayDraft = "2003: Rd 1, Pk 1 (CLE)",
            displayExperience = "24th Season",
            debutYear = 2003,
            team = AthleteBioTeam(id = "13", displayName = "Los Angeles Lakers", abbreviation = "LAL"),
            statsSummary = AthleteStatsSummary(
                displayName = "2026-27",
                statistics = listOf(
                    AthleteSummaryStat(shortDisplayName = "PPG", displayValue = "24.8", rankDisplayValue = "12th"),
                    AthleteSummaryStat(shortDisplayName = "APG", displayValue = "7.5", rankDisplayValue = "8th")
                )
            )
        )
        val overview = AthleteOverviewResponse(
            statistics = AthleteOverviewStats(
                labels = listOf("GP", "PTS", "REB", "AST", "FG%"),
                splits = listOf(
                    AthleteOverviewSplit("Regular Season", listOf("40", "24.8", "7.1", "7.5", "52.1")),
                    AthleteOverviewSplit("Career", listOf("1600", "27.0", "7.5", "7.4", "50.6"))
                )
            ),
            awards = listOf(
                AthleteAwardRaw(name = "NBA MVP", displayCount = "4x", seasons = listOf("2013", "2012", "2010", "2009"))
            )
        )
        val regStats = AthleteCareerStatsResponse(
            teams = mapOf("13" to AthleteCareerTeamMeta(id = "13", abbreviation = "LAL")),
            categories = listOf(
                AthleteCareerCategory(
                    name = "averages",
                    labels = listOf("GP", "PTS"),
                    statistics = listOf(
                        AthleteCareerSeasonRow(AthleteCareerSeason(2026, "2025-26"), teamId = "13", stats = listOf("70", "25.0"))
                    ),
                    totals = listOf("1600", "27.0")
                ),
                AthleteCareerCategory(
                    name = "totals",
                    labels = listOf("PTS", "REB", "AST"),
                    statistics = emptyList(),
                    totals = listOf("42500", "11800", "11500")
                )
            )
        )
        val gameLog = AthleteGameLogResponse(
            labels = listOf("MIN", "FG", "FG%", "3PT", "3P%", "FT", "FT%", "REB", "AST", "BLK", "STL", "PF", "TO", "PTS"),
            events = mapOf(
                "401999" to AthleteGameLogEventMeta(
                    id = "401999",
                    atVs = "vs",
                    gameDate = "2026-12-20T03:00Z",
                    score = "118-110",
                    gameResult = "W",
                    opponent = AthleteGameLogOpponent(id = "2", abbreviation = "BOS", displayName = "Boston Celtics")
                )
            ),
            seasonTypes = listOf(
                AthleteGameLogSeasonType(
                    displayName = "2026-27 Regular Season",
                    categories = listOf(
                        AthleteGameLogCategory(
                            displayName = "December",
                            events = listOf(
                                AthleteGameLogEventStats(
                                    eventId = "401999",
                                    stats = listOf("36", "11-20", "55.0", "3-6", "50.0", "5-6", "83.3", "8", "10", "1", "2", "2", "3", "30")
                                )
                            )
                        )
                    )
                )
            )
        )

        val details = buildPlayerProfileDetails(target, bio, overview, regStats, null, gameLog)

        assertEquals("LeBron James", details.displayName)
        assertEquals("LAL", details.teamAbbr)
        assertEquals(2, details.headlineStats.size)
        assertEquals("12th", details.headlineStats[0].rank)
        assertTrue(details.seasonVsCareer.any { it.label == "PTS" && it.seasonValue == "24.8" && it.careerValue == "27.0" })
        assertTrue(details.careerMilestones.any { it.first == "Career PTS" && it.second == "42,500" })
        assertEquals(1, details.awards.size)
        assertEquals("4x", details.awards[0].displayCount)
        assertEquals(1, details.gameLogs.size)
        assertEquals("30", details.gameLogs[0].pts)
        assertEquals("BOS", details.gameLogs[0].opponentAbbr)
        assertEquals("W", details.gameLogs[0].result)
    }

    @Test
    fun buildTeamLiveProfileExtras_mergesCoreRanksCoachAndSchedule() {
        val detail = EspnTeamDetail(
            id = "13",
            displayName = "Los Angeles Lakers",
            abbreviation = "LAL",
            standingSummary = "1st in Pacific Division",
            franchise = EspnTeamFranchise(
                venue = EspnTeamVenue(
                    fullName = "crypto.com Arena",
                    address = EspnVenueAddress(city = "Los Angeles", state = "CA")
                )
            ),
            record = EspnTeamRecordWrapper(
                items = listOf(
                    EspnTeamRecordItem(
                        type = "total",
                        summary = "23-7",
                        stats = listOf(
                            EspnTeamRecordStat("avgPointsFor", 117.1),
                            EspnTeamRecordStat("avgPointsAgainst", 112.4),
                            EspnTeamRecordStat("differential", 4.7),
                            EspnTeamRecordStat("streak", 3.0)
                        )
                    ),
                    EspnTeamRecordItem(type = "home", summary = "10-4"),
                    EspnTeamRecordItem(type = "road", summary = "13-3")
                )
            )
        )
        val siteStats = TeamStatisticsResponse(
            results = TeamStatisticsResults(
                stats = TeamStatisticsSplit(
                    categories = listOf(
                        TeamStatisticsCategory(
                            name = "offensive",
                            stats = listOf(
                                TeamStatItem(name = "fieldGoalPct", displayValue = "47.9"),
                                TeamStatItem(name = "avgPoints", displayValue = "117.1")
                            )
                        )
                    )
                )
            )
        )
        val coreStats = CoreTeamStatisticsResponse(
            splits = TeamStatisticsSplit(
                categories = listOf(
                    TeamStatisticsCategory(
                        name = "offensive",
                        stats = listOf(
                            TeamStatItem(name = "fieldGoalPct", displayValue = "47.9", rank = 1, rankDisplayValue = "1st")
                        )
                    )
                )
            )
        )
        val schedEv = TeamScheduleEvent(
            id = "401000",
            date = "2026-10-22T02:00Z",
            shortName = "GS @ LAL",
            competitions = listOf(
                TeamScheduleCompetition(
                    competitors = listOf(
                        TeamScheduleCompetitor(
                            homeAway = "home",
                            winner = true,
                            score = TeamScheduleScore(127.0, "127"),
                            team = TeamScheduleTeam(id = "13", abbreviation = "LAL", logos = listOf(TeamLogo("https://logo/lal.png")))
                        )
                    ),
                    status = GameStatus(type = StatusType(state = "post", shortDetail = "Final"))
                )
            )
        ).toNbaEvent()

        val extras = buildTeamLiveProfileExtras(
            detail = detail,
            coach = TeamCoach(firstName = "JJ", lastName = "Redick"),
            siteStats = siteStats,
            coreStats = coreStats,
            scheduleEvents = listOf(schedEv)
        )

        assertEquals("23-7", extras.overallRecord)
        assertEquals("10-4", extras.homeRecord)
        assertEquals("13-3", extras.roadRecord)
        assertEquals("JJ Redick", extras.headCoach)
        assertEquals("crypto.com Arena", extras.arenaName)
        assertEquals("W3", extras.streak)
        assertEquals("+4.7", extras.pointDiff)
        assertEquals("1st", extras.shootingMetrics.first { it.label == "FG%" }.rank)
        assertEquals("127", extras.scheduleEvents.first().competitions.first().competitors.first().score)
    }

    @Test
    fun franchiseHistoryAsset_containsAll30TeamsWithFullHistoricalSeasonsAndLeaders() {
        val assetFile = File("src/main/assets/nba_franchise_history.json")
        assertTrue("Expected bundled asset at ${assetFile.absolutePath}", assetFile.exists())

        val type = object : TypeToken<Map<String, FranchiseHistory>>() {}.type
        val map: Map<String, FranchiseHistory> = Gson().fromJson(assetFile.readText(), type)

        assertEquals(30, map.size)

        val lakers = map["LAL"]
        assertNotNull(lakers)
        assertTrue(lakers!!.seasons.size >= 75)
        assertTrue(lakers.seasons.any { it.season == 1949 && it.teamName == "Minneapolis Lakers" })
        assertEquals("Kobe Bryant", lakers.leaders["PTS"]?.firstOrNull()?.name)
        assertTrue(lakers.retiredNumbers.isNotEmpty())

        val celtics = map["BOS"]
        assertNotNull(celtics)
        assertEquals(1947, celtics!!.firstSeason)
        assertTrue(celtics.seasons.size >= 80)

        val okc = map["OKC"]
        assertNotNull(okc)
        assertTrue(okc!!.seasons.any { it.abbr == "SEA" })
        assertFalse(okc.retiredNumbers.isEmpty())

        assertEquals("GSW", TeamHistoryRepository.normalizeCanonicalAbbr("GS"))
        assertEquals("BKN", TeamHistoryRepository.normalizeCanonicalAbbr("BRK"))
        assertEquals("OKC", TeamHistoryRepository.normalizeCanonicalAbbr("SEA"))
        assertEquals("NOP", TeamHistoryRepository.normalizeCanonicalAbbr("NO"))
    }
}
