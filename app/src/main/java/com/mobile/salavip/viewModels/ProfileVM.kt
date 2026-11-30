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

/**
 * [AndroidViewModel] responsável por gerenciar os dados do perfil e as preferências do usuário.
 *
 * Atua como intermediária entre [ProfileFragment] e os repositórios [UserRepository],
 * [AuthRepository] e [SettingsRepository], controlando o carregamento em tempo real dos dados
 * da conta, configurações de tema, idioma, notificações e o fluxo de encerramento de sessão.
 *
 * @param application Instância de [Application] utilizada para inicializar os repositórios.
 */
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

    /**
     * Atualiza as preferências de recebimento de noticações do usúarios no [SettingsRepository]
     * e atualiza o [notifications];
     *
     * @param value: valor desejado que a configuração de notificação esteja, se for true
     * a ativa, se for false desativa.
     */
    fun setNotifications(value: Boolean) {
        settingsRepository.setNotifications(value)
        notifications.value = value
    }

    /**
    * Altera o idioma do aplicativo caso o código informado seja diferente do atual.
    *
    * Persiste a escolha no [SettingsRepository] e aplica a nova localidade globalmente
    * por meio de [AppCompatDelegate.setApplicationLocales].
    *
    * @param tag Código de idioma (ex: pt, en).
    */
    fun setLanguage(tag: String) {
        if (tag == settingsRepository.language()) return
        settingsRepository.setLanguage(tag)
        language.value = tag
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
    /**
     * Alterna entre o tema escuro e o tema claro caso o estado informado seja diferente do atual.
     *
     * Persiste a preferência no [SettingsRepository] e aplica o novo tema imediatamente.
     *
     * @param enabled `true` para ativar o modo escuro, `false` para o modo claro.
     */
    fun SwitchTheme(enabled: Boolean) {
        if (enabled == settingsRepository.isDarkTheme()) return
        settingsRepository.setDarkTheme(enabled)
        _isDark.value = enabled
       settingsRepository.apply()
    }
    /**
     * Inicia a escuta em tempo real dos dados do perfil do usuário autenticado via [UserRepository].
     *
     * Evita registrar múltiplos listeners caso a observação já esteja ativa. Os resultados
     * são emitidos em [profile] ou em [error] em caso de falha.
     */
    fun loadProfile() {
        if (profileListener != null) return
        profileListener = userRepository.observeProfile(
            onSuccess = { _profile.value = it },
            onError = { _error.value = it }
        )
    }
    /**
     * Encerra a sessão do usuário atual.
     *
     * Remove o listener ativo do Firestore, realiza o logout no [AuthRepository] e sinaliza
     * a conclusão através de [loggedOut].
     */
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
