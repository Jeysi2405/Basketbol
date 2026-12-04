package com.basketbol.app

import com.basketbol.app.ui.components.computeNbaCupSeeds
import org.junit.Assert.assertEquals
import org.junit.Test

class StandingsSortTest {

    @Test
    fun `sortStandingsEntries orders reversed ESPN seeds 15 down to 1 into 1 to 15`() {
        val reversed = (15 downTo 1).map { seed ->
            StandingsEntry(
                team = StandingsTeam(id = seed.toString(), abbreviation = "T$seed"),
                stats = listOf(
                    StandingsStat(name = "playoffSeed", displayValue = seed.toString(), value = seed.toDouble()),
                    StandingsStat(name = "winPercent", displayValue = ".500", value = 0.5)
                )
            )
        }

        val sorted = sortStandingsEntries(reversed)
        assertEquals((1..15).map { it.toString() }, sorted.map { it.team.id })
    }

    @Test
    fun `sortStandingsEntries falls back to winPercent descending when playoffSeed is missing`() {
        val entries = listOf(
            StandingsEntry(
                team = StandingsTeam(id = "low", abbreviation = "LOW"),
                stats = listOf(StandingsStat(name = "winPercent", displayValue = ".350", value = 0.35))
            ),
            StandingsEntry(
                team = StandingsTeam(id = "high", abbreviation = "HIGH"),
                stats = listOf(StandingsStat(name = "winPercent", displayValue = ".720", value = 0.72))
            )
        )

        val sorted = sortStandingsEntries(entries)
        assertEquals(listOf("high", "low"), sorted.map { it.team.id })
    }

    @Test
    fun `computeNbaCupSeeds picks 3 group winners plus best runner-up wild card`() {
        fun team(id: String, seed: Int, winPct: Double, diff: Double) = StandingsEntry(
            team = StandingsTeam(id = id, abbreviation = id),
            stats = listOf(
                StandingsStat("playoffSeed", "$seed", seed.toDouble()),
                StandingsStat("winPercent", "$winPct", winPct),
                StandingsStat("pointDifferential", "$diff", diff)
            )
        )

        val conf = ConferenceStandings(
            name = "Eastern Conference",
            children = listOf(
                ConferenceStandings("Group A", StandingsGroup(listOf(team("A1", 1, 1.0, 30.0), team("A2", 2, 0.75, 22.0)))),
                ConferenceStandings("Group B", StandingsGroup(listOf(team("B1", 1, 0.75, 40.0), team("B2", 2, 0.75, 10.0)))),
                ConferenceStandings("Group C", StandingsGroup(listOf(team("C1", 1, 0.75, 15.0), team("C2", 2, 0.50, 5.0))))
            )
        )

        val seeds = computeNbaCupSeeds(conf)
        assertEquals(listOf("A1", "B1", "C1", "A2"), seeds.map { it.team.id })
    }
}
