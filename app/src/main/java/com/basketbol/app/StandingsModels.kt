package com.basketbol.app

import com.google.gson.annotations.SerializedName

data class StandingsResponse(
    @SerializedName("children") val children: List<ConferenceStandings> = emptyList(),
    @SerializedName("standings") val standings: StandingsGroup? = null
)

data class ConferenceStandings(
    @SerializedName("name") val name: String = "",
    @SerializedName("standings") val standings: StandingsGroup? = null,
    @SerializedName("children") val children: List<ConferenceStandings> = emptyList()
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
    @SerializedName("displayValue") val displayValue: String = "",
    @SerializedName("value") val value: Double? = null
)

data class TeamLogo(
    @SerializedName("href") val href: String = ""
)

internal fun sortStandingsEntries(entries: List<StandingsEntry>): List<StandingsEntry> {
    fun StandingsEntry.statDouble(statName: String): Double? {
        val stat = stats.find { it.name == statName } ?: return null
        return stat.value ?: stat.displayValue.toDoubleOrNull()
    }

    return entries.sortedWith(
        compareBy<StandingsEntry>(
            { it.statDouble("playoffSeed") ?: Double.MAX_VALUE },
            { -(it.statDouble("winPercent") ?: -1.0) },
            { -(it.statDouble("pointDifferential") ?: Double.NEGATIVE_INFINITY) },
            { -(it.statDouble("wins") ?: -1.0) }
        )
    )
}
