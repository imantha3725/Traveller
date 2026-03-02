package com.imantha.traveller.data.local.entity

import androidx.room.*

@Entity(tableName = "travel_tips")
data class TravelTipEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firestoreId: String = "",
    val userId: String,
    val userName: String = "",
    val userInitial: String = "",
    val country: String,
    val city: String = "",
    val title: String,
    val content: String,
    val category: String = "General",
    val upvotes: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)