package com.basketbol.app

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.util.Locale

enum class JerseyCategory(val label: String) {
    CURRENT("2026–27 Latest"),
    RECENT_NIKE("2023–26 Nike Era"),
    SPECIAL_ALT("Alternates & Specials"),
    ERA("Classic Eras")
}

data class TeamJersey(
    val name: String,
    val edition: String,
    val years: String,
    val category: JerseyCategory,
    val imageUrl: String,
    val description: String = ""
)

private data class ArchivedJerseyJson(
    @SerializedName("n") val name: String = "",
    @SerializedName("e") val edition: String = "",
    @SerializedName("y") val years: String = "",
    @SerializedName("c") val category: String = "ERA",
    @SerializedName("u") val url: String = "",
    @SerializedName("d") val description: String = ""
)

object TeamJerseyRepository {
    private const val ASSET_NAME = "nba_jerseys_archive.json"
    private val gson = Gson()

    @Volatile
    private var cached: Map<String, List<TeamJersey>>? = null

    fun loadAll(context: Context): Map<String, List<TeamJersey>> {
        cached?.let { return it }
        return synchronized(this) {
            cached?.let { return@synchronized it }
            val loaded = runCatching {
                context.assets.open(ASSET_NAME).bufferedReader().use { reader ->
                    val type = object : TypeToken<Map<String, List<ArchivedJerseyJson>>>() {}.type
                    val raw = gson.fromJson<Map<String, List<ArchivedJerseyJson>>>(reader, type).orEmpty()
                    raw.mapValues { (_, list) ->
                        list.map { item ->
                            val cat = when (item.category) {
                                "CURRENT" -> JerseyCategory.CURRENT
                                "RECENT_NIKE" -> JerseyCategory.RECENT_NIKE
                                "SPECIAL_ALT" -> JerseyCategory.SPECIAL_ALT
                                else -> JerseyCategory.ERA
                            }
                            TeamJersey(
                                name = item.name,
                                edition = item.edition,
                                years = item.years,
                                category = cat,
                                imageUrl = item.url,
                                description = item.description
                            )
                        }
                    }
                }
            }.getOrDefault(emptyMap())
            cached = loaded
            loaded
        }
    }

    fun getForTeam(context: Context, abbreviation: String): List<TeamJersey> {
        val canon = TeamHistoryRepository.normalizeCanonicalAbbr(abbreviation)
        return loadAll(context)[canon].orEmpty()
    }
}

fun getTeamJerseys(context: Context, abbreviation: String): List<TeamJersey> {
    return TeamJerseyRepository.getForTeam(context, abbreviation)
}
