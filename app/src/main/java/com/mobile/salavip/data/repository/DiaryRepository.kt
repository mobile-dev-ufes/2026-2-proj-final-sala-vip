package com.mobile.salavip.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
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

    fun addToWatchList(movieId: Int,status: WatchStatus){
        val watchList = WatchListEntity(movieId, status,addedAt = System.currentTimeMillis())
        watchListDao.insert(watchList)
    }

    fun removeFromWatchList(movieId: Int) {
        watchListDao.deleteByMovieId(movieId)
    }

    fun getWatchListEntry(movieId: Int): LiveData<WatchListEntity?> {
        return watchListDao.getEntryByMovieId(movieId)
    }

    //Quando movie tiver pronto é só descomentar isso aqui
//    fun getWatchListByStatus(status: WatchStatus): LiveData<List<WatchListItem>>{
//       return watchListDao.getWatchListByStatus(status)
//    }

    fun saveReview(movieId:Int,rating: Float,comment: String?,watchedAt: LocalDate = LocalDate.now()){
        val review = ReviewEntity(movieId,rating,comment,watchedAt)
        val watchList = WatchListEntity(movieId, WatchStatus.WATCHED,addedAt = System.currentTimeMillis())

        reviewDao.insert(review)
        watchListDao.insert(watchList)
    }

    fun getReview(movieId: Int): LiveData<ReviewEntity?>{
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

}