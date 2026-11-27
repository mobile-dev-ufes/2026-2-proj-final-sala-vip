package com.mobile.salavip.viewModels

import android.R
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseUser
import com.mobile.salavip.data.repository.AuthRepository

class AuthVM(application: Application) : AndroidViewModel(application) {

    private val _msg = MutableLiveData<Result<Unit>>()

    val msg : LiveData<Result<Unit>> get() = _msg

    private var authRepository = AuthRepository()
    fun subscribeUser(name: String, email: String, password: String, checkPassword: String){
        if (email.isBlank() || password.isBlank() || name.isBlank() || checkPassword.isBlank()) {
            _msg.value = Result.failure(Exception("Preencha todos os campos"))
            return
        }
        if (password != checkPassword) {
            _msg.value = Result.failure(Exception("Senhas incompativéis"))
            return
        }
        authRepository.registerUser(email, password, name) { result ->
            _msg.value = result
        }
    }
    fun loginUser(email: String, password: String){
        if (email.isBlank() || password.isBlank()) {
            _msg.value = Result.failure(Exception("Preencha todos os campos"))
            return
        }
        authRepository.loginUser(email, password) { result ->
            _msg.value = result
        }
    }
    fun isUserLoggedIn(): Boolean{
        return authRepository.isUserLoggedIn()
    }
}