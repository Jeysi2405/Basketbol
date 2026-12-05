package com.basketbol.app

import org.junit.Assert.assertTrue
import org.junit.Test

class TeamJerseyHistoryTest {

    private val all30Teams = listOf(
        "ATL", "BOS", "BKN", "CHA", "CHI", "CLE", "DAL", "DEN", "DET", "GSW",
        "HOU", "IND", "LAC", "LAL", "MEM", "MIA", "MIL", "MIN", "NOP", "NYK",
        "OKC", "ORL", "PHI", "PHX", "POR", "SAC", "SAS", "TOR", "UTA", "WAS"
    )

    @Test
    fun `all 30 NBA teams have current alternates and era jerseys with valid urls`() {
        for (abbr in all30Teams) {
            val jerseys = getTeamJerseys(abbr)
            assertTrue("$abbr should have current & alternate jerseys", jerseys.any { it.category == JerseyCategory.CURRENT })
            assertTrue("$abbr should have classic alternate jerseys", jerseys.any { it.category == JerseyCategory.CLASSIC_ALTERNATE })
            assertTrue("$abbr should have historical era jerseys", jerseys.any { it.category == JerseyCategory.ERA })
            assertTrue("$abbr jersey URLs should be HTTPS", jerseys.all { it.imageUrl.startsWith("https://") })
        }
    }

    @Test
    fun `espn short abbreviations normalize properly`() {
        for (alias in listOf("GS", "NO", "NY", "SA", "UTAH", "WSH")) {
            val jerseys = getTeamJerseys(alias)
            assertTrue("$alias should resolve jerseys", jerseys.size >= 8)
        }
    }
}
