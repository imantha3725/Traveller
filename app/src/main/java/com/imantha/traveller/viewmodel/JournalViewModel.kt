package com.imantha.traveller.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.data.local.TravellerDatabase
import com.imantha.traveller.data.local.entity.*
import com.imantha.traveller.data.repository.*
import com.imantha.traveller.util.savePhotoLocally
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class JournalViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TravellerDatabase.getDatabase(application)
    private val repo = JournalRepository(db.journalDao())
    private val userId get() = Firebase.auth.currentUser?.uid ?: ""

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    val entries = _searchQuery.debounce(300).flatMapLatest { q ->
        if (q.isBlank()) repo.getAllEntries(userId) else repo.searchEntries(userId, q)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    private val _selectedEntry = MutableStateFlow<JournalEntryEntity?>(null)
    val selectedEntry: StateFlow<JournalEntryEntity?> = _selectedEntry
    
    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState

    fun updateQuery(q: String) { _searchQuery.value = q }
    
    fun loadEntry(id: Int) { 
        viewModelScope.launch { 
            _selectedEntry.value = repo.getEntryById(id) 
        } 
    }
    
    fun saveEntry(id: Int = 0, title: String, content: String, mood: String, photoUri: Uri?, lat: Double, lng: Double, locationName: String) {
        if (title.isBlank() || content.isBlank()) { 
            _operationState.value = OperationState.Error("Title and content are required")
            return 
        }
        
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            try {
                val path = if (photoUri != null) {
                    if (photoUri.scheme == "file" || photoUri.scheme == "content") {
                        savePhotoLocally(getApplication(), photoUri)
                    } else {
                        photoUri.toString() 
                    }
                } else {
                    _selectedEntry.value?.photoUrl ?: ""
                }

                if (id == 0) {
                    repo.insertEntry(JournalEntryEntity(
                        userId=userId, title=title, content=content, mood=mood, 
                        photoUrl=path, latitude=lat, longitude=lng, locationName=locationName
                    ))
                } else {
                    val updatedEntry = _selectedEntry.value?.copy(
                        title=title, content=content, mood=mood, 
                        photoUrl=path, latitude=lat, longitude=lng, locationName=locationName
                    )
                    updatedEntry?.let { repo.updateEntry(it) }
                }
                _operationState.value = OperationState.Success
            } catch (e: Exception) { 
                _operationState.value = OperationState.Error(e.message ?: "Failed to save entry") 
            }
        }
    }
    
    fun deleteEntry(entry: JournalEntryEntity) { 
        viewModelScope.launch { repo.deleteEntry(entry) } 
    }
    
    fun resetOperationState() { 
        _operationState.value = OperationState.Idle 
        _selectedEntry.value = null
    }

    fun syncFromFirestore() {
        viewModelScope.launch { repo.syncFromFirestore(userId) }
    }
    
    init {
        syncFromFirestore()
    }
}