package com.basketbol.app

import com.basketbol.app.ui.components.computeNbaCupSeeds
import java.util.TimeZone

data class BracketTeamSlot(
    val id: String = "",
    val abbreviation: String = "TBD",
    val displayName: String = "TBD",
    val logo: String = "",
    val seed: Int? = null,
    val scoreOrWins: String? = null,
    val isWinner: Boolean = false,
    val isEliminated: Boolean = false
)

data class BracketMatchup(
    val top: BracketTeamSlot? = null,
    val bottom: BracketTeamSlot? = null,
    val statusText: String = "",
    val winner: BracketTeamSlot? = null,
    val isLive: Boolean = false,
    val isCompleted: Boolean = false
)

data class NbaCupBracketState(
    val westQf1: BracketMatchup,
    val westQf2: BracketMatchup,
    val eastQf1: BracketMatchup,
    val eastQf2: BracketMatchup,
    val westSemifinal: BracketMatchup,
    val eastSemifinal: BracketMatchup,
    val championship: BracketMatchup,
    val champion: BracketTeamSlot? = null
)

data class PlayInConferenceState(
    val game78: BracketMatchup,
    val game910: BracketMatchup,
    val game8thSeed: BracketMatchup
)

data class PlayoffConferenceState(
    val playIn: PlayInConferenceState,
    val r1_1v8: BracketMatchup,
    val r1_4v5: BracketMatchup,
    val r1_3v6: BracketMatchup,
    val r1_2v7: BracketMatchup,
    val semi1: BracketMatchup,
    val semi2: BracketMatchup,
    val confFinals: BracketMatchup
)

data class PlayoffBracketState(
    val west: PlayoffConferenceState,
    val east: PlayoffConferenceState,
    val finals: BracketMatchup,
    val champion: BracketTeamSlot? = null,
    val isProjected: Boolean = true
)

private fun StandingsEntry?.toBracketSlot(seed: Int): BracketTeamSlot? {
    if (this == null) return null
    val abbr = team.abbreviation.ifBlank { team.displayName.ifBlank { "TBD" } }
    return BracketTeamSlot(
        id = team.id,
        abbreviation = abbr,
        displayName = team.displayName.ifBlank { abbr },
        logo = team.logos.firstOrNull()?.href.orEmpty(),
        seed = seed
    )
}

private fun Competitor.toFallbackSlot(seed: Int? = null): BracketTeamSlot {
    val abbr = team.abbreviation.ifBlank { team.displayName.ifBlank { "TBD" } }
    return BracketTeamSlot(
        id = team.id,
        abbreviation = abbr,
        displayName = team.displayName.ifBlank { abbr },
        logo = team.logo,
        seed = seed
    )
}

private fun NbaEvent.noteHeadlines(): String =
    competitions.firstOrNull()?.notes.orEmpty().joinToString(" ") { it.headline }

private fun NbaEvent.matchesTeams(idA: String, idB: String): Boolean {
    if (idA.isBlank() || idB.isBlank()) return false
    val ids = competitions.firstOrNull()?.competitors?.map { it.team.id }?.toSet().orEmpty()
    return idA in ids && idB in ids
}

private fun NbaEvent.matchesAnyTeam(idA: String?, idB: String?): Boolean {
    val ids = competitions.firstOrNull()?.competitors?.map { it.team.id }?.filter { it.isNotBlank() }?.toSet().orEmpty()
    if (ids.isEmpty()) return false
    return (!idA.isNullOrBlank() && idA in ids) || (!idB.isNullOrBlank() && idB in ids)
}

private fun resolveSingleEliminationMatchup(
    slotA: BracketTeamSlot?,
    slotB: BracketTeamSlot?,
    events: List<NbaEvent>,
    defaultLabel: String,
    allowSingleTeamMatch: Boolean = false,
    timeZone: TimeZone = PH_TIME_ZONE
): BracketMatchup {
    val idA = slotA?.id.orEmpty()
    val idB = slotB?.id.orEmpty()

    val matchedEvent = events.firstOrNull { event ->
        event.matchesTeams(idA, idB)
    } ?: if (allowSingleTeamMatch && (idA.isNotBlank() || idB.isNotBlank())) {
        events.firstOrNull { event -> event.matchesAnyTeam(idA, idB) }
    } else {
        null
    }

    if (matchedEvent == null) {
        return BracketMatchup(
            top = slotA?.copy(scoreOrWins = null, isWinner = false, isEliminated = false),
            bottom = slotB?.copy(scoreOrWins = null, isWinner = false, isEliminated = false),
            statusText = defaultLabel
        )
    }

    val comp = matchedEvent.competitions.firstOrNull()
    val competitors = comp?.competitors.orEmpty()
    val state = matchedEvent.status?.type?.state.orEmpty()
    val isLive = state == "in"
    val isPost = state == "post"
    val hasScores = isLive || isPost

    val compA = competitors.find { it.team.id == idA && idA.isNotBlank() }
    val compB = competitors.find { it.team.id == idB && idB.isNotBlank() }
    val orderedCompetitors = when {
        compA != null && compB != null -> compA to compB
        compA != null -> compA to competitors.firstOrNull { it != compA }
        compB != null -> competitors.firstOrNull { it != compB } to compB
        else -> competitors.find { it.homeAway == "home" } to competitors.find { it.homeAway == "away" }
    }

    val resolvedTopBase = slotA ?: orderedCompetitors.first?.toFallbackSlot()
    val resolvedBottomBase = slotB ?: orderedCompetitors.second?.toFallbackSlot()

    val topComp = orderedCompetitors.first
    val bottomComp = orderedCompetitors.second

    val topScoreInt = topComp?.score?.toIntOrNull()
    val bottomScoreInt = bottomComp?.score?.toIntOrNull()

    val topWon = isPost && (
        topComp?.winner == true ||
            (topScoreInt != null && bottomScoreInt != null && topScoreInt > bottomScoreInt)
        )
    val bottomWon = isPost && !topWon && (
        bottomComp?.winner == true ||
            (topScoreInt != null && bottomScoreInt != null && bottomScoreInt > topScoreInt)
        )

    val topSlot = resolvedTopBase?.copy(
        logo = resolvedTopBase.logo.ifBlank { topComp?.team?.logo.orEmpty() },
        scoreOrWins = if (hasScores) topComp?.score else null,
        isWinner = topWon,
        isEliminated = bottomWon
    )
    val bottomSlot = resolvedBottomBase?.copy(
        logo = resolvedBottomBase.logo.ifBlank { bottomComp?.team?.logo.orEmpty() },
        scoreOrWins = if (hasScores) bottomComp?.score else null,
        isWinner = bottomWon,
        isEliminated = topWon
    )

    val winner = when {
        topWon -> topSlot?.copy(scoreOrWins = null, isWinner = false, isEliminated = false)
        bottomWon -> bottomSlot?.copy(scoreOrWins = null, isWinner = false, isEliminated = false)
        else -> null
    }

    val statusText = when {
        isLive -> matchedEvent.status?.type?.shortDetail?.ifBlank { "LIVE" } ?: "LIVE"
        isPost -> "FINAL"
        else -> formatScheduleTime(matchedEvent.date, timeZone).ifBlank {
            matchedEvent.status?.type?.shortDetail?.ifBlank { defaultLabel } ?: defaultLabel
        }
    }

    return BracketMatchup(
        top = topSlot,
        bottom = bottomSlot,
        statusText = statusText,
        winner = winner,
        isLive = isLive,
        isCompleted = isPost && winner != null
    )
}

fun resolveNbaCupBracket(
    cupConferences: List<ConferenceStandings>,
    events: List<NbaEvent>,
    timeZone: TimeZone = PH_TIME_ZONE
): NbaCupBracketState {
    val westConf = cupConferences.find { it.name.contains("West", ignoreCase = true) }
        ?: cupConferences.getOrNull(1)
    val eastConf = cupConferences.find { it.name.contains("East", ignoreCase = true) }
        ?: cupConferences.getOrNull(0)

    val westSeeds = computeNbaCupSeeds(westConf)
    val eastSeeds = computeNbaCupSeeds(eastConf)

    val cupEvents = events.filter { event ->
        val comp = event.competitions.firstOrNull()
        val notes = event.noteHeadlines()
        notes.contains("NBA Cup", ignoreCase = true) ||
            comp?.type?.abbreviation.equals("CC", ignoreCase = true)
    }

    val qfEvents = cupEvents.filter { it.noteHeadlines().contains("Quarterfinal", ignoreCase = true) }
    val sfEvents = cupEvents.filter { it.noteHeadlines().contains("Semifinal", ignoreCase = true) }
    val champEvents = cupEvents.filter { event ->
        val notes = event.noteHeadlines()
        val compType = event.competitions.firstOrNull()?.type?.abbreviation.orEmpty()
        notes.contains("Championship", ignoreCase = true) || compType.equals("CC", ignoreCase = true)
    }

    val west1 = westSeeds.getOrNull(0).toBracketSlot(1)
    val west2 = westSeeds.getOrNull(1).toBracketSlot(2)
    val west3 = westSeeds.getOrNull(2).toBracketSlot(3)
    val west4 = westSeeds.getOrNull(3).toBracketSlot(4)

    val east1 = eastSeeds.getOrNull(0).toBracketSlot(1)
    val east2 = eastSeeds.getOrNull(1).toBracketSlot(2)
    val east3 = eastSeeds.getOrNull(2).toBracketSlot(3)
    val east4 = eastSeeds.getOrNull(3).toBracketSlot(4)

    val westQf1 = resolveSingleEliminationMatchup(west1, west4, qfEvents, "QF 1", timeZone = timeZone)
    val westQf2 = resolveSingleEliminationMatchup(west2, west3, qfEvents, "QF 2", timeZone = timeZone)
    val eastQf1 = resolveSingleEliminationMatchup(east1, east4, qfEvents, "QF 1", timeZone = timeZone)
    val eastQf2 = resolveSingleEliminationMatchup(east2, east3, qfEvents, "QF 2", timeZone = timeZone)

    val westSemifinal = resolveSingleEliminationMatchup(
        slotA = westQf1.winner,
        slotB = westQf2.winner,
        events = sfEvents,
        defaultLabel = "QF 1 vs QF 2",
        allowSingleTeamMatch = true,
        timeZone = timeZone
    )
    val eastSemifinal = resolveSingleEliminationMatchup(
        slotA = eastQf1.winner,
        slotB = eastQf2.winner,
        events = sfEvents,
        defaultLabel = "QF 1 vs QF 2",
        allowSingleTeamMatch = true,
        timeZone = timeZone
    )

    val championship = resolveSingleEliminationMatchup(
        slotA = westSemifinal.winner,
        slotB = eastSemifinal.winner,
        events = champEvents,
        defaultLabel = "WEST vs EAST",
        allowSingleTeamMatch = true,
        timeZone = timeZone
    )

    return NbaCupBracketState(
        westQf1 = westQf1,
        westQf2 = westQf2,
        eastQf1 = eastQf1,
        eastQf2 = eastQf2,
        westSemifinal = westSemifinal,
        eastSemifinal = eastSemifinal,
        championship = championship,
        champion = championship.winner
    )
}

private fun resolvePlayoffSeriesMatchup(
    slotA: BracketTeamSlot?,
    slotB: BracketTeamSlot?,
    events: List<NbaEvent>,
    defaultLabel: String,
    allowSingleTeamMatch: Boolean = false
): BracketMatchup {
    val idA = slotA?.id.orEmpty()
    val idB = slotB?.id.orEmpty()

    val matchingEvents = events.filter { event ->
        event.matchesTeams(idA, idB)
    }.ifEmpty {
        if (allowSingleTeamMatch && (idA.isNotBlank() || idB.isNotBlank())) {
            events.filter { event -> event.matchesAnyTeam(idA, idB) }
        } else {
            emptyList()
        }
    }

    if (matchingEvents.isEmpty()) {
        return BracketMatchup(
            top = slotA?.copy(scoreOrWins = null, isWinner = false, isEliminated = false),
            bottom = slotB?.copy(scoreOrWins = null, isWinner = false, isEliminated = false),
            statusText = defaultLabel
        )
    }

    val sortedEvents = matchingEvents.sortedBy { parseEspnIsoDateMillis(it.date) ?: Long.MAX_VALUE }
    val latestEvent = sortedEvents.last()
    val latestComp = latestEvent.competitions.firstOrNull()
    val series = latestComp?.series

    val firstCompA = latestComp?.competitors?.find { it.team.id == idA && idA.isNotBlank() }
    val firstCompB = latestComp?.competitors?.find { it.team.id == idB && idB.isNotBlank() }
    val resolvedTopBase = slotA ?: latestComp?.competitors?.firstOrNull { it != firstCompB }?.toFallbackSlot()
    val resolvedBottomBase = slotB ?: latestComp?.competitors?.firstOrNull { it != firstCompA }?.toFallbackSlot()

    val topId = resolvedTopBase?.id.orEmpty()
    val bottomId = resolvedBottomBase?.id.orEmpty()

    var winsTop = series?.competitors?.find { it.id == topId && topId.isNotBlank() }?.wins
    var winsBottom = series?.competitors?.find { it.id == bottomId && bottomId.isNotBlank() }?.wins

    if (winsTop == null || winsBottom == null) {
        var computedTop = 0
        var computedBottom = 0
        sortedEvents.forEach { ev ->
            if (ev.status?.type?.state == "post") {
                val comps = ev.competitions.firstOrNull()?.competitors.orEmpty()
                val cTop = comps.find { it.team.id == topId }
                val cBot = comps.find { it.team.id == bottomId }
                val sTop = cTop?.score?.toIntOrNull()
                val sBot = cBot?.score?.toIntOrNull()
                when {
                    cTop?.winner == true || (sTop != null && sBot != null && sTop > sBot) -> computedTop++
                    cBot?.winner == true || (sTop != null && sBot != null && sBot > sTop) -> computedBottom++
                }
            }
        }
        winsTop = winsTop ?: computedTop
        winsBottom = winsBottom ?: computedBottom
    }

    val isLive = sortedEvents.any { it.status?.type?.state == "in" }
    val isCompleted = (series?.completed == true) || winsTop >= 4 || winsBottom >= 4
    val topWon = isCompleted && winsTop > winsBottom
    val bottomWon = isCompleted && winsBottom > winsTop

    val topSlot = resolvedTopBase?.copy(
        scoreOrWins = winsTop.toString(),
        isWinner = topWon,
        isEliminated = bottomWon
    )
    val bottomSlot = resolvedBottomBase?.copy(
        scoreOrWins = winsBottom.toString(),
        isWinner = bottomWon,
        isEliminated = topWon
    )

    val winner = when {
        topWon -> topSlot?.copy(scoreOrWins = null, isWinner = false, isEliminated = false)
        bottomWon -> bottomSlot?.copy(scoreOrWins = null, isWinner = false, isEliminated = false)
        else -> null
    }

    val statusText = when {
        isLive -> "LIVE $winsTop-$winsBottom"
        !series?.summary.isNullOrBlank() -> series?.summary.orEmpty()
        isCompleted -> "${maxOf(winsTop, winsBottom)}-${minOf(winsTop, winsBottom)}"
        else -> "$winsTop-$winsBottom"
    }

    return BracketMatchup(
        top = topSlot,
        bottom = bottomSlot,
        statusText = statusText,
        winner = winner,
        isLive = isLive,
        isCompleted = isCompleted && winner != null
    )
}

private fun resolvePlayoffConference(
    conf: ConferenceStandings?,
    confLabel: String,
    playInEvents: List<NbaEvent>,
    round1Events: List<NbaEvent>,
    semiEvents: List<NbaEvent>,
    confFinalsEvents: List<NbaEvent>,
    timeZone: TimeZone = PH_TIME_ZONE
): PlayoffConferenceState {
    val seeds = sortStandingsEntries(conf?.standings?.entries.orEmpty()).take(10)
    fun seedSlot(index: Int) = seeds.getOrNull(index).toBracketSlot(index + 1)

    val s1 = seedSlot(0)
    val s2 = seedSlot(1)
    val s3 = seedSlot(2)
    val s4 = seedSlot(3)
    val s5 = seedSlot(4)
    val s6 = seedSlot(5)
    val s7 = seedSlot(6)
    val s8 = seedSlot(7)
    val s9 = seedSlot(8)
    val s10 = seedSlot(9)

    val game78 = resolveSingleEliminationMatchup(s7, s8, playInEvents, "7 vs 8", timeZone = timeZone)
    val game910 = resolveSingleEliminationMatchup(s9, s10, playInEvents, "9 vs 10", timeZone = timeZone)

    val game78Loser = when {
        !game78.isCompleted -> null
        game78.winner?.id == s7?.id -> s8?.copy(scoreOrWins = null, isWinner = false, isEliminated = false)
        else -> s7?.copy(scoreOrWins = null, isWinner = false, isEliminated = false)
    }
    val game8thSeed = resolveSingleEliminationMatchup(
        slotA = game78Loser,
        slotB = game910.winner,
        events = playInEvents,
        defaultLabel = "8th Seed",
        allowSingleTeamMatch = game78Loser != null || game910.winner != null,
        timeZone = timeZone
    )

    val effectiveSeed7 = game78.winner ?: s7
    val effectiveSeed8 = game8thSeed.winner ?: if (playInEvents.isEmpty()) s8 else null

    val r1_1v8 = resolvePlayoffSeriesMatchup(s1, effectiveSeed8, round1Events, "1 vs 8")
    val r1_4v5 = resolvePlayoffSeriesMatchup(s4, s5, round1Events, "4 vs 5")
    val r1_3v6 = resolvePlayoffSeriesMatchup(s3, s6, round1Events, "3 vs 6")
    val r1_2v7 = resolvePlayoffSeriesMatchup(s2, effectiveSeed7, round1Events, "2 vs 7")

    val semi1 = resolvePlayoffSeriesMatchup(
        slotA = r1_1v8.winner,
        slotB = r1_4v5.winner,
        events = semiEvents,
        defaultLabel = "1/8 vs 4/5",
        allowSingleTeamMatch = true
    )
    val semi2 = resolvePlayoffSeriesMatchup(
        slotA = r1_3v6.winner,
        slotB = r1_2v7.winner,
        events = semiEvents,
        defaultLabel = "3/6 vs 2/7",
        allowSingleTeamMatch = true
    )

    val confFinals = resolvePlayoffSeriesMatchup(
        slotA = semi1.winner,
        slotB = semi2.winner,
        events = confFinalsEvents,
        defaultLabel = "$confLabel FINALS",
        allowSingleTeamMatch = true
    )

    return PlayoffConferenceState(
        playIn = PlayInConferenceState(
            game78 = game78,
            game910 = game910,
            game8thSeed = game8thSeed
        ),
        r1_1v8 = r1_1v8,
        r1_4v5 = r1_4v5,
        r1_3v6 = r1_3v6,
        r1_2v7 = r1_2v7,
        semi1 = semi1,
        semi2 = semi2,
        confFinals = confFinals
    )
}

fun resolvePlayoffBracket(
    conferences: List<ConferenceStandings>,
    events: List<NbaEvent>,
    timeZone: TimeZone = PH_TIME_ZONE
): PlayoffBracketState {
    val eastConf = conferences.find { it.name.contains("East", ignoreCase = true) }
        ?: conferences.getOrNull(0)
    val westConf = conferences.find { it.name.contains("West", ignoreCase = true) }
        ?: conferences.getOrNull(1)

    val postseasonEvents = events.filter { event ->
        val notes = event.noteHeadlines()
        event.season?.type == 3 ||
            notes.contains("Play-In", ignoreCase = true) ||
            notes.contains("1st Round", ignoreCase = true) ||
            notes.contains("First Round", ignoreCase = true) ||
            notes.contains("Semifinals", ignoreCase = true) && !notes.contains("NBA Cup", ignoreCase = true) ||
            notes.contains("Finals", ignoreCase = true)
    }

    val playInEvents = postseasonEvents.filter { it.noteHeadlines().contains("Play-In", ignoreCase = true) }
    val round1Events = postseasonEvents.filter {
        val n = it.noteHeadlines()
        n.contains("1st Round", ignoreCase = true) || n.contains("First Round", ignoreCase = true)
    }
    val semiEvents = postseasonEvents.filter {
        val n = it.noteHeadlines()
        n.contains("Semifinals", ignoreCase = true) && !n.contains("NBA Cup", ignoreCase = true)
    }
    val confFinalsEvents = postseasonEvents.filter {
        val n = it.noteHeadlines()
        (n.contains("East", ignoreCase = true) || n.contains("West", ignoreCase = true)) &&
            n.contains("Finals", ignoreCase = true)
    }
    val nbaFinalsEvents = postseasonEvents.filter {
        it.noteHeadlines().contains("NBA Finals", ignoreCase = true)
    }

    val westState = resolvePlayoffConference(
        conf = westConf,
        confLabel = "WEST",
        playInEvents = playInEvents,
        round1Events = round1Events,
        semiEvents = semiEvents,
        confFinalsEvents = confFinalsEvents,
        timeZone = timeZone
    )
    val eastState = resolvePlayoffConference(
        conf = eastConf,
        confLabel = "EAST",
        playInEvents = playInEvents,
        round1Events = round1Events,
        semiEvents = semiEvents,
        confFinalsEvents = confFinalsEvents,
        timeZone = timeZone
    )

    val finals = resolvePlayoffSeriesMatchup(
        slotA = westState.confFinals.winner,
        slotB = eastState.confFinals.winner,
        events = nbaFinalsEvents,
        defaultLabel = "WEST vs EAST",
        allowSingleTeamMatch = true
    )

    return PlayoffBracketState(
        west = westState,
        east = eastState,
        finals = finals,
        champion = finals.winner,
        isProjected = postseasonEvents.isEmpty()
    )
}
