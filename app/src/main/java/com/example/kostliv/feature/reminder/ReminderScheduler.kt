
package com.example.kostliv.feature.reminder

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object ReminderScheduler {

    fun schedule(
        context: Context,
        reminder: Reminder
    ) {
        if (!reminder.isActive ||
            reminder.repeat != ReminderRepeat.SEKALI
        ) return

        val formatter = DateTimeFormatter.ofPattern(
            "d MMMM yyyy HH.mm",
            Locale.forLanguageTag("id-ID")
        )

        val reminderDateTime = LocalDateTime.parse(
            "${reminder.date} ${reminder.time}",
            formatter
        )

        val reminderInstant = reminderDateTime
            .atZone(ZoneId.of("Asia/Jakarta"))
            .toInstant()

        val delay = Duration.between(
            java.time.Instant.now(),
            reminderInstant
        ).toMillis()

        if (delay <= 0) return

        val inputData = Data.Builder()
            .putString("message", reminder.title)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, java.util.concurrent.TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "reminder_${reminder.id}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, reminderId: String) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("reminder_$reminderId")
    }
}
