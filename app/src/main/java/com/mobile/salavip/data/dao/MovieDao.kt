package com.mobile.salavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salavip.data.model.MovieEntity

@Dao
interface MovieDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(movie: MovieEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(movies: List<MovieEntity>)

    @Query("SELECT * FROM movie WHERE id = :movieId")
    fun getMovieById(movieId: Long): LiveData<MovieEntity?>

    @Query("SELECT * FROM movie WHERE id = :movieId")
    fun getMovieByIdSync(movieId: Long): MovieEntity?

    @Query("SELECT * FROM movie")
    fun getAllMoviesSync(): List<MovieEntity>

    @Query("SELECT * FROM movie WHERE title LIKE '%' || :query || '%'")
    fun searchMoviesSync(query: String): List<MovieEntity>


}