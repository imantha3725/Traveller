package com.imantha.traveller.data.repository

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.data.local.dao.JournalDao
import com.imantha.traveller.data.local.entity.JournalEntryEntity
import kotlinx.coroutines.tasks.await

class JournalRepository(private val dao: JournalDao) {

    private val db = Firebase.firestore

    fun getAllEntries(userId: String) = dao.getAllEntries(userId)

    fun searchEntries(userId: String, q: String) = dao.searchEntries(userId, q)

    suspend fun getEntryById(id: Int) = dao.getEntryById(id)

    suspend fun insertEntry(entry: JournalEntryEntity) {
        val localId = dao.insertJournalEntry(entry).toInt()
        try {
            val ref = db.collection("journal_entries").document()
            val updated = entry.copy(id = localId, firestoreId = ref.id)
            dao.updateJournalEntry(updated)
            ref.set(updated).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateEntry(entry: JournalEntryEntity) {
        dao.updateJournalEntry(entry)
        try {
            if (entry.firestoreId.isNotEmpty()) {
                db.collection("journal_entries")
                    .document(entry.firestoreId)
                    .set(entry).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteEntry(entry: JournalEntryEntity) {
        dao.deleteJournalEntry(entry)
        try {
            if (entry.firestoreId.isNotEmpty()) {
                db.collection("journal_entries")
                    .document(entry.firestoreId)
                    .delete().await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncFromFirestore(userId: String) {
        try {
            val snapshot = db.collection("journal_entries")
                .whereEqualTo("userId", userId)
                .get().await()

            Log.d("SYNC", "Total journal docs from Firestore: ${snapshot.documents.size}")

            snapshot.documents.forEach { doc ->
                try {
                    val entry = doc.toObject(JournalEntryEntity::class.java)
                    entry?.let {
                        val existing = dao.getJournalEntryByFirestoreId(it.firestoreId)
                        val entryToSave = it.copy(id = existing?.id ?: 0)
                        dao.insertJournalEntry(entryToSave)
                        Log.d("SYNC", "Synced journal: ${it.title}")
                    }
                } catch (e: Exception) {
                    Log.e("SYNC", "Error mapping journal ${doc.id}: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("SYNC", "Journal sync failed: ${e.message}", e)
        }
    }
}