package com.imantha.traveller.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.data.local.TravellerDatabase
import com.imantha.traveller.data.local.entity.*
import com.imantha.traveller.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TravelTipsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TravellerDatabase.getDatabase(application)
    private val repo = TravelTipRepository(db.travelTipDao())
    private val userId get() = Firebase.auth.currentUser?.uid ?: ""
    private val userName get() = Firebase.auth.currentUser?.displayName ?: "Traveller"

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    val tips = _searchQuery.debounce(300).flatMapLatest { q ->
        if (q.isBlank()) repo.getAllTips() else repo.searchTips(q)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState

    fun updateQuery(q: String) { _searchQuery.value = q }
    fun postTip(title: String, content: String, country: String, city: String, category: String) {
        if (title.isBlank() || content.isBlank() || country.isBlank()) { _operationState.value = OperationState.Error("Title, content and country are required"); return }
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            try {
                repo.insertTip(TravelTipEntity(userId=userId, userName=userName, userInitial=userName.firstOrNull()?.uppercase() ?: "T", country=country, city=city, title=title, content=content, category=category))
                _operationState.value = OperationState.Success
            } catch (e: Exception) { _operationState.value = OperationState.Error(e.message ?: "Failed") }
        }
    }
    fun upvoteTip(tip: TravelTipEntity) { viewModelScope.launch { repo.upvoteTip(tip) } }
    fun deleteTip(tip: TravelTipEntity) { viewModelScope.launch { repo.deleteTip(tip) } }
    fun syncTips() { viewModelScope.launch { repo.syncFromFirestore() } }
    fun resetOperationState() { _operationState.value = OperationState.Idle }

    fun syncUserTips() {
        viewModelScope.launch {
            repo.syncUserTipsFromFirestore(userId)
        }
    }
}