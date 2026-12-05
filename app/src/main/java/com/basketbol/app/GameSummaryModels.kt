package com.basketbol.app

data class GameSummaryResponse(
    val boxscore: Boxscore? = null,
    val pickcenter: List<PickCenterItem> = emptyList(),
    val predictor: GamePredictor? = null,
    val leaders: List<SummaryTeamLeaders> = emptyList(),
    val injuries: List<TeamInjuryReport> = emptyList()
)

data class PickCenterItem(
    val provider: OddsProvider? = null,
    val details: String = "",
    val overUnder: Double? = null,
    val spread: Double? = null,
    val awayTeamOdds: TeamOdds? = null,
    val homeTeamOdds: TeamOdds? = null
)

data class OddsProvider(
    val name: String = ""
)

data class TeamOdds(
    val favorite: Boolean = false,
    val underdog: Boolean = false,
    val moneyLine: Int? = null,
    val teamId: String = ""
)

data class GamePredictor(
    val header: String = "",
    val homeTeam: PredictorTeam? = null,
    val awayTeam: PredictorTeam? = null
)

data class PredictorTeam(
    val id: String = "",
    val gameProjection: String = "",
    val teamChanceLoss: String = ""
)

data class SummaryTeamLeaders(
    val team: TeamInfo = TeamInfo(),
    val leaders: List<SummaryLeaderCategory> = emptyList()
)

data class SummaryLeaderCategory(
    val name: String = "",
    val displayName: String = "",
    val leaders: List<SummaryLeaderEntry> = emptyList()
)

data class SummaryLeaderEntry(
    val displayValue: String = "",
    val summary: String = "",
    val athlete: AthleteInfo? = null
)

data class TeamInjuryReport(
    val team: TeamInfo = TeamInfo(),
    val injuries: List<InjuryItem> = emptyList()
)

data class InjuryItem(
    val status: String = "",
    val athlete: AthleteInfo? = null,
    val details: InjuryDetails? = null
)

data class InjuryDetails(
    val type: String = "",
    val detail: String = "",
    val side: String = "",
    val returnDate: String = ""
)

data class UpcomingGamePreview(
    val pickcenter: List<PickCenterItem> = emptyList(),
    val predictor: GamePredictor? = null,
    val leaders: List<SummaryTeamLeaders> = emptyList(),
    val injuries: List<TeamInjuryReport> = emptyList(),
    val awayRoster: List<RosterAthlete> = emptyList(),
    val homeRoster: List<RosterAthlete> = emptyList()
)

internal fun partitionStartersAndBench(
    roster: List<RosterAthlete>,
    injuries: List<InjuryItem>,
    leaderIds: Set<String>
): Pair<List<RosterAthlete>, List<RosterAthlete>> {
    val outInjuries = injuries.filter { it.status.equals("Out", ignoreCase = true) }
    val outIds = outInjuries.mapNotNull { it.athlete?.id?.takeIf { id -> id.isNotBlank() } }.toSet()
    val outNames = outInjuries.mapNotNull {
        it.athlete?.displayName?.trim()?.lowercase()?.takeIf { n -> n.isNotEmpty() }
    }.toSet()

    val active = roster.filter { player ->
        player.id !in outIds && player.displayName.trim().lowercase() !in outNames
    }
    if (active.isEmpty()) return emptyList<RosterAthlete>() to emptyList()

    val starters = mutableListOf<RosterAthlete>()
    // 1. Prioritize active team leaders
    active.filter { it.id in leaderIds }.forEach { player ->
        if (starters.size < 5 && player !in starters) starters.add(player)
    }

    // 2. Balance positions (Guards, Forwards, Center)
    fun addByPos(targetCount: Int, predicate: (String) -> Boolean) {
        if (starters.size >= 5) return
        var current = starters.count { predicate(it.position?.abbreviation.orEmpty().uppercase()) }
        for (player in active) {
            if (starters.size >= 5 || current >= targetCount) break
            if (player !in starters && predicate(player.position?.abbreviation.orEmpty().uppercase())) {
                starters.add(player)
                current++
            }
        }
    }

    addByPos(2) { it.contains("G") }
    addByPos(2) { it.contains("F") }
    addByPos(1) { it == "C" }

    // 3. Fill any remaining starter spots up to 5
    for (player in active) {
        if (starters.size >= 5) break
        if (player !in starters) starters.add(player)
    }

    val starterIds = starters.map { it.id }.toSet()
    val bench = active.filter { it.id !in starterIds }
    return starters to bench
}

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
    val headshot: AthleteHeadshot? = null,
    val position: AthletePosition? = null
) {
    fun avatarUrl(): String {
        val explicit = headshot?.href.orEmpty().trim()
        if (explicit.isNotEmpty()) return explicit
        return if (id.isNotBlank()) {
            "https://a.espncdn.com/i/headshots/nba/players/full/$id.png"
        } else {
            ""
        }
    }
}

data class AthleteHeadshot(
    val href: String = ""
)

data class AthletePosition(
    val abbreviation: String = ""            // hal. "PG", "SF", "C"
)