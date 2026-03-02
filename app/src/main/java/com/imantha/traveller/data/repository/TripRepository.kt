package com.imantha.traveller.data.repository

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.data.local.dao.TripDao
import com.imantha.traveller.data.local.entity.TripEntity
import kotlinx.coroutines.tasks.await

class TripRepository(private val dao: TripDao) {
    private val db = Firebase.firestore
    fun getAllTrips(userId: String) = dao.getAllTrips(userId)
    suspend fun getTripById(id: Int) = dao.getTripById(id)
    suspend fun insertTrip(trip: TripEntity) {
        val localId = dao.insertTrip(trip).toInt()
        try { val ref = db.collection("trips").document(); dao.updateTrip(trip.copy(id=localId, firestoreId=ref.id)); ref.set(trip.copy(id=localId, firestoreId=ref.id)).await() } catch (_: Exception) {}
    }
    suspend fun updateTrip(trip: TripEntity) {
        dao.updateTrip(trip)
        try { if (trip.firestoreId.isNotEmpty()) db.collection("trips").document(trip.firestoreId).set(trip).await() } catch (_: Exception) {}
    }
    suspend fun deleteTrip(trip: TripEntity) {
        dao.deleteTrip(trip)
        try { if (trip.firestoreId.isNotEmpty()) db.collection("trips").document(trip.firestoreId).delete().await() } catch (_: Exception) {}
    }
    suspend fun syncFromFirestore(userId: String) {
        try {
            val snapshot = db.collection("trips")
                .whereEqualTo("userId", userId)
                .get().await()

            Log.d("SYNC", "Total trip docs from Firestore: ${snapshot.documents.size}")

            snapshot.documents.forEach { doc ->
                try {
                    val trip = doc.toObject(TripEntity::class.java)
                    trip?.let {
                        val existing = dao.getTripByFirestoreId(it.firestoreId)
                        val tripToSave = it.copy(id = existing?.id ?: 0)
                        dao.insertTrip(tripToSave)
                        Log.d("SYNC", "Synced trip: ${it.title}")
                    }
                } catch (e: Exception) {
                    Log.e("SYNC", "Error mapping trip ${doc.id}: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("SYNC", "Trip sync failed: ${e.message}", e)
        }
    }
}