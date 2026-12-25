package com.basketbol.app

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.util.Locale

// --- Bundled All-Time Franchise History JSON Models (1946-47 to 2026-27) ---

data class FranchiseHistory(
    @SerializedName("abbr") val abbr: String = "",
    @SerializedName("totalWins") val totalWins: Int = 0,
    @SerializedName("totalLosses") val totalLosses: Int = 0,
    @SerializedName("totalSeasons") val totalSeasons: Int = 0,
    @SerializedName("playoffAppearances") val playoffAppearances: Int = 0,
    @SerializedName("nbaTitles") val nbaTitles: Int = 0,
    @SerializedName("abaTitles") val abaTitles: Int = 0,
    @SerializedName("firstSeason") val firstSeason: Int = 1947,
    @SerializedName("records") val records: FranchiseRecords = FranchiseRecords(),
    @SerializedName("eras") val eras: List<FranchiseEra> = emptyList(),
    @SerializedName("leaders") val leaders: Map<String, List<FranchiseLeader>> = emptyMap(),
    @SerializedName("awards") val awards: List<FranchiseAward> = emptyList(),
    @SerializedName("allStars") val allStars: List<FranchiseAllStar> = emptyList(),
    @SerializedName("retiredNumbers") val retiredNumbers: List<RetiredNumber> = emptyList(),
    @SerializedName("seasons") val seasons: List<HistoricalSeasonStats> = emptyList()
) {
    val allTimeWinPct: String
        get() {
            val total = totalWins + totalLosses
            if (total <= 0) return ".000"
            return String.format(Locale.US, "%.3f", totalWins.toDouble() / total.toDouble())
                .removePrefix("0")
        }
}

data class FranchiseRecords(
    @SerializedName("bestSeason") val bestSeason: String = "",
    @SerializedName("highestPpg") val highestPpg: String = "",
    @SerializedName("bestDefense") val bestDefense: String = "",
    @SerializedName("bestNetRating") val bestNetRating: String = ""
)

data class FranchiseEra(
    @SerializedName("name") val name: String = "",
    @SerializedName("league") val league: String = "NBA",
    @SerializedName("years") val years: String = "",
    @SerializedName("wins") val wins: Int = 0,
    @SerializedName("losses") val losses: Int = 0,
    @SerializedName("arenas") val arenas: List<String> = emptyList()
)

data class FranchiseLeader(
    @SerializedName("name") val name: String = "",
    @SerializedName("value") val value: Int = 0,
    @SerializedName("years") val years: String = ""
)

data class FranchiseAward(
    @SerializedName("award") val award: String = "",
    @SerializedName("player") val player: String = "",
    @SerializedName("count") val count: Int = 1,
    @SerializedName("years") val years: String = ""
)

data class FranchiseAllStar(
    @SerializedName("name") val name: String = "",
    @SerializedName("count") val count: Int = 1
)

data class RetiredNumber(
    @SerializedName("number") val number: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("position") val position: String = "",
    @SerializedName("years") val years: String = "",
    @SerializedName("hof") val hof: Boolean = false
)

data class HistoricalSeasonStats(
    @SerializedName("s") val season: Int = 0,
    @SerializedName("lg") val league: String = "NBA",
    @SerializedName("tm") val teamName: String = "",
    @SerializedName("ab") val abbr: String = "",
    @SerializedName("w") val wins: Int = 0,
    @SerializedName("l") val losses: Int = 0,
    @SerializedName("po") val madePlayoffs: Boolean = false,
    @SerializedName("ch") val championshipLabel: String = "",
    @SerializedName("age") val avgAge: Double? = null,
    @SerializedName("mov") val mov: Double? = null,
    @SerializedName("srs") val srs: Double? = null,
    @SerializedName("ortg") val oRtg: Double? = null,
    @SerializedName("drtg") val dRtg: Double? = null,
    @SerializedName("nrtg") val netRtg: Double? = null,
    @SerializedName("pace") val pace: Double? = null,
    @SerializedName("ts") val tsPct: Double? = null,
    @SerializedName("efg") val efgPct: Double? = null,
    @SerializedName("ppg") val ppg: Double? = null,
    @SerializedName("oppg") val oppPpg: Double? = null,
    @SerializedName("fg") val fgPct: Double? = null,
    @SerializedName("tp") val threePct: Double? = null,
    @SerializedName("ft") val ftPct: Double? = null,
    @SerializedName("rpg") val rpg: Double? = null,
    @SerializedName("orpg") val orpg: Double? = null,
    @SerializedName("drpg") val drpg: Double? = null,
    @SerializedName("apg") val apg: Double? = null,
    @SerializedName("spg") val spg: Double? = null,
    @SerializedName("bpg") val bpg: Double? = null,
    @SerializedName("tov") val tov: Double? = null,
    @SerializedName("pf") val pf: Double? = null,
    @SerializedName("ofg") val oppFgPct: Double? = null,
    @SerializedName("otp") val oppThreePct: Double? = null,
    @SerializedName("ar") val arena: String = "",
    @SerializedName("att") val avgAttendance: Int? = null
) {
    val seasonLabel: String get() = formatNbaSeasonLabel(season)
    val recordText: String get() = "$wins-$losses"
    val winPctText: String
        get() {
            val games = wins + losses
            if (games <= 0) return ".000"
            return String.format(Locale.US, "%.3f", wins.toDouble() / games.toDouble())
                .removePrefix("0")
        }
    val isChampion: Boolean get() = championshipLabel.isNotBlank()
}

// --- Live ESPN Team Detail, Statistics, Core Ranked Stats & Full Schedule Models ---

data class TeamDetailResponse(
    @SerializedName("team") val team: EspnTeamDetail? = null
)

data class EspnTeamDetail(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("standingSummary") val standingSummary: String = "",
    @SerializedName("franchise") val franchise: EspnTeamFranchise? = null,
    @SerializedName("record") val record: EspnTeamRecordWrapper? = null
)

data class EspnTeamFranchise(
    @SerializedName("venue") val venue: EspnTeamVenue? = null
)

data class EspnTeamVenue(
    @SerializedName("fullName") val fullName: String = "",
    @SerializedName("address") val address: EspnVenueAddress? = null
)

data class EspnVenueAddress(
    @SerializedName("city") val city: String = "",
    @SerializedName("state") val state: String = ""
)

data class EspnTeamRecordWrapper(
    @SerializedName("items") val items: List<EspnTeamRecordItem> = emptyList()
)

data class EspnTeamRecordItem(
    @SerializedName("description") val description: String = "",
    @SerializedName("type") val type: String = "",
    @SerializedName("summary") val summary: String = "",
    @SerializedName("stats") val stats: List<EspnTeamRecordStat> = emptyList()
)

data class EspnTeamRecordStat(
    @SerializedName("name") val name: String = "",
    @SerializedName("value") val value: Double? = null
)

data class TeamStatisticsResponse(
    @SerializedName("results") val results: TeamStatisticsResults? = null
)

data class TeamStatisticsResults(
    @SerializedName("stats") val stats: TeamStatisticsSplit? = null
)

data class TeamStatisticsSplit(
    @SerializedName("categories") val categories: List<TeamStatisticsCategory> = emptyList()
)

data class TeamStatisticsCategory(
    @SerializedName("name") val name: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("stats") val stats: List<TeamStatItem> = emptyList()
)

data class TeamStatItem(
    @SerializedName("name") val name: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("displayValue") val displayValue: String = "",
    @SerializedName("value") val value: Double? = null,
    @SerializedName("rank") val rank: Int? = null,
    @SerializedName("rankDisplayValue") val rankDisplayValue: String = ""
)

data class CoreTeamStatisticsResponse(
    @SerializedName("splits") val splits: TeamStatisticsSplit? = null
)

// --- Full Team Schedule Response (/teams/{teamId}/schedule) ---

data class TeamScheduleResponse(
    @SerializedName("events") val events: List<TeamScheduleEvent> = emptyList()
)

data class TeamScheduleEvent(
    @SerializedName("id") val id: String = "",
    @SerializedName("date") val date: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("shortName") val shortName: String = "",
    @SerializedName("competitions") val competitions: List<TeamScheduleCompetition> = emptyList()
) {
    fun toNbaEvent(): NbaEvent {
        val comp = competitions.firstOrNull()
        val mappedCompetitors = comp?.competitors.orEmpty().map { c ->
            Competitor(
                homeAway = c.homeAway,
                score = c.score?.displayValue.orEmpty(),
                winner = c.winner,
                team = TeamInfo(
                    id = c.team.id,
                    displayName = c.team.displayName,
                    abbreviation = c.team.abbreviation,
                    logo = c.team.logos.firstOrNull()?.href.orEmpty()
                )
            )
        }
        return NbaEvent(
            id = id,
            date = date,
            name = name,
            shortName = shortName,
            competitions = listOf(Competition(competitors = mappedCompetitors)),
            status = comp?.status
        )
    }
}

data class TeamScheduleCompetition(
    @SerializedName("competitors") val competitors: List<TeamScheduleCompetitor> = emptyList(),
    @SerializedName("status") val status: GameStatus? = null
)

data class TeamScheduleCompetitor(
    @SerializedName("homeAway") val homeAway: String = "",
    @SerializedName("winner") val winner: Boolean? = null,
    @SerializedName("score") val score: TeamScheduleScore? = null,
    @SerializedName("team") val team: TeamScheduleTeam = TeamScheduleTeam()
)

data class TeamScheduleScore(
    @SerializedName("value") val value: Double? = null,
    @SerializedName("displayValue") val displayValue: String = ""
)

data class TeamScheduleTeam(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("logos") val logos: List<TeamLogo> = emptyList()
)

// --- UI Enriched Team Profile Data ---

data class TeamLiveMetric(
    val label: String,
    val value: String,
    val rank: String = ""
)

data class TeamLiveProfileExtras(
    val standingSummary: String = "",
    val overallRecord: String = "",
    val homeRecord: String = "",
    val roadRecord: String = "",
    val arenaName: String = "",
    val arenaCity: String = "",
    val headCoach: String = "",
    val ppg: String = "",
    val oppPpg: String = "",
    val pointDiff: String = "",
    val streak: String = "",
    val shootingMetrics: List<TeamLiveMetric> = emptyList(),
    val offenseMetrics: List<TeamLiveMetric> = emptyList(),
    val defenseMetrics: List<TeamLiveMetric> = emptyList(),
    val scheduleEvents: List<NbaEvent> = emptyList()
)

fun buildTeamLiveMetricsMap(
    siteStats: TeamStatisticsResponse?,
    coreStats: CoreTeamStatisticsResponse?
): Map<String, TeamStatItem> {
    val result = LinkedHashMap<String, TeamStatItem>()
    siteStats?.results?.stats?.categories.orEmpty().forEach { cat ->
        cat.stats.forEach { stat ->
            if (stat.name.isNotBlank()) result[stat.name] = stat
        }
    }
    coreStats?.splits?.categories.orEmpty().forEach { cat ->
        cat.stats.forEach { coreStat ->
            if (coreStat.name.isBlank()) return@forEach
            val existing = result[coreStat.name]
            if (existing == null) {
                result[coreStat.name] = coreStat
            } else if (existing.rankDisplayValue.isBlank() && coreStat.rankDisplayValue.isNotBlank()) {
                result[coreStat.name] = existing.copy(
                    rank = coreStat.rank,
                    rankDisplayValue = coreStat.rankDisplayValue
                )
            }
        }
    }
    return result
}

fun buildTeamLiveProfileExtras(
    detail: EspnTeamDetail?,
    coach: TeamCoach?,
    siteStats: TeamStatisticsResponse?,
    coreStats: CoreTeamStatisticsResponse?,
    scheduleEvents: List<NbaEvent>
): TeamLiveProfileExtras {
    val statsMap = buildTeamLiveMetricsMap(siteStats, coreStats)

    fun metric(label: String, vararg keys: String, suffix: String = ""): TeamLiveMetric? {
        for (k in keys) {
            val s = statsMap[k]
            if (s != null && s.displayValue.isNotBlank()) {
                val formatted = if (suffix.isNotEmpty() && !s.displayValue.endsWith(suffix)) {
                    "${s.displayValue}$suffix"
                } else {
                    s.displayValue
                }
                return TeamLiveMetric(label = label, value = formatted, rank = s.rankDisplayValue)
            }
        }
        return null
    }

    val totalItem = detail?.record?.items?.find { it.type.equals("total", ignoreCase = true) }
    val homeItem = detail?.record?.items?.find { it.type.equals("home", ignoreCase = true) }
    val roadItem = detail?.record?.items?.find { it.type.equals("road", ignoreCase = true) }

    fun recordDouble(name: String): Double? = totalItem?.stats?.find { it.name == name }?.value

    val ppgVal = statsMap["avgPoints"]?.displayValue?.takeIf { it.isNotBlank() }
        ?: recordDouble("avgPointsFor")?.let { String.format(Locale.US, "%.1f", it) }.orEmpty()
    val oppPpgVal = recordDouble("avgPointsAgainst")?.let { String.format(Locale.US, "%.1f", it) }.orEmpty()
    val diffVal = recordDouble("differential")?.let {
        val sign = if (it > 0) "+" else ""
        "$sign${String.format(Locale.US, "%.1f", it)}"
    }.orEmpty()
    val streakVal = recordDouble("streak")?.toInt()?.let { st ->
        when {
            st > 0 -> "W$st"
            st < 0 -> "L${-st}"
            else -> ""
        }
    }.orEmpty()

    val shooting = listOfNotNull(
        metric("FG%", "fieldGoalPct", suffix = "%"),
        metric("3P%", "threePointFieldGoalPct", "threePointPct", suffix = "%"),
        metric("FT%", "freeThrowPct", suffix = "%"),
        metric("eFG%", "effectiveFGPct", suffix = "%")
    )

    val offense = listOfNotNull(
        metric("PPG", "avgPoints"),
        metric("APG", "avgAssists"),
        metric("RPG", "avgRebounds"),
        metric("OREB", "avgOffensiveRebounds"),
        metric("3PM", "avgThreePointFieldGoalsMade"),
        metric("TOV", "avgTurnovers"),
        metric("AST/TO", "assistTurnoverRatio")
    )

    val defense = listOfNotNull(
        metric("DREB", "avgDefensiveRebounds"),
        metric("SPG", "avgSteals"),
        metric("BPG", "avgBlocks"),
        metric("PF", "avgFouls")
    )

    val coachName = listOfNotNull(
        coach?.firstName?.takeIf { it.isNotBlank() },
        coach?.lastName?.takeIf { it.isNotBlank() }
    ).joinToString(" ")

    val venue = detail?.franchise?.venue
    val cityState = listOfNotNull(
        venue?.address?.city?.takeIf { it.isNotBlank() },
        venue?.address?.state?.takeIf { it.isNotBlank() }
    ).joinToString(", ")

    return TeamLiveProfileExtras(
        standingSummary = detail?.standingSummary.orEmpty(),
        overallRecord = totalItem?.summary.orEmpty(),
        homeRecord = homeItem?.summary.orEmpty(),
        roadRecord = roadItem?.summary.orEmpty(),
        arenaName = venue?.fullName.orEmpty(),
        arenaCity = cityState,
        headCoach = coachName,
        ppg = ppgVal,
        oppPpg = oppPpgVal,
        pointDiff = diffVal,
        streak = streakVal,
        shootingMetrics = shooting,
        offenseMetrics = offense,
        defenseMetrics = defense,
        scheduleEvents = scheduleEvents
    )
}

// --- Franchise History Asset Loader ---

object TeamHistoryRepository {
    private const val ASSET_NAME = "nba_franchise_history.json"
    private val gson = Gson()

    @Volatile
    private var cachedMap: Map<String, FranchiseHistory>? = null

    fun normalizeCanonicalAbbr(abbr: String): String = when (abbr.uppercase(Locale.US).trim()) {
        "GS" -> "GSW"
        "NY" -> "NYK"
        "SA" -> "SAS"
        "NO", "NOH", "NOK" -> "NOP"
        "UTAH", "NOJ" -> "UTA"
        "WSH", "WSB", "BAL", "CAP", "CHP", "CHZ" -> "WAS"
        "PHO" -> "PHX"
        "BRK", "NJN", "NYN", "NYA", "NJA" -> "BKN"
        "CHO", "CHH" -> "CHA"
        "SEA" -> "OKC"
        "VAN" -> "MEM"
        "MNL" -> "LAL"
        "SYR" -> "PHI"
        "FTW" -> "DET"
        "PHW", "SFW" -> "GSW"
        "SDR" -> "HOU"
        "BUF", "SDC" -> "LAC"
        "ROC", "CIN", "KCO", "KCK" -> "SAC"
        "TRI", "MLH", "STL" -> "ATL"
        "INA" -> "IND"
        "DNR", "DNA" -> "DEN"
        "DLC", "TEX", "SAA" -> "SAS"
        else -> abbr.uppercase(Locale.US).trim()
    }

    fun getAll(context: Context): Map<String, FranchiseHistory> {
        cachedMap?.let { return it }
        return synchronized(this) {
            cachedMap?.let { return@synchronized it }
            val loaded = runCatching {
                context.assets.open(ASSET_NAME).bufferedReader().use { reader ->
                    val type = object : TypeToken<Map<String, FranchiseHistory>>() {}.type
                    gson.fromJson<Map<String, FranchiseHistory>>(reader, type) ?: emptyMap()
                }
            }.getOrDefault(emptyMap())
            cachedMap = loaded
            loaded
        }
    }

    fun getForTeam(context: Context, abbreviation: String): FranchiseHistory? {
        val canon = normalizeCanonicalAbbr(abbreviation)
        return getAll(context)[canon]
    }
}
