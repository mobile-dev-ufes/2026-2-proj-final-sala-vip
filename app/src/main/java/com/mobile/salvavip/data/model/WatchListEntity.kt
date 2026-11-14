package com.mobile.salvavip.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "watch_list")
data class WatchListEntity (
    @PrimaryKey
    val movieId:Int,
    val status: WatchStatus,
    val addedAt: Long
)