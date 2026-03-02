package com.imantha.traveller.data.local

import android.content.Context
import androidx.room.*
import com.imantha.traveller.data.local.dao.*
import com.imantha.traveller.data.local.entity.*

@Database(
    entities = [
        TripEntity::class,
        JournalEntryEntity::class,
        PlaceEntity::class,
        ReviewEntity::class,
        TripPlaceEntity::class,
        TravelTipEntity::class,
    ],
    version = 2,
    exportSchema = false
)
abstract class TravellerDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun journalDao(): JournalDao
    abstract fun placeDao(): PlaceDao
    abstract fun reviewDao(): ReviewDao
    abstract fun tripPlaceDao(): TripPlaceDao
    abstract fun travelTipDao(): TravelTipDao

    companion object {
        @Volatile private var INSTANCE: TravellerDatabase? = null
        fun getDatabase(context: Context): TravellerDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, TravellerDatabase::class.java, "traveller_db")
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}