package com.mobile.salvavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salvavip.data.model.WatchListEntity
import com.mobile.salvavip.data.model.WatchListItem
import com.mobile.salvavip.data.model.WatchStatus


@Dao
interface WatchListDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(watchList: WatchListEntity)

    @Delete
    fun delete(watchList: WatchListEntity)

    @Query("DELETE FROM watch_list WHERE movieId = :movieId")
    fun deleteByMovieId(movieId: Int)

    @Query("SELECT COUNT(*) FROM watch_list WHERE status = :status")
    fun countByStatus(status: WatchStatus): LiveData<Int>

    @Query("SELECT * FROM watch_list WHERE movieId = :movieId")
    fun getEntryByMovieId(movieId: Int): LiveData<WatchListEntity?>

//    @Query(
//        "SELECT m.*, w.status FROM watch_list w " +
//                "INNER JOIN movies m ON m.id = w.movieId " +
//                "WHERE w.status = :status " +
//                "ORDER BY w.addedAt DESC"
//    )
//    fun getWatchListByStatus(status: WatchStatus): LiveData<List<WatchListItem>>
}