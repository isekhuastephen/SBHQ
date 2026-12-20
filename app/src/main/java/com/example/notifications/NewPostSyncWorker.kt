package com.example.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.ScreenbukaRepository
import java.util.concurrent.TimeUnit

class NewPostSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repository = ScreenbukaRepository(applicationContext)
        val syncResult = repository.syncFromWebsite()

        return syncResult.fold(
            onSuccess = { outcome ->
                val settings = repository.getSettingsSnapshot()
                if (
                    settings.notificationsEnabled &&
                    !outcome.isInitialSeed &&
                    outcome.newlyAddedPosts.isNotEmpty()
                ) {
                    PostNotificationHelper.notifyNewPosts(
                        context = applicationContext,
                        newPosts = outcome.newlyAddedPosts
                    )
                }
                Result.success()
            },
            onFailure = {
                Result.retry()
            }
        )
    }
}

object SyncScheduler {
    private const val UNIQUE_WORK_NAME = "screenbuka_auto_sync"

    fun schedulePeriodicSync(
        context: Context,
        intervalMinutes: Int = 15,
        replaceExisting: Boolean = false
    ) {
        val safeMinutes = intervalMinutes.coerceAtLeast(15).toLong()
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<NewPostSyncWorker>(
            repeatInterval = safeMinutes,
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        val policy = if (replaceExisting) {
            ExistingPeriodicWorkPolicy.UPDATE
        } else {
            ExistingPeriodicWorkPolicy.KEEP
        }

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            policy,
            request
        )
    }
}
