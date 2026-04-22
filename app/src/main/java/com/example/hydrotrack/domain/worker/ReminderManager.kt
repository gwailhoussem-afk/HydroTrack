package com.example.hydrotrack.domain.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class ReminderManager(private val context: Context) {

    fun scheduleWaterReminders() {
        // Enforce basic constraints to save battery
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        // Remind every 2 hours
        val workRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(2, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "WaterReminderWork",
            ExistingPeriodicWorkPolicy.UPDATE, // Allows updating without cancelling if it exists
            workRequest
        )
    }

    fun cancelWaterReminders() {
        WorkManager.getInstance(context).cancelUniqueWork("WaterReminderWork")
    }
}
