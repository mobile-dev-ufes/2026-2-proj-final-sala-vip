package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.model.WatchListEntity
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository

class MovieScreenVM(application: Application) : AndroidViewModel(application) {

    val diaryRepository = DiaryRepository(application)

    private val _message = MutableLiveData<Int?>()
    val message: LiveData<Int?> = _message

    lateinit var review: LiveData<ReviewEntity?>

    lateinit var watchListEntry: LiveData<WatchListEntity?>
    fun saveMovie(movie: MovieEntity) {
        diaryRepository.saveMovie(movie,
            onSuccess = { },
            onFailure = { _message.value = R.string.error_save_database }
        )
    }

    fun addToWatchList(movie: MovieEntity, status: WatchStatus){
        diaryRepository.addToWatchList(movie, status,
            onSuccess = { _message.value = R.string.watchlist_added },
            onFailure = { _message.value = R.string.error_save_database }
        )
    }
    fun loadReview(movieId: Long){
        review = diaryRepository.getReview(movieId)

    }

    fun loadStatus(movieId: Long){
        watchListEntry = diaryRepository.getWatchListEntry(movieId)
    }


}