package com.imantha.traveller.data.local.dao

import androidx.room.*
import com.imantha.traveller.data.local.entity.JournalEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao interface JournalDao {
    @Query("SELECT * FROM journal_entries WHERE userId=:userId ORDER BY timestamp DESC")
    fun getAllEntries(userId: String): Flow<List<JournalEntryEntity>>
    @Query("SELECT * FROM journal_entries WHERE id=:id") suspend fun getEntryById(id: Int): JournalEntryEntity?
    @Query("SELECT * FROM journal_entries WHERE userId=:userId AND (title LIKE '%'||:q||'%' OR locationName LIKE '%'||:q||'%')")
    fun searchEntries(userId: String, q: String): Flow<List<JournalEntryEntity>>
    @Query("SELECT * FROM journal_entries WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getJournalEntryByFirestoreId(firestoreId: String): JournalEntryEntity?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertJournalEntry(e: JournalEntryEntity): Long
    @Update suspend fun updateJournalEntry(e: JournalEntryEntity)
    @Delete suspend fun deleteJournalEntry(e: JournalEntryEntity)
}
