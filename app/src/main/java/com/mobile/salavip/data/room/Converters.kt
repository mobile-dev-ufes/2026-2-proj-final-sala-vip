package com.mobile.salavip.data.room

import androidx.room.TypeConverter
import com.mobile.salavip.data.model.WatchStatus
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

    @TypeConverter
    fun intListToString(list: List<Int>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun stringToIntList(value: String): List<Int> {
        return if (value.isBlank()) emptyList() else value.split(",").map { it.toInt() }
    }
}