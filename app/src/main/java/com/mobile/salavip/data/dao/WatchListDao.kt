package com.mobile.salavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salavip.data.model.WatchListEntity
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus

@Dao
interface WatchListDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(watchList: WatchListEntity)

    @Delete
    fun delete(watchList: WatchListEntity)

    @Query("DELETE FROM watch_list WHERE userId = :userId AND movieId = :movieId")
    fun deleteByMovieId(userId: String, movieId: Long)

    @Query("SELECT COUNT(*) FROM watch_list WHERE userId = :userId AND status = :status")
    fun countByStatus(userId: String, status: WatchStatus): LiveData<Int>

    @Query("SELECT * FROM watch_list WHERE userId = :userId AND movieId = :movieId")
    fun getEntryByMovieId(userId: String, movieId: Long): LiveData<WatchListEntity?>

    @Query(
        "SELECT m.*, w.status FROM watch_list w " +
                "INNER JOIN movie m ON m.id = w.movieId " +
                "WHERE w.userId = :userId AND w.status = :status " +
                "AND m.title LIKE '%' || :string || '%' " +
                "ORDER BY w.addedAt DESC"
    )
    fun getWatchListByStringAndStatus(userId: String, status: WatchStatus, string: String): LiveData<List<WatchListItem>>
}