package com.basketbol.app

import android.content.Context
import com.google.gson.GsonBuilder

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
    val notifyOnGame: Boolean = true
)

data class ProfileBackup(
    val schemaVersion: Int = 1,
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
        schemaVersion = 1,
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
        return UserProfile(
            displayName = name,
            favoriteTeamId = prefs.getString(KEY_FAV_ID, "").orEmpty(),
            favoriteTeamName = prefs.getString(KEY_FAV_NAME, "").orEmpty(),
            favoriteTeamAbbr = prefs.getString(KEY_FAV_ABBR, "").orEmpty(),
            favoriteTeamLogo = prefs.getString(KEY_FAV_LOGO, "").orEmpty(),
            favoritePlayerId = prefs.getString(KEY_FAV_PLAYER_ID, "").orEmpty(),
            favoritePlayerName = prefs.getString(KEY_FAV_PLAYER_NAME, "").orEmpty(),
            favoritePlayerTeamId = prefs.getString(KEY_FAV_PLAYER_TEAM_ID, "").orEmpty(),
            favoritePlayerTeamAbbr = prefs.getString(KEY_FAV_PLAYER_TEAM_ABBR, "").orEmpty(),
            favoritePlayerAvatar = prefs.getString(KEY_FAV_PLAYER_AVATAR, "").orEmpty(),
            notifyOnGame = prefs.getBoolean(KEY_NOTIFY_ON_GAME, true)
        )
    }

    fun save(profile: UserProfile) {
        prefs.edit()
            .putBoolean(KEY_EXISTS, true)
            .putString(KEY_DISPLAY_NAME, profile.displayName.trim())
            .putString(KEY_FAV_ID, profile.favoriteTeamId)
            .putString(KEY_FAV_NAME, profile.favoriteTeamName)
            .putString(KEY_FAV_ABBR, profile.favoriteTeamAbbr)
            .putString(KEY_FAV_LOGO, profile.favoriteTeamLogo)
            .putString(KEY_FAV_PLAYER_ID, profile.favoritePlayerId)
            .putString(KEY_FAV_PLAYER_NAME, profile.favoritePlayerName)
            .putString(KEY_FAV_PLAYER_TEAM_ID, profile.favoritePlayerTeamId)
            .putString(KEY_FAV_PLAYER_TEAM_ABBR, profile.favoritePlayerTeamAbbr)
            .putString(KEY_FAV_PLAYER_AVATAR, profile.favoritePlayerAvatar)
            .putBoolean(KEY_NOTIFY_ON_GAME, profile.notifyOnGame)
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
        private const val KEY_NOTIFY_ON_GAME = "notify_on_game"
    }
}
