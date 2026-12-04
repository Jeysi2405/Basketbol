package com.basketbol.app

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class ScoreboardResponse(
    val events: List<NbaEvent> = emptyList()
)

data class NbaEvent(
    val id: String = "",
    val date: String = "",
    val name: String = "",
    val shortName: String = "",
    val competitions: List<Competition> = emptyList(),
    val status: GameStatus? = null
)

data class Competition(
    val competitors: List<Competitor> = emptyList()
)

data class Competitor(
    val homeAway: String = "", // "home" o "away"
    val score: String = "0",
    val team: TeamInfo = TeamInfo(),
    val records: List<TeamRecord> = emptyList()
)

data class TeamRecord(
    val summary: String = "" // hal. "10-6"
)

data class TeamInfo(
    val id: String = "",
    val displayName: String = "",
    val abbreviation: String = "",
    val logo: String = ""
)

data class GameStatus(
    val displayClock: String = "",
    val period: Int = 0,
    val type: StatusType = StatusType()
)

data class StatusType(
    val state: String = "",        // "pre", "in" (live), o "post"
    val shortDetail: String = ""   // hal. "Q4 2:15", "Final", "8:00 AM"
)

internal fun parseEspnIsoDateMillis(isoDate: String): Long? {
    if (isoDate.isBlank()) return null
    val utc = TimeZone.getTimeZone("UTC")
    val formats = listOf("yyyy-MM-dd'T'HH:mm'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
    for (pattern in formats) {
        val parsed = runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = utc
            }.parse(isoDate)?.time
        }.getOrNull()
        if (parsed != null) return parsed
    }
    return null
}