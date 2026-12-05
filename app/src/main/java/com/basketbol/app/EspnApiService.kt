package com.basketbol.app

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface EspnApiService {

    @GET("apis/site/v2/sports/basketball/nba/scoreboard")
    suspend fun getScoreboard(
        @Query("dates") dates: String? = null,
        @Query("limit") limit: Int? = null
    ): ScoreboardResponse

    @GET("apis/site/v2/sports/basketball/nba/summary")
    suspend fun getGameSummary(
        @Query("event") eventId: String
    ): GameSummaryResponse

    @GET("apis/v2/sports/basketball/nba/standings")
    suspend fun getStandings(
        @Query("season") season: Int? = null
    ): StandingsResponse

    @GET("apis/v2/sports/basketball/nba/standings")
    suspend fun getNbaCupStandings(
        @Query("type") type: Int = 3,
        @Query("level") level: Int = 3
    ): StandingsResponse

    @GET("apis/site/v2/sports/basketball/nba/teams")
    suspend fun getTeams(): TeamsResponse

    @GET("apis/site/v2/sports/basketball/nba/teams/{teamId}/roster")
    suspend fun getTeamRoster(
        @Path("teamId") teamId: String
    ): TeamRosterResponse
}
