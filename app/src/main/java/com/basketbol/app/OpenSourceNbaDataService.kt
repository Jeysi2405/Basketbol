package com.basketbol.app

import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Open-source NBA data provider backed by community-maintained GitHub datasets
 * (sumitrodatta/bball-reference-datasets) for current-season roster fallbacks
 * and open historical season verification.
 */
object OpenSourceNbaDataService {

    private const val PLAYER_PER_GAME_CSV_URL =
        "https://raw.githubusercontent.com/sumitrodatta/bball-reference-datasets/master/Data/Player%20Per%20Game.csv"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var cachedCurrentSeasonCsvLines: List<String>? = null

    /**
     * Fetches the latest-season team roster from the open-source Basketball-Reference GitHub CSV.
     * Used automatically as a fallback if live ESPN roster fetches fail or return empty.
     */
    fun fetchOpenSourceTeamRoster(teamAbbr: String, targetSeason: Int = CURRENT_NBA_SEASON_YEAR): List<RosterAthlete> {
        val canonical = TeamHistoryRepository.normalizeCanonicalAbbr(teamAbbr)
        val bbrefAbbr = toBbrefAbbr(canonical)
        val lines = loadCurrentSeasonPlayerLines(targetSeason)
        if (lines.isEmpty()) return emptyList()

        return parseOpenSourceRosterFromCsv(
            csvLines = lines,
            bbrefTeamAbbr = bbrefAbbr,
            targetSeason = targetSeason
        )
    }

    internal fun parseOpenSourceRosterFromCsv(
        csvLines: List<String>,
        bbrefTeamAbbr: String,
        targetSeason: Int
    ): List<RosterAthlete> {
        if (csvLines.size < 2) return emptyList()
        val header = parseCsvLine(csvLines.first())
        val seasonIdx = header.indexOf("season")
        val playerIdx = header.indexOf("player")
        val idIdx = header.indexOf("player_id")
        val ageIdx = header.indexOf("age")
        val teamIdx = header.indexOf("team")
        val posIdx = header.indexOf("pos")
        if (seasonIdx == -1 || playerIdx == -1 || teamIdx == -1) return emptyList()

        val seenNames = HashSet<String>()
        val result = mutableListOf<RosterAthlete>()
        for (i in 1 until csvLines.size) {
            val cols = parseCsvLine(csvLines[i])
            if (cols.size <= maxOf(seasonIdx, playerIdx, teamIdx)) continue
            val season = cols[seasonIdx].toIntOrNull() ?: continue
            if (season != targetSeason) continue
            val team = cols[teamIdx].trim().uppercase(Locale.US)
            if (team != bbrefTeamAbbr) continue

            val name = cols[playerIdx].trim()
            if (name.isBlank() || !seenNames.add(name.lowercase(Locale.US))) continue
            val pos = cols.getOrNull(posIdx)?.trim().orEmpty()
            val age = cols.getOrNull(ageIdx)?.toIntOrNull()
            val playerId = cols.getOrNull(idIdx)?.trim().orEmpty()

            result.add(
                RosterAthlete(
                    id = playerId,
                    displayName = name,
                    shortName = name,
                    age = age,
                    position = if (pos.isNotBlank()) RosterPosition(abbreviation = pos, displayName = pos) else null,
                    status = RosterStatus(name = "Active")
                )
            )
        }
        return result.sortedBy { it.displayName }
    }

    private fun loadCurrentSeasonPlayerLines(targetSeason: Int): List<String> {
        cachedCurrentSeasonCsvLines?.let { return it }
        return runCatching {
            val request = Request.Builder()
                .url(PLAYER_PER_GAME_CSV_URL)
                .header("User-Agent", "HoopLive-Android")
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.charStream() ?: return emptyList()
                val targetPrefix = "$targetSeason,"
                val filtered = mutableListOf<String>()
                body.buffered().useLines { seq ->
                    var first = true
                    for (line in seq) {
                        if (first) {
                            filtered.add(line)
                            first = false
                            continue
                        }
                        if (line.startsWith(targetPrefix)) {
                            filtered.add(line)
                        } else if (filtered.size > 1) {
                            // CSV is sorted newest season first; stop reading once past current season
                            break
                        }
                    }
                }
                if (filtered.size > 1) {
                    cachedCurrentSeasonCsvLines = filtered
                }
                filtered
            }
        }.getOrDefault(emptyList())
    }

    internal fun toBbrefAbbr(canonicalAbbr: String): String = when (canonicalAbbr.uppercase(Locale.US)) {
        "BKN" -> "BRK"
        "CHA" -> "CHO"
        "PHX" -> "PHO"
        else -> canonicalAbbr.uppercase(Locale.US)
    }

    internal fun parseCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    out.add(cur.toString())
                    cur.setLength(0)
                }
                else -> cur.append(ch)
            }
        }
        out.add(cur.toString())
        return out
    }
}
