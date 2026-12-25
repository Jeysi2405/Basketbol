package com.basketbol.app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

data class ScoreboardResponse(
    val events: List<NbaEvent> = emptyList()
)

data class NbaEvent(
    val id: String = "",
    val date: String = "",
    val name: String = "",
    val shortName: String = "",
    val season: EventSeason? = null,
    val competitions: List<Competition> = emptyList(),
    val status: GameStatus? = null
)

data class EventSeason(
    val year: Int = 0,
    val type: Int = 0
)

data class Competition(
    val competitors: List<Competitor> = emptyList(),
    val venue: CompetitionVenue? = null,
    val type: CompetitionType? = null,
    val notes: List<CompetitionNote> = emptyList(),
    val series: PlayoffSeries? = null
)

data class CompetitionType(
    val abbreviation: String = ""
)

data class CompetitionNote(
    val headline: String = ""
)

data class PlayoffSeries(
    val type: String = "",
    val title: String = "",
    val summary: String = "",
    val completed: Boolean = false,
    val totalCompetitions: Int = 7,
    val competitors: List<SeriesCompetitor> = emptyList()
)

data class SeriesCompetitor(
    val id: String = "",
    val wins: Int = 0,
    val ties: Int = 0
)

data class CompetitionVenue(
    val fullName: String = "",
    val address: VenueAddress? = null
)

data class VenueAddress(
    val city: String = "",
    val state: String = ""
)

data class Competitor(
    val homeAway: String = "", // "home" o "away"
    val score: String = "0",
    val winner: Boolean? = null,
    val team: TeamInfo = TeamInfo(),
    val records: List<TeamRecord> = emptyList(),
    val leaders: List<LeaderCategory> = emptyList()
)

data class LeaderCategory(
    val name: String = "",
    val shortDisplayName: String = "",
    val leaders: List<LeaderEntry> = emptyList()
)

data class LeaderEntry(
    val displayValue: String = "",
    val athlete: LeaderAthlete? = null
)

data class LeaderAthlete(
    val id: String = "",
    val displayName: String = "",
    val shortName: String = "",
    val headshot: String = ""
)

data class PlayerToWatch(
    val teamAbbr: String,
    val playerName: String,
    val statLine: String,
    val headshot: String = "",
    val isFromLastGame: Boolean = true
)

internal data class CompletedGameLeader(
    val eventId: String,
    val eventMillis: Long,
    val player: PlayerToWatch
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
private val UTC_TIME_ZONE: TimeZone = TimeZone.getTimeZone("UTC")

private val isoDateCache = ConcurrentHashMap<String, Long>()
private val phTimeCache = ConcurrentHashMap<String, String>()
private val phDayKeyCache = ConcurrentHashMap<String, String>()

private val utcParsers = object : ThreadLocal<List<SimpleDateFormat>>() {
    override fun initialValue(): List<SimpleDateFormat> = listOf(
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'", Locale.US).apply { timeZone = UTC_TIME_ZONE },
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = UTC_TIME_ZONE },
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = UTC_TIME_ZONE },
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = UTC_TIME_ZONE }
    )
}

private val phTimeFormatter = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat =
        SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = PH_TIME_ZONE }
}

private val phDayKeyFormatter = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = PH_TIME_ZONE }
}

internal fun parseEspnIsoDateMillis(isoDate: String): Long? {
    if (isoDate.isBlank()) return null
    isoDateCache[isoDate]?.let { return it }
    val normalized = isoDate.trim()
        .replace("+00:00", "Z")
        .replace("+0000", "Z")
    val parsers = utcParsers.get().orEmpty()
    for (formatter in parsers) {
        val parsed = runCatching { formatter.parse(normalized)?.time }.getOrNull()
        if (parsed != null) {
            if (isoDateCache.size > 2000) isoDateCache.clear()
            isoDateCache[isoDate] = parsed
            return parsed
        }
    }
    return null
}

internal fun formatScheduleTime(
    isoDate: String,
    timeZone: TimeZone = PH_TIME_ZONE
): String {
    if (isoDate.isBlank()) return ""
    val cacheKey = "${timeZone.id}|$isoDate"
    phTimeCache[cacheKey]?.let { return it }
    val millis = parseEspnIsoDateMillis(isoDate) ?: return ""
    val formatted = if (timeZone.id == PH_TIME_ZONE.id) {
        phTimeFormatter.get()?.format(Date(millis)).orEmpty()
    } else {
        SimpleDateFormat("h:mm a", Locale.US).apply {
            this.timeZone = timeZone
        }.format(Date(millis))
    }
    if (phTimeCache.size > 2000) phTimeCache.clear()
    phTimeCache[cacheKey] = formatted
    return formatted
}

internal fun formatPhScheduleTime(isoDate: String): String =
    formatScheduleTime(isoDate, PH_TIME_ZONE)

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

internal fun formatPhDateSubtitle(isoDate: String): String {
    val millis = parseEspnIsoDateMillis(isoDate) ?: return ""
    return SimpleDateFormat("EEE, MMM d", Locale.US).apply {
        timeZone = PH_TIME_ZONE
    }.format(Date(millis))
}

internal fun formatCourtLabel(competition: Competition?, homeTeam: Competitor?): String {
    val venueName = competition?.venue?.fullName?.trim().orEmpty()
    val homeAbbr = homeTeam?.team?.abbreviation?.trim().orEmpty()
    val homeName = homeTeam?.team?.displayName?.trim().orEmpty()
    return when {
        venueName.isNotEmpty() && homeAbbr.isNotEmpty() -> "$venueName ($homeAbbr Home)"
        venueName.isNotEmpty() -> venueName
        homeName.isNotEmpty() -> "$homeName Home Court"
        homeAbbr.isNotEmpty() -> "$homeAbbr Home Court"
        else -> ""
    }
}

internal fun compactStatLine(raw: String): String {
    return raw.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString(", ")
}

internal fun extractBestPlayerFromCompetitor(
    competitor: Competitor,
    isFromLastGame: Boolean
): PlayerToWatch? {
    val preferredOrder = listOf("rating", "points", "pointsPerGame")
    val category = preferredOrder.firstNotNullOfOrNull { key ->
        competitor.leaders.firstOrNull {
            it.name.equals(key, ignoreCase = true) && it.leaders.isNotEmpty()
        }
    } ?: competitor.leaders.firstOrNull { it.leaders.isNotEmpty() } ?: return null

    val entry = category.leaders.firstOrNull { it.athlete != null } ?: return null
    val athlete = entry.athlete ?: return null
    val playerName = athlete.shortName.ifBlank { athlete.displayName }.trim()
    if (playerName.isEmpty()) return null

    val rawDisplay = entry.displayValue.trim()
    val statLine = when {
        category.name.equals("points", ignoreCase = true) &&
            rawDisplay.isNotEmpty() &&
            !rawDisplay.contains("PTS", ignoreCase = true) -> "$rawDisplay PTS"
        category.name.equals("pointsPerGame", ignoreCase = true) &&
            rawDisplay.isNotEmpty() &&
            !rawDisplay.contains("PPG", ignoreCase = true) -> "$rawDisplay PPG"
        else -> compactStatLine(rawDisplay)
    }

    val teamAbbr = competitor.team.abbreviation.ifBlank { competitor.team.displayName }
    return PlayerToWatch(
        teamAbbr = teamAbbr,
        playerName = playerName,
        statLine = statLine,
        headshot = athlete.headshot,
        isFromLastGame = isFromLastGame
    )
}

internal fun buildLastGameLeaderIndex(events: List<NbaEvent>): Map<String, List<CompletedGameLeader>> {
    val index = mutableMapOf<String, MutableList<CompletedGameLeader>>()
    for (event in events) {
        if (event.status?.type?.state != "post") continue
        val eventMillis = parseEspnIsoDateMillis(event.date) ?: Long.MIN_VALUE
        val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
        for (competitor in competitors) {
            val teamId = competitor.team.id
            if (teamId.isBlank()) continue
            val player = extractBestPlayerFromCompetitor(competitor, isFromLastGame = true) ?: continue
            index.getOrPut(teamId) { mutableListOf() }.add(
                CompletedGameLeader(
                    eventId = event.id,
                    eventMillis = eventMillis,
                    player = player
                )
            )
        }
    }
    return index.mapValues { (_, list) -> list.sortedByDescending { it.eventMillis } }
}

internal fun resolvePlayerToWatch(
    event: NbaEvent,
    competitor: Competitor?,
    lastGameIndex: Map<String, List<CompletedGameLeader>>
): PlayerToWatch? {
    if (competitor == null) return null
    if (event.status?.type?.state == "post") {
        return extractBestPlayerFromCompetitor(competitor, isFromLastGame = false)
    }
    val eventMillis = parseEspnIsoDateMillis(event.date)
    val lastGame = lastGameIndex[competitor.team.id]?.firstOrNull { entry ->
        entry.eventId != event.id && (eventMillis == null || entry.eventMillis < eventMillis)
    }
    return lastGame?.player ?: extractBestPlayerFromCompetitor(competitor, isFromLastGame = false)
}

data class CalendarDayItem(
    val dayKey: String,
    val weekdayShort: String,
    val dayNumber: String,
    val monthShort: String,
    val primaryLabel: String,
    val dateLabel: String,
    val fullLabel: String,
    val isToday: Boolean
)

internal fun formatDayKey(
    isoDate: String,
    timeZone: TimeZone = PH_TIME_ZONE
): String {
    if (isoDate.isBlank()) return ""
    val cacheKey = "${timeZone.id}|$isoDate"
    phDayKeyCache[cacheKey]?.let { return it }
    val millis = parseEspnIsoDateMillis(isoDate) ?: return ""
    val key = if (timeZone.id == PH_TIME_ZONE.id) {
        phDayKeyFormatter.get()?.format(Date(millis)).orEmpty()
    } else {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }.format(Date(millis))
    }
    if (phDayKeyCache.size > 2000) phDayKeyCache.clear()
    phDayKeyCache[cacheKey] = key
    return key
}

internal fun formatPhDayKey(isoDate: String): String =
    formatDayKey(isoDate, PH_TIME_ZONE)

internal fun todayDayKey(
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = PH_TIME_ZONE
): String {
    return if (timeZone.id == PH_TIME_ZONE.id) {
        phDayKeyFormatter.get()?.format(Date(nowMillis)).orEmpty()
    } else {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }.format(Date(nowMillis))
    }
}

internal fun todayPhDayKey(nowMillis: Long = System.currentTimeMillis()): String =
    todayDayKey(nowMillis, PH_TIME_ZONE)

internal fun buildCalendarDays(
    events: List<NbaEvent>,
    nowMillis: Long = System.currentTimeMillis(),
    daysBefore: Int = 14,
    daysAfter: Int = 14,
    timeZone: TimeZone = PH_TIME_ZONE
): List<CalendarDayItem> {
    val keyFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
    val weekdayFormatter = SimpleDateFormat("EEE", Locale.US).apply { this.timeZone = timeZone }
    val dayNumFormatter = SimpleDateFormat("d", Locale.US).apply { this.timeZone = timeZone }
    val monthFormatter = SimpleDateFormat("MMM", Locale.US).apply { this.timeZone = timeZone }
    val fullDateFormatter = SimpleDateFormat("EEE, MMM d", Locale.US).apply { this.timeZone = timeZone }
    val fullWeekdayFormatter = SimpleDateFormat("EEEE", Locale.US).apply { this.timeZone = timeZone }

    val baseCal = Calendar.getInstance(timeZone).apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayMillis = baseCal.timeInMillis

    var minOffset = -daysBefore
    var maxOffset = daysAfter
    val dayMs = 24L * 60 * 60 * 1000
    for (event in events) {
        val millis = parseEspnIsoDateMillis(event.date) ?: continue
        val eventCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = ((eventCal.timeInMillis - todayMillis) / dayMs).toInt()
        if (diffDays in -45..45) {
            if (diffDays < minOffset) minOffset = diffDays
            if (diffDays > maxOffset) maxOffset = diffDays
        }
    }

    return (minOffset..maxOffset).map { offset ->
        val cal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
        val date = cal.time
        val dayKey = keyFormatter.format(date)
        val weekday = weekdayFormatter.format(date).uppercase(Locale.US)
        val dayNum = dayNumFormatter.format(date)
        val month = monthFormatter.format(date).uppercase(Locale.US)
        val fullDate = fullDateFormatter.format(date)
        val fullWeekday = fullWeekdayFormatter.format(date).uppercase(Locale.US)
        val isToday = offset == 0
        val primaryLabel = when (offset) {
            0 -> "TODAY"
            1 -> "TOMORROW"
            -1 -> "YESTERDAY"
            else -> fullWeekday
        }
        val fullLabel = "$primaryLabel $fullDate"
        CalendarDayItem(
            dayKey = dayKey,
            weekdayShort = if (isToday) "TODAY" else weekday,
            dayNumber = dayNum,
            monthShort = month,
            primaryLabel = primaryLabel,
            dateLabel = fullDate,
            fullLabel = fullLabel,
            isToday = isToday
        )
    }
}