package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.data.repository.MovieRepository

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

    fun searchMoviesWithString(query: String, language: String = "pt-BR", page: Int = 1 ){
        _page.value = 1
        movieRepository.getMoviesFromSearch(query, page, language, onSucesso ={
            result -> _movies.value = result
                                       _results.value = result.size},
            onErro={ message ->_msg.value= message })

    }
    fun searchMoreMoviesWithString(query: String, language: String = "pt-BR", page: Int = 1 ){
        _page.value = _page.value?.plus(1)
        movieRepository.getMoviesFromSearch(query, _page.value?: 1 , language, onSucesso ={
                result -> _movies.value = _movies.value?.plus(result)
                _results.value = result.size
        }, onErro={ message ->_msg.value= message })

    }
}