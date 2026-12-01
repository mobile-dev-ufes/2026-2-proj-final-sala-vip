package com.mobile.salavip.data.repository

import android.content.Context
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.mobile.salavip.R

/**
 * Cadastro, login e logout com o Firebase Authentication.
 *
 * @property context usado para ler as mensagens do `strings.xml`.
 */
class AuthRepository(private val context: Context) {
    private val auth = FirebaseAuth.getInstance()

    private val userRepository = UserRepository(context)

    /** Cria a conta com [email] e [password], salva o [name] no perfil e devolve o resultado em [result]. */
    fun registerUser(email: String, password: String,name: String, result: (Result<Unit>) -> Unit){
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { it ->
                if (it.isSuccessful) {
                    userRepository.saveDisplayName(name){ msg ->
                       result(msg)
                    }
                }

            }
            .addOnFailureListener {
            val msg = when (it) {
                is FirebaseAuthInvalidCredentialsException -> context.getString(R.string.invalid_credentials_exception)
                is FirebaseAuthWeakPasswordException -> context.getString(R.string.weak_password_exception)
                is FirebaseAuthUserCollisionException -> context.getString(R.string.user_collision_exception)
                is FirebaseNetworkException -> context.getString(R.string.network_exception)
                else -> context.getString(R.string.auth_else)
            }
            result(Result.failure(Exception(msg)))
        }
    }
    /** Entra na conta com [email] e [password] e devolve o resultado em [result]. */
    fun loginUser(email: String, password: String, result: (Result<Unit>) -> Unit){
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { it ->
            if (it.isSuccessful) {
                result(Result.success(Unit))
            }
        }
            .addOnFailureListener {
                val msg = when (it) {
                    is FirebaseAuthInvalidUserException  -> context.getString(R.string.invalid_user_exception)
                    is FirebaseNetworkException -> context.getString(R.string.network_exception)
                    else -> context.getString(R.string.login_else)
                }
                result(Result.failure(Exception(msg)))
            }

    }
    /** Sai da conta do usuário logado. */
    fun logout(){
        auth.signOut()
    }

    /** Diz se há um usuário logado. */
    fun isUserLoggedIn(): Boolean{
        if(auth.currentUser!=null) return true
        return false
    }
}