package com.mobile.salavip.notification

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.mobile.salavip.data.repository.SettingsRepository

class SessionReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        if (!SettingsRepository(applicationContext).notificationsOn()) {
            return Result.success()
        }

        val sessionTitle = inputData.getString(KEY_SESSION_TITLE) ?: return Result.failure()

        NotificationHelper.createChannel(applicationContext)
        NotificationHelper.show(applicationContext, sessionTitle)
        return Result.success()
    }

    companion object {
        const val KEY_SESSION_TITLE = "session_title"
    }
}