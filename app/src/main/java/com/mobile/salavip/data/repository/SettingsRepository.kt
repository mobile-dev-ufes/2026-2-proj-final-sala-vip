package com.mobile.salavip.data.repository

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK, true)

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK, enabled).apply()
    }

    fun notificationsOn() = prefs.getBoolean("notifications", true)
    fun setNotifications(value: Boolean) = prefs.edit().putBoolean("notifications", value).apply()

    fun language() = prefs.getString("language", "pt") ?: "pt"
    fun setLanguage(tag: String) = prefs.edit().putString("language", tag).apply()

    fun apply() {
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkTheme()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    private companion object {
        const val KEY_DARK = "dark_theme"
    }
}