package com.basketbol.app

import android.content.Context
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken

data class FavoriteTeamItem(
    val id: String = "",
    val name: String = "",
    val abbr: String = "",
    val logo: String = ""
)

data class FavoritePlayerItem(
    val id: String = "",
    val name: String = "",
    val teamId: String = "",
    val teamAbbr: String = "",
    val avatar: String = ""
)

data class UserProfile(
    val displayName: String = "",
    val favoriteTeamId: String = "",
    val favoriteTeamName: String = "",
    val favoriteTeamAbbr: String = "",
    val favoriteTeamLogo: String = "",
    val favoritePlayerId: String = "",
    val favoritePlayerName: String = "",
    val favoritePlayerTeamId: String = "",
    val favoritePlayerTeamAbbr: String = "",
    val favoritePlayerAvatar: String = "",
    val favoriteTeams: List<FavoriteTeamItem> = emptyList(),
    val favoritePlayers: List<FavoritePlayerItem> = emptyList(),
    val notifyOnGame: Boolean = true,
    val notifyTipoff: Boolean = true,
    val notifyLiveStart: Boolean = true,
    val notifyCloseFourth: Boolean = true,
    val notifyFinalScore: Boolean = true
) {
    fun resolvedFavoriteTeams(): List<FavoriteTeamItem> {
        val base = favoriteTeams.filter { it.id.isNotBlank() }
        if (base.isNotEmpty()) return base
        return if (favoriteTeamId.isNotBlank()) {
            listOf(
                FavoriteTeamItem(
                    id = favoriteTeamId,
                    name = favoriteTeamName,
                    abbr = favoriteTeamAbbr,
                    logo = favoriteTeamLogo
                )
            )
        } else {
            emptyList()
        }
    }

    fun resolvedFavoritePlayers(): List<FavoritePlayerItem> {
        val base = favoritePlayers.filter { it.id.isNotBlank() }
        if (base.isNotEmpty()) return base
        return if (favoritePlayerId.isNotBlank()) {
            listOf(
                FavoritePlayerItem(
                    id = favoritePlayerId,
                    name = favoritePlayerName,
                    teamId = favoritePlayerTeamId,
                    teamAbbr = favoritePlayerTeamAbbr,
                    avatar = favoritePlayerAvatar
                )
            )
        } else {
            emptyList()
        }
    }

    fun allFavoriteTeamIds(): Set<String> = buildSet {
        if (favoriteTeamId.isNotBlank()) add(favoriteTeamId)
        favoriteTeams.forEach { if (it.id.isNotBlank()) add(it.id) }
    }

    fun allFollowedAlertTeamIds(): Set<String> = buildSet {
        addAll(allFavoriteTeamIds())
        if (favoritePlayerTeamId.isNotBlank()) add(favoritePlayerTeamId)
        favoritePlayers.forEach { if (it.teamId.isNotBlank()) add(it.teamId) }
    }
}

data class ProfileBackup(
    val schemaVersion: Int = 2,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val profile: UserProfile = UserProfile(),
    val settings: AppSettings = AppSettings()
)

private val backupGson by lazy {
    GsonBuilder().setPrettyPrinting().create()
}

internal fun serializeProfileBackup(
    profile: UserProfile,
    settings: AppSettings,
    exportedAtMillis: Long = System.currentTimeMillis()
): String {
    val backup = ProfileBackup(
        schemaVersion = 2,
        exportedAtMillis = exportedAtMillis,
        profile = profile,
        settings = settings
    )
    return backupGson.toJson(backup)
}

internal fun deserializeProfileBackup(json: String): Result<ProfileBackup> {
    return runCatching {
        val parsed = backupGson.fromJson(json, ProfileBackup::class.java)
            ?: error("Invalid backup file")
        val trimmedName = parsed.profile.displayName.trim()
        if (trimmedName.isEmpty()) {
            error("Backup file does not contain a valid profile")
        }
        parsed.copy(profile = parsed.profile.copy(displayName = trimmedName))
    }
}

class UserProfileRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): UserProfile? {
        if (!prefs.getBoolean(KEY_EXISTS, false)) return null
        val name = prefs.getString(KEY_DISPLAY_NAME, "").orEmpty()
        if (name.isBlank()) return null

        val primaryTeamId = prefs.getString(KEY_FAV_ID, "").orEmpty()
        val primaryTeamName = prefs.getString(KEY_FAV_NAME, "").orEmpty()
        val primaryTeamAbbr = prefs.getString(KEY_FAV_ABBR, "").orEmpty()
        val primaryTeamLogo = prefs.getString(KEY_FAV_LOGO, "").orEmpty()
        val primaryPlayerId = prefs.getString(KEY_FAV_PLAYER_ID, "").orEmpty()
        val primaryPlayerName = prefs.getString(KEY_FAV_PLAYER_NAME, "").orEmpty()
        val primaryPlayerTeamId = prefs.getString(KEY_FAV_PLAYER_TEAM_ID, "").orEmpty()
        val primaryPlayerTeamAbbr = prefs.getString(KEY_FAV_PLAYER_TEAM_ABBR, "").orEmpty()
        val primaryPlayerAvatar = prefs.getString(KEY_FAV_PLAYER_AVATAR, "").orEmpty()

        val savedTeams = runCatching {
            val raw = prefs.getString(KEY_FAV_TEAMS_JSON, null)
            if (raw.isNullOrBlank()) {
                emptyList()
            } else {
                val type = object : TypeToken<List<FavoriteTeamItem>>() {}.type
                backupGson.fromJson<List<FavoriteTeamItem>>(raw, type).orEmpty()
            }
        }.getOrDefault(emptyList()).ifEmpty {
            if (primaryTeamId.isNotBlank()) {
                listOf(FavoriteTeamItem(primaryTeamId, primaryTeamName, primaryTeamAbbr, primaryTeamLogo))
            } else {
                emptyList()
            }
        }

        val savedPlayers = runCatching {
            val raw = prefs.getString(KEY_FAV_PLAYERS_JSON, null)
            if (raw.isNullOrBlank()) {
                emptyList()
            } else {
                val type = object : TypeToken<List<FavoritePlayerItem>>() {}.type
                backupGson.fromJson<List<FavoritePlayerItem>>(raw, type).orEmpty()
            }
        }.getOrDefault(emptyList()).ifEmpty {
            if (primaryPlayerId.isNotBlank()) {
                listOf(
                    FavoritePlayerItem(
                        id = primaryPlayerId,
                        name = primaryPlayerName,
                        teamId = primaryPlayerTeamId,
                        teamAbbr = primaryPlayerTeamAbbr,
                        avatar = primaryPlayerAvatar
                    )
                )
            } else {
                emptyList()
            }
        }

        return UserProfile(
            displayName = name,
            favoriteTeamId = primaryTeamId,
            favoriteTeamName = primaryTeamName,
            favoriteTeamAbbr = primaryTeamAbbr,
            favoriteTeamLogo = primaryTeamLogo,
            favoritePlayerId = primaryPlayerId,
            favoritePlayerName = primaryPlayerName,
            favoritePlayerTeamId = primaryPlayerTeamId,
            favoritePlayerTeamAbbr = primaryPlayerTeamAbbr,
            favoritePlayerAvatar = primaryPlayerAvatar,
            favoriteTeams = savedTeams,
            favoritePlayers = savedPlayers,
            notifyOnGame = prefs.getBoolean(KEY_NOTIFY_ON_GAME, true),
            notifyTipoff = prefs.getBoolean(KEY_NOTIFY_TIPOFF, true),
            notifyLiveStart = prefs.getBoolean(KEY_NOTIFY_LIVE_START, true),
            notifyCloseFourth = prefs.getBoolean(KEY_NOTIFY_CLOSE_FOURTH, true),
            notifyFinalScore = prefs.getBoolean(KEY_NOTIFY_FINAL_SCORE, true)
        )
    }

    fun save(profile: UserProfile) {
        val teamsList = profile.resolvedFavoriteTeams()
        val playersList = profile.resolvedFavoritePlayers()
        val primaryTeam = teamsList.firstOrNull()
        val primaryPlayer = playersList.firstOrNull()

        prefs.edit()
            .putBoolean(KEY_EXISTS, true)
            .putString(KEY_DISPLAY_NAME, profile.displayName.trim())
            .putString(KEY_FAV_ID, primaryTeam?.id.orEmpty())
            .putString(KEY_FAV_NAME, primaryTeam?.name.orEmpty())
            .putString(KEY_FAV_ABBR, primaryTeam?.abbr.orEmpty())
            .putString(KEY_FAV_LOGO, primaryTeam?.logo.orEmpty())
            .putString(KEY_FAV_PLAYER_ID, primaryPlayer?.id.orEmpty())
            .putString(KEY_FAV_PLAYER_NAME, primaryPlayer?.name.orEmpty())
            .putString(KEY_FAV_PLAYER_TEAM_ID, primaryPlayer?.teamId.orEmpty())
            .putString(KEY_FAV_PLAYER_TEAM_ABBR, primaryPlayer?.teamAbbr.orEmpty())
            .putString(KEY_FAV_PLAYER_AVATAR, primaryPlayer?.avatar.orEmpty())
            .putString(KEY_FAV_TEAMS_JSON, backupGson.toJson(teamsList))
            .putString(KEY_FAV_PLAYERS_JSON, backupGson.toJson(playersList))
            .putBoolean(KEY_NOTIFY_ON_GAME, profile.notifyOnGame)
            .putBoolean(KEY_NOTIFY_TIPOFF, profile.notifyTipoff)
            .putBoolean(KEY_NOTIFY_LIVE_START, profile.notifyLiveStart)
            .putBoolean(KEY_NOTIFY_CLOSE_FOURTH, profile.notifyCloseFourth)
            .putBoolean(KEY_NOTIFY_FINAL_SCORE, profile.notifyFinalScore)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "basketbol_profile"
        private const val KEY_EXISTS = "profile_exists"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_FAV_ID = "favorite_team_id"
        private const val KEY_FAV_NAME = "favorite_team_name"
        private const val KEY_FAV_ABBR = "favorite_team_abbr"
        private const val KEY_FAV_LOGO = "favorite_team_logo"
        private const val KEY_FAV_PLAYER_ID = "favorite_player_id"
        private const val KEY_FAV_PLAYER_NAME = "favorite_player_name"
        private const val KEY_FAV_PLAYER_TEAM_ID = "favorite_player_team_id"
        private const val KEY_FAV_PLAYER_TEAM_ABBR = "favorite_player_team_abbr"
        private const val KEY_FAV_PLAYER_AVATAR = "favorite_player_avatar"
        private const val KEY_FAV_TEAMS_JSON = "favorite_teams_json"
        private const val KEY_FAV_PLAYERS_JSON = "favorite_players_json"
        private const val KEY_NOTIFY_ON_GAME = "notify_on_game"
        private const val KEY_NOTIFY_TIPOFF = "notify_tipoff"
        private const val KEY_NOTIFY_LIVE_START = "notify_live_start"
        private const val KEY_NOTIFY_CLOSE_FOURTH = "notify_close_fourth"
        private const val KEY_NOTIFY_FINAL_SCORE = "notify_final_score"
    }
}
