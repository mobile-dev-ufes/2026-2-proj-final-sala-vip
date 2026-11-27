package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.data.model.UserProfile
import com.mobile.salavip.data.repository.AuthRepository
import com.mobile.salavip.data.repository.UserRepository

class ProfileVM(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository()
    private val authRepository = AuthRepository()

    private val _profile = MutableLiveData<UserProfile>()
    val profile: LiveData<UserProfile> get() = _profile

    private val _error = MutableLiveData<Int>()
    val error: LiveData<Int> get() = _error

    private val _loggedOut = MutableLiveData<Boolean>()
    val loggedOut: LiveData<Boolean> get() = _loggedOut

    private var profileListener: ListenerRegistration? = null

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
