package com.mobile.salavip.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.mobile.salavip.data.model.Session
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private val REMINDER_ADVANCE_MS = TimeUnit.HOURS.toMillis(2)

    fun schedule(context: Context, session: Session) {
        val sessionTime = session.date.toDate().time
        val delay = sessionTime - REMINDER_ADVANCE_MS - System.currentTimeMillis()

        if (delay <= 0) return

        val request = OneTimeWorkRequestBuilder<SessionReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(SessionReminderWorker.KEY_SESSION_TITLE to session.title))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "reminder_${session.id}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
    fun cancel(context: Context, sessionId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("reminder_$sessionId")
    }
}