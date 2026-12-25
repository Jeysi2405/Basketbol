package com.basketbol.app

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TeamJerseyHistoryTest {

    private val all30Teams = listOf(
        "ATL", "BOS", "BKN", "CHA", "CHI", "CLE", "DAL", "DEN", "DET", "GSW",
        "HOU", "IND", "LAC", "LAL", "MEM", "MIA", "MIL", "MIN", "NOP", "NYK",
        "OKC", "ORL", "PHI", "PHX", "POR", "SAC", "SAS", "TOR", "UTA", "WAS"
    )

    private val specterTeams = listOf("ATL", "BOS", "DET", "GSW", "LAL", "NYK", "PHI", "SAC")

    private data class RawJersey(
        val n: String = "",
        val e: String = "",
        val y: String = "",
        val c: String = "",
        val u: String = "",
        val d: String = ""
    )

    @Test
    fun `bundled jersey archive covers all 30 teams with 2026-27 latest and full historical eras`() {
        val assetFile = File("src/main/assets/nba_jerseys_archive.json")
        assertTrue("Expected bundled asset at ${assetFile.absolutePath}", assetFile.exists())

        val type = object : TypeToken<Map<String, List<RawJersey>>>() {}.type
        val map: Map<String, List<RawJersey>> = Gson().fromJson(assetFile.readText(), type)

        assertEquals(30, map.size)
        val totalJerseys = map.values.sumOf { it.size }
        assertTrue("Expected at least 2000 unique jerseys, found $totalJerseys", totalJerseys >= 2000)

        for (abbr in all30Teams) {
            val list = map[abbr].orEmpty()
            assertTrue("$abbr should have at least 25 jerseys, found ${list.size}", list.size >= 25)
            assertTrue("$abbr should have 2026-27 CURRENT jerseys", list.any { it.c == "CURRENT" && it.y.contains("2026") })
            assertTrue("$abbr should have historical ERA jerseys", list.any { it.c == "ERA" })
            assertTrue("$abbr jersey URLs must be HTTPS", list.all { it.u.startsWith("https://") })
        }

        for (abbr in specterTeams) {
            val list = map[abbr].orEmpty()
            assertTrue("$abbr should include 2026-27 Specter Edition jersey", list.any { it.e.equals("Specter", ignoreCase = true) })
        }

        val okc = map["OKC"].orEmpty()
        assertTrue("OKC should include Seattle SuperSonics jerseys", okc.any { it.n.contains("SuperSonics", ignoreCase = true) })
    }

    @Test
    fun `team roster response deserializes coach array and contracts list cleanly`() {
        val sampleJson = """
            {
              "athletes": [
                {
                  "id": "3945274",
                  "displayName": "Luka Doncic",
                  "jersey": "77",
                  "headshot": { "href": "https://a.espncdn.com/i/headshots/nba/players/full/3945274.png" },
                  "contracts": [
                    { "salary": 49500000, "season": { "year": 2027 } },
                    { "salary": 54126450, "season": { "year": 2026 } }
                  ]
                }
              ],
              "coach": [
                { "id": "3024", "firstName": "JJ", "lastName": "Redick", "experience": 2 }
              ]
            }
        """.trimIndent()

        val parsed = Gson().fromJson(sampleJson, TeamRosterResponse::class.java)
        assertEquals(1, parsed.athletes.size)
        assertEquals("JJ", parsed.headCoach?.firstName)
        assertEquals("Redick", parsed.headCoach?.lastName)
        assertEquals("$49.5M", parsed.athletes.first().formattedSalary())
        assertEquals("$103.6M", parsed.athletes.first().careerEarningsFormatted())
        assertTrue(parsed.athletes.first().resolvedAvatarUrl().contains("?v=202627"))
    }

    @Test
    fun `open source csv parser extracts current season team roster and avatars`() {
        val csv = listOf(
            "season,lg,player,player_id,age,team,pos,g,gs",
            "2027,NBA,Luka Doncic,doncilu01,27,LAL,PG,30,30",
            "2027,NBA,LeBron James,jamesle01,41,LAL,PF,28,28",
            "2027,NBA,Jayson Tatum,tatumja01,28,BOS,PF,30,30",
            "2026,NBA,Old Roster Player,oldpl01,31,LAL,SG,50,10"
        )

        val lakers = OpenSourceNbaDataService.parseOpenSourceRosterFromCsv(
            csvLines = csv,
            bbrefTeamAbbr = OpenSourceNbaDataService.toBbrefAbbr("LAL"),
            targetSeason = 2027
        )
        assertEquals(2, lakers.size)
        assertEquals("LeBron James", lakers[0].displayName)
        assertEquals("Luka Doncic", lakers[1].displayName)
        assertTrue(lakers[1].resolvedAvatarUrl().contains("basketball-reference.com/req/202106291/images/headshots/doncilu01.jpg"))
        assertEquals("BRK", OpenSourceNbaDataService.toBbrefAbbr("BKN"))
        assertEquals("CHO", OpenSourceNbaDataService.toBbrefAbbr("CHA"))
        assertEquals("PHO", OpenSourceNbaDataService.toBbrefAbbr("PHX"))
    }
}
