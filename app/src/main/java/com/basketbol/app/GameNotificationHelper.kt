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
import kotlin.math.abs

data class GameAlertPayload(
    val dedupeKey: String,
    val title: String,
    val body: String
)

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
                description = "Notifications for your followed teams and players"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    internal fun evaluateGameAlerts(
        profile: UserProfile,
        event: NbaEvent,
        todayKey: String,
        timeZone: TimeZone = PH_TIME_ZONE
    ): List<GameAlertPayload> {
        if (!profile.notifyOnGame) return emptyList()

        val followedTeams = profile.resolvedFavoriteTeams()
        val followedPlayers = profile.resolvedFavoritePlayers()
        val favTeamIds = profile.allFavoriteTeamIds()
        val playerTeamIds = followedPlayers.map { it.teamId }.filter { it.isNotBlank() }.toSet()
        if (favTeamIds.isEmpty() && playerTeamIds.isEmpty()) return emptyList()

        val competitors = event.competitions.firstOrNull()?.competitors.orEmpty()
        val eventTeamIds = competitors.map { it.team.id }.toSet()
        val matchedTeam = followedTeams.firstOrNull { it.id in eventTeamIds }
        val matchedPlayer = followedPlayers.firstOrNull { it.teamId in eventTeamIds }
        if (matchedTeam == null && matchedPlayer == null) return emptyList()

        val away = competitors.find { it.homeAway == "away" }
        val home = competitors.find { it.homeAway == "home" }
        val awayAbbr = away?.team?.abbreviation ?: "AWY"
        val homeAbbr = home?.team?.abbreviation ?: "HME"
        val awayScore = away?.score?.toIntOrNull()
        val homeScore = home?.score?.toIntOrNull()
        val state = event.status?.type?.state.orEmpty()
        val period = event.status?.period ?: 0
        val shortDetail = event.status?.type?.shortDetail.orEmpty()
        val isToday = formatDayKey(event.date, timeZone) == todayKey

        val subject = when {
            matchedPlayer != null && matchedPlayer.name.isNotBlank() -> matchedPlayer.name
            matchedTeam != null && matchedTeam.abbr.isNotBlank() -> matchedTeam.abbr
            else -> "$awayAbbr vs $homeAbbr"
        }

        val alerts = mutableListOf<GameAlertPayload>()

        // 1. Tipoff / Game-day reminder
        if (profile.notifyTipoff && state == "pre" && isToday) {
            val time = formatScheduleTime(event.date, timeZone)
            alerts.add(
                GameAlertPayload(
                    dedupeKey = "${event.id}_pre",
                    title = if (matchedPlayer != null) "$subject Plays Today" else "$subject Game Today",
                    body = if (time.isNotEmpty()) "$awayAbbr @ $homeAbbr at $time" else "$awayAbbr @ $homeAbbr"
                )
            )
        }

        // 2. Live start alert
        if (profile.notifyLiveStart && state == "in") {
            alerts.add(
                GameAlertPayload(
                    dedupeKey = "${event.id}_in",
                    title = "LIVE: $subject ($awayAbbr vs $homeAbbr)",
                    body = "${away?.score ?: "0"} - ${home?.score ?: "0"} (${shortDetail.ifBlank { "Live" }})"
                )
            )
        }

        // 3. Close 4th Quarter / OT crunch-time alert (within 6 points in Q4 or OT)
        if (profile.notifyCloseFourth &&
            state == "in" &&
            period >= 4 &&
            awayScore != null &&
            homeScore != null &&
            abs(awayScore - homeScore) <= 6
        ) {
            val periodLabel = if (period > 4) "OT" else "4th Qtr"
            alerts.add(
                GameAlertPayload(
                    dedupeKey = "${event.id}_clutch",
                    title = "CRUNCH TIME ($periodLabel): $awayAbbr vs $homeAbbr",
                    body = "$awayAbbr $awayScore - $homeScore $homeAbbr (${shortDetail.ifBlank { periodLabel }})"
                )
            )
        }

        // 4. Final score alert
        if (profile.notifyFinalScore && state == "post" && isToday) {
            alerts.add(
                GameAlertPayload(
                    dedupeKey = "${event.id}_post",
                    title = "FINAL: $awayAbbr ${away?.score ?: "0"} - ${home?.score ?: "0"} $homeAbbr",
                    body = "$subject game finished • Tap for box score & play-by-play"
                )
            )
        }

        return alerts
    }

    fun checkAndNotify(
        context: Context,
        profile: UserProfile?,
        events: List<NbaEvent>,
        timeZone: TimeZone = PH_TIME_ZONE
    ) {
        if (profile == null || !profile.notifyOnGame) return
        if (profile.allFollowedAlertTeamIds().isEmpty()) return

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
            val payloads = evaluateGameAlerts(profile, event, todayKey, timeZone)
            for (payload in payloads) {
                if (prefs.getBoolean(payload.dedupeKey, false)) continue

                val intent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(EXTRA_OPEN_GAME_ID, event.id)
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    payload.dedupeKey.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(payload.title)
                    .setContentText(payload.body)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()

                runCatching {
                    NotificationManagerCompat.from(context).notify(payload.dedupeKey.hashCode(), notification)
                    prefs.edit().putBoolean(payload.dedupeKey, true).apply()
                }
            }
        }
    }
}
