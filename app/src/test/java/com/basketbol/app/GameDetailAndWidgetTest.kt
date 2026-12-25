package com.basketbol.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameDetailAndWidgetTest {

    @Test
    fun `extractQuarterScores reads away and home periods including overtime`() {
        val header = GameSummaryHeader(
            id = "g1",
            competitions = listOf(
                SummaryHeaderCompetition(
                    competitors = listOf(
                        SummaryHeaderCompetitor(
                            homeAway = "away",
                            score = "118",
                            linescores = listOf("28", "30", "25", "24", "11").map { SummaryLineScore(it) }
                        ),
                        SummaryHeaderCompetitor(
                            homeAway = "home",
                            score = "114",
                            linescores = listOf("25", "29", "27", "26", "7").map { SummaryLineScore(it) }
                        )
                    )
                )
            )
        )

        val q = extractQuarterScores(header)
        assertTrue(q.isAvailable)
        assertEquals(5, q.periodCount)
        assertEquals(listOf("28", "30", "25", "24", "11"), q.awayPeriods)
        assertEquals(listOf("25", "29", "27", "26", "7"), q.homePeriods)
        assertEquals("Q1", periodShortLabel(0))
        assertEquals("Q4", periodShortLabel(3))
        assertEquals("OT", periodShortLabel(4))
        assertEquals("2OT", periodShortLabel(5))
    }

    @Test
    fun `buildTeamStatComparisons formats percentages and flags turnovers as lower-is-better`() {
        val away = TeamBoxscoreStats(
            team = TeamInfo(id = "18", abbreviation = "NY"),
            statistics = listOf(
                TeamBoxStatItem("fieldGoalsMade-fieldGoalsAttempted", displayValue = "42-90"),
                TeamBoxStatItem("fieldGoalPct", displayValue = "47"),
                TeamBoxStatItem("threePointFieldGoalsMade-threePointFieldGoalsAttempted", displayValue = "11-34"),
                TeamBoxStatItem("threePointFieldGoalPct", displayValue = "32"),
                TeamBoxStatItem("totalRebounds", displayValue = "34"),
                TeamBoxStatItem("assists", displayValue = "32"),
                TeamBoxStatItem("totalTurnovers", displayValue = "17")
            )
        )
        val home = TeamBoxscoreStats(
            team = TeamInfo(id = "8", abbreviation = "DET"),
            statistics = listOf(
                TeamBoxStatItem("fieldGoalsMade-fieldGoalsAttempted", displayValue = "47-82"),
                TeamBoxStatItem("fieldGoalPct", displayValue = "57"),
                TeamBoxStatItem("threePointFieldGoalsMade-threePointFieldGoalsAttempted", displayValue = "8-22"),
                TeamBoxStatItem("threePointFieldGoalPct", displayValue = "36"),
                TeamBoxStatItem("totalRebounds", displayValue = "35"),
                TeamBoxStatItem("assists", displayValue = "20"),
                TeamBoxStatItem("totalTurnovers", displayValue = "15")
            )
        )

        val rows = buildTeamStatComparisons(listOf(home, away), awayTeamId = "18", homeTeamId = "8")
        assertEquals(5, rows.size)
        assertEquals("42-90 (47%)", rows[0].awayDisplay)
        assertEquals("47-82 (57%)", rows[0].homeDisplay)
        assertFalse(rows[0].lowerIsBetter)

        val toRow = rows.find { it.label == "Turnovers" }
        assertNotNull(toRow)
        assertTrue(toRow!!.lowerIsBetter)
        assertEquals("17", toRow.awayDisplay)
        assertEquals("15", toRow.homeDisplay)
    }

    @Test
    fun `partitionTeamSchedule separates live upcoming and completed games in order`() {
        fun game(id: String, date: String, state: String, awayId: String, homeId: String) = NbaEvent(
            id = id,
            date = date,
            status = GameStatus(type = StatusType(state = state)),
            competitions = listOf(
                Competition(
                    competitors = listOf(
                        Competitor(homeAway = "away", team = TeamInfo(id = awayId, abbreviation = "T$awayId")),
                        Competitor(homeAway = "home", team = TeamInfo(id = homeId, abbreviation = "T$homeId"))
                    )
                )
            )
        )

        val events = listOf(
            game("past1", "2026-12-01T00:00Z", "post", "13", "2"),
            game("past2", "2026-12-04T00:00Z", "post", "2", "13"),
            game("future2", "2026-12-10T00:00Z", "pre", "13", "9"),
            game("future1", "2026-12-07T00:00Z", "pre", "9", "13"),
            game("live1", "2026-12-05T00:00Z", "in", "13", "10"),
            game("other", "2026-12-05T00:00Z", "in", "1", "2")
        )

        val split = partitionTeamSchedule("13", "T13", events)
        assertEquals(listOf("live1", "future1", "future2"), split.upcomingOrLive.map { it.id })
        assertEquals(listOf("past2", "past1"), split.recentCompleted.map { it.id })
    }

    @Test
    fun `selectFeaturedWidgetEvent prioritizes favorite live over other live and upcoming`() {
        fun game(id: String, date: String, state: String, awayId: String, homeId: String) = NbaEvent(
            id = id,
            date = date,
            status = GameStatus(type = StatusType(state = state)),
            competitions = listOf(
                Competition(
                    competitors = listOf(
                        Competitor(homeAway = "away", team = TeamInfo(id = awayId)),
                        Competitor(homeAway = "home", team = TeamInfo(id = homeId))
                    )
                )
            )
        )

        val otherLive = game("live_other", "2026-12-05T00:00Z", "in", "1", "2")
        val favLive = game("live_fav", "2026-12-05T01:00Z", "in", "13", "9")
        val favNext = game("pre_fav", "2026-12-06T00:00Z", "pre", "13", "4")
        val otherNext = game("pre_other", "2026-12-05T03:00Z", "pre", "5", "6")

        assertEquals(
            "live_fav",
            selectFeaturedWidgetEvent(listOf(otherLive, favNext, favLive), favoriteTeamId = "13")?.id
        )
        assertEquals(
            "live_other",
            selectFeaturedWidgetEvent(listOf(otherLive, favNext), favoriteTeamId = "13")?.id
        )
        assertEquals(
            "pre_fav",
            selectFeaturedWidgetEvent(listOf(otherNext, favNext), favoriteTeamId = "13")?.id
        )
    }
}
