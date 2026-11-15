package com.mobile.salvavip.data.room

import androidx.room.TypeConverter
import com.mobile.salvavip.data.model.WatchStatus
import java.time.LocalDate

class Converters {

    @TypeConverter
    fun watchStatusToString(status: WatchStatus): String{
        return status.name
    }

    @TypeConverter
    fun stringToWatchStatus(status: String): WatchStatus{
        return WatchStatus.valueOf(status)
    }

    @TypeConverter
    fun localDateToLong(date: LocalDate): Long {
        return date.toEpochDay()
    }

    @TypeConverter
    fun longToLocalDate(value: Long): LocalDate {
        return LocalDate.ofEpochDay(value)
    }
}