package com.mobile.salavip.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mobile.salavip.R
import com.mobile.salavip.ui.MainActivity

/**
 * Cria o canal e mostra a notificação de lembrete de sessão do clube.
 *
 * É chamado por [SessionReminderWorker] quando chega a hora do lembrete.
 */
object NotificationHelper {

    /** Id do canal de lembretes de sessão, que aparece nas configurações de notificação do app. */
    const val CHANNEL_ID = "session_reminder"

    /**
     * Cria o canal de lembretes de sessão.
     *
     * Pode ser chamada várias vezes: se o canal já existir, o Android mantém o canal e
     * as escolhas que o usuário fez nele.
     *
     * @param context contexto usado para ler os textos e acessar o serviço de notificações.
     */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.notification_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        channel.description = context.getString(R.string.notification_description)

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    /**
     * Mostra o lembrete de uma sessão. Tocar na notificação abre o app e a fecha.
     *
     * Se o usuário não deu permissão de notificação, nada é mostrado e nenhum erro é lançado.
     *
     * @param context contexto usado para montar e mostrar a notificação.
     * @param sessionTitle título da sessão, exibido no texto da notificação. Também define
     * o id da notificação, então duas sessões com o mesmo título usam a mesma notificação.
     */
    fun show(context: Context, sessionTitle: String) {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.notification_svg)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_text, sessionTitle))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(sessionTitle.hashCode(), notification)
        }
    }
}