package com.mobile.salavip.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "watch_list")
data class WatchListEntity (
    @PrimaryKey
    val movieId: Long,
    val status: WatchStatus,
    val addedAt: Long
)