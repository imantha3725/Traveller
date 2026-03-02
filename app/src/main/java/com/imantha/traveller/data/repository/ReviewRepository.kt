package com.imantha.traveller.data.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.data.local.dao.ReviewDao
import com.imantha.traveller.data.local.entity.ReviewEntity
import kotlinx.coroutines.tasks.await

class ReviewRepository(private val dao: ReviewDao) {
    private val db = Firebase.firestore
    fun getReviewsForPlace(placeId: Int) = dao.getReviewsForPlace(placeId)
    suspend fun getUserReviewForPlace(userId: String, placeId: Int) = dao.getUserReviewForPlace(userId, placeId)
    suspend fun insertReview(review: ReviewEntity) {
        val localId = dao.insertReview(review).toInt()
        try { val ref = db.collection("reviews").document(); dao.updateReview(review.copy(id=localId, firestoreId=ref.id)); ref.set(review.copy(id=localId, firestoreId=ref.id)).await() } catch (_: Exception) {}
    }
    suspend fun upvoteReview(review: ReviewEntity) {
        dao.updateReview(review.copy(upvotes = review.upvotes + 1))
        try { if (review.firestoreId.isNotEmpty()) db.runTransaction { tx -> val ref = db.collection("reviews").document(review.firestoreId); tx.update(ref, "upvotes", (tx.get(ref).getLong("upvotes") ?: 0) + 1) }.await() } catch (_: Exception) {}
    }
}