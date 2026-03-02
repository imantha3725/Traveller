package com.imantha.traveller.data.local.dao

import androidx.room.*
import com.imantha.traveller.data.local.entity.TripEntity
import kotlinx.coroutines.flow.Flow

@Dao interface TripDao {
    @Query("SELECT * FROM trips WHERE userId=:userId ORDER BY startDate DESC")
    fun getAllTrips(userId: String): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getTripByFirestoreId(firestoreId: String): TripEntity?
    @Query("SELECT * FROM trips WHERE id=:id") suspend fun getTripById(id: Int): TripEntity?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertTrip(t: TripEntity): Long
    @Update suspend fun updateTrip(t: TripEntity)
    @Delete suspend fun deleteTrip(t: TripEntity)
}
