package com.basketbol.app

import android.content.Context

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class RefreshInterval(val label: String, val millis: Long?) {
    FIFTEEN_SEC("15s", 15_000L),
    TWENTY_SEC("20s", 20_000L),
    SIXTY_SEC("60s", 60_000L),
    OFF("Off", null)
}

enum class StartTabOption(val label: String, val tab: BasketbolTab) {
    GAMES("Games", BasketbolTab.GAMES),
    STANDINGS("Standings", BasketbolTab.STANDINGS),
    TEAMS("Teams", BasketbolTab.TEAMS)
}

data class AppSettings(
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val refreshInterval: RefreshInterval = RefreshInterval.TWENTY_SEC,
    val defaultStartTab: StartTabOption = StartTabOption.GAMES,
    val hideScores: Boolean = false
)

class SettingsRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val theme = prefs.getString(KEY_THEME, null)
            ?.let { name -> ThemePreference.entries.find { it.name == name } }
            ?: ThemePreference.SYSTEM

        val refresh = prefs.getString(KEY_REFRESH, null)
            ?.let { name -> RefreshInterval.entries.find { it.name == name } }
            ?: RefreshInterval.TWENTY_SEC

        val startTab = prefs.getString(KEY_START_TAB, null)
            ?.let { name -> StartTabOption.entries.find { it.name == name } }
            ?: StartTabOption.GAMES

        val hideScores = prefs.getBoolean(KEY_HIDE_SCORES, false)

        return AppSettings(
            theme = theme,
            refreshInterval = refresh,
            defaultStartTab = startTab,
            hideScores = hideScores
        )
    }

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.theme.name)
            .putString(KEY_REFRESH, settings.refreshInterval.name)
            .putString(KEY_START_TAB, settings.defaultStartTab.name)
            .putBoolean(KEY_HIDE_SCORES, settings.hideScores)
            .apply()
    }

    fun getLastSeenVersionCode(): Int = prefs.getInt(KEY_LAST_SEEN_VERSION, 0)

    fun setLastSeenVersionCode(versionCode: Int) {
        prefs.edit().putInt(KEY_LAST_SEEN_VERSION, versionCode).apply()
    }

    companion object {
        private const val PREFS_NAME = "basketbol_settings"
        private const val KEY_THEME = "theme"
        private const val KEY_REFRESH = "refresh_interval"
        private const val KEY_START_TAB = "start_tab"
        private const val KEY_HIDE_SCORES = "hide_scores"
        private const val KEY_LAST_SEEN_VERSION = "last_seen_version_code"
    }
}
