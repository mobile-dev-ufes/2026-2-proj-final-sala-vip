package com.mobile.salavip.viewModels

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.data.model.UserProfile
import com.mobile.salavip.data.repository.AuthRepository
import com.mobile.salavip.data.repository.SettingsRepository
import com.mobile.salavip.data.repository.UserRepository

class ProfileVM(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)
    private val authRepository = AuthRepository(application)

    private val _profile = MutableLiveData<UserProfile>()
    val profile: LiveData<UserProfile> get() = _profile

    private val _error = MutableLiveData<Int>()
    val error: LiveData<Int> get() = _error

    private val _loggedOut = MutableLiveData<Boolean>()
    val loggedOut: LiveData<Boolean> get() = _loggedOut

    private var profileListener: ListenerRegistration? = null


    private val settingsRepository = SettingsRepository(application)

    private val _isDark = MutableLiveData<Boolean>(settingsRepository.isDarkTheme())
    val isDark: LiveData<Boolean> = _isDark

    val notifications = MutableLiveData<Boolean>(settingsRepository.notificationsOn())
    val language = MutableLiveData<String>(settingsRepository.language())

    fun setNotifications(value: Boolean) {
        settingsRepository.setNotifications(value)
        notifications.value = value
    }

    fun setLanguage(tag: String) {
        if (tag == settingsRepository.language()) return
        settingsRepository.setLanguage(tag)
        language.value = tag
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    fun SwitchTheme(enabled: Boolean) {
        if (enabled == settingsRepository.isDarkTheme()) return
        settingsRepository.setDarkTheme(enabled)
        _isDark.value = enabled
       settingsRepository.apply()
    }

    fun loadProfile() {
        if (profileListener != null) return
        profileListener = userRepository.observeProfile(
            onSuccess = { _profile.value = it },
            onError = { _error.value = it }
        )
    }

    fun logout() {
        profileListener?.remove()
        profileListener = null
        authRepository.logout()
        _loggedOut.value = true
    }

    override fun onCleared() {
        super.onCleared()
        profileListener?.remove()
    }
}
