package com.mobile.salavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salavip.data.model.MovieEntity

/** Acesso à tabela `movie`, com os dados dos filmes salvos pelo app. */
@Dao
interface MovieDao {

    /** Salva o [movie], substituindo os dados se ele já existir. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(movie: MovieEntity)

    /** Salva todos os [movies], substituindo os que já existirem. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(movies: List<MovieEntity>)

    /** Acompanha o filme de id [movieId]; o valor é `null` se ele não estiver salvo. */
    @Query("SELECT * FROM movie WHERE id = :movieId")
    fun getMovieById(movieId: Long): LiveData<MovieEntity?>

    /** Busca o filme de id [movieId] fora da thread principal, ou `null` se ele não estiver salvo. */
    @Query("SELECT * FROM movie WHERE id = :movieId")
    fun getMovieByIdSync(movieId: Long): MovieEntity?

    /** Lista todos os filmes salvos, fora da thread principal. */
    @Query("SELECT * FROM movie")
    fun getAllMoviesSync(): List<MovieEntity>

    /** Busca, fora da thread principal, os filmes salvos cujo título contém [query]. */
    @Query("SELECT * FROM movie WHERE title LIKE '%' || :query || '%'")
    fun searchMoviesSync(query: String): List<MovieEntity>


}