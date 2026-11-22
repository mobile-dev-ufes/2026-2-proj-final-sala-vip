package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.data.repository.MovieRepository
import org.intellij.lang.annotations.Language

class SearchVM(application: Application) : AndroidViewModel(application) {

    private val _msg = MutableLiveData<String>()

    val msg : LiveData<String> get() = _msg

    private val _movies = MutableLiveData<List<MovieDto>>()

    val movies : LiveData<List<MovieDto>> get() = _movies

    private var movieRepository = MovieRepository(application)

    fun searchMoviesWithString(query: String, language: String = "pt-BR", page: Int = 1 ){
        movieRepository.getMoviesFromSearch(query, page, language, onSucesso ={
            result -> _movies.value = result }, onErro={ message ->_msg.value= message })

    }
}