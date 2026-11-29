package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.R
import com.mobile.salavip.data.repository.ClubRepository

class RateSessionVM(application: Application) : AndroidViewModel(application) {

    private val clubRepository = ClubRepository()

    private val _error = MutableLiveData<Int?>()
    val error: LiveData<Int?> = _error

    private val _saved = MutableLiveData<Boolean>()
    val saved: LiveData<Boolean> = _saved

    fun save(
        clubId: String, sessionId: String, movieId: Long,
        title: String, posterPath: String?, rating: Float, comment: String?
    ) {
        if (rating < 0.5f) {
            _error.value = R.string.review_error_rating
            return
        }

        clubRepository.submitRating(
            clubId, sessionId, movieId, title, posterPath, rating, comment
        ) { result ->
            result.onSuccess { _saved.value = true }
            result.onFailure { _error.value = R.string.rate_session_error_save }
        }
    }
}