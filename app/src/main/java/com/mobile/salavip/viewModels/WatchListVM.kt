package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import com.mobile.salavip.R
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository

/**
 * ViewModel da tela Minha lista.
 *
 * Guarda a aba aberta e o texto da busca, e entrega os filmes que combinam com os dois.
 * Também conta os filmes de cada aba e remove filmes da lista.
 *
 * @param application usada para abrir o banco.
 */
class WatchListVM(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)
    private val _selectedStatus = MutableLiveData<WatchStatus>(WatchStatus.WANT_TO_WATCH)

    /** Status da aba aberta. */
    val selectedStatus:LiveData<WatchStatus> = _selectedStatus

    private val _error = MutableLiveData<Int?>()

    /** Id da mensagem de erro a mostrar, ou `null` se não houver erro. */
    val error: LiveData<Int?> = _error

    private val _message = MutableLiveData<Int?>()

    /** Id da mensagem de sucesso a mostrar, ou `null` se não houver mensagem. */
    val message: LiveData<Int?> = _message

    /** Quantos filmes o usuário tem na aba "Quero ver". */
    val wantToWatchCount = diaryRepository.countByStatus(WatchStatus.WANT_TO_WATCH)

    /** Quantos filmes o usuário tem na aba "Vendo". */
    val watchingCount = diaryRepository.countByStatus(WatchStatus.WATCHING)

    /** Quantos filmes o usuário tem na aba "Visto". */
    val watchedCount = diaryRepository.countByStatus(WatchStatus.WATCHED)

    private val _searchText = MutableLiveData("")

    /**
     * Filmes da aba aberta cujo título contém o texto da busca, do mais recente para o
     * mais antigo.
     *
     * A consulta é refeita sempre que a aba ou o texto mudam. Com a busca vazia, traz
     * todos os filmes da aba.
     */
    val items: LiveData<List<WatchListItem>> = selectedStatus.switchMap { status ->
        _searchText.switchMap { text ->
            diaryRepository.getWatchListByStringAndStatus(status, text)
        }
    }

    /**
     * Troca o texto da busca. A lista em [items] é atualizada na hora.
     *
     * @param text parte do título a procurar; vazio mostra a aba inteira.
     */
    fun search(text: String) {
        _searchText.value = text
    }

    /**
     * Troca a aba aberta.
     *
     * @param status status da aba a abrir.
     */
    fun selectStatus(status: WatchStatus) {
        _selectedStatus.value = status
    }

    /**
     * Remove o filme da lista do usuário, junto com a avaliação dele.
     *
     * O resultado chega por [message] ou [error].
     *
     * @param movieId id do filme no TMDB.
     */
    fun removeFromWatchList(movieId: Long) {
        diaryRepository.removeFromWatchList(movieId,
            onSuccess = { _message.value = R.string.watchlist_removed },
            onFailure = { _error.value = R.string.error_remove_database }
        )
    }

    /** Limpa [message] depois que a tela mostrou a mensagem, para ela não aparecer de novo. */
    fun clearMessage() {
        _message.value = null
    }

    /** Limpa [error] depois que a tela mostrou o erro, para ele não aparecer de novo. */
    fun clearError() {
        _error.value = null
    }
}