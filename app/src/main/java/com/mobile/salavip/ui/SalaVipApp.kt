package com.mobile.salavip.ui

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.mobile.salavip.data.repository.SettingsRepository

class SalaVipApp: Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(
            if (SettingsRepository(this).isDarkTheme()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}