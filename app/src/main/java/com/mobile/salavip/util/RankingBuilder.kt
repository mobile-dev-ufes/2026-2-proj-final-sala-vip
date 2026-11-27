package com.mobile.salavip.util

import com.mobile.salavip.data.model.RankingItem
import com.mobile.salavip.data.model.Rating

object RankingBuilder {
    fun build(ratings: List<Rating>): List<RankingItem> {
        val byMovie = mutableMapOf<Long, MutableList<Rating>>()
        for (rating in ratings) {
            val list = byMovie.getOrPut(rating.movieId) { mutableListOf() }
            list.add(rating)
        }

        val result = mutableListOf<RankingItem>()
        for ((movieId, movieRatings) in byMovie) {
            var sum = 0f
            for (r in movieRatings) {
                sum += r.rating
            }
            val first = movieRatings[0]
            result.add(
                RankingItem(
                    movieId = movieId,
                    title = first.title,
                    posterPath = first.posterPath,
                    average = sum / movieRatings.size,
                    count = movieRatings.size
                )
            )
        }

        return result.sortedByDescending { it.average }
    }
}