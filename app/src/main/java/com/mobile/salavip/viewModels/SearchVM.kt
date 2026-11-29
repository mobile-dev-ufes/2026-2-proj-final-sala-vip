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

    private fun currentLanguage() = when(settingsRepository.language()){
        ("pt") -> "pt-BR"
        ("en") -> "en-US"
        else -> "pt-BR"
    }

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