package com.imantha.traveller.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "places",
    indices = [Index(value = ["firestoreId"], unique = true)]
)
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoUrl: String = "",
    val openTime: String = "",
    val closeTime: String = "",
    val dressCode: String = "",
    val safetyTips: String = "",
    val localPhrases: String = "",
    val category: String = "",
    val createdByUserId: String = "",
    val firestoreId: String = "",
    val isMustVisit: Boolean = false,
    val averageRating: Float = 0.0f,
    val reviewCount: Int = 0
)