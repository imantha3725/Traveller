package com.imantha.traveller.data.local.entity

import androidx.room.*

@Entity(tableName = "trip_places")
data class TripPlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tripId: Int,
    val placeId: Int,
    val placeName: String = "",
    val dayNumber: Int = 1,
    val notes: String = "",
    val visitTime: String = "",
    val category: String = "Visit",
    val estimatedCost: Double = 0.0
)
