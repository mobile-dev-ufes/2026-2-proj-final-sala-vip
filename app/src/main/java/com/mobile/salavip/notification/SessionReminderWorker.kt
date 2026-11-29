package com.mobile.salavip.notification

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.mobile.salavip.data.repository.SettingsRepository

/**
 * Tarefa do WorkManager que mostra o lembrete de uma sessão quando chega a hora.
 *
 * É agendada por [ReminderScheduler] e recebe o título da sessão em [KEY_SESSION_TITLE].
 *
 * @param context contexto do app, fornecido pelo WorkManager.
 * @param params parâmetros da tarefa, fornecidos pelo WorkManager.
 */
class SessionReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    /**
     * Mostra a notificação de lembrete da sessão.
     *
     * Se o usuário desligou os lembretes no Perfil, termina sem mostrar nada. A
     * preferência é lida na hora de disparar, então ligar ou desligar o switch vale
     * também para os lembretes já agendados.
     *
     * @return [Result.success] quando terminou, com ou sem notificação;
     * [Result.failure] se o título da sessão não foi informado.
     */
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

        /** Chave dos dados de entrada que guarda o título da sessão. */
        const val KEY_SESSION_TITLE = "session_title"
    }
}