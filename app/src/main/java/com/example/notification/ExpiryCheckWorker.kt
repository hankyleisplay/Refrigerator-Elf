package com.example.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.AppDatabase
import com.example.data.FridgeRepository
import com.example.data.UserPreferencesRepository
import com.example.data.userPrefsDataStore
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class ExpiryCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefsRepo = UserPreferencesRepository(applicationContext.userPrefsDataStore)
        val settings = prefsRepo.settingsFlow.first()
        if (!settings.notificationsEnabled) {
            return Result.success()
        }

        val db = AppDatabase.getDatabase(applicationContext)
        val repo = FridgeRepository(db.fridgeDao())
        val items = repo.getAllFridgeItemsOnce()

        FridgeNotificationHelper.notifyInventoryStatus(
            context = applicationContext,
            items = items,
            expiringThresholdDays = settings.expiringThresholdDays,
            forceWhenHealthy = false
        )
        return Result.success()
    }
}

object ExpiryReminderScheduler {

    private const val WORK_NAME = "fridge_elf_daily_expiry_check"

    fun syncSchedule(context: Context, enabled: Boolean) {
        val workManager = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(12, TimeUnit.HOURS)
                .build()
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } else {
            workManager.cancelUniqueWork(WORK_NAME)
        }
    }
}
