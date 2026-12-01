package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.application
import com.mobile.salavip.R
import com.mobile.salavip.data.repository.AuthRepository

/**
 * Responsável por gerenciar os fluxos de autenticação do aplicativo.
 *
 * Faz a intermediação entre as telas [LoginFragment] e [SubscribeFragment] e o repositório
 * [AuthRepository], realizando validações de campos de entrada e expondo o resultado das
 * operações por meio de [msg].
 *
 * @param application Instância de [Application] utilizada para acessar recursos de string e inicializar o repositório.
 */
class AuthVM(application: Application) : AndroidViewModel(application) {

    private val _msg = MutableLiveData<Result<Unit>>()

    val msg : LiveData<Result<Unit>> get() = _msg

    private var authRepository = AuthRepository(application)

    /**
     * Valida os dados de cadastro e solicita a criação de uma nova conta no [AuthRepository].
     *
     * Verifica se todos os campos foram preenchidos e se as senhas coincidem, emitindo
     * um [Result.failure] em [msg] caso alguma validação falhe.
     *
     * @param name Nome de exibição do usuário.
     * @param email Endereço de e-mail para cadastro.
     * @param password Senha escolhida pelo usuário.
     * @param checkPassword Confirmação da senha digitada.
     */
    fun subscribeUser(name: String, email: String, password: String, checkPassword: String){
        if (email.isBlank() || password.isBlank() || name.isBlank() || checkPassword.isBlank()) {
            _msg.value = Result.failure(Exception(application.getString(R.string.missing_fields_error)))
            return
        }
        if (password != checkPassword) {
            _msg.value = Result.failure(Exception((application.getString(R.string.incompatible_passwords_error))))
            return
        }
        authRepository.registerUser(email, password, name) { result ->
            _msg.value = result
        }
    }

    /**
     * Valida as credenciais informadas e realiza a autenticação do usuário via [AuthRepository].
     *
     * Caso o e-mail ou a senha estejam em branco, emite um [Result.failure] em [msg]
     * sem consultar o repositório.
     *
     * @param email Endereço de e-mail cadastrado.
     * @param password Senha da conta.
     */
    fun loginUser(email: String, password: String){
        if (email.isBlank() || password.isBlank()) {
            _msg.value = Result.failure(Exception(application.getString(R.string.missing_fields_error)))
            return
        }
        authRepository.loginUser(email, password) { result ->
            _msg.value = result
        }
    }

    /**
     * Verifica se existe uma sessão de usuário autenticada ativa no momento.
     *
     * @return `true` se o usuário já estiver conectado, `false` caso contrário.
     */
    fun isUserLoggedIn(): Boolean{
        return authRepository.isUserLoggedIn()
    }
}