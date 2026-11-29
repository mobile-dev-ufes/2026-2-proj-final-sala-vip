package com.mobile.salavip.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.mobile.salavip.data.model.Session
import java.util.concurrent.TimeUnit

/**
 * Agenda e cancela os lembretes de sessão do clube no WorkManager.
 *
 * O lembrete dispara 2 horas antes da sessão e é mostrado por [SessionReminderWorker].
 * Cada sessão tem no máximo um lembrete, identificado pelo id da sessão.
 */
object ReminderScheduler {

    /** Antecedência do lembrete em relação ao horário da sessão. */
    private val REMINDER_ADVANCE_MS = TimeUnit.HOURS.toMillis(2)

    /**
     * Agenda o lembrete de uma sessão para 2 horas antes do horário dela.
     *
     * Agendar de novo a mesma sessão substitui o lembrete anterior, então a função pode
     * ser chamada sempre que a sessão for criada ou carregada. Se faltar menos de 2 horas
     * para a sessão, ou se ela já passou, nada é agendado.
     *
     * @param context contexto usado para acessar o WorkManager.
     * @param session sessão a lembrar. Usa o `id` para identificar o lembrete, o `date`
     * para calcular o horário e o `title` no texto da notificação.
     */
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

    /**
     * Cancela o lembrete de uma sessão. Não faz nada se não houver lembrete agendado.
     *
     * @param context contexto usado para acessar o WorkManager.
     * @param sessionId id da sessão no Firestore.
     */
    fun cancel(context: Context, sessionId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("reminder_$sessionId")
    }
}