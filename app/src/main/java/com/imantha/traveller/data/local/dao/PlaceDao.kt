package com.imantha.traveller.data.local.dao

import androidx.room.*
import com.imantha.traveller.data.local.entity.PlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao interface PlaceDao {
    @Query("SELECT * FROM places ORDER BY isMustVisit DESC, averageRating DESC")
    fun getAllPlaces(): Flow<List<PlaceEntity>>
    @Query("SELECT * FROM places WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getPlaceByFirestoreId(firestoreId: String): PlaceEntity?
    @Query("SELECT * FROM places WHERE name LIKE '%'||:q||'%' OR category LIKE '%'||:q||'%'")
    fun searchPlaces(q: String): Flow<List<PlaceEntity>>
    @Query("SELECT * FROM places WHERE id=:id") suspend fun getPlaceById(id: Int): PlaceEntity?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertPlace(p: PlaceEntity): Long
    @Update suspend fun updatePlace(p: PlaceEntity)
}
