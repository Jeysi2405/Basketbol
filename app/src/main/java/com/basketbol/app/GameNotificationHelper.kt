package com.basketbol.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.TimeZone

object GameNotificationHelper {

    const val EXTRA_OPEN_GAME_ID = "extra_open_game_id"

    private const val CHANNEL_ID = "basketbol_game_alerts"
    private const val PREFS_NAME = "basketbol_notified_games"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Game Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when your favorite team or player has a game"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun checkAndNotify(
        context: Context,
        profile: UserProfile?,
        events: List<NbaEvent>,
        timeZone: TimeZone = PH_TIME_ZONE
    ) {
        if (profile == null || !profile.notifyOnGame) return
        val favTeamId = profile.favoriteTeamId
        val favPlayerTeamId = profile.favoritePlayerTeamId
        if (favTeamId.isBlank() && favPlayerTeamId.isBlank()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context)
        val todayKey = todayDayKey(timeZone = timeZone)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        for (event in events) {
            val state = event.status?.type?.state.orEmpty()
            if (state != "in" && (state != "pre" || formatDayKey(event.date, timeZone) != todayKey)) {
                continue
            }

            val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
            val teamIds = competitors.map { it.team.id }.toSet()
            val matchesTeam = favTeamId.isNotBlank() && favTeamId in teamIds
            val matchesPlayerTeam = favPlayerTeamId.isNotBlank() && favPlayerTeamId in teamIds
            if (!matchesTeam && !matchesPlayerTeam) continue

            val dedupeKey = "${event.id}_$state"
            if (prefs.getBoolean(dedupeKey, false)) continue

            val away = competitors.find { it.homeAway == "away" }
            val home = competitors.find { it.homeAway == "home" }
            val awayAbbr = away?.team?.abbreviation ?: "AWY"
            val homeAbbr = home?.team?.abbreviation ?: "HME"

            val title = when {
                state == "in" && matchesPlayerTeam && profile.favoritePlayerName.isNotBlank() ->
                    "LIVE: ${profile.favoritePlayerName} ($awayAbbr vs $homeAbbr)"
                state == "in" ->
                    "LIVE Game: $awayAbbr vs $homeAbbr"
                matchesPlayerTeam && profile.favoritePlayerName.isNotBlank() ->
                    "${profile.favoritePlayerName} Plays Today"
                else ->
                    "${profile.favoriteTeamAbbr.ifBlank { "Favorite Team" }} Game Today"
            }

            val body = if (state == "in") {
                "${away?.score ?: "0"} - ${home?.score ?: "0"} (${event.status?.type?.shortDetail ?: "Live"})"
            } else {
                val time = formatScheduleTime(event.date, timeZone)
                if (time.isNotEmpty()) "$awayAbbr @ $homeAbbr at $time" else "$awayAbbr @ $homeAbbr"
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_GAME_ID, event.id)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                event.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            runCatching {
                NotificationManagerCompat.from(context).notify(dedupeKey.hashCode(), notification)
                prefs.edit().putBoolean(dedupeKey, true).apply()
            }
        }
    }
}
