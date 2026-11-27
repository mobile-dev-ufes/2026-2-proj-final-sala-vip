package com.mobile.salavip.data.model

data class RankingItem(
    val movieId: Long,
    val title: String,
    val posterPath: String?,
    val average: Float,
    val count: Int
)
