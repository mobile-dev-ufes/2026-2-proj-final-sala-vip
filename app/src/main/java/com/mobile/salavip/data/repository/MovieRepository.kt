package com.mobile.salavip.data.repository

import android.util.Log
import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.mobile.salavip.R
import com.mobile.salavip.data.client.RetrofitClient
import com.mobile.salavip.data.model.response.Genres
import com.mobile.salavip.data.model.response.GenresDto
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.data.model.response.MovieResponse
import com.mobile.salavip.data.service.TmdbService
import org.intellij.lang.annotations.Language
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.collections.emptyMap

class MovieRepository(context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val service = RetrofitClient.createService(TmdbService::class.java)


    fun getMoviesFromTMDB(page: Int = 1, language: String = "pt-BR", onSucesso: (List<MovieDto>) -> Unit,
                          onErro: (String) -> Unit){
        service.getMovies(false, false,  language, page).enqueue(object : Callback<MovieResponse> {
            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                val novos = response.body()?.movies
                if (response.isSuccessful && novos != null) {
                    onSucesso(novos)
                } else {
                    onErro("Erro HTTP: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                onErro(R.string.conection_error.toString())
                Log.e("RetrofitDebug", "Erro: ${t.message}", t)
            }
        })
    }

    fun getMoviesFromSearch(query: String, page: Int, language: String = "pt-BR",  onSucesso: (List<MovieDto>) -> Unit,
                            onErro: (String) -> Unit) {
        getGenres(
            language = language,
            onSucesso = { listaGeneros ->
                val mapa = listaGeneros.associateBy { it.id }
                executeSearch(query, page, language, mapa, onSucesso, onErro)
            },
            onErro = {
                executeSearch(query, page, language, emptyMap(), onSucesso, onErro)
            }
        )
    }
    fun executeSearch(query: String,page: Int = 1, language: String = "pt-BR", genreMap: Map<Long, GenresDto>,onSucesso: (List<MovieDto>) -> Unit,
                          onErro: (String) -> Unit){
        service.getMoviesFromQuery(query,  language, page).enqueue(object : Callback<MovieResponse> {
            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                val results = response.body()?.movies

                if (response.isSuccessful && results != null) {
                    val genredMovies = results.map { movie ->
                        val foundGenres = movie.genres.mapNotNull { id ->
                            genreMap[id.toLong()]?.name }
                            .joinToString(", ")


                        movie.copy(genreNames = foundGenres)
                    }

                    onSucesso(genredMovies)

                } else {
                    onErro("Erro HTTP: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                onErro(R.string.conection_error.toString())
                Log.e("RetrofitDebug", "Erro: ${t.message}", t)
            }
        })
    }

    fun getGenres(language: String = "pt-BR", onSucesso: (List<GenresDto>) -> Unit,
                  onErro: (String) -> Unit){

        cachedGenres?.let { mapa ->
            onSucesso(mapa.values.toList())
            return
        }
        service.getMovieGenres( language).enqueue(object : Callback<Genres> {
            override fun onResponse(call: Call<Genres>, response: Response<Genres>) {
                val novos = response.body()?.genres
                if (response.isSuccessful && novos != null) {
                    cachedGenres = novos.associateBy { it.id }
                    onSucesso(novos)
                } else {
                    onErro("Erro HTTP: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<Genres>, t: Throwable) {
                onErro(R.string.conection_error.toString())
                Log.e("RetrofitDebug", "Erro: ${t.message}", t)
            }
        })
    }
    companion object{
        private var cachedGenres: Map<Long, GenresDto>? = null
    }

}