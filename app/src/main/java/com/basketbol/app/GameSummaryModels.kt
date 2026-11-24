package com.basketbol.app

data class GameSummaryResponse(
    val boxscore: Boxscore? = null
)

data class Boxscore(
    val players: List<TeamPlayerStats> = emptyList()
)

data class TeamPlayerStats(
    val team: TeamInfo = TeamInfo(),
    val statistics: List<StatGroup> = emptyList()
)

data class StatGroup(
    val names: List<String> = emptyList(),   // hal. ["MIN", "FG", "3PT", "FT", "OREB", "DREB", "REB", "AST", "STL", "BLK", "TO", "PF", "+/-", "PTS"]
    val athletes: List<AthleteStat> = emptyList()
)

data class AthleteStat(
    val starter: Boolean = false,
    val athlete: AthleteInfo = AthleteInfo(),
    val stats: List<String> = emptyList()    // values na ka-align sa `names` list
)

data class AthleteInfo(
    val id: String = "",
    val displayName: String = "",
    val shortName: String = "",
    val jersey: String = "",
    val position: AthletePosition? = null
)

data class AthletePosition(
    val abbreviation: String = ""            // hal. "PG", "SF", "C"
)