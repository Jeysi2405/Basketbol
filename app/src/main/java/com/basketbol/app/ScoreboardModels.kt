package com.basketbol.app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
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

internal val PH_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Manila")

internal fun parseEspnIsoDateMillis(isoDate: String): Long? {
    if (isoDate.isBlank()) return null
    val utc = TimeZone.getTimeZone("UTC")
    val formats = listOf(
        "yyyy-MM-dd'T'HH:mm'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss"
    )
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

internal fun formatPhScheduleTime(isoDate: String): String {
    val millis = parseEspnIsoDateMillis(isoDate) ?: return ""
    val formatter = SimpleDateFormat("h:mm a", Locale.US).apply {
        timeZone = PH_TIME_ZONE
    }
    return formatter.format(Date(millis))
}

internal fun formatPhDateHeader(
    isoDate: String,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val millis = parseEspnIsoDateMillis(isoDate) ?: return ""
    val eventCal = Calendar.getInstance(PH_TIME_ZONE).apply { timeInMillis = millis }
    val todayCal = Calendar.getInstance(PH_TIME_ZONE).apply { timeInMillis = nowMillis }
    val tomorrowCal = Calendar.getInstance(PH_TIME_ZONE).apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, 1)
    }
    val yesterdayCal = Calendar.getInstance(PH_TIME_ZONE).apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, -1)
    }

    fun Calendar.sameDayAs(other: Calendar): Boolean =
        get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
            get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

    return when {
        eventCal.sameDayAs(todayCal) -> "TODAY"
        eventCal.sameDayAs(tomorrowCal) -> "TOMORROW"
        eventCal.sameDayAs(yesterdayCal) -> "YESTERDAY"
        else -> SimpleDateFormat("EEE, MMM d", Locale.US).apply {
            timeZone = PH_TIME_ZONE
        }.format(Date(millis)).uppercase(Locale.US)
    }
}