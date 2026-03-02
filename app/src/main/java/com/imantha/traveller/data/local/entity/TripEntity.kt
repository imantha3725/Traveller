package com.imantha.traveller.data.local.entity

import androidx.room.*

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firestoreId: String = "",
    val userId: String,
    val title: String,
    val destination: String,
    val startDate: Long,
    val endDate: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)