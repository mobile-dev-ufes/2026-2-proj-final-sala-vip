package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository

class WatchListVM(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)
    private val _selectedStatus = MutableLiveData<WatchStatus>(WatchStatus.WANT_TO_WATCH)
    val selectedStatus:LiveData<WatchStatus> = _selectedStatus

    val wantToWatchCount = diaryRepository.countByStatus(WatchStatus.WANT_TO_WATCH)
    val watchingCount = diaryRepository.countByStatus(WatchStatus.WATCHING)
    val watchedCount = diaryRepository.countByStatus(WatchStatus.WATCHED)

    // Descomentar quando o MovieEntity da A estiver na main
// val items: LiveData<List<WatchListItem>> = selectedStatus.switchMap { status ->
//     diaryRepository.getWatchListByStatus(status)
// }

    fun selectStatus(status: WatchStatus) {
        _selectedStatus.value = status
    }

    fun removeFromWatchList(movieId: Int) {
        diaryRepository.removeFromWatchList(movieId)
    }


}