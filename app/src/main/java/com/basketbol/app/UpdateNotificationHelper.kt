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

internal fun shouldNotifyUpdate(
    enabled: Boolean,
    remoteVersion: String,
    lastNotifiedVersion: String?
): Boolean {
    if (!enabled) return false
    val cleanRemote = remoteVersion.trim().removePrefix("v").removePrefix("V")
    if (cleanRemote.isEmpty()) return false
    val cleanLast = lastNotifiedVersion?.trim()?.removePrefix("v")?.removePrefix("V")
    return cleanRemote != cleanLast
}

object UpdateNotificationHelper {

    const val EXTRA_OPEN_SETTINGS = "extra_open_settings"

    private const val CHANNEL_ID = "basketbol_app_updates"
    private const val PREFS_NAME = "basketbol_update_notifications"
    private const val KEY_LAST_NOTIFIED_VERSION = "last_notified_version"
    private const val NOTIFICATION_ID = 2001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "App Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders when a new version of Basketbol is available"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun notifyIfNewUpdate(
        context: Context,
        release: ReleaseInfo,
        enabled: Boolean
    ) {
        if (!enabled) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastNotified = prefs.getString(KEY_LAST_NOTIFIED_VERSION, null)
        if (!shouldNotifyUpdate(enabled, release.versionName, lastNotified)) return

        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_SETTINGS, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "New Update Available (v${release.versionName})"
        val body = "Basketbol v${release.versionName} is ready. Tap to open Settings and update."

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            prefs.edit().putString(KEY_LAST_NOTIFIED_VERSION, release.versionName).apply()
        }
    }

    fun clearNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }
}
