package com.mobile.salvavip.data.room

import androidx.room.TypeConverter
import com.mobile.salvavip.data.model.WatchStatus

class Converters {

    @TypeConverter
    fun watchStatusToString(status: WatchStatus): String{
        return status.name
    }

    @TypeConverter
    fun stringToWatchStatus(status: String): WatchStatus{
        return WatchStatus.valueOf(status)
    }
}