package com.basketbol.app

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface TheSportsDbApiService {

    @GET("eventsnextleague.php")
    suspend fun getUpcomingNbaGames(
        @Query("id") leagueId: String = "4387"
    ): TheSportsDbEventsResponse

    @GET("eventspastleague.php")
    suspend fun getPastNbaGames(
        @Query("id") leagueId: String = "4387"
    ): TheSportsDbEventsResponse
}

data class TheSportsDbEventsResponse(
    @SerializedName("events") val events: List<TheSportsDbEvent>? = null
)

data class TheSportsDbEvent(
    @SerializedName("idEvent") val idEvent: String = "",
    @SerializedName("strEvent") val strEvent: String = "",
    @SerializedName("strTimestamp") val strTimestamp: String? = null,
    @SerializedName("dateEvent") val dateEvent: String? = null,
    @SerializedName("strTime") val strTime: String? = null,
    @SerializedName("strHomeTeam") val strHomeTeam: String = "",
    @SerializedName("strAwayTeam") val strAwayTeam: String = "",
    @SerializedName("idHomeTeam") val idHomeTeam: String? = null,
    @SerializedName("idAwayTeam") val idAwayTeam: String? = null,
    @SerializedName("intHomeScore") val intHomeScore: String? = null,
    @SerializedName("intAwayScore") val intAwayScore: String? = null,
    @SerializedName("strHomeTeamBadge") val strHomeTeamBadge: String? = null,
    @SerializedName("strAwayTeamBadge") val strAwayTeamBadge: String? = null,
    @SerializedName("strStatus") val strStatus: String? = null,
    @SerializedName("strVenue") val strVenue: String? = null
)

internal fun TheSportsDbEvent.toNbaEvent(): NbaEvent {
    val isoDate = strTimestamp?.takeIf { it.isNotBlank() }
        ?: if (!dateEvent.isNullOrBlank() && !strTime.isNullOrBlank()) {
            "${dateEvent}T${strTime}"
        } else {
            ""
        }

    val rawStatus = strStatus.orEmpty().trim()
    val state = when {
        rawStatus.equals("NS", ignoreCase = true) || rawStatus.isEmpty() -> "pre"
        rawStatus.equals("FT", ignoreCase = true) ||
            rawStatus.equals("AOT", ignoreCase = true) ||
            rawStatus.contains("Final", ignoreCase = true) -> "post"
        else -> "in"
    }

    val shortDetail = when (state) {
        "post" -> if (rawStatus.equals("AOT", ignoreCase = true)) "Final/OT" else "Final"
        "pre" -> formatPhScheduleTime(isoDate).ifEmpty { "Scheduled" }
        else -> rawStatus.ifEmpty { "Live" }
    }

    val awayComp = Competitor(
        homeAway = "away",
        score = intAwayScore?.takeIf { it.isNotBlank() } ?: "0",
        team = TeamInfo(
            id = idAwayTeam.orEmpty(),
            displayName = strAwayTeam,
            abbreviation = strAwayTeam.take(3).uppercase(),
            logo = strAwayTeamBadge.orEmpty()
        )
    )

    val homeComp = Competitor(
        homeAway = "home",
        score = intHomeScore?.takeIf { it.isNotBlank() } ?: "0",
        team = TeamInfo(
            id = idHomeTeam.orEmpty(),
            displayName = strHomeTeam,
            abbreviation = strHomeTeam.take(3).uppercase(),
            logo = strHomeTeamBadge.orEmpty()
        )
    )

    val venue = strVenue?.takeIf { it.isNotBlank() }?.let { CompetitionVenue(fullName = it) }

    return NbaEvent(
        id = "tsdb_$idEvent",
        date = isoDate,
        name = strEvent,
        shortName = "$strAwayTeam @ $strHomeTeam",
        competitions = listOf(Competition(competitors = listOf(awayComp, homeComp), venue = venue)),
        status = GameStatus(
            type = StatusType(
                state = state,
                shortDetail = shortDetail
            )
        )
    )
}
