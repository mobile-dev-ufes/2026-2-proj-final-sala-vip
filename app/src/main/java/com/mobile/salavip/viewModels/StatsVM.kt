package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.mobile.salavip.data.model.RatingCount
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository
import com.mobile.salavip.util.GenreNames

class StatsVM(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)

    val watchedCount: LiveData<Int> = diaryRepository.countByStatus(WatchStatus.WATCHED)
    val reviewCount: LiveData<Int> = diaryRepository.countReviews()
    val averageRating: LiveData<Double?> = diaryRepository.getAverageRating()
    val wantToWatchCount: LiveData<Int> = diaryRepository.countByStatus(WatchStatus.WANT_TO_WATCH)

    val ratingDistribution: LiveData<List<RatingCount>> =
        diaryRepository.getRatingDistribution().map { counts ->
            (1..10).map { step ->
                val rating = step * 0.5f
                val total = counts.find { it.rating == rating }?.total ?: 0
                RatingCount(rating, total)
            }
        }

    val topGenres: LiveData<List<Pair<String, Int>>> =
        diaryRepository.getWatchListByStringAndStatus(WatchStatus.WATCHED, "").map { items ->
            items.flatMap { it.movie.genres }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(5)
                .map { GenreNames.getName(getApplication(), it.key) to it.value }
        }
}