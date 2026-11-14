package com.mobile.salvavip.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "review")
data class ReviewEntity(
    @PrimaryKey
    val movieId: Int,
    val rating: Float,
    val comment: String?,
    val watchedAt: LocalDate
)
