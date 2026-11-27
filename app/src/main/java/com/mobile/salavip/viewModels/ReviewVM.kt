package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.repository.DiaryRepository
import java.time.LocalDate

class ReviewVM(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)

    private val _error = MutableLiveData<Int?>()
    val error: LiveData<Int?> = _error

    private val _saved = MutableLiveData<Boolean>()
    val saved: LiveData<Boolean> = _saved

    lateinit var review: LiveData<ReviewEntity?>

    fun loadReview(movieId: Long) {
        review = diaryRepository.getReview(movieId)
    }

    fun save(movieId: Long, rating: Float, comment: String?, watchedAt: LocalDate) {
        if (rating < 0.5f) {
            _error.value = R.string.review_error_rating
            return
        }
        if (watchedAt.isAfter(LocalDate.now())) {
            _error.value = R.string.review_error_post_date
            return
        }
        _error.value = null
        diaryRepository.saveReview(movieId, rating, comment?.ifBlank { null }, watchedAt,
            onSuccess = { _saved.value = true },
            onFailure = { _error.value = R.string.error_save_database }
        )
    }
}