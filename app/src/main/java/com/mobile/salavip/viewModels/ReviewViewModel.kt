package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.repository.DiaryRepository
import java.time.LocalDate

class ReviewViewModel(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)

    val error = MutableLiveData<Int?>()

    val saved = MutableLiveData<Boolean>()

    lateinit var review: LiveData<ReviewEntity?>

    fun loadReview(movieId: Int) {
        review = diaryRepository.getReview(movieId)
    }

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