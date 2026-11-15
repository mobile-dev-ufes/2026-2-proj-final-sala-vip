package com.mobile.salvavip.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mobile.salvavip.data.dao.ReviewDao
import com.mobile.salvavip.data.dao.WatchListDao
import com.mobile.salvavip.data.model.ReviewEntity
import com.mobile.salvavip.data.model.WatchListEntity


//Adicionar o movie aqui posteriormente
@Database(entities = [ReviewEntity::class, WatchListEntity::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase(): RoomDatabase() {

    abstract fun reviewDAO(): ReviewDao

//    abstract fun movieDAO(): MovieDao

    abstract fun watchListDAO(): WatchListDao

    companion object {
        private lateinit var INSTANCE: AppDatabase
        fun getDatabase(context: Context): AppDatabase {

            if(!::INSTANCE.isInitialized) {

                synchronized(AppDatabase::class) {

                    INSTANCE = Room.databaseBuilder(context, AppDatabase::class.java, "mydatabase.db")
                        .allowMainThreadQueries()
                        .build()
                }
            }
            return INSTANCE
        }
    }
}
