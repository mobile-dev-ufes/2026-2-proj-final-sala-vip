package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import com.mobile.salavip.R
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository

class WatchListVM(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)
    private val _selectedStatus = MutableLiveData<WatchStatus>(WatchStatus.WANT_TO_WATCH)
    val selectedStatus:LiveData<WatchStatus> = _selectedStatus

    private val _error = MutableLiveData<Int?>()
    val error: LiveData<Int?> = _error

    private val _message = MutableLiveData<Int?>()
    val message: LiveData<Int?> = _message

    val wantToWatchCount = diaryRepository.countByStatus(WatchStatus.WANT_TO_WATCH)
    val watchingCount = diaryRepository.countByStatus(WatchStatus.WATCHING)
    val watchedCount = diaryRepository.countByStatus(WatchStatus.WATCHED)

    private val _searchText = MutableLiveData("")

    val items: LiveData<List<WatchListItem>> = selectedStatus.switchMap { status ->
        _searchText.switchMap { text ->
            diaryRepository.getWatchListByStringAndStatus(status, text)
        }
    }

    fun search(text: String) {
        _searchText.value = text
    }

    fun selectStatus(status: WatchStatus) {
        _selectedStatus.value = status
    }

    fun removeFromWatchList(movieId: Long) {
        diaryRepository.removeFromWatchList(movieId,
            onSuccess = { _message.value = R.string.watchlist_removed },
            onFailure = { _error.value = R.string.error_remove_database }
        )
    }

    fun clearMessage() {
        _message.value = null
    }

    fun clearError() {
        _error.value = null
    }
}