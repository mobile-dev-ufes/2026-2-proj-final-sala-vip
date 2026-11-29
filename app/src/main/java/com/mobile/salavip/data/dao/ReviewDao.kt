package com.mobile.salavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.RatingCount
import com.mobile.salavip.data.model.ReviewEntity

@Dao
interface ReviewDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(review: ReviewEntity)

    @Delete
    fun delete(review: ReviewEntity)

    @Query("SELECT * FROM review WHERE userId = :userId AND movieId = :movieId")
    fun getReviewByMovieId(userId: String, movieId: Long): LiveData<ReviewEntity?>

    @Query("SELECT COUNT(*) FROM review WHERE userId = :userId")
    fun countReviews(userId: String): LiveData<Int>

    @Query("SELECT AVG(rating) FROM review WHERE userId = :userId")
    fun averageRating(userId: String): LiveData<Double?>

    @Query("SELECT rating, COUNT(movieId) AS total FROM review WHERE userId = :userId GROUP BY rating ORDER BY rating ASC")
    fun ratingDistribution(userId: String): LiveData<List<RatingCount>>

    @Query("SELECT m.* FROM review r INNER JOIN movie m ON m.id = r.movieId WHERE r.userId = :userId")
    fun getReviewedMovies(userId: String): LiveData<List<MovieEntity>>

    @Query("DELETE FROM review WHERE userId = :userId AND movieId = :movieId")
    fun deleteByMovieId(userId: String, movieId: Long)
}
