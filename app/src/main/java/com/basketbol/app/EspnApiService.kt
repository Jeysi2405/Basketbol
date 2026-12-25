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

    @GET("apis/site/v2/sports/basketball/nba/teams/{teamId}")
    suspend fun getTeamDetail(
        @Path("teamId") teamId: String
    ): TeamDetailResponse

    @GET("apis/site/v2/sports/basketball/nba/teams/{teamId}/statistics")
    suspend fun getTeamStatistics(
        @Path("teamId") teamId: String,
        @Query("season") season: Int? = null
    ): TeamStatisticsResponse

    @GET("apis/site/v2/sports/basketball/nba/teams/{teamId}/schedule")
    suspend fun getTeamSchedule(
        @Path("teamId") teamId: String
    ): TeamScheduleResponse

    @GET("apis/site/v2/sports/basketball/nba/teams/{teamId}/roster")
    suspend fun getTeamRoster(
        @Path("teamId") teamId: String
    ): TeamRosterResponse

    @GET("apis/site/v2/sports/basketball/nba/news")
    suspend fun getNbaNews(
        @Query("limit") limit: Int = 30
    ): NbaNewsResponse

    @GET("apis/site/v2/sports/basketball/nba/injuries")
    suspend fun getLeagueInjuries(): NbaInjuriesResponse
}

interface EspnWebApiService {

    @GET("apis/common/v3/sports/basketball/nba/athletes/{athleteId}")
    suspend fun getAthleteBio(
        @Path("athleteId") athleteId: String
    ): AthleteBioResponse

    @GET("apis/common/v3/sports/basketball/nba/athletes/{athleteId}/overview")
    suspend fun getAthleteOverview(
        @Path("athleteId") athleteId: String
    ): AthleteOverviewResponse

    @GET("apis/common/v3/sports/basketball/nba/athletes/{athleteId}/stats")
    suspend fun getAthleteStats(
        @Path("athleteId") athleteId: String,
        @Query("seasontype") seasonType: Int? = null
    ): AthleteCareerStatsResponse

    @GET("apis/common/v3/sports/basketball/nba/athletes/{athleteId}/gamelog")
    suspend fun getAthleteGameLog(
        @Path("athleteId") athleteId: String
    ): AthleteGameLogResponse

    @GET("apis/site/v3/sports/basketball/nba/leaders")
    suspend fun getLeagueLeaders(): NbaLeadersResponse

    @GET("apis/common/v3/search")
    suspend fun searchNbaPlayers(
        @Query("query") query: String,
        @Query("limit") limit: Int = 15,
        @Query("type") type: String = "player",
        @Query("sport") sport: String = "basketball",
        @Query("league") league: String = "nba"
    ): EspnSearchResponse
}

interface EspnCoreApiService {

    @GET("v2/sports/basketball/leagues/nba/seasons/{season}/types/2/teams/{teamId}/statistics")
    suspend fun getCoreTeamStatistics(
        @Path("season") season: Int,
        @Path("teamId") teamId: String
    ): CoreTeamStatisticsResponse

    @GET("v2/sports/basketball/leagues/nba/athletes/{athleteId}")
    suspend fun getCoreAthlete(
        @Path("athleteId") athleteId: String
    ): CoreAthleteDetail
}
