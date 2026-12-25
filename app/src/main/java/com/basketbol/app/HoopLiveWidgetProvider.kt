package com.basketbol.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HoopLiveWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId)
        }
        GameAlertScheduler.ensureScheduled(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            updateAllWidgets(context)
            GameAlertScheduler.triggerImmediateSync(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.basketbol.app.ACTION_REFRESH_WIDGET"

        fun updateAllWidgets(context: Context) {
            runCatching {
                val appContext = context.applicationContext
                val manager = AppWidgetManager.getInstance(appContext)
                val component = ComponentName(appContext, HoopLiveWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                ids.forEach { id -> updateWidget(appContext, manager, id) }
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_hooplive)

            val events = OfflineCacheRepository(context).loadEvents()
            val profile = UserProfileRepository(context).load()
            val settings = SettingsRepository(context).load()
            val timeZone = settings.timezone.resolveTimeZone()

            val featured = selectFeaturedWidgetEvent(
                events = events,
                favoriteTeamId = profile?.favoriteTeamId.orEmpty(),
                timeZone = timeZone
            )

            // Refresh tap intent
            val refreshIntent = Intent(context, HoopLiveWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                appWidgetId + 10_000,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPending)

            // Deep-link open intent
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (featured != null) {
                    putExtra(GameNotificationHelper.EXTRA_OPEN_GAME_ID, featured.id)
                }
            }
            val openPending = PendingIntent.getActivity(
                context,
                appWidgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            if (featured == null) {
                views.setTextViewText(R.id.widget_status_badge, "NBA")
                views.setTextColor(
                    R.id.widget_status_badge,
                    ContextCompat.getColor(context, R.color.widget_muted)
                )
                views.setViewVisibility(R.id.widget_game_container, View.GONE)
                views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                views.setTextViewText(R.id.widget_footer, "Tap to load live NBA scores")
            } else {
                val comp = featured.competitions.firstOrNull()
                val away = comp?.competitors?.find { it.homeAway == "away" }
                val home = comp?.competitors?.find { it.homeAway == "home" }

                val state = featured.status?.type?.state.orEmpty()
                val isLive = state == "in"
                val isFinal = state == "post"
                val hasScores = isLive || isFinal

                val awayName = away?.team?.displayName?.ifBlank { away.team.abbreviation } ?: "Away"
                val homeName = home?.team?.displayName?.ifBlank { home.team.abbreviation } ?: "Home"
                val awayRecord = away?.records?.firstOrNull()?.summary.orEmpty()
                val homeRecord = home?.records?.firstOrNull()?.summary.orEmpty()

                val statusText = when {
                    isLive -> "● LIVE · ${featured.status?.type?.shortDetail?.ifBlank { "IN PROGRESS" } ?: "LIVE"}"
                    isFinal -> featured.status?.type?.shortDetail?.uppercase(Locale.US)?.ifBlank { "FINAL" } ?: "FINAL"
                    else -> {
                        val time = formatScheduleTime(featured.date, timeZone)
                        val millis = parseEspnIsoDateMillis(featured.date)
                        val datePart = if (millis != null) {
                            SimpleDateFormat("MMM d", Locale.US).apply {
                                this.timeZone = timeZone
                            }.format(Date(millis))
                        } else {
                            ""
                        }
                        listOf(datePart, time).filter { it.isNotBlank() }.joinToString(" · ")
                            .ifBlank { "NEXT GAME" }
                    }
                }

                views.setTextViewText(R.id.widget_status_badge, statusText)
                views.setTextColor(
                    R.id.widget_status_badge,
                    ContextCompat.getColor(
                        context,
                        if (isLive) R.color.widget_live else R.color.widget_muted
                    )
                )

                views.setViewVisibility(R.id.widget_game_container, View.VISIBLE)
                views.setViewVisibility(R.id.widget_empty_text, View.GONE)

                views.setTextViewText(R.id.widget_away_team, awayName)
                views.setTextViewText(R.id.widget_home_team, homeName)
                views.setTextViewText(
                    R.id.widget_away_value,
                    if (hasScores) away?.score ?: "0" else awayRecord.ifBlank { "AWAY" }
                )
                views.setTextViewText(
                    R.id.widget_home_value,
                    if (hasScores) home?.score ?: "0" else homeRecord.ifBlank { "HOME" }
                )

                val awayNum = away?.score?.toIntOrNull() ?: 0
                val homeNum = home?.score?.toIntOrNull() ?: 0
                val inkColor = ContextCompat.getColor(context, R.color.widget_ink)
                val mutedColor = ContextCompat.getColor(context, R.color.widget_muted)

                views.setTextColor(
                    R.id.widget_away_team,
                    if (hasScores && homeNum > awayNum) mutedColor else inkColor
                )
                views.setTextColor(
                    R.id.widget_away_value,
                    if (hasScores && homeNum > awayNum) mutedColor else inkColor
                )
                views.setTextColor(
                    R.id.widget_home_team,
                    if (hasScores && awayNum > homeNum) mutedColor else inkColor
                )
                views.setTextColor(
                    R.id.widget_home_value,
                    if (hasScores && awayNum > homeNum) mutedColor else inkColor
                )

                val venue = comp?.venue?.fullName?.trim().orEmpty()
                val footerText = when {
                    venue.isNotEmpty() -> "$venue · Tap for box score"
                    else -> "Tap to open game details"
                }
                views.setTextViewText(R.id.widget_footer, footerText)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
