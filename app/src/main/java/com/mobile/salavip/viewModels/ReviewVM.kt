package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.repository.DiaryRepository
import java.time.LocalDate

/**
 * ViewModel da tela Avaliar.
 *
 * Carrega a avaliação que o usuário já deu ao filme, se houver, e valida e grava a nova
 * avaliação no banco local.
 *
 * @param application usada para abrir o banco.
 */
class ReviewVM(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)

    private val _error = MutableLiveData<Int?>()

    /** Id da mensagem de erro a mostrar, ou `null` se não houver erro. */
    val error: LiveData<Int?> = _error

    private val _saved = MutableLiveData<Boolean>()

    /** Passa a `true` quando a avaliação foi gravada. */
    val saved: LiveData<Boolean> = _saved

    /**
     * Avaliação que o usuário já deu ao filme, ou `null` se ele ainda não avaliou.
     *
     */
    lateinit var review: LiveData<ReviewEntity?>

    /**
     * Carrega a avaliação do usuário para o filme.
     *
     * @param movieId id do filme no TMDB.
     */
    fun loadReview(movieId: Long) {
        review = diaryRepository.getReview(movieId)
    }

    /**
     * Valida e grava a avaliação do usuário, marcando o filme como visto na Minha lista.
     *
     * Se o filme já tiver avaliação, ela é substituída. O resultado chega por [saved] ou [error].
     *
     * @param movieId id do filme no TMDB.
     * @param rating nota de 0,5 a 5. Abaixo de 0,5 a avaliação não é gravada.
     * @param comment comentário do usuário. Em branco é gravado como `null`.
     * @param watchedAt data em que o usuário assistiu. Datas futuras não são aceitas.
     */
    fun save(movieId: Long, rating: Float, comment: String?, watchedAt: LocalDate) {
        if (rating < 0.5f) {
            _error.value = R.string.review_error_rating
            return
        }
        if (watchedAt.isAfter(LocalDate.now())) {
            _error.value = R.string.review_error_post_date
            return
        }
        _error.value = null
        diaryRepository.saveReview(movieId, rating, comment?.ifBlank { null }, watchedAt,
            onSuccess = { _saved.value = true },
            onFailure = { _error.value = R.string.error_save_database }
        )
    }
}