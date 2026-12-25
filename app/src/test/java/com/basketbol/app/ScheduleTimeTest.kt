package com.basketbol.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTimeTest {

    @Test
    fun `formatPhScheduleTime converts UTC tipoff to Asia Manila PHT`() {
        assertEquals("8:00 AM", formatPhScheduleTime("2026-12-05T00:00Z"))
        assertEquals("10:30 AM", formatPhScheduleTime("2026-12-05T02:30Z"))
        assertEquals("4:30 AM", formatPhScheduleTime("2026-12-06T20:30:00"))
    }

    @Test
    fun `formatPhDateHeader labels yesterday today tomorrow in PHT`() {
        val nowMillis = parseEspnIsoDateMillis("2026-12-05T04:00Z")
        assertNotNull(nowMillis)
        assertEquals("TODAY", formatPhDateHeader("2026-12-05T00:00Z", nowMillis!!))
        assertEquals("TOMORROW", formatPhDateHeader("2026-12-06T00:00Z", nowMillis))
        assertEquals("YESTERDAY", formatPhDateHeader("2026-12-04T00:00Z", nowMillis))
    }

    @Test
    fun `formatCourtLabel formats venue and home court fallbacks`() {
        val homeComp = Competitor(
            homeAway = "home",
            team = TeamInfo(id = "1", displayName = "Atlanta Hawks", abbreviation = "ATL")
        )
        val withVenue = Competition(
            competitors = listOf(homeComp),
            venue = CompetitionVenue(fullName = "State Farm Arena")
        )
        assertEquals("State Farm Arena (ATL Home)", formatCourtLabel(withVenue, homeComp))

        assertEquals(
            "State Farm Arena",
            formatCourtLabel(withVenue, homeComp.copy(team = TeamInfo(id = "1")))
        )

        val noVenue = Competition(competitors = listOf(homeComp), venue = null)
        assertEquals("Atlanta Hawks Home Court", formatCourtLabel(noVenue, homeComp))
        assertEquals(
            "ATL Home Court",
            formatCourtLabel(noVenue, homeComp.copy(team = TeamInfo(id = "1", abbreviation = "ATL")))
        )
    }

    @Test
    fun `compactStatLine preserves two parts and compacts season averages`() {
        assertEquals("29 PTS, 13 REB", compactStatLine("29 PTS, 13 REB"))
        assertEquals(
            "25.1 PPG, 3.4 RPG",
            compactStatLine("25.1 PPG, 3.4 RPG, 5.7 APG, 1.2 SPG, 0.4 BPG")
        )
    }

    @Test
    fun `resolvePlayerToWatch picks most recent prior post game leader and falls back cleanly`() {
        val olderPostGame = NbaEvent(
            id = "g1",
            date = "2026-12-01T00:00Z",
            status = GameStatus(type = StatusType(state = "post")),
            competitions = listOf(
                Competition(
                    competitors = listOf(
                        Competitor(
                            homeAway = "away",
                            team = TeamInfo(id = "20", abbreviation = "PHI"),
                            leaders = listOf(
                                LeaderCategory(
                                    name = "rating",
                                    leaders = listOf(
                                        LeaderEntry(
                                            displayValue = "20 PTS, 5 AST",
                                            athlete = LeaderAthlete(id = "101", shortName = "T. Maxey")
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )

        val latestPostGame = NbaEvent(
            id = "g2",
            date = "2026-12-03T00:00Z",
            status = GameStatus(type = StatusType(state = "post")),
            competitions = listOf(
                Competition(
                    competitors = listOf(
                        Competitor(
                            homeAway = "home",
                            team = TeamInfo(id = "20", abbreviation = "PHI"),
                            leaders = listOf(
                                LeaderCategory(
                                    name = "rating",
                                    leaders = listOf(
                                        LeaderEntry(
                                            displayValue = "34 PTS, 8 AST",
                                            athlete = LeaderAthlete(id = "101", shortName = "T. Maxey")
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )

        val upcomingAway = Competitor(
            homeAway = "away",
            team = TeamInfo(id = "20", abbreviation = "PHI"),
            leaders = listOf(
                LeaderCategory(
                    name = "rating",
                    leaders = listOf(
                        LeaderEntry(
                            displayValue = "25.1 PPG, 3.4 RPG, 5.7 APG",
                            athlete = LeaderAthlete(id = "101", shortName = "T. Maxey")
                        )
                    )
                )
            )
        )
        val upcomingHomeNoHistory = Competitor(
            homeAway = "home",
            team = TeamInfo(id = "1", abbreviation = "ATL"),
            leaders = listOf(
                LeaderCategory(
                    name = "rating",
                    leaders = listOf(
                        LeaderEntry(
                            displayValue = "20.7 PPG, 9.4 RPG, 6.6 APG",
                            athlete = LeaderAthlete(id = "202", shortName = "J. Johnson")
                        )
                    )
                )
            )
        )
        val upcomingGame = NbaEvent(
            id = "g3",
            date = "2026-12-05T00:00Z",
            status = GameStatus(type = StatusType(state = "pre")),
            competitions = listOf(Competition(competitors = listOf(upcomingAway, upcomingHomeNoHistory)))
        )

        val index = buildLastGameLeaderIndex(listOf(olderPostGame, latestPostGame, upcomingGame))

        val awayWatch = resolvePlayerToWatch(upcomingGame, upcomingAway, index)
        assertNotNull(awayWatch)
        assertTrue(awayWatch!!.isFromLastGame)
        assertEquals("T. Maxey", awayWatch.playerName)
        assertEquals("34 PTS, 8 AST", awayWatch.statLine)

        val homeWatch = resolvePlayerToWatch(upcomingGame, upcomingHomeNoHistory, index)
        assertNotNull(homeWatch)
        assertFalse(homeWatch!!.isFromLastGame)
        assertEquals("J. Johnson", homeWatch.playerName)
        assertEquals("20.7 PPG, 9.4 RPG", homeWatch.statLine)

        val postWatch = resolvePlayerToWatch(
            latestPostGame,
            latestPostGame.competitions.first().competitors.first(),
            index
        )
        assertNotNull(postWatch)
        assertFalse(postWatch!!.isFromLastGame)
        assertEquals("34 PTS, 8 AST", postWatch.statLine)
    }

    @Test
    fun `formatPhDayKey and buildCalendarDays align with PH timezone and mark today`() {
        // 2026-12-04T20:00Z is 2026-12-05 04:00 AM in Asia/Manila (PHT)
        val nowMillis = parseEspnIsoDateMillis("2026-12-04T20:00Z")
        assertNotNull(nowMillis)
        assertEquals("2026-12-05", todayPhDayKey(nowMillis!!))
        assertEquals("2026-12-05", formatPhDayKey("2026-12-05T00:00Z"))
        assertEquals("", formatPhDayKey(""))

        val days = buildCalendarDays(events = emptyList(), nowMillis = nowMillis, daysBefore = 2, daysAfter = 2)
        assertEquals(5, days.size)
        val todayItem = days.find { it.isToday }
        assertNotNull(todayItem)
        assertEquals("2026-12-05", todayItem!!.dayKey)
        assertEquals("TODAY", todayItem.weekdayShort)
        assertEquals("TODAY", todayItem.primaryLabel)
        assertEquals("Sat, Dec 5", todayItem.dateLabel)
        assertFalse(todayItem.fullLabel.contains("\u00B7"))
        assertEquals("YESTERDAY Fri, Dec 4", days[1].fullLabel)
        assertEquals("TOMORROW Sun, Dec 6", days[3].fullLabel)
    }

    @Test
    fun `formatScheduleTime and formatDayKey honor selected ET and PHT timezones`() {
        val etZone = TimezonePreference.ET.resolveTimeZone()
        val phtZone = TimezonePreference.PHT.resolveTimeZone()

        // 2026-12-05T00:00Z = Dec 4 7:00 PM EST (ET), Dec 5 8:00 AM PHT
        assertEquals("7:00 PM", formatScheduleTime("2026-12-05T00:00Z", etZone))
        assertEquals("2026-12-04", formatDayKey("2026-12-05T00:00Z", etZone))
        assertEquals("8:00 AM", formatScheduleTime("2026-12-05T00:00Z", phtZone))
        assertEquals("2026-12-05", formatDayKey("2026-12-05T00:00Z", phtZone))
    }
}
