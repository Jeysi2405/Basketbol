package com.basketbol.app

import com.google.gson.annotations.SerializedName

data class CoreAthleteDetail(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("jersey") val jersey: String = "",
    @SerializedName("displayHeight") val displayHeight: String = "",
    @SerializedName("displayWeight") val displayWeight: String = "",
    @SerializedName("age") val age: Int? = null,
    @SerializedName("debutYear") val debutYear: Int? = null,
    @SerializedName("headshot") val headshot: RosterHeadshot? = null,
    @SerializedName("birthPlace") val birthPlace: RosterBirthPlace? = null,
    @SerializedName("draft") val draft: CoreAthleteDraft? = null,
    @SerializedName("contract") val contract: CoreAthleteContract? = null
)

data class CoreAthleteDraft(
    @SerializedName("displayText") val displayText: String = ""
)

data class CoreAthleteContract(
    @SerializedName("salary") val salary: Long? = null,
    @SerializedName("yearsRemaining") val yearsRemaining: Int? = null
)

// --- ESPN Common v3 Athlete API Response Models ---

data class AthleteBioResponse(
    @SerializedName("athlete") val athlete: AthleteBioDetail? = null
)

data class AthleteBioDetail(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("fullName") val fullName: String = "",
    @SerializedName("jersey") val jersey: String = "",
    @SerializedName("displayJersey") val displayJersey: String = "",
    @SerializedName("displayHeight") val displayHeight: String = "",
    @SerializedName("displayWeight") val displayWeight: String = "",
    @SerializedName("age") val age: Int? = null,
    @SerializedName("displayDOB") val displayDob: String = "",
    @SerializedName("displayBirthPlace") val displayBirthPlace: String = "",
    @SerializedName("displayExperience") val displayExperience: String = "",
    @SerializedName("displayDraft") val displayDraft: String = "",
    @SerializedName("debutYear") val debutYear: Int? = null,
    @SerializedName("active") val active: Boolean = true,
    @SerializedName("headshot") val headshot: RosterHeadshot? = null,
    @SerializedName("position") val position: RosterPosition? = null,
    @SerializedName("college") val college: RosterCollege? = null,
    @SerializedName("status") val status: RosterStatus? = null,
    @SerializedName("team") val team: AthleteBioTeam? = null,
    @SerializedName("injuries") val injuries: List<AthleteBioInjury> = emptyList(),
    @SerializedName("statsSummary") val statsSummary: AthleteStatsSummary? = null
)

data class AthleteBioTeam(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("logos") val logos: List<TeamLogo> = emptyList()
)

data class AthleteBioInjury(
    @SerializedName("status") val status: String = "",
    @SerializedName("shortComment") val shortComment: String = "",
    @SerializedName("longComment") val longComment: String = "",
    @SerializedName("date") val date: String = ""
)

data class AthleteStatsSummary(
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("statistics") val statistics: List<AthleteSummaryStat> = emptyList()
)

data class AthleteSummaryStat(
    @SerializedName("name") val name: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("shortDisplayName") val shortDisplayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("displayValue") val displayValue: String = "",
    @SerializedName("rank") val rank: Int? = null,
    @SerializedName("rankDisplayValue") val rankDisplayValue: String = ""
)

// --- Overview (Season vs Career + Awards + Recent GameLog) ---

data class AthleteOverviewResponse(
    @SerializedName("statistics") val statistics: AthleteOverviewStats? = null,
    @SerializedName("awards") val awards: List<AthleteAwardRaw> = emptyList()
)

data class AthleteOverviewStats(
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("labels") val labels: List<String> = emptyList(),
    @SerializedName("names") val names: List<String> = emptyList(),
    @SerializedName("splits") val splits: List<AthleteOverviewSplit> = emptyList()
)

data class AthleteOverviewSplit(
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("stats") val stats: List<String> = emptyList()
)

data class AthleteAwardRaw(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("displayCount") val displayCount: String = "",
    @SerializedName("seasons") val seasons: List<String> = emptyList()
)

// --- Career Stats (/stats and /stats?seasontype=3) ---

data class AthleteCareerStatsResponse(
    @SerializedName("categories") val categories: List<AthleteCareerCategory> = emptyList(),
    @SerializedName("teams") val teams: Map<String, AthleteCareerTeamMeta> = emptyMap()
)

data class AthleteCareerTeamMeta(
    @SerializedName("id") val id: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("slug") val slug: String = ""
)

data class AthleteCareerCategory(
    @SerializedName("name") val name: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("labels") val labels: List<String> = emptyList(),
    @SerializedName("names") val names: List<String> = emptyList(),
    @SerializedName("statistics") val statistics: List<AthleteCareerSeasonRow> = emptyList(),
    @SerializedName("totals") val totals: List<String> = emptyList()
)

data class AthleteCareerSeasonRow(
    @SerializedName("season") val season: AthleteCareerSeason? = null,
    @SerializedName("teamId") val teamId: String = "",
    @SerializedName("teamSlug") val teamSlug: String = "",
    @SerializedName("stats") val stats: List<String> = emptyList()
)

data class AthleteCareerSeason(
    @SerializedName("year") val year: Int = 0,
    @SerializedName("displayName") val displayName: String = ""
)

// --- Full Season Game Log (/gamelog) ---

data class AthleteGameLogResponse(
    @SerializedName("labels") val labels: List<String> = emptyList(),
    @SerializedName("names") val names: List<String> = emptyList(),
    @SerializedName("events") val events: Map<String, AthleteGameLogEventMeta> = emptyMap(),
    @SerializedName("seasonTypes") val seasonTypes: List<AthleteGameLogSeasonType> = emptyList()
)

data class AthleteGameLogSeasonType(
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("categories") val categories: List<AthleteGameLogCategory> = emptyList()
)

data class AthleteGameLogCategory(
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("events") val events: List<AthleteGameLogEventStats> = emptyList()
)

data class AthleteGameLogEventStats(
    @SerializedName("eventId") val eventId: String = "",
    @SerializedName("stats") val stats: List<String> = emptyList()
)

data class AthleteGameLogEventMeta(
    @SerializedName("id") val id: String = "",
    @SerializedName("atVs") val atVs: String = "",
    @SerializedName("gameDate") val gameDate: String = "",
    @SerializedName("score") val score: String = "",
    @SerializedName("gameResult") val gameResult: String = "",
    @SerializedName("opponent") val opponent: AthleteGameLogOpponent? = null
)

data class AthleteGameLogOpponent(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("logo") val logo: String = ""
)

// --- UI Domain Models ---

data class PlayerProfileTarget(
    val id: String,
    val displayName: String,
    val jersey: String = "",
    val position: String = "",
    val headshotUrl: String = "",
    val teamId: String = "",
    val teamName: String = "",
    val teamAbbr: String = "",
    val teamLogo: String = "",
    val salaryDisplay: String = "",
    val contractYears: Int? = null,
    val careerEarningsDisplay: String = ""
)

data class PlayerHeadlineStat(
    val label: String,
    val value: String,
    val rank: String = ""
)

data class PlayerSplitComparisonRow(
    val label: String,
    val seasonValue: String,
    val careerValue: String,
    val isPercent: Boolean = false
)

data class PlayerCareerTableRow(
    val seasonLabel: String,
    val teamAbbr: String,
    val stats: List<String>
)

data class PlayerCareerTable(
    val labels: List<String> = emptyList(),
    val rows: List<PlayerCareerTableRow> = emptyList(),
    val totals: List<String> = emptyList()
) {
    val isEmpty: Boolean get() = rows.isEmpty() && totals.isEmpty()
}

data class PlayerGameLogEntry(
    val eventId: String,
    val gameDate: String,
    val atVs: String,
    val opponentAbbr: String,
    val opponentName: String,
    val opponentLogo: String,
    val score: String,
    val result: String,
    val min: String,
    val pts: String,
    val reb: String,
    val ast: String,
    val fg: String,
    val fgPct: String,
    val threePt: String,
    val threePct: String,
    val ft: String,
    val ftPct: String,
    val stl: String,
    val blk: String,
    val tov: String
)

data class PlayerAwardItem(
    val name: String,
    val displayCount: String,
    val seasonsText: String
)

data class PlayerProfileDetails(
    val id: String = "",
    val displayName: String = "",
    val jersey: String = "",
    val positionDisplay: String = "",
    val positionAbbr: String = "",
    val headshotUrl: String = "",
    val teamId: String = "",
    val teamName: String = "",
    val teamAbbr: String = "",
    val teamLogo: String = "",
    val height: String = "",
    val weight: String = "",
    val age: Int? = null,
    val dob: String = "",
    val birthPlace: String = "",
    val college: String = "",
    val experience: String = "",
    val draft: String = "",
    val debutYear: Int? = null,
    val salaryDisplay: String = "",
    val contractYears: Int? = null,
    val careerEarningsDisplay: String = "",
    val status: String = "Active",
    val injuryStatus: String = "",
    val injuryComment: String = "",
    val seasonLabel: String = "",
    val headlineStats: List<PlayerHeadlineStat> = emptyList(),
    val seasonVsCareer: List<PlayerSplitComparisonRow> = emptyList(),
    val careerMilestones: List<Pair<String, String>> = emptyList(),
    val regularAverages: PlayerCareerTable = PlayerCareerTable(),
    val regularTotals: PlayerCareerTable = PlayerCareerTable(),
    val regularMisc: PlayerCareerTable = PlayerCareerTable(),
    val playoffAverages: PlayerCareerTable = PlayerCareerTable(),
    val playoffTotals: PlayerCareerTable = PlayerCareerTable(),
    val playoffMisc: PlayerCareerTable = PlayerCareerTable(),
    val gameLogs: List<PlayerGameLogEntry> = emptyList(),
    val awards: List<PlayerAwardItem> = emptyList()
)

fun buildPlayerProfileDetails(
    target: PlayerProfileTarget,
    bio: AthleteBioDetail?,
    overview: AthleteOverviewResponse?,
    regularStats: AthleteCareerStatsResponse?,
    playoffStats: AthleteCareerStatsResponse?,
    gameLog: AthleteGameLogResponse?,
    coreAthlete: CoreAthleteDetail? = null
): PlayerProfileDetails {
    val resolvedId = bio?.id?.ifBlank { coreAthlete?.id?.ifBlank { target.id } ?: target.id }
        ?: coreAthlete?.id?.ifBlank { target.id }
        ?: target.id
    val directHeadshot = bio?.headshot?.href?.ifBlank { null }
        ?: coreAthlete?.headshot?.href?.ifBlank { null }
        ?: target.headshotUrl.ifBlank { null }
    val resolvedHeadshot = resolvePlayerAvatarUrl(resolvedId, directHeadshot)

    val resolvedTeamId = bio?.team?.id?.ifBlank { target.teamId } ?: target.teamId
    val resolvedTeamName = bio?.team?.displayName?.ifBlank { target.teamName } ?: target.teamName
    val resolvedTeamAbbr = bio?.team?.abbreviation?.ifBlank { target.teamAbbr } ?: target.teamAbbr
    val resolvedTeamLogo = bio?.team?.logos?.firstOrNull()?.href?.ifBlank { null } ?: target.teamLogo

    val headlines = bio?.statsSummary?.statistics.orEmpty().map { s ->
        PlayerHeadlineStat(
            label = s.shortDisplayName.ifBlank { s.abbreviation.ifBlank { s.displayName } },
            value = s.displayValue.ifBlank { "-" },
            rank = s.rankDisplayValue
        )
    }

    val overviewStats = overview?.statistics
    val seasonSplit = overviewStats?.splits?.firstOrNull {
        it.displayName.contains("Regular", ignoreCase = true) ||
            it.displayName.contains("202", ignoreCase = true)
    } ?: overviewStats?.splits?.firstOrNull()
    val careerSplit = overviewStats?.splits?.firstOrNull {
        it.displayName.contains("Career", ignoreCase = true)
    } ?: overviewStats?.splits?.getOrNull(1)

    val overviewLabels = overviewStats?.labels.orEmpty()
    val desiredOrder = listOf("PTS", "REB", "AST", "STL", "BLK", "FG%", "3P%", "FT%", "MIN", "TO", "GP")
    val pctSet = setOf("FG%", "3P%", "FT%")
    val seasonVsCareer = desiredOrder.mapNotNull { lbl ->
        val idx = overviewLabels.indexOf(lbl)
        if (idx == -1) return@mapNotNull null
        val sVal = seasonSplit?.stats?.getOrNull(idx).orEmpty().ifBlank { "-" }
        val cVal = careerSplit?.stats?.getOrNull(idx).orEmpty().ifBlank { "-" }
        PlayerSplitComparisonRow(
            label = lbl,
            seasonValue = sVal,
            careerValue = cVal,
            isPercent = lbl in pctSet
        )
    }

    fun parseCareerTable(resp: AthleteCareerStatsResponse?, categoryName: String): PlayerCareerTable {
        val cat = resp?.categories?.find { it.name.equals(categoryName, ignoreCase = true) }
            ?: return PlayerCareerTable()
        val teamsMap = resp.teams
        val rows = cat.statistics.reversed().map { row ->
            val teamAbbr = teamsMap[row.teamId]?.abbreviation?.ifBlank { null }
                ?: row.teamSlug.split("-").lastOrNull()?.take(3)?.uppercase().orEmpty()
            PlayerCareerTableRow(
                seasonLabel = row.season?.displayName.orEmpty().ifBlank { row.season?.year?.toString().orEmpty() },
                teamAbbr = teamAbbr,
                stats = row.stats
            )
        }
        return PlayerCareerTable(
            labels = cat.labels,
            rows = rows,
            totals = cat.totals
        )
    }

    val regAvg = parseCareerTable(regularStats, "averages")
    val regTot = parseCareerTable(regularStats, "totals")
    val regMisc = parseCareerTable(regularStats, "miscellaneous")
    val poAvg = parseCareerTable(playoffStats, "averages")
    val poTot = parseCareerTable(playoffStats, "totals")
    val poMisc = parseCareerTable(playoffStats, "miscellaneous")

    fun tableTotal(table: PlayerCareerTable, label: String): String {
        val idx = table.labels.indexOf(label)
        return if (idx != -1) table.totals.getOrNull(idx).orEmpty() else ""
    }

    val milestones = buildList {
        tableTotal(regTot, "PTS").takeIf { it.isNotBlank() }?.let { add("Career PTS" to formatCommaNumber(it)) }
        tableTotal(regTot, "REB").takeIf { it.isNotBlank() }?.let { add("Career REB" to formatCommaNumber(it)) }
        tableTotal(regTot, "AST").takeIf { it.isNotBlank() }?.let { add("Career AST" to formatCommaNumber(it)) }
        tableTotal(regAvg, "GP").takeIf { it.isNotBlank() }?.let { add("Games" to formatCommaNumber(it)) }
        tableTotal(regTot, "STL").takeIf { it.isNotBlank() }?.let { add("Steals" to formatCommaNumber(it)) }
        tableTotal(regTot, "BLK").takeIf { it.isNotBlank() }?.let { add("Blocks" to formatCommaNumber(it)) }
        tableTotal(regMisc, "DD2").takeIf { it.isNotBlank() }?.let { add("Double-Doubles" to formatCommaNumber(it)) }
        tableTotal(regMisc, "TD3").takeIf { it.isNotBlank() }?.let { add("Triple-Doubles" to formatCommaNumber(it)) }
    }

    val parsedLogs = buildList {
        if (gameLog != null) {
            val labels = gameLog.labels
            fun statAt(stats: List<String>, key: String): String {
                val i = labels.indexOf(key)
                return if (i != -1 && i < stats.size) stats[i] else "-"
            }
            val regType = gameLog.seasonTypes.firstOrNull {
                it.displayName.contains("Regular", ignoreCase = true)
            } ?: gameLog.seasonTypes.firstOrNull()
            val allEventStats = regType?.categories?.flatMap { it.events }.orEmpty()
            allEventStats.forEach { ev ->
                val meta = gameLog.events[ev.eventId]
                add(
                    PlayerGameLogEntry(
                        eventId = ev.eventId,
                        gameDate = meta?.gameDate.orEmpty(),
                        atVs = meta?.atVs.orEmpty().ifBlank { "vs" },
                        opponentAbbr = meta?.opponent?.abbreviation.orEmpty(),
                        opponentName = meta?.opponent?.displayName.orEmpty(),
                        opponentLogo = meta?.opponent?.logo.orEmpty(),
                        score = meta?.score.orEmpty(),
                        result = meta?.gameResult.orEmpty(),
                        min = statAt(ev.stats, "MIN"),
                        pts = statAt(ev.stats, "PTS"),
                        reb = statAt(ev.stats, "REB"),
                        ast = statAt(ev.stats, "AST"),
                        fg = statAt(ev.stats, "FG"),
                        fgPct = statAt(ev.stats, "FG%"),
                        threePt = statAt(ev.stats, "3PT"),
                        threePct = statAt(ev.stats, "3P%"),
                        ft = statAt(ev.stats, "FT"),
                        ftPct = statAt(ev.stats, "FT%"),
                        stl = statAt(ev.stats, "STL"),
                        blk = statAt(ev.stats, "BLK"),
                        tov = statAt(ev.stats, "TO")
                    )
                )
            }
        }
    }

    val awards = overview?.awards.orEmpty()
        .filter { it.name.isNotBlank() }
        .map { aw ->
            PlayerAwardItem(
                name = aw.name,
                displayCount = aw.displayCount.ifBlank { "${aw.seasons.size}x" },
                seasonsText = aw.seasons.joinToString(", ")
            )
        }

    val firstInjury = bio?.injuries?.firstOrNull()

    val coreBirthPlace = coreAthlete?.birthPlace?.let { bp ->
        listOf(bp.city, bp.state, bp.country).filter { it.isNotBlank() }.joinToString(", ")
    }.orEmpty()
    val resolvedSalary = formatUsdSalary(coreAthlete?.contract?.salary)
        .ifBlank { target.salaryDisplay }
    val resolvedContractYears = coreAthlete?.contract?.yearsRemaining?.takeIf { it > 0 }
        ?: target.contractYears?.takeIf { it > 0 }

    return PlayerProfileDetails(
        id = resolvedId,
        displayName = bio?.displayName?.ifBlank { coreAthlete?.displayName?.ifBlank { target.displayName } ?: target.displayName }
            ?: coreAthlete?.displayName?.ifBlank { target.displayName }
            ?: target.displayName,
        jersey = bio?.jersey?.ifBlank { coreAthlete?.jersey?.ifBlank { target.jersey } ?: target.jersey }
            ?: coreAthlete?.jersey?.ifBlank { target.jersey }
            ?: target.jersey,
        positionDisplay = bio?.position?.displayName?.ifBlank { bio.position.abbreviation }
            ?: target.position,
        positionAbbr = bio?.position?.abbreviation?.ifBlank { target.position } ?: target.position,
        headshotUrl = resolvedHeadshot,
        teamId = resolvedTeamId,
        teamName = resolvedTeamName,
        teamAbbr = resolvedTeamAbbr,
        teamLogo = resolvedTeamLogo,
        height = bio?.displayHeight?.ifBlank { coreAthlete?.displayHeight.orEmpty() }
            ?: coreAthlete?.displayHeight.orEmpty(),
        weight = bio?.displayWeight?.ifBlank { coreAthlete?.displayWeight.orEmpty() }
            ?: coreAthlete?.displayWeight.orEmpty(),
        age = bio?.age ?: coreAthlete?.age,
        dob = bio?.displayDob.orEmpty(),
        birthPlace = bio?.displayBirthPlace?.ifBlank { coreBirthPlace } ?: coreBirthPlace,
        college = bio?.college?.name.orEmpty(),
        experience = bio?.displayExperience.orEmpty(),
        draft = bio?.displayDraft?.ifBlank { coreAthlete?.draft?.displayText.orEmpty() }
            ?: coreAthlete?.draft?.displayText.orEmpty(),
        debutYear = bio?.debutYear ?: coreAthlete?.debutYear,
        salaryDisplay = resolvedSalary,
        contractYears = resolvedContractYears,
        careerEarningsDisplay = target.careerEarningsDisplay,
        status = bio?.status?.name?.ifBlank { if (bio.active) "Active" else "Inactive" } ?: "Active",
        injuryStatus = firstInjury?.status.orEmpty(),
        injuryComment = firstInjury?.shortComment?.ifBlank { firstInjury.longComment }.orEmpty(),
        seasonLabel = bio?.statsSummary?.displayName.orEmpty(),
        headlineStats = headlines,
        seasonVsCareer = seasonVsCareer,
        careerMilestones = milestones,
        regularAverages = regAvg,
        regularTotals = regTot,
        regularMisc = regMisc,
        playoffAverages = poAvg,
        playoffTotals = poTot,
        playoffMisc = poMisc,
        gameLogs = parsedLogs,
        awards = awards
    )
}

fun formatCommaNumber(raw: String): String {
    val clean = raw.trim()
    val asInt = clean.toLongOrNull() ?: return clean
    return String.format(java.util.Locale.US, "%,d", asInt)
}
