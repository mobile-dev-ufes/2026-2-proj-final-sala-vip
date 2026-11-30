package com.mobile.salavip.util

import android.content.Context
import android.text.format.DateFormat
import androidx.core.os.ConfigurationCompat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

object DataFormater{


    fun dateTime(context: Context, millis: Long): String = format(context, millis, "EEEdMjm")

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