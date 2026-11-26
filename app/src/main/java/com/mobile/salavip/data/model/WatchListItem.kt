package com.mobile.salavip.data.model

import androidx.room.Embedded

data class WatchListItem(
    @Embedded val movie: MovieEntity,
    val status: WatchStatus
)
