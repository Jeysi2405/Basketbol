package com.basketbol.app

import com.google.gson.annotations.SerializedName
import java.util.Locale

data class TeamsResponse(
    @SerializedName("sports") val sports: List<SportItem> = emptyList()
)

data class SportItem(
    @SerializedName("leagues") val leagues: List<LeagueItem> = emptyList()
)

data class LeagueItem(
    @SerializedName("teams") val teams: List<TeamWrapper> = emptyList()
)

data class TeamWrapper(
    @SerializedName("team") val team: NbaTeamInfo = NbaTeamInfo()
)

data class NbaTeamInfo(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("location") val location: String = "",
    @SerializedName("logos") val logos: List<TeamLogo> = emptyList()
)

data class TeamRosterResponse(
    @SerializedName("athletes") val athletes: List<RosterAthlete> = emptyList(),
    @SerializedName("coach") val coach: List<TeamCoach> = emptyList()
) {
    val headCoach: TeamCoach? get() = coach.firstOrNull()
}

data class TeamCoach(
    @SerializedName("id") val id: String = "",
    @SerializedName("firstName") val firstName: String = "",
    @SerializedName("lastName") val lastName: String = "",
    @SerializedName("experience") val experience: Int? = null
)

data class RosterContractSeason(
    @SerializedName("year") val year: Int = 0
)

data class RosterContractEntry(
    @SerializedName("salary") val salary: Long? = null,
    @SerializedName("season") val season: RosterContractSeason? = null
)

data class RosterAthlete(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("shortName") val shortName: String = "",
    @SerializedName("jersey") val jersey: String = "",
    @SerializedName("displayHeight") val displayHeight: String = "",
    @SerializedName("displayWeight") val displayWeight: String = "",
    @SerializedName("age") val age: Int? = null,
    @SerializedName("dateOfBirth") val dateOfBirth: String = "",
    @SerializedName("headshot") val headshot: RosterHeadshot? = null,
    @SerializedName("position") val position: RosterPosition? = null,
    @SerializedName("experience") val experience: RosterExperience? = null,
    @SerializedName("birthPlace") val birthPlace: RosterBirthPlace? = null,
    @SerializedName("college") val college: RosterCollege? = null,
    @SerializedName("status") val status: RosterStatus? = null,
    @SerializedName("contracts") val contracts: List<RosterContractEntry> = emptyList(),
    @SerializedName("injuries") val injuries: List<AthleteBioInjury> = emptyList()
) {
    fun resolvedAvatarUrl(): String = resolvePlayerAvatarUrl(id, headshot?.href)

    fun currentSeasonSalary(): Long? {
        val current = contracts.firstOrNull { it.season?.year == CURRENT_NBA_SEASON_YEAR }?.salary
        if (current != null && current > 0L) return current
        return contracts
            .filter { (it.salary ?: 0L) > 0L }
            .maxByOrNull { it.season?.year ?: 0 }
            ?.salary
    }

    fun formattedSalary(): String = formatUsdSalary(currentSeasonSalary())

    fun careerEarningsFormatted(): String {
        val total = contracts.mapNotNull { it.salary?.takeIf { s -> s > 0L } }.sum()
        return if (total > 0L) formatUsdSalary(total) else ""
    }
}

private const val PLAYER_AVATAR_SEASON_TAG = "202627"

fun resolvePlayerAvatarUrl(id: String, directUrl: String? = null): String {
    val cleanId = id.trim()
    val raw = directUrl?.trim().orEmpty()
    val base = when {
        raw.isNotBlank() -> raw
        cleanId.isNotBlank() && cleanId.all { it.isDigit() } ->
            "https://a.espncdn.com/i/headshots/nba/players/full/$cleanId.png"
        cleanId.isNotBlank() && cleanId.all { it.isLetterOrDigit() } ->
            "https://www.basketball-reference.com/req/202106291/images/headshots/${cleanId.lowercase(Locale.US)}.jpg"
        else -> ""
    }
    if (base.isBlank()) return ""
    return if (base.contains("espncdn.com/i/headshots/") && !base.contains("?")) {
        "$base?v=$PLAYER_AVATAR_SEASON_TAG"
    } else {
        base
    }
}

fun formatUsdSalary(salary: Long?): String {
    if (salary == null || salary <= 0L) return ""
    return when {
        salary >= 1_000_000L -> String.format(Locale.US, "$%.1fM", salary / 1_000_000.0)
        salary >= 1_000L -> String.format(Locale.US, "$%,dK", salary / 1_000L)
        else -> String.format(Locale.US, "$%,d", salary)
    }
}

data class RosterBirthPlace(
    @SerializedName("city") val city: String = "",
    @SerializedName("state") val state: String = "",
    @SerializedName("country") val country: String = ""
)

data class RosterCollege(
    @SerializedName("name") val name: String = ""
)

data class RosterStatus(
    @SerializedName("name") val name: String = ""
)

data class RosterHeadshot(
    @SerializedName("href") val href: String = ""
)

data class RosterPosition(
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("displayName") val displayName: String = ""
)

data class RosterExperience(
    @SerializedName("years") val years: Int = 0
)
