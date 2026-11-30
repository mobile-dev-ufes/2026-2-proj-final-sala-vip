package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.model.WatchListEntity
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository

/**
 * Responsável por gerenciar os dados e ações da tela de detalhes do filme.
 *
 * Faz a intermediação entre [MovieScreenFragment] e [DiaryRepository], permitindo persistir
 * informações do filme, gerenciar seu status na lista de acompanhamento (watchlist) e carregar
 * avaliações pessoais associadas.
 *
 * @param application Instância de [Application] utilizada para inicializar o [DiaryRepository].
 */

class MovieScreenVM(application: Application) : AndroidViewModel(application) {

    val diaryRepository = DiaryRepository(application)

    private val _message = MutableLiveData<Int?>()
    val message: LiveData<Int?> = _message

    lateinit var review: LiveData<ReviewEntity?>

    lateinit var watchListEntry: LiveData<WatchListEntity?>

    /**
     * Salva ou atualiza os metadados de um filme no banco de dados local via [DiaryRepository].
     *
     * Em caso de falha na persistência, emite o identificador do recurso de erro em [message].
     *
     * @param movie Entidade [MovieEntity] contendo os dados do filme a ser salvo.
     */
    fun saveMovie(movie: MovieEntity) {
        diaryRepository.saveMovie(movie,
            onSuccess = { },
            onFailure = { _message.value = R.string.error_save_database }
        )
    }

    /**
     * Adiciona ou atualiza um filme na watchlist do usuário com o status informado.
     *
     * Emite uma mensagem de confirmação ou de erro em [message] conforme o resultado da operação.
     *
     * @param movie Entidade [MovieEntity] representando o filme selecionado.
     * @param status Estado de acompanhamento definido em [WatchStatus].
     */
    fun addToWatchList(movie: MovieEntity, status: WatchStatus) {
        diaryRepository.addToWatchList(
            movie,
            status,
            onSuccess = { _message.value = R.string.watchlist_added },
            onFailure = { _message.value = R.string.error_save_database }
        )
    }

    /**
     * Inicializa o [review] com a avaliação pessoal do filme especificado.
     *
     * @param movieId Identificador único do filme na API do TMDB.
     */
    fun loadReview(movieId: Long){
        review = diaryRepository.getReview(movieId)

    }
    /**
     * Inicializa o [watchListEntry] com o registro atual do filme na watchlist.
     *
     * @param movieId Identificador único do filme na API do TMDB.
     */
    fun loadStatus(movieId: Long){
        watchListEntry = diaryRepository.getWatchListEntry(movieId)
    }


}