package com.basketbol.app

import com.google.gson.annotations.SerializedName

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
    @SerializedName("coach") val coach: TeamCoach? = null
)

data class TeamCoach(
    @SerializedName("id") val id: String = "",
    @SerializedName("firstName") val firstName: String = "",
    @SerializedName("lastName") val lastName: String = "",
    @SerializedName("experience") val experience: Int? = null
)

data class RosterAthlete(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("shortName") val shortName: String = "",
    @SerializedName("jersey") val jersey: String = "",
    @SerializedName("displayHeight") val displayHeight: String = "",
    @SerializedName("displayWeight") val displayWeight: String = "",
    @SerializedName("age") val age: Int? = null,
    @SerializedName("headshot") val headshot: RosterHeadshot? = null,
    @SerializedName("position") val position: RosterPosition? = null,
    @SerializedName("experience") val experience: RosterExperience? = null,
    @SerializedName("birthPlace") val birthPlace: RosterBirthPlace? = null,
    @SerializedName("college") val college: RosterCollege? = null,
    @SerializedName("status") val status: RosterStatus? = null,
    @SerializedName("injuries") val injuries: List<AthleteBioInjury> = emptyList()
)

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
