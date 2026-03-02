package com.imantha.traveller.data.local.entity

import androidx.room.*

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firestoreId: String = "",
    val userId: String,
    val userName: String = "",
    val placeId: Int,
    val rating: Float,
    val comment: String,
    val upvotes: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
