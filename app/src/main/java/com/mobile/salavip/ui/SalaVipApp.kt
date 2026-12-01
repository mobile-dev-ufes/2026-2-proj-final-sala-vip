package com.mobile.salavip.ui

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.mobile.salavip.data.repository.SettingsRepository
/**
 * classe [Application] principal do aplicativo.
 *  *
 *  * Inicializa e aplica as preferências globais de tema (claro/escuro) e idioma
 *  * salvas no [SettingsRepository] e configuradas pelo usuário em [ProfileFragment].
 */
class SalaVipApp: Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(
            if (SettingsRepository(this).isDarkTheme()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(SettingsRepository(this).language()))
    }
}