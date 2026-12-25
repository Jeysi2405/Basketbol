package com.basketbol.app

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class CachedStandingsBundle(
    val conferences: List<ConferenceStandings> = emptyList(),
    val nbaCupConferences: List<ConferenceStandings> = emptyList()
)

class OfflineCacheRepository(context: Context) {

    private val cacheDir = File(context.filesDir, "offline_cache").apply { mkdirs() }
    private val gson = Gson()

    private val eventsFile = File(cacheDir, "events.json")
    private val standingsFile = File(cacheDir, "standings.json")
    private val teamsFile = File(cacheDir, "teams.json")

    fun loadEvents(): List<NbaEvent> = runCatching {
        if (!eventsFile.exists()) return emptyList()
        val type = object : TypeToken<List<NbaEvent>>() {}.type
        gson.fromJson<List<NbaEvent>>(eventsFile.readText(), type).orEmpty()
    }.getOrDefault(emptyList())

    fun saveEvents(events: List<NbaEvent>) {
        if (events.isEmpty()) return
        runCatching {
            writeAtomically(eventsFile, gson.toJson(events))
        }
    }

    fun loadStandings(): CachedStandingsBundle = runCatching {
        if (!standingsFile.exists()) return CachedStandingsBundle()
        gson.fromJson(standingsFile.readText(), CachedStandingsBundle::class.java)
            ?: CachedStandingsBundle()
    }.getOrDefault(CachedStandingsBundle())

    fun saveStandings(
        conferences: List<ConferenceStandings>,
        nbaCupConferences: List<ConferenceStandings>
    ) {
        if (conferences.isEmpty() && nbaCupConferences.isEmpty()) return
        runCatching {
            val bundle = CachedStandingsBundle(
                conferences = conferences,
                nbaCupConferences = nbaCupConferences
            )
            writeAtomically(standingsFile, gson.toJson(bundle))
        }
    }

    fun loadTeams(): List<NbaTeamInfo> = runCatching {
        if (!teamsFile.exists()) return emptyList()
        val type = object : TypeToken<List<NbaTeamInfo>>() {}.type
        gson.fromJson<List<NbaTeamInfo>>(teamsFile.readText(), type).orEmpty()
    }.getOrDefault(emptyList())

    fun saveTeams(teams: List<NbaTeamInfo>) {
        if (teams.isEmpty()) return
        runCatching {
            writeAtomically(teamsFile, gson.toJson(teams))
        }
    }

    private fun writeAtomically(target: File, content: String) {
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(content)
        if (!tmp.renameTo(target)) {
            target.writeText(content)
            tmp.delete()
        }
    }
}
