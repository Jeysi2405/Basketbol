package com.basketbol.app

import retrofit2.http.GET
import retrofit2.http.Query

interface EspnApiService {

    @GET("apis/site/v2/sports/basketball/nba/scoreboard")
    suspend fun getScoreboard(
        @Query("dates") dates: String? = null
    ): ScoreboardResponse

    @GET("apis/site/v2/sports/basketball/nba/summary")
    suspend fun getGameSummary(
        @Query("event") eventId: String
    ): GameSummaryResponse

    @GET("apis/v2/sports/basketball/nba/standings")
    suspend fun getStandings(): StandingsResponse

    @GET("apis/site/v2/sports/basketball/nba/teams")
    suspend fun getTeams(): TeamsResponse
}