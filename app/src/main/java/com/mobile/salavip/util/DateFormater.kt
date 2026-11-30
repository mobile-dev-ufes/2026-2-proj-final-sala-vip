package com.mobile.salavip.util

import android.content.Context
import android.text.format.DateFormat
import androidx.core.os.ConfigurationCompat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
/**
 * Utilitário responsável por formatar as variavéis de data e hora (`timestamps`) de acordo
 * com o idioma e a região configurados no dispositivo.
 */
object DateFormater{

    /**
    * Formata um timestamp em milissegundos para uma representação completa contendo
    * dia da semana, dia, mês e horário (ex.: seg., 30 de nov. 16:04).
    *
    * @param context Contexto utilizado para obter a configuração de idioma atual.
    * @param millis Tempo em milissegundos.
    * @return String formatada com data e hora.
    */
    fun dateTime(context: Context, millis: Long): String = format(context, millis, "EEEdMjm")
    /**
     * Formata um timestamp em milissegundos para uma representação curta contendo
     * apenas dia e mês (ex.: 30/11 ou Nov 30).
     *
     * @param context Contexto utilizado para obter a configuração de idioma atual.
     * @param millis Tempo em milissegundos.
     * @return String formatada com a data curta.
     */
    fun shortDate(context: Context, millis: Long): String = format(context, millis, "dM")

    private fun format(context: Context, millis: Long, skeleton: String): String {
        val locale = currentLocale(context)
        val pattern = DateFormat.getBestDateTimePattern(locale, skeleton)
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern(pattern, locale))
    }

    private fun currentLocale(context: Context): Locale =
        ConfigurationCompat.getLocales(context.resources.configuration)[0]
            ?: Locale.getDefault()

}