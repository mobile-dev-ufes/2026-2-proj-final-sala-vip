package com.mobile.salavip.data.service

import com.mobile.salavip.data.model.response.Genres
import com.mobile.salavip.data.model.response.MovieResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Call

interface TmdbService {

    @GET("discover/movie")
    fun getMovies(@Query("include_adult") includeAdult: Boolean = false,
                  @Query("include_video") includeVideo: Boolean = false,
                  @Query("language") language: String = "pt-BR",
                  @Query("page")page: Int = 1): Call<MovieResponse>

    @GET("genre/movie/list")
    fun getMovieGenres(@Query("language") language: String = "pt-BR"): Call<Genres>

    @GET("search/movie")
    fun getMoviesFromQuery(@Query("query")query: String, @Query("language") language: String = "pt-BR", @Query("page")page: Int = 1):Call<MovieResponse>

}