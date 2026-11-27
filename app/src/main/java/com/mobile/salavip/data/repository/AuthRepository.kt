package com.mobile.salavip.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()

    private val userRepository = UserRepository()

    fun registerUser(email: String, senha: String,name: String, result: (Result<Unit>) -> Unit){
        auth.createUserWithEmailAndPassword(email, senha).addOnCompleteListener { it ->
                if (it.isSuccessful) {
                    userRepository.saveDisplayName(name){ msg ->
                       result(msg)
                    }
                }

            }
            .addOnFailureListener {
            val msg = when (it) {
                is FirebaseAuthInvalidCredentialsException -> "Digite um email válido"
                is FirebaseAuthWeakPasswordException -> "Digite uma senha com no mínimo 6 caracteres"
                is FirebaseAuthUserCollisionException -> "Este e-mail já foi cadastrado"
                is FirebaseNetworkException -> "Falha ao conectar com a internet"
                else -> "Houve algum problema no cadastro"
            }
            result(Result.failure(Exception(msg)))
        }
    }
    fun loginUser(email: String, senha: String, result: (Result<Unit>) -> Unit){
        auth.signInWithEmailAndPassword(email, senha).addOnCompleteListener { it ->
            if (it.isSuccessful) {
                result(Result.success(Unit))
            }
        }
            .addOnFailureListener {
                val msg = when (it) {
                    is FirebaseAuthInvalidUserException  -> "Este usuário não existe"
                    is FirebaseNetworkException -> "Falha ao conectar com a internet"
                    else -> "Houve algum problema no login, tente novamente"
                }
                result(Result.failure(Exception(msg)))
            }

    }
    fun logout(){
        auth.signOut()
    }

    fun isUserLoggedIn(): Boolean{
        if(auth.currentUser!=null) return true
        return false
    }
}