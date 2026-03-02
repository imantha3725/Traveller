package com.imantha.traveller.data.local.dao

import androidx.room.*
import com.imantha.traveller.data.local.entity.ReviewEntity
import kotlinx.coroutines.flow.Flow

@Dao interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE placeId=:placeId ORDER BY upvotes DESC, timestamp DESC")
    fun getReviewsForPlace(placeId: Int): Flow<List<ReviewEntity>>
    @Query("SELECT * FROM reviews WHERE userId=:userId AND placeId=:placeId LIMIT 1")
    suspend fun getUserReviewForPlace(userId: String, placeId: Int): ReviewEntity?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertReview(r: ReviewEntity): Long
    @Update suspend fun updateReview(r: ReviewEntity)
}
