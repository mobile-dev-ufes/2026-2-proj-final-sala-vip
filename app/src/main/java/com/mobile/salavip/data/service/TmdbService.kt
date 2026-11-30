package com.mobile.salavip.data.service

import com.mobile.salavip.data.model.response.Genres
import com.mobile.salavip.data.model.response.MovieResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Call

/** Endpoints da API do TMDB usados pelo app. */
interface TmdbService {

    /** Busca a página [page] de filmes populares no idioma [language]. */
    @GET("discover/movie")
    fun getMovies(@Query("include_adult") includeAdult: Boolean = false,
                  @Query("include_video") includeVideo: Boolean = false,
                  @Query("language") language: String = "pt-BR",
                  @Query("page")page: Int = 1): Call<MovieResponse>

    /** Busca a lista de gêneros de filmes no idioma [language]. */
    @GET("genre/movie/list")
    fun getMovieGenres(@Query("language") language: String = "pt-BR"): Call<Genres>

    /** Busca a página [page] de filmes cujo título combina com [query]. */
    @GET("search/movie")
    fun getMoviesFromQuery(@Query("query")query: String, @Query("language") language: String = "pt-BR", @Query("page")page: Int = 1):Call<MovieResponse>

}