package com.basketbol.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BracketResolutionTest {

    private fun entry(id: String, abbr: String, seed: Int, winPct: Double, diff: Double = 10.0) =
        StandingsEntry(
            team = StandingsTeam(id = id, displayName = abbr, abbreviation = abbr),
            stats = listOf(
                StandingsStat("playoffSeed", "$seed", seed.toDouble()),
                StandingsStat("winPercent", "$winPct", winPct),
                StandingsStat("pointDifferential", "$diff", diff),
                StandingsStat("wins", "3", 3.0)
            )
        )

    private fun singleGameEvent(
        id: String,
        note: String,
        homeId: String,
        homeAbbr: String,
        homeScore: Int,
        awayId: String,
        awayAbbr: String,
        awayScore: Int,
        state: String = "post",
        seasonType: Int = 2,
        compTypeAbbr: String = "STD"
    ): NbaEvent {
        val homeWon = state == "post" && homeScore > awayScore
        val awayWon = state == "post" && awayScore > homeScore
        return NbaEvent(
            id = id,
            date = "2026-12-05T00:00Z",
            season = EventSeason(year = 2026, type = seasonType),
            competitions = listOf(
                Competition(
                    type = CompetitionType(abbreviation = compTypeAbbr),
                    notes = listOf(CompetitionNote(headline = note)),
                    competitors = listOf(
                        Competitor(
                            homeAway = "home",
                            score = homeScore.toString(),
                            winner = homeWon,
                            team = TeamInfo(id = homeId, displayName = homeAbbr, abbreviation = homeAbbr)
                        ),
                        Competitor(
                            homeAway = "away",
                            score = awayScore.toString(),
                            winner = awayWon,
                            team = TeamInfo(id = awayId, displayName = awayAbbr, abbreviation = awayAbbr)
                        )
                    )
                )
            ),
            status = GameStatus(
                type = StatusType(state = state, shortDetail = if (state == "post") "Final" else "Q4 1:00")
            )
        )
    }

    @Test
    fun `resolveNbaCupBracket advances QF winners to Semifinals and crowns Championship winner`() {
        val east = ConferenceStandings(
            name = "Eastern Conference",
            children = listOf(
                ConferenceStandings("Group A", StandingsGroup(listOf(entry("1", "ATL", 1, 1.0, 40.0), entry("20", "PHI", 2, 0.75, 25.0)))),
                ConferenceStandings("Group B", StandingsGroup(listOf(entry("8", "DET", 1, 0.75, 35.0)))),
                ConferenceStandings("Group C", StandingsGroup(listOf(entry("2", "BOS", 1, 0.75, 30.0))))
            )
        )
        val west = ConferenceStandings(
            name = "Western Conference",
            children = listOf(
                ConferenceStandings("Group A", StandingsGroup(listOf(entry("6", "DAL", 1, 1.0, 45.0), entry("24", "SAS", 2, 0.75, 28.0)))),
                ConferenceStandings("Group B", StandingsGroup(listOf(entry("22", "POR", 1, 0.75, 32.0)))),
                ConferenceStandings("Group C", StandingsGroup(listOf(entry("29", "MEM", 1, 0.75, 29.0))))
            )
        )

        val events = listOf(
            singleGameEvent("qf_e1", "NBA Cup - Quarterfinals", "1", "ATL", 107, "20", "PHI", 98),
            singleGameEvent("qf_e2", "NBA Cup - Quarterfinals", "8", "DET", 112, "2", "BOS", 105),
            singleGameEvent("qf_w1", "NBA Cup - Quarterfinals", "6", "DAL", 118, "24", "SAS", 110),
            singleGameEvent("qf_w2", "NBA Cup - Quarterfinals", "22", "POR", 99, "29", "MEM", 104),
            singleGameEvent("sf_e", "NBA Cup - Semifinals", "1", "ATL", 102, "8", "DET", 115),
            singleGameEvent("sf_w", "NBA Cup - Semifinals", "6", "DAL", 121, "29", "MEM", 114),
            singleGameEvent("champ", "NBA Cup Championship", "6", "DAL", 109, "8", "DET", 101, compTypeAbbr = "CC")
        )

        val bracket = resolveNbaCupBracket(listOf(east, west), events)

        assertEquals("ATL", bracket.eastQf1.winner?.abbreviation)
        assertEquals("DET", bracket.eastQf2.winner?.abbreviation)
        assertEquals("DAL", bracket.westQf1.winner?.abbreviation)
        assertEquals("MEM", bracket.westQf2.winner?.abbreviation)

        assertEquals("DET", bracket.eastSemifinal.winner?.abbreviation)
        assertEquals("DAL", bracket.westSemifinal.winner?.abbreviation)
        assertEquals("DAL", bracket.championship.winner?.abbreviation)
        assertEquals("DAL", bracket.champion?.abbreviation)
    }

    @Test
    fun `resolvePlayoffBracket resolves Play-In and advances Best-of-7 series winners to NBA Finals`() {
        val westEntries = (1..10).map { s -> entry("w$s", "W$s", s, 0.80 - s * 0.04) }
        val eastEntries = (1..10).map { s -> entry("e$s", "E$s", s, 0.80 - s * 0.04) }
        val west = ConferenceStandings("Western Conference", StandingsGroup(westEntries))
        val east = ConferenceStandings("Eastern Conference", StandingsGroup(eastEntries))

        fun seriesEvent(
            id: String,
            note: String,
            homeId: String,
            homeAbbr: String,
            homeWins: Int,
            awayId: String,
            awayAbbr: String,
            awayWins: Int
        ): NbaEvent {
            val completed = homeWins >= 4 || awayWins >= 4
            return NbaEvent(
                id = id,
                date = "2026-05-01T00:00Z",
                season = EventSeason(year = 2026, type = 3),
                competitions = listOf(
                    Competition(
                        notes = listOf(CompetitionNote(headline = note)),
                        series = PlayoffSeries(
                            type = "playoff",
                            summary = if (homeWins >= awayWins) "$homeAbbr wins series $homeWins-$awayWins" else "$awayAbbr wins series $awayWins-$homeWins",
                            completed = completed,
                            totalCompetitions = 7,
                            competitors = listOf(
                                SeriesCompetitor(id = homeId, wins = homeWins),
                                SeriesCompetitor(id = awayId, wins = awayWins)
                            )
                        ),
                        competitors = listOf(
                            Competitor(homeAway = "home", score = "110", winner = homeWins > awayWins, team = TeamInfo(id = homeId, displayName = homeAbbr, abbreviation = homeAbbr)),
                            Competitor(homeAway = "away", score = "100", winner = awayWins > homeWins, team = TeamInfo(id = awayId, displayName = awayAbbr, abbreviation = awayAbbr))
                        )
                    )
                ),
                status = GameStatus(type = StatusType(state = "post", shortDetail = "Final"))
            )
        }

        val events = listOf(
            // West Play-In: W8 upsets W7 for #7 seed; W9 beats W10, then W7 beats W9 for #8 seed
            singleGameEvent("pi_w78", "Play-In Tournament", "w7", "W7", 102, "w8", "W8", 108, seasonType = 3),
            singleGameEvent("pi_w910", "Play-In Tournament", "w9", "W9", 115, "w10", "W10", 109, seasonType = 3),
            singleGameEvent("pi_w8th", "Play-In Tournament", "w7", "W7", 114, "w9", "W9", 101, seasonType = 3),
            // West 1st Round
            seriesEvent("w_r1_1", "West 1st Round - Game 5", "w1", "W1", 4, "w7", "W7", 1),
            seriesEvent("w_r1_2", "West 1st Round - Game 6", "w4", "W4", 4, "w5", "W5", 2),
            seriesEvent("w_r1_3", "West 1st Round - Game 6", "w3", "W3", 2, "w6", "W6", 4),
            seriesEvent("w_r1_4", "West 1st Round - Game 5", "w2", "W2", 4, "w8", "W8", 1),
            // West Semis & Finals
            seriesEvent("w_sf_1", "West Semifinals - Game 6", "w1", "W1", 4, "w4", "W4", 2),
            seriesEvent("w_sf_2", "West Semifinals - Game 7", "w2", "W2", 4, "w6", "W6", 3),
            seriesEvent("w_cf", "West Finals - Game 5", "w1", "W1", 4, "w2", "W2", 1),
            // East 1st Round -> East Finals
            seriesEvent("e_r1_1", "East 1st Round - Game 4", "e1", "E1", 4, "e8", "E8", 0),
            seriesEvent("e_r1_2", "East 1st Round - Game 7", "e4", "E4", 4, "e5", "E5", 3),
            seriesEvent("e_r1_3", "East 1st Round - Game 5", "e3", "E3", 4, "e6", "E6", 1),
            seriesEvent("e_r1_4", "East 1st Round - Game 6", "e2", "E2", 4, "e7", "E7", 2),
            seriesEvent("e_sf_1", "East Semifinals - Game 6", "e1", "E1", 4, "e4", "E4", 2),
            seriesEvent("e_sf_2", "East Semifinals - Game 6", "e2", "E2", 4, "e3", "E3", 2),
            seriesEvent("e_cf", "East Finals - Game 6", "e1", "E1", 2, "e2", "E2", 4),
            // NBA Finals
            seriesEvent("finals", "NBA Finals - Game 6", "w1", "W1", 4, "e2", "E2", 2)
        )

        val bracket = resolvePlayoffBracket(listOf(east, west), events)

        assertFalse(bracket.isProjected)
        assertEquals("W8", bracket.west.playIn.game78.winner?.abbreviation)
        assertEquals("W7", bracket.west.playIn.game8thSeed.winner?.abbreviation)
        assertEquals("W1", bracket.west.confFinals.winner?.abbreviation)
        assertEquals("E2", bracket.east.confFinals.winner?.abbreviation)
        assertNotNull(bracket.champion)
        assertEquals("W1", bracket.champion?.abbreviation)
    }

    @Test
    fun `getTeamAchievement normalizes ESPN short team abbreviations`() {
        val gsw = getTeamAchievement("GS")
        val nyk = getTeamAchievement("NY")
        val sas = getTeamAchievement("SA")

        assertEquals(7, gsw.championships)
        assertEquals(3, nyk.championships)
        assertTrue(nyk.nbaCupTitles >= 1)
        assertEquals(5, sas.championships)
    }

    @Test
    fun `partitionStartersAndBench excludes Out players and picks 5 starters`() {
        val roster = listOf(
            RosterAthlete(id = "1", displayName = "Star Guard", position = RosterPosition("G")),
            RosterAthlete(id = "2", displayName = "Injured Star", position = RosterPosition("F")),
            RosterAthlete(id = "3", displayName = "Point Guard", position = RosterPosition("PG")),
            RosterAthlete(id = "4", displayName = "Wing Forward", position = RosterPosition("SF")),
            RosterAthlete(id = "5", displayName = "Power Forward", position = RosterPosition("PF")),
            RosterAthlete(id = "6", displayName = "Starting Center", position = RosterPosition("C")),
            RosterAthlete(id = "7", displayName = "Sixth Man", position = RosterPosition("G")),
            RosterAthlete(id = "8", displayName = "Backup Big", position = RosterPosition("C"))
        )
        val injuries = listOf(
            InjuryItem(status = "Out", athlete = AthleteInfo(id = "2", displayName = "Injured Star")),
            InjuryItem(status = "Day-To-Day", athlete = AthleteInfo(id = "3", displayName = "Point Guard"))
        )

        val (starters, bench) = partitionStartersAndBench(roster, injuries, leaderIds = setOf("1"))

        assertEquals(5, starters.size)
        assertEquals(2, bench.size)
        assertFalse((starters + bench).any { it.id == "2" })
        assertTrue(starters.any { it.id == "1" })
    }

    @Test
    fun `getTeamLogoHistory returns historical eras and ends with current logo`() {
        val lalHistory = getTeamLogoHistory("LAL", "https://example.com/lal-current.png")
        assertTrue(lalHistory.size >= 3)
        assertEquals("Current", lalHistory.last().years)
        assertEquals("https://example.com/lal-current.png", lalHistory.last().logoUrl)

        val gswHistory = getTeamLogoHistory("GS", "https://example.com/gsw-current.png")
        assertTrue(gswHistory.size >= 3)
    }

    @Test
    fun `resolveMatchupColors guarantees distinct colors even for same-color teams`() {
        val (houColor, chiColor) = resolveMatchupColors("HOU", "CHI")
        assertTrue(colorDistance(houColor, chiColor) >= 0.34f)

        val (gswColor, dalColor) = resolveMatchupColors("GS", "DAL")
        assertTrue(colorDistance(gswColor, dalColor) >= 0.34f)

        val (lalColor, bosColor) = resolveMatchupColors("LAL", "BOS")
        assertEquals(getTeamColorPalette("LAL").primary, lalColor)
        assertEquals(getTeamColorPalette("BOS").primary, bosColor)
    }

    @Test
    fun `formatNbaSeasonLabel formats current and historical seasons cleanly`() {
        assertEquals("2026-27", formatNbaSeasonLabel(2027))
        assertEquals("1999-00", formatNbaSeasonLabel(2000))
        assertEquals("1946-47", formatNbaSeasonLabel(1947))
        assertEquals(1947, AVAILABLE_STANDINGS_SEASONS.last())
    }
}
