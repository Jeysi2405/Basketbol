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
