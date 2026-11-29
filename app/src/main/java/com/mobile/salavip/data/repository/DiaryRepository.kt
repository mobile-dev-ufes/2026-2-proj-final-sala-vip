package com.mobile.salavip.data.repository

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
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

    private val userId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun addToWatchList(movie: MovieEntity, status: WatchStatus, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            movieDao.insert(movie)
            val watchList = WatchListEntity(userId, movie.id, status, addedAt = System.currentTimeMillis())
            watchListDao.insert(watchList)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    fun removeFromWatchList(movieId: Long, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            watchListDao.deleteByMovieId(userId, movieId)
            reviewDao.deleteByMovieId(userId, movieId)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    fun getWatchListEntry(movieId: Long): LiveData<WatchListEntity?> {
        return watchListDao.getEntryByMovieId(userId, movieId)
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
            val review = ReviewEntity(userId, movieId, rating, comment, watchedAt)
            val watchList = WatchListEntity(userId, movieId, WatchStatus.WATCHED, addedAt = System.currentTimeMillis())
            reviewDao.insert(review)
            watchListDao.insert(watchList)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    fun getReview(movieId: Long): LiveData<ReviewEntity?>{
        return reviewDao.getReviewByMovieId(userId, movieId)
    }

    fun countReviews(): LiveData<Int>{
        return reviewDao.countReviews(userId)
    }

    fun getAverageRating(): LiveData<Double?>{
        return reviewDao.averageRating(userId)
    }

    fun countByStatus(status: WatchStatus): LiveData<Int>{
        return watchListDao.countByStatus(userId, status)
    }

    fun getMovie(movieId: Long): LiveData<MovieEntity?> {
        return movieDao.getMovieById(movieId)
    }

    fun getRatingDistribution(): LiveData<List<RatingCount>>{
        return reviewDao.ratingDistribution(userId)
    }

    fun getReviewedMovies():LiveData<List<MovieEntity>>{
        return reviewDao.getReviewedMovies(userId)
    }

    fun saveMovie(movie: MovieEntity, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            movieDao.insert(movie)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }
    fun getWatchListByStringAndStatus(status: WatchStatus, string: String): LiveData<List<WatchListItem>> {
        return watchListDao.getWatchListByStringAndStatus(userId, status, string)
    }


}