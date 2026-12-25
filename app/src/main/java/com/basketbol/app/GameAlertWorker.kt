package com.basketbol.app

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class GameAlertWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val cacheRepo = OfflineCacheRepository(applicationContext)
            val profile = UserProfileRepository(applicationContext).load()
            val settings = SettingsRepository(applicationContext).load()
            val timeZone = settings.timezone.resolveTimeZone()

            val liveEvents = runCatching {
                RetrofitClient.withEspnFallback { it.getScoreboard(dates = null).events }
            }.getOrDefault(emptyList())

            val mergedEvents = if (liveEvents.isNotEmpty()) {
                val cached = cacheRepo.loadEvents()
                val byId = LinkedHashMap<String, NbaEvent>(cached.size + liveEvents.size)
                cached.forEach { byId[it.id] = it }
                liveEvents.forEach { byId[it.id] = it }
                val merged = byId.values.toList()
                cacheRepo.saveEvents(merged)
                merged
            } else {
                cacheRepo.loadEvents()
            }

            if (mergedEvents.isNotEmpty()) {
                GameNotificationHelper.checkAndNotify(
                    context = applicationContext,
                    profile = profile,
                    events = mergedEvents,
                    timeZone = timeZone
                )
            }

            HoopLiveWidgetProvider.updateAllWidgets(applicationContext)
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}

object GameAlertScheduler {

    private const val PERIODIC_WORK_NAME = "hooplive_background_game_alerts"
    private const val IMMEDIATE_WORK_NAME = "hooplive_widget_sync_now"

    fun ensureScheduled(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<GameAlertWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun triggerImmediateSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<GameAlertWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
