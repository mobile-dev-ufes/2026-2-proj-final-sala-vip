package com.mobile.salavip.data.repository

import android.util.Log
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.mobile.salavip.R
import com.mobile.salavip.data.client.RetrofitClient
import com.mobile.salavip.data.model.response.Genres
import com.mobile.salavip.data.model.response.GenresDto
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.data.model.response.MovieResponse
import com.mobile.salavip.data.model.toDto
import com.mobile.salavip.data.model.toEntity
import com.mobile.salavip.data.room.AppDatabase
import com.mobile.salavip.data.service.TmdbService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.Executors
import kotlin.collections.emptyMap

class MovieRepository(private val context: Context) {

    private val service = RetrofitClient.createService(TmdbService::class.java)

    private val movieDao = AppDatabase.getDatabase(context).movieDAO()
    private val diskIO = Executors.newSingleThreadExecutor()
    private val mainThread = Handler(Looper.getMainLooper())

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
                onErro(context.getString(R.string.conection_error))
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
                    diskIO.execute {
                        movieDao.insertAll(genredMovies.map { it.toEntity() })
                    }

                    onSucesso(genredMovies)

                } else {
                    onErro("Erro HTTP: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                if(page == 1){
                    diskIO.execute {
                        val cached = movieDao.searchMoviesSync(query)
                        mainThread.post {
                            if (cached.isNotEmpty()) {
                                onSucesso(cached.map { it.toDto() })
                            } else {
                                onErro(context.getString(R.string.conection_error))
                            }
                        }
                    }
                } else {
                    onErro(context.getString(R.string.conection_error))
                }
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
                onErro(context.getString(R.string.conection_error))
                Log.e("RetrofitDebug", "Erro: ${t.message}", t)
            }
        })
    }
    companion object{
        private var cachedGenres: Map<Long, GenresDto>? = null
    }

}