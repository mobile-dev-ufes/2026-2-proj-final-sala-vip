package com.mobile.salavip.data.model

import androidx.room.Entity
import java.time.LocalDate

@Entity(tableName = "review", primaryKeys = ["userId", "movieId"])
data class ReviewEntity(
    val userId: String,
    val movieId: Long,
    val rating: Float,
    val comment: String?,
    val watchedAt: LocalDate
)
