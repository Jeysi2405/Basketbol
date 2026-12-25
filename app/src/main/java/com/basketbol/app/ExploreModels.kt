package com.basketbol.app

import com.google.gson.annotations.SerializedName
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

// --- ESPN NBA News ---

data class NbaNewsResponse(
    @SerializedName("articles") val articles: List<NbaNewsArticle> = emptyList()
)

data class NbaNewsArticle(
    @SerializedName("id") val id: String = "",
    @SerializedName("headline") val headline: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("published") val published: String = "",
    @SerializedName("type") val type: String = "",
    @SerializedName("images") val images: List<NbaNewsImage> = emptyList(),
    @SerializedName("links") val links: NbaNewsLinks? = null
) {
    val imageUrl: String get() = images.firstOrNull()?.url.orEmpty()
    val webUrl: String get() = links?.web?.href.orEmpty()
}

data class NbaNewsImage(
    @SerializedName("url") val url: String = ""
)

data class NbaNewsLinks(
    @SerializedName("web") val web: NbaNewsWebLink? = null
)

data class NbaNewsWebLink(
    @SerializedName("href") val href: String = ""
)

// --- ESPN League-Wide NBA Injuries ---

data class NbaInjuriesResponse(
    @SerializedName("injuries") val injuries: List<TeamInjuryGroup> = emptyList()
)

data class TeamInjuryGroup(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("injuries") val injuries: List<LeagueInjuryItem> = emptyList()
)

data class LeagueInjuryItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("status") val status: String = "",
    @SerializedName("shortComment") val shortComment: String = "",
    @SerializedName("longComment") val longComment: String = "",
    @SerializedName("date") val date: String = "",
    @SerializedName("athlete") val athlete: LeagueInjuryAthlete? = null,
    @SerializedName("details") val details: LeagueInjuryDetails? = null
)

data class LeagueInjuryAthlete(
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("shortName") val shortName: String = "",
    @SerializedName("headshot") val headshot: RosterHeadshot? = null,
    @SerializedName("position") val position: RosterPosition? = null,
    @SerializedName("team") val team: LeagueInjuryTeamRef? = null,
    @SerializedName("links") val links: List<LeagueInjuryLink> = emptyList()
) {
    fun resolvedAthleteId(): String {
        for (link in links) {
            val extracted = extractEspnAthleteIdFromUrl(link.href)
            if (extracted.isNotBlank()) return extracted
        }
        return ""
    }
}

data class LeagueInjuryTeamRef(
    @SerializedName("id") val id: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("displayName") val displayName: String = ""
)

data class LeagueInjuryLink(
    @SerializedName("href") val href: String = ""
)

data class LeagueInjuryDetails(
    @SerializedName("type") val type: String = "",
    @SerializedName("detail") val detail: String = "",
    @SerializedName("side") val side: String = "",
    @SerializedName("returnDate") val returnDate: String = ""
)

private val ESPN_ATHLETE_ID_REGEX = Regex("""/id/(\d+)""")

fun extractEspnAthleteIdFromUrl(url: String): String {
    if (url.isBlank()) return ""
    return ESPN_ATHLETE_ID_REGEX.find(url)?.groupValues?.getOrNull(1).orEmpty()
}

// --- ESPN NBA League Leaders ---

data class NbaLeadersResponse(
    @SerializedName("leaders") val leaders: NbaLeadersContainer? = null
)

data class NbaLeadersContainer(
    @SerializedName("categories") val categories: List<NbaLeaderCategory> = emptyList()
)

data class NbaLeaderCategory(
    @SerializedName("name") val name: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("shortDisplayName") val shortDisplayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("leaders") val leaders: List<NbaLeaderEntry> = emptyList()
)

data class NbaLeaderEntry(
    @SerializedName("displayValue") val displayValue: String = "",
    @SerializedName("value") val value: Double? = null,
    @SerializedName("athlete") val athlete: NbaLeaderAthlete? = null,
    @SerializedName("team") val team: NbaLeaderTeam? = null
)

data class NbaLeaderAthlete(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("shortName") val shortName: String = "",
    @SerializedName("jersey") val jersey: String = "",
    @SerializedName("headshot") val headshot: RosterHeadshot? = null,
    @SerializedName("position") val position: RosterPosition? = null
)

data class NbaLeaderTeam(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("logos") val logos: List<TeamLogo> = emptyList()
)

// --- ESPN Global Player Search ---

data class EspnSearchResponse(
    @SerializedName("items") val items: List<EspnSearchItem> = emptyList()
)

data class EspnSearchItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("shortName") val shortName: String = "",
    @SerializedName("type") val type: String = "",
    @SerializedName("league") val league: String = "",
    @SerializedName("jersey") val jersey: String = "",
    @SerializedName("isActive") val isActive: Boolean = true,
    @SerializedName("headshot") val headshot: RosterHeadshot? = null,
    @SerializedName("position") val position: RosterPosition? = null,
    @SerializedName("teamRelationships") val teamRelationships: List<EspnSearchTeamRel> = emptyList()
) {
    fun toPlayerProfileTarget(): PlayerProfileTarget {
        val teamCore = teamRelationships.firstOrNull()?.core
        val abbr = teamCore?.abbreviation.orEmpty()
        val headshotUrl = headshot?.href?.ifBlank { null }
            ?: if (id.isNotBlank()) "https://a.espncdn.com/i/headshots/nba/players/full/$id.png" else ""
        val logoUrl = if (abbr.isNotBlank()) {
            "https://a.espncdn.com/i/teamlogos/nba/500/${abbr.lowercase()}.png"
        } else {
            ""
        }
        return PlayerProfileTarget(
            id = id,
            displayName = displayName,
            jersey = jersey,
            position = position?.abbreviation.orEmpty(),
            headshotUrl = headshotUrl,
            teamId = teamCore?.id.orEmpty(),
            teamName = teamCore?.displayName.orEmpty(),
            teamAbbr = abbr,
            teamLogo = logoUrl
        )
    }
}

data class EspnSearchTeamRel(
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("core") val core: EspnSearchTeamCore? = null
)

data class EspnSearchTeamCore(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = ""
)

// --- Compare Domain Models & Helpers ---

data class StatComparisonLine(
    val label: String,
    val leftDisplay: String,
    val rightDisplay: String,
    val leftNumeric: Float,
    val rightNumeric: Float,
    val lowerIsBetter: Boolean = false
)

fun buildPlayerComparisonRows(
    left: PlayerProfileDetails,
    right: PlayerProfileDetails,
    useCareer: Boolean
): List<StatComparisonLine> {
    val keys = listOf("PTS", "REB", "AST", "STL", "BLK", "FG%", "3P%", "FT%", "MIN", "TO", "GP")
    val leftMap = left.seasonVsCareer.associateBy { it.label }
    val rightMap = right.seasonVsCareer.associateBy { it.label }
    val lowerSet = setOf("TO")

    return keys.mapNotNull { key ->
        val lRow = leftMap[key]
        val rRow = rightMap[key]
        if (lRow == null && rRow == null) return@mapNotNull null
        val lRaw = (if (useCareer) lRow?.careerValue else lRow?.seasonValue).orEmpty().ifBlank { "-" }
        val rRaw = (if (useCareer) rRow?.careerValue else rRow?.seasonValue).orEmpty().ifBlank { "-" }
        val suffix = if (lRow?.isPercent == true || rRow?.isPercent == true) "%" else ""
        val lDisplay = if (lRaw != "-" && suffix.isNotEmpty() && !lRaw.endsWith(suffix)) "$lRaw$suffix" else lRaw
        val rDisplay = if (rRaw != "-" && suffix.isNotEmpty() && !rRaw.endsWith(suffix)) "$rRaw$suffix" else rRaw
        StatComparisonLine(
            label = key,
            leftDisplay = lDisplay,
            rightDisplay = rDisplay,
            leftNumeric = lRaw.removeSuffix("%").toFloatOrNull() ?: 0f,
            rightNumeric = rRaw.removeSuffix("%").toFloatOrNull() ?: 0f,
            lowerIsBetter = key in lowerSet
        )
    }
}

fun buildTeamComparisonRows(
    leftLive: TeamLiveProfileExtras,
    rightLive: TeamLiveProfileExtras,
    leftHistory: FranchiseHistory?,
    rightHistory: FranchiseHistory?,
    showAllTime: Boolean
): List<StatComparisonLine> {
    if (showAllTime) {
        if (leftHistory == null && rightHistory == null) return emptyList()
        val lWinPct = if (leftHistory != null && (leftHistory.totalWins + leftHistory.totalLosses) > 0) {
            leftHistory.totalWins.toFloat() / (leftHistory.totalWins + leftHistory.totalLosses) * 100f
        } else 0f
        val rWinPct = if (rightHistory != null && (rightHistory.totalWins + rightHistory.totalLosses) > 0) {
            rightHistory.totalWins.toFloat() / (rightHistory.totalWins + rightHistory.totalLosses) * 100f
        } else 0f

        return listOf(
            StatComparisonLine(
                label = "NBA Titles",
                leftDisplay = (leftHistory?.nbaTitles ?: 0).toString(),
                rightDisplay = (rightHistory?.nbaTitles ?: 0).toString(),
                leftNumeric = (leftHistory?.nbaTitles ?: 0).toFloat(),
                rightNumeric = (rightHistory?.nbaTitles ?: 0).toFloat()
            ),
            StatComparisonLine(
                label = "All-Time Wins",
                leftDisplay = formatCommaNumber((leftHistory?.totalWins ?: 0).toString()),
                rightDisplay = formatCommaNumber((rightHistory?.totalWins ?: 0).toString()),
                leftNumeric = (leftHistory?.totalWins ?: 0).toFloat(),
                rightNumeric = (rightHistory?.totalWins ?: 0).toFloat()
            ),
            StatComparisonLine(
                label = "All-Time Win%",
                leftDisplay = leftHistory?.allTimeWinPct ?: "-",
                rightDisplay = rightHistory?.allTimeWinPct ?: "-",
                leftNumeric = lWinPct,
                rightNumeric = rWinPct
            ),
            StatComparisonLine(
                label = "Playoff Apps",
                leftDisplay = (leftHistory?.playoffAppearances ?: 0).toString(),
                rightDisplay = (rightHistory?.playoffAppearances ?: 0).toString(),
                leftNumeric = (leftHistory?.playoffAppearances ?: 0).toFloat(),
                rightNumeric = (rightHistory?.playoffAppearances ?: 0).toFloat()
            ),
            StatComparisonLine(
                label = "Seasons",
                leftDisplay = (leftHistory?.totalSeasons ?: 0).toString(),
                rightDisplay = (rightHistory?.totalSeasons ?: 0).toString(),
                leftNumeric = (leftHistory?.totalSeasons ?: 0).toFloat(),
                rightNumeric = (rightHistory?.totalSeasons ?: 0).toFloat()
            ),
            StatComparisonLine(
                label = "Retired #s",
                leftDisplay = (leftHistory?.retiredNumbers?.size ?: 0).toString(),
                rightDisplay = (rightHistory?.retiredNumbers?.size ?: 0).toString(),
                leftNumeric = (leftHistory?.retiredNumbers?.size ?: 0).toFloat(),
                rightNumeric = (rightHistory?.retiredNumbers?.size ?: 0).toFloat()
            )
        )
    }

    val leftAll = (leftLive.shootingMetrics + leftLive.offenseMetrics + leftLive.defenseMetrics).associateBy { it.label }
    val rightAll = (rightLive.shootingMetrics + rightLive.offenseMetrics + rightLive.defenseMetrics).associateBy { it.label }
    val order = listOf("PPG", "FG%", "3P%", "FT%", "eFG%", "RPG", "APG", "SPG", "BPG", "TOV")
    val lowerSet = setOf("TOV")

    return buildList {
        if (leftLive.oppPpg.isNotBlank() || rightLive.oppPpg.isNotBlank()) {
            add(
                StatComparisonLine(
                    label = "OPP PPG",
                    leftDisplay = leftLive.oppPpg.ifBlank { "-" },
                    rightDisplay = rightLive.oppPpg.ifBlank { "-" },
                    leftNumeric = leftLive.oppPpg.toFloatOrNull() ?: 0f,
                    rightNumeric = rightLive.oppPpg.toFloatOrNull() ?: 0f,
                    lowerIsBetter = true
                )
            )
        }
        order.forEach { key ->
            val l = leftAll[key]?.value.orEmpty().ifBlank { "-" }
            val r = rightAll[key]?.value.orEmpty().ifBlank { "-" }
            if (l == "-" && r == "-") return@forEach
            add(
                StatComparisonLine(
                    label = key,
                    leftDisplay = l,
                    rightDisplay = r,
                    leftNumeric = l.removeSuffix("%").toFloatOrNull() ?: 0f,
                    rightNumeric = r.removeSuffix("%").toFloatOrNull() ?: 0f,
                    lowerIsBetter = key in lowerSet
                )
            )
        }
    }
}

// --- Game Score Flow Chart Helper ---

data class ScoreFlowPoint(
    val margin: Int, // homeScore - awayScore (positive = home leading, negative = away leading)
    val period: Int,
    val awayScore: Int,
    val homeScore: Int
)

data class GameScoreFlowSummary(
    val points: List<ScoreFlowPoint> = emptyList(),
    val maxHomeLead: Int = 0,
    val maxAwayLead: Int = 0,
    val leadChanges: Int = 0,
    val ties: Int = 0,
    val maxAbsMargin: Int = 10
) {
    val isAvailable: Boolean get() = points.size >= 3
}

fun buildGameScoreFlow(plays: List<GamePlay>): GameScoreFlowSummary {
    if (plays.isEmpty()) return GameScoreFlowSummary()
    val rawPoints = mutableListOf(ScoreFlowPoint(margin = 0, period = 1, awayScore = 0, homeScore = 0))
    var lastAway = 0
    var lastHome = 0
    var maxHomeLead = 0
    var maxAwayLead = 0
    var leadChanges = 0
    var ties = 0
    var prevLeader = 0 // 1 = home, -1 = away, 0 = tied

    for (play in plays) {
        val away = play.awayScore
        val home = play.homeScore
        if (away == lastAway && home == lastHome) continue
        lastAway = away
        lastHome = home
        val margin = home - away
        if (margin > maxHomeLead) maxHomeLead = margin
        if (-margin > maxAwayLead) maxAwayLead = -margin

        val currentLeader = when {
            margin > 0 -> 1
            margin < 0 -> -1
            else -> 0
        }
        if (currentLeader == 0) {
            ties++
        } else if (prevLeader != 0 && currentLeader != prevLeader) {
            leadChanges++
        }
        if (currentLeader != 0) prevLeader = currentLeader

        rawPoints.add(
            ScoreFlowPoint(
                margin = margin,
                period = (play.period?.number ?: 1).coerceAtLeast(1),
                awayScore = away,
                homeScore = home
            )
        )
    }

    // Downsample cleanly if > 120 scoring points while keeping extremes & last point
    val sampled = if (rawPoints.size <= 120) {
        rawPoints
    } else {
        val step = rawPoints.size / 100.0
        buildList {
            var cursor = 0.0
            while (cursor < rawPoints.size - 1) {
                add(rawPoints[cursor.toInt()])
                cursor += step
            }
            add(rawPoints.last())
        }
    }

    val maxAbs = max(8, max(maxHomeLead, maxAwayLead))
    return GameScoreFlowSummary(
        points = sampled,
        maxHomeLead = maxHomeLead,
        maxAwayLead = maxAwayLead,
        leadChanges = leadChanges,
        ties = ties,
        maxAbsMargin = maxAbs
    )
}
