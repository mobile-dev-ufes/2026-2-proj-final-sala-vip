package com.mobile.salavip.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mobile.salavip.data.dao.MovieDao
import com.mobile.salavip.data.dao.ReviewDao
import com.mobile.salavip.data.dao.WatchListDao
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.model.WatchListEntity


@Database(entities = [ReviewEntity::class, WatchListEntity::class, MovieEntity::class], version = 2)
@TypeConverters(Converters::class)
abstract class AppDatabase(): RoomDatabase() {

    abstract fun reviewDAO(): ReviewDao

    abstract fun watchListDAO(): WatchListDao

    abstract fun movieDAO(): MovieDao
    companion object {
        private lateinit var INSTANCE: AppDatabase
        fun getDatabase(context: Context): AppDatabase {

            if(!::INSTANCE.isInitialized) {

                synchronized(AppDatabase::class) {

                    INSTANCE = Room.databaseBuilder(context, AppDatabase::class.java, "mydatabase.db")
                        .allowMainThreadQueries()
                        .fallbackToDestructiveMigration(true)
                        .build()
                }
            }
            return INSTANCE
        }
    }
}
