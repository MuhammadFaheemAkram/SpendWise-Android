package com.example.spendwise.data.recurring

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.spendwise.domain.model.RecurringTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class RecurringReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun schedule(recurringTransaction: RecurringTransaction) {
        if (!recurringTransaction.isEnabled) {
            cancel(recurringTransaction.id)
            return
        }

        val delayMillis = (recurringTransaction.nextRunDate - System.currentTimeMillis()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<RecurringReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueWorkName(recurringTransaction.id),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun cancel(id: String) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkName(id))
    }

    private fun uniqueWorkName(id: String): String = "recurring-reminder-$id"
}
