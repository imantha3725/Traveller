package com.imantha.traveller.data.local.dao

import androidx.room.*
import com.imantha.traveller.data.local.entity.TravelTipEntity
import kotlinx.coroutines.flow.Flow

@Dao interface TravelTipDao {
    @Query("SELECT * FROM travel_tips ORDER BY upvotes DESC, timestamp DESC")
    fun getAllTips(): Flow<List<TravelTipEntity>>
    @Query("SELECT * FROM travel_tips WHERE country LIKE '%'||:q||'%' OR title LIKE '%'||:q||'%'")
    fun searchTips(q: String): Flow<List<TravelTipEntity>>
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertTip(t: TravelTipEntity): Long
    @Update suspend fun updateTip(t: TravelTipEntity)
    @Delete suspend fun deleteTip(t: TravelTipEntity)
}