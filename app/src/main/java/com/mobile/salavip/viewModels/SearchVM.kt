package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.application
import com.mobile.salavip.R
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.data.repository.MovieRepository
import com.mobile.salavip.data.repository.SettingsRepository

/**
 * Faz o intermédio entre as telas de [com.mobile.salavip.ui.SearchFragment] e
 * [com.mobile.salavip.ui.AddSuggestionFragment] e os repositoies de [MovieRepository]
 * e [SettingsRepository].
 *
 * Permite que o usuário faça busca de filmes pela api do tmdb com uma string e
 * que busque por mais resultados. Também devolve o idioma atual do app;
 *
 * @param application Instância de [Application] necessária para acesso a recursos e repositórios.
 */

class SearchVM(application: Application) : AndroidViewModel(application) {

    private val _msg = MutableLiveData<String>()

    val msg : LiveData<String> get() = _msg

    private val _movies = MutableLiveData<List<MovieDto>>()

    val movies : LiveData<List<MovieDto>> get() = _movies

    private val _page = MutableLiveData<Int>()

    val page: LiveData<Int> get() = _page

    private val _results = MutableLiveData<Int>()

    val results: LiveData<Int> get() = _results

    private var movieRepository = MovieRepository(application)

    private val _loading = MutableLiveData<Boolean>()

    val loading: LiveData<Boolean> get() = _loading
    private val settingsRepository = SettingsRepository(application)


    /**
    * Converte o código de idioma configurado no aplicativo para o padrão esperado pela API do TMDB.
    *
    * @return Código de localidade no formato `"pt-BR"` ou `"en-US"` (padrão `"pt-BR"`).
    */

    private fun currentLanguage() = when(settingsRepository.language()){
        ("pt") -> "pt-BR"
        ("en") -> "en-US"
        else -> "pt-BR"
    }

    /**
     * Permite a busca de filmes com string, linguagem atual do app e default de paginação.
     * Caso [query] esteja vazio, emite uma mensagem de aviso em [msg] sem consultar a API.
     * @param query: string de busca digitada pelo usuário;
     * @param language: idioma obtido através de da função [currentLanguage] que retorna a configuração
     * de idioma do aplicativo.
     * @param page: padrão de página 1 para a primeira busca com uma string.
     */
    fun searchMoviesWithString(query: String, language: String = currentLanguage() , page: Int = 1 ){
        if(query.isEmpty()){
            _msg.value = application.getString(R.string.empty_search)
        }
        else {
            _page.value = 1
            _loading.value = true
            movieRepository.getMoviesFromSearch(
                query, page, language, onSucesso = { result ->
                    _movies.value = result
                    _results.value = result.size
                    _loading.value = false
                },
                onErro = { message ->
                    _msg.value = message
                    _loading.value = false
                })
        }
    }
    /**
    * Carrega a próxima página de resultados para a busca atual e anexa os novos filmes à lista [movies].
    *
    * @param query Termo de busca digitado pelo usuário.
    * @param language Código de idioma da consulta (obtido por padrão via [currentLanguage]).
    * @param page Parâmetro reservado para compatibilidade de assinatura; a paginação real incrementa [_page].
    */
    fun searchMoreMoviesWithString(query: String, language: String = currentLanguage() , page: Int = 1 ){

        if(query.isEmpty()){
            _msg.value = application.getString(R.string.empty_search)
        }else {

            _loading.value = true
            _page.value = _page.value?.plus(1)
            movieRepository.getMoviesFromSearch(
                query,
                _page.value ?: 1,
                language,
                onSucesso = { result ->
                    _movies.value = _movies.value?.plus(result)
                    _results.value = result.size
                    _loading.value = false
                },
                onErro = { message ->
                    _msg.value = message
                    _loading.value = false
                })
        }
    }
}