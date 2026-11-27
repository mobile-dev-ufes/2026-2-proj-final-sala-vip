package com.mobile.salavip.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.RatingCount
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.model.WatchListEntity
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.room.AppDatabase
import java.time.LocalDate

class DiaryRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)

    private val reviewDao = database.reviewDAO()

    private val watchListDao = database.watchListDAO()

    private val movieDao = database.movieDAO()

    fun addToWatchList(movie: MovieEntity, status: WatchStatus, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            movieDao.insert(movie)
            val watchList = WatchListEntity(movie.id, status, addedAt = System.currentTimeMillis())
            watchListDao.insert(watchList)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    fun removeFromWatchList(movieId: Long, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            watchListDao.deleteByMovieId(movieId)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    fun getWatchListEntry(movieId: Long): LiveData<WatchListEntity?> {
        return watchListDao.getEntryByMovieId(movieId)
    }

    fun getWatchListByStatus(status: WatchStatus): LiveData<List<WatchListItem>>{
       return watchListDao.getWatchListByStatus(status)
    }

    fun saveReview(
        movieId: Long,
        rating: Float,
        comment: String?,
        watchedAt: LocalDate = LocalDate.now(),
        onSuccess: () -> Unit,
        onFailure: () -> Unit
    ) {
        try {
            val review = ReviewEntity(movieId, rating, comment, watchedAt)
            val watchList = WatchListEntity(movieId, WatchStatus.WATCHED, addedAt = System.currentTimeMillis())
            reviewDao.insert(review)
            watchListDao.insert(watchList)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    fun getReview(movieId: Long): LiveData<ReviewEntity?>{
        return reviewDao.getReviewByMovieId(movieId)
    }

    fun countReviews(): LiveData<Int>{
        return reviewDao.countReviews()
    }

    fun getAverageRating(): LiveData<Double?>{
        return reviewDao.averageRating()
    }

    fun countByStatus(status: WatchStatus): LiveData<Int>{
        return watchListDao.countByStatus(status)
    }

    fun getMovie(movieId: Long): LiveData<MovieEntity?> {
        return movieDao.getMovieById(movieId)
    }

    fun getRatingDistribution(): LiveData<List<RatingCount>>{
        return reviewDao.ratingDistribution()
    }

    fun getReviewedMovies():LiveData<List<MovieEntity>>{
        return reviewDao.getReviewedMovies()
    }

    fun saveMovie(movie: MovieEntity, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            movieDao.insert(movie)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

}