package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.repository.SessionRepository

/**
 * ViewModel da tela de avaliação pós-sessão.
 *
 * Valida a nota e grava a avaliação do usuário no Firestore, no clube da sessão.
 *
 * @param application usada pelo [AndroidViewModel].
 */
class RateSessionVM(application: Application) : AndroidViewModel(application) {

    private val sessionRepository = SessionRepository()

    private val _error = MutableLiveData<Int?>()

    /** Id da mensagem de erro a mostrar, ou `null` se não houver erro. */
    val error: LiveData<Int?> = _error

    private val _saved = MutableLiveData<Boolean>()

    /** Passa a `true` quando a avaliação foi gravada. */
    val saved: LiveData<Boolean> = _saved

    /**
     * Valida e grava a avaliação do usuário para o filme vencedor de uma sessão.
     *
     * Se o usuário já tiver avaliado a mesma sessão, a avaliação anterior é substituída.
     * O resultado chega por [saved] ou [error].
     *
     * @param clubId id do clube no Firestore.
     * @param sessionId id da sessão no Firestore.
     * @param movieId id do filme no TMDB.
     * @param title título do filme, guardado para exibir no ranking.
     * @param posterPath caminho do pôster no TMDB, ou `null` se o filme não tiver.
     * @param rating nota de 0,5 a 5. Abaixo de 0,5 a avaliação não é gravada e [error]
     * recebe a mensagem de nota inválida.
     * @param comment comentário do usuário, ou `null`.
     */
    fun save(
        clubId: String, sessionId: String, movieId: Long,
        title: String, posterPath: String?, rating: Float, comment: String?
    ) {
        if (rating < 0.5f) {
            _error.value = R.string.review_error_rating
            return
        }

        sessionRepository.submitRating(
            clubId, sessionId, movieId, title, posterPath, rating, comment
        ) { result ->
            result.onSuccess { _saved.value = true }
            result.onFailure { _error.value = R.string.rate_session_error_save }
        }
    }
}