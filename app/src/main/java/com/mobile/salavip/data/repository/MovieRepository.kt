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

/**
 * Busca filmes e gêneros no TMDB e salva os filmes no banco local.
 * Sem conexão, a primeira página da busca usa os filmes já salvos.
 *
 * @property context usado para abrir o banco, ler o idioma e as mensagens de erro.
 */
class MovieRepository(private val context: Context) {

    private val service = RetrofitClient.createService(TmdbService::class.java)

    private val movieDao = AppDatabase.getDatabase(context).movieDAO()
    private val diskIO = Executors.newSingleThreadExecutor()
    private val mainThread = Handler(Looper.getMainLooper())

    private val settingsRepository = SettingsRepository(context)
    /** Idioma escolhido no app, no formato usado pelo TMDB. */
    private fun currentLanguage() = when(settingsRepository.language()){
        ("pt") -> "pt-BR"
        ("en") -> "en-US"
        else -> "pt-BR"
    }
    /** Busca filmes pelo título [query], com os nomes dos gêneros preenchidos sempre que possível. */
    fun getMoviesFromSearch(query: String, page: Int, language: String = currentLanguage(),  onSucesso: (List<MovieDto>) -> Unit,
                            onErro: (String) -> Unit) {
        getGenres(
            language = language,
            onSucesso = { genreList ->
                val mapa = genreList.associateBy { it.id }
                executeSearch(query, page, language, mapa, onSucesso, onErro)
            },
            onErro = {
                executeSearch(query, page, language, emptyMap(), onSucesso, onErro)
            }
        )
    }
    /** Faz a busca no TMDB, preenche os gêneros com [genreMap] e salva os filmes no banco. */
    fun executeSearch(query: String,page: Int = 1, language: String =currentLanguage(), genreMap: Map<Long, GenresDto>,onSucesso: (List<MovieDto>) -> Unit,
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
                    onErro(context.getString(R.string.error_http, response.code()))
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

    /** Busca os gêneros do TMDB; depois da primeira vez, usa a lista guardada em memória. */
    fun getGenres(language: String = currentLanguage(), onSucesso: (List<GenresDto>) -> Unit,
                  onErro: (String) -> Unit){

        cachedGenres?.let { map ->
            onSucesso(map.values.toList())
            return
        }
        service.getMovieGenres( language).enqueue(object : Callback<Genres> {
            override fun onResponse(call: Call<Genres>, response: Response<Genres>) {
                val new = response.body()?.genres
                if (response.isSuccessful && new != null) {
                    cachedGenres = new.associateBy { it.id }
                    onSucesso(new)
                } else {
                    onErro(context.getString(R.string.error_http, response.code()))
                }
            }
            override fun onFailure(call: Call<Genres>, t: Throwable) {
                onErro(context.getString(R.string.conection_error))
            }
        })
    }
    companion object{
        private var cachedGenres: Map<Long, GenresDto>? = null
    }

}