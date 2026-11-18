package com.mobile.salavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salavip.data.model.RatingCount
import com.mobile.salavip.data.model.ReviewEntity


@Dao
interface ReviewDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(review: ReviewEntity)

    @Delete
    fun delete(review: ReviewEntity)

    @Query("SELECT * FROM review WHERE movieId = :movieId")
    fun getReviewByMovieId(movieId: Int): LiveData<ReviewEntity?>

    @Query("SELECT COUNT(*) FROM review")
    fun countReviews(): LiveData<Int>

    @Query("SELECT AVG(rating) FROM review")
    fun averageRating():LiveData<Double?>

    @Query("SELECT rating,COUNT(movieId) AS contagem FROM review GROUP BY rating ORDER BY rating ASC")
    fun ratingDistribution(): LiveData<List<RatingCount>>
}