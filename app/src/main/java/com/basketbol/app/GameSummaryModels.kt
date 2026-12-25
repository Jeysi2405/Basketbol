package com.basketbol.app

import java.util.TimeZone

data class GameSummaryResponse(
    val header: GameSummaryHeader? = null,
    val boxscore: Boxscore? = null,
    val plays: List<GamePlay> = emptyList(),
    val pickcenter: List<PickCenterItem> = emptyList(),
    val predictor: GamePredictor? = null,
    val leaders: List<SummaryTeamLeaders> = emptyList(),
    val injuries: List<TeamInjuryReport> = emptyList()
)

data class GameSummaryHeader(
    val id: String = "",
    val competitions: List<SummaryHeaderCompetition> = emptyList()
)

data class SummaryHeaderCompetition(
    val date: String = "",
    val competitors: List<SummaryHeaderCompetitor> = emptyList(),
    val status: GameStatus? = null
)

data class SummaryHeaderCompetitor(
    val id: String = "",
    val homeAway: String = "",
    val score: String = "",
    val winner: Boolean? = null,
    val team: TeamInfo = TeamInfo(),
    val linescores: List<SummaryLineScore> = emptyList()
)

data class SummaryLineScore(
    val displayValue: String = ""
)

data class TeamBoxscoreStats(
    val team: TeamInfo = TeamInfo(),
    val statistics: List<TeamBoxStatItem> = emptyList()
)

data class TeamBoxStatItem(
    val name: String = "",
    val label: String = "",
    val abbreviation: String = "",
    val displayValue: String = ""
)

data class GamePlay(
    val id: String = "",
    val text: String = "",
    val awayScore: Int = 0,
    val homeScore: Int = 0,
    val period: PlayPeriod? = null,
    val clock: PlayClock? = null,
    val scoringPlay: Boolean = false,
    val team: PlayTeamRef? = null
)

data class PlayPeriod(
    val number: Int = 0,
    val displayValue: String = ""
)

data class PlayClock(
    val displayValue: String = ""
)

data class PlayTeamRef(
    val id: String = ""
)

data class TeamQuarterScores(
    val awayPeriods: List<String> = emptyList(),
    val homePeriods: List<String> = emptyList()
) {
    val periodCount: Int get() = maxOf(awayPeriods.size, homePeriods.size)
    val isAvailable: Boolean get() = periodCount > 0
}

data class TeamStatComparisonRow(
    val label: String,
    val awayDisplay: String,
    val homeDisplay: String,
    val awayNumeric: Float,
    val homeNumeric: Float,
    val lowerIsBetter: Boolean = false
)

data class GameDetailExtras(
    val quarterScores: TeamQuarterScores = TeamQuarterScores(),
    val teamComparisons: List<TeamStatComparisonRow> = emptyList(),
    val plays: List<GamePlay> = emptyList(),
    val updatedAwayScore: String? = null,
    val updatedHomeScore: String? = null,
    val updatedStatus: GameStatus? = null
)

data class TeamScheduleSplit(
    val upcomingOrLive: List<NbaEvent> = emptyList(),
    val recentCompleted: List<NbaEvent> = emptyList()
)

internal fun extractQuarterScores(header: GameSummaryHeader?): TeamQuarterScores {
    val competitors = header?.competitions?.firstOrNull()?.competitors.orEmpty()
    val away = competitors.find { it.homeAway == "away" }
    val home = competitors.find { it.homeAway == "home" }
    val awayPeriods = away?.linescores?.map { it.displayValue.ifBlank { "-" } }.orEmpty()
    val homePeriods = home?.linescores?.map { it.displayValue.ifBlank { "-" } }.orEmpty()
    return TeamQuarterScores(awayPeriods = awayPeriods, homePeriods = homePeriods)
}

internal fun periodShortLabel(index: Int): String = when {
    index < 4 -> "Q${index + 1}"
    index == 4 -> "OT"
    else -> "${index - 3}OT"
}

internal fun buildTeamStatComparisons(
    teams: List<TeamBoxscoreStats>,
    awayTeamId: String,
    homeTeamId: String
): List<TeamStatComparisonRow> {
    if (teams.size < 2) return emptyList()
    val awayStats = (teams.find { it.team.id == awayTeamId && awayTeamId.isNotBlank() } ?: teams[0]).statistics
    val homeStats = (teams.find { it.team.id == homeTeamId && homeTeamId.isNotBlank() } ?: teams[1]).statistics
    if (awayStats.isEmpty() || homeStats.isEmpty()) return emptyList()

    val awayMap = awayStats.associateBy { it.name }
    val homeMap = homeStats.associateBy { it.name }

    fun parseNum(raw: String): Float =
        raw.trim().removeSuffix("%").toFloatOrNull() ?: 0f

    fun pctRow(label: String, pctKey: String, madeAttKey: String): TeamStatComparisonRow? {
        val aPct = awayMap[pctKey]?.displayValue?.trim().orEmpty()
        val hPct = homeMap[pctKey]?.displayValue?.trim().orEmpty()
        if (aPct.isEmpty() && hPct.isEmpty()) return null
        val aMadeAtt = awayMap[madeAttKey]?.displayValue?.trim().orEmpty()
        val hMadeAtt = homeMap[madeAttKey]?.displayValue?.trim().orEmpty()
        val aDisp = if (aMadeAtt.isNotEmpty() && aPct.isNotEmpty()) "$aMadeAtt ($aPct%)" else if (aPct.isNotEmpty()) "$aPct%" else "-"
        val hDisp = if (hMadeAtt.isNotEmpty() && hPct.isNotEmpty()) "$hMadeAtt ($hPct%)" else if (hPct.isNotEmpty()) "$hPct%" else "-"
        return TeamStatComparisonRow(
            label = label,
            awayDisplay = aDisp,
            homeDisplay = hDisp,
            awayNumeric = parseNum(aPct),
            homeNumeric = parseNum(hPct)
        )
    }

    fun simpleRow(
        label: String,
        vararg keys: String,
        lowerIsBetter: Boolean = false
    ): TeamStatComparisonRow? {
        val aVal = keys.firstNotNullOfOrNull { k -> awayMap[k]?.displayValue?.trim()?.takeIf { it.isNotEmpty() } }
        val hVal = keys.firstNotNullOfOrNull { k -> homeMap[k]?.displayValue?.trim()?.takeIf { it.isNotEmpty() } }
        if (aVal == null && hVal == null) return null
        return TeamStatComparisonRow(
            label = label,
            awayDisplay = aVal ?: "-",
            homeDisplay = hVal ?: "-",
            awayNumeric = parseNum(aVal.orEmpty()),
            homeNumeric = parseNum(hVal.orEmpty()),
            lowerIsBetter = lowerIsBetter
        )
    }

    return listOfNotNull(
        pctRow("FG%", "fieldGoalPct", "fieldGoalsMade-fieldGoalsAttempted"),
        pctRow("3P%", "threePointFieldGoalPct", "threePointFieldGoalsMade-threePointFieldGoalsAttempted"),
        pctRow("FT%", "freeThrowPct", "freeThrowsMade-freeThrowsAttempted"),
        simpleRow("Rebounds", "totalRebounds", "avgRebounds"),
        simpleRow("Assists", "assists", "avgAssists"),
        simpleRow("Turnovers", "totalTurnovers", "turnovers", "avgTotalTurnovers", lowerIsBetter = true),
        simpleRow("Steals", "steals", "avgSteals"),
        simpleRow("Blocks", "blocks", "avgBlocks"),
        simpleRow("Points in Paint", "pointsInPaint"),
        simpleRow("Fast Break Pts", "fastBreakPoints")
    )
}

internal fun partitionTeamSchedule(
    teamId: String,
    teamAbbr: String,
    events: List<NbaEvent>
): TeamScheduleSplit {
    if (teamId.isBlank() && teamAbbr.isBlank()) return TeamScheduleSplit()
    val matching = events.filter { event ->
        event.competitions.firstOrNull()?.competitors.orEmpty().any { comp ->
            (teamId.isNotBlank() && comp.team.id == teamId) ||
                (teamAbbr.isNotBlank() && comp.team.abbreviation.equals(teamAbbr, ignoreCase = true))
        }
    }
    val upcomingOrLive = matching
        .filter { it.status?.type?.state != "post" }
        .sortedWith(
            compareBy<NbaEvent>(
                { if (it.status?.type?.state == "in") 0 else 1 },
                { parseEspnIsoDateMillis(it.date) ?: Long.MAX_VALUE }
            )
        )
    val recentCompleted = matching
        .filter { it.status?.type?.state == "post" }
        .sortedByDescending { parseEspnIsoDateMillis(it.date) ?: Long.MIN_VALUE }
    return TeamScheduleSplit(
        upcomingOrLive = upcomingOrLive,
        recentCompleted = recentCompleted
    )
}

internal fun selectFeaturedWidgetEvent(
    events: List<NbaEvent>,
    favoriteTeamId: String,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = PH_TIME_ZONE
): NbaEvent? {
    if (events.isEmpty()) return null
    fun NbaEvent.hasFavorite(): Boolean =
        favoriteTeamId.isNotBlank() && competitions.firstOrNull()?.competitors.orEmpty()
            .any { it.team.id == favoriteTeamId }

    val todayKey = todayDayKey(nowMillis, timeZone)
    val live = events.filter { it.status?.type?.state == "in" }
    live.firstOrNull { it.hasFavorite() }?.let { return it }
    live.firstOrNull()?.let { return it }

    val upcoming = events
        .filter { it.status?.type?.state == "pre" }
        .sortedBy { parseEspnIsoDateMillis(it.date) ?: Long.MAX_VALUE }
    upcoming.firstOrNull { it.hasFavorite() }?.let { return it }
    upcoming.firstOrNull { formatDayKey(it.date, timeZone) == todayKey }?.let { return it }
    upcoming.firstOrNull()?.let { return it }

    val completed = events
        .filter { it.status?.type?.state == "post" }
        .sortedByDescending { parseEspnIsoDateMillis(it.date) ?: Long.MIN_VALUE }
    completed.firstOrNull { it.hasFavorite() }?.let { return it }
    return completed.firstOrNull() ?: events.firstOrNull()
}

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
    active.filter { it.id in leaderIds }.forEach { player ->
        if (starters.size < 5 && player !in starters) starters.add(player)
    }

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

    for (player in active) {
        if (starters.size >= 5) break
        if (player !in starters) starters.add(player)
    }

    val starterIds = starters.map { it.id }.toSet()
    val bench = active.filter { it.id !in starterIds }
    return starters to bench
}

data class Boxscore(
    val teams: List<TeamBoxscoreStats> = emptyList(),
    val players: List<TeamPlayerStats> = emptyList()
)

data class TeamPlayerStats(
    val team: TeamInfo = TeamInfo(),
    val statistics: List<StatGroup> = emptyList()
)

data class StatGroup(
    val names: List<String> = emptyList(),
    val athletes: List<AthleteStat> = emptyList()
)

data class AthleteStat(
    val starter: Boolean = false,
    val athlete: AthleteInfo = AthleteInfo(),
    val stats: List<String> = emptyList()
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
    val abbreviation: String = ""
)
