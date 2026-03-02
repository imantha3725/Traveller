package com.imantha.traveller.data.local.dao

import androidx.room.*
import com.imantha.traveller.data.local.entity.TripPlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao interface TripPlaceDao {
    @Query("SELECT * FROM trip_places WHERE tripId=:tripId ORDER BY dayNumber ASC")
    fun getPlacesForTrip(tripId: Int): Flow<List<TripPlaceEntity>>
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertTripPlace(tp: TripPlaceEntity): Long
    @Delete suspend fun deleteTripPlace(tp: TripPlaceEntity)
}
