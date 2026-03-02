package com.imantha.traveller.data.repository

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.data.local.dao.PlaceDao
import com.imantha.traveller.data.local.entity.PlaceEntity
import kotlinx.coroutines.tasks.await

class PlaceRepository(private val dao: PlaceDao) {
    private val db = Firebase.firestore
    private val placesCollection = db.collection("places")

    fun getAllPlaces() = dao.getAllPlaces()
    fun searchPlaces(q: String) = dao.searchPlaces(q)
    suspend fun getPlaceById(id: Int) = dao.getPlaceById(id)

    suspend fun insertPlace(place: PlaceEntity) {
        try {
            val ref = placesCollection.document()
            val placeWithFirestoreId = place.copy(firestoreId = ref.id)
            val localId = dao.insertPlace(placeWithFirestoreId).toInt()
            val finalPlace = placeWithFirestoreId.copy(id = localId)
            dao.updatePlace(finalPlace)
            ref.set(finalPlace).await()
            Log.d("PlaceRepo", "Successfully uploaded place: ${finalPlace.name}")
        } catch (e: Exception) {
            Log.e("PlaceRepo", "Error inserting place: ${e.message}", e)
        }
    }

    suspend fun syncFromFirestore() {
        try {
            val snapshot = placesCollection.get().await()
            Log.d("SYNC", "Total docs from Firestore: ${snapshot.documents.size}")

            snapshot.documents.forEach { doc ->
                try {
                    val place = doc.toObject(PlaceEntity::class.java)
                    place?.let {
                        val existing = dao.getPlaceByFirestoreId(it.firestoreId)
                        val placeToSave = it.copy(id = existing?.id ?: 0)
                        dao.insertPlace(placeToSave)
                        Log.d("SYNC", "Synced place: ${it.name}")
                    }
                } catch (e: Exception) {
                    Log.e("SYNC", "Error mapping document ${doc.id}: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("SYNC", "Sync failed: ${e.message}", e)
        }
    }
}
