package com.mobile.salavip.data.repository

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/**
 * Preferências do usuário salvas no aparelho: tema, lembretes e idioma.
 *
 * @param context usado para abrir as `SharedPreferences`.
 */
class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Diz se o tema escuro está ativado (é o padrão). */
    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK, true)

    /** Salva a escolha de tema; chame [apply] para trocar o tema na tela. */
    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK, enabled).apply()
    }

    /** Diz se os lembretes de sessão estão ligados (começam ligados). */
    fun notificationsOn() = prefs.getBoolean("notifications", true)
    /** Liga ou desliga os lembretes de sessão. */
    fun setNotifications(value: Boolean) = prefs.edit().putBoolean("notifications", value).apply()

    /** Idioma escolhido: `pt` (padrão) ou `en`. */
    fun language() = prefs.getString("language", "pt") ?: "pt"
    /** Salva o idioma [tag], que deve ser `pt` ou `en`. */
    fun setLanguage(tag: String) = prefs.edit().putString("language", tag).apply()

    /** Aplica o tema salvo em todo o app. */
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