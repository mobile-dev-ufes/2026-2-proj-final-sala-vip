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


/**
 * Banco local do app, com as tabelas `review`, `watch_list` e `movie`.
 *
 */
@Database(entities = [ReviewEntity::class, WatchListEntity::class, MovieEntity::class], version = 5)
@TypeConverters(Converters::class)
abstract class AppDatabase(): RoomDatabase() {

    /** @return DAO da tabela `review`. */
    abstract fun reviewDAO(): ReviewDao

    /** @return DAO da tabela `watch_list`. */
    abstract fun watchListDAO(): WatchListDao

    /** @return DAO da tabela `movie`. */
    abstract fun movieDAO(): MovieDao
    companion object {
        private lateinit var INSTANCE: AppDatabase

        /**
         * Retorna a instância única do banco, criando-a na primeira chamada.
         *
         * @param context contexto usado para criar o banco na primeira chamada.
         * @return a instância do banco.
         */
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