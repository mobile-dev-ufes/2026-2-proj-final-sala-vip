package com.mobile.salavip.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.repository.DiaryRepository
import java.time.LocalDate

class ReviewViewModel(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)

    val error = MutableLiveData<Int?>()

    val saved = MutableLiveData<Boolean>()

    fun save(movieId: Int, rating: Float, comment: String?, watchedAt: LocalDate) {
        if (rating < 0.5f) {
            error.value = R.string.review_error_rating
            return
        }
        if (watchedAt.isAfter(LocalDate.now())) {
            error.value = R.string.review_error_post_date
            return
        }
        error.value = null
        diaryRepository.saveReview(movieId, rating, comment?.ifBlank { null }, watchedAt)
        saved.value = true
    }
}