package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository

class MovieScreenVM(application: Application) : AndroidViewModel(application) {

    val diaryRepository = DiaryRepository(application)


    fun addToWatchList(movie: MovieEntity, status: WatchStatus){
        diaryRepository.addToWatchList(movie, status)
    }
}