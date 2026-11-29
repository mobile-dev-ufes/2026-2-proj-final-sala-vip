package com.mobile.salavip.data.model

import androidx.room.Entity

@Entity(tableName = "watch_list", primaryKeys = ["userId", "movieId"])
data class WatchListEntity (
    val userId: String,
    val movieId: Long,
    val status: WatchStatus,
    val addedAt: Long
)
