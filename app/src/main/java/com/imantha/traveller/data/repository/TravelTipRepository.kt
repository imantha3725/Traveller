package com.imantha.traveller.data.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.data.local.dao.TravelTipDao
import com.imantha.traveller.data.local.entity.TravelTipEntity
import kotlinx.coroutines.tasks.await

class TravelTipRepository(private val dao: TravelTipDao) {
    private val db = Firebase.firestore
    fun getAllTips() = dao.getAllTips()
    fun searchTips(q: String) = dao.searchTips(q)
    suspend fun insertTip(tip: TravelTipEntity) {
        val localId = dao.insertTip(tip).toInt()
        try { val ref = db.collection("travel_tips").document(); dao.updateTip(tip.copy(id=localId, firestoreId=ref.id)); ref.set(tip.copy(id=localId, firestoreId=ref.id)).await() } catch (_: Exception) {}
    }
    suspend fun upvoteTip(tip: TravelTipEntity) {
        dao.updateTip(tip.copy(upvotes = tip.upvotes + 1))
        try { if (tip.firestoreId.isNotEmpty()) db.runTransaction { tx -> val ref = db.collection("travel_tips").document(tip.firestoreId); tx.update(ref, "upvotes", (tx.get(ref).getLong("upvotes") ?: 0) + 1) }.await() } catch (_: Exception) {}
    }
    suspend fun syncFromFirestore() {
        try { db.collection("travel_tips").get().await().documents.forEach { it.toObject(TravelTipEntity::class.java)?.let { t -> dao.insertTip(t) } } } catch (_: Exception) {}
    }
    suspend fun deleteTip(tip: TravelTipEntity) { dao.deleteTip(tip) }

    suspend fun syncUserTipsFromFirestore(userId: String) {
        try {
            val snapshot = db.collection("travel_tips")
                .whereEqualTo("userId", userId)
                .get().await()
            snapshot.documents.forEach { doc ->
                val tip = doc.toObject(TravelTipEntity::class.java)
                tip?.let { dao.insertTip(it.copy(id = 0)) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}