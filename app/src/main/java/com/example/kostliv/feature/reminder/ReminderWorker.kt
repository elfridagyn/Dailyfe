
package com.example.kostliv.feature.reminder

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val message = inputData.getString("message")
            ?: "Jangan lupa cek pengingatmu!"

        ReminderNotification.createChannel(applicationContext)
        ReminderNotification.show(applicationContext, message)

        return Result.success()
    }
}
