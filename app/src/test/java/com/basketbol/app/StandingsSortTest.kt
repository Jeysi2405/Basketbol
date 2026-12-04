package com.basketbol.app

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
}
