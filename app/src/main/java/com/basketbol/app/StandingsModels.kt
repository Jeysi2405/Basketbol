package com.basketbol.app

import com.google.gson.annotations.SerializedName

data class StandingsResponse(
    @SerializedName("children") val children: List<ConferenceStandings> = emptyList()
)

data class ConferenceStandings(
    @SerializedName("name") val name: String = "",
    @SerializedName("standings") val standings: StandingsGroup? = null
)

data class StandingsGroup(
    @SerializedName("entries") val entries: List<StandingsEntry> = emptyList()
)

data class StandingsEntry(
    @SerializedName("team") val team: StandingsTeam = StandingsTeam(),
    @SerializedName("stats") val stats: List<StandingsStat> = emptyList()
)

data class StandingsTeam(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("logos") val logos: List<TeamLogo> = emptyList()
)

data class StandingsStat(
    @SerializedName("name") val name: String = "",
    @SerializedName("displayValue") val displayValue: String = ""
)

data class TeamLogo(
    @SerializedName("href") val href: String = ""
)
