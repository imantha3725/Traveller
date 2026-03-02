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

class TripViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TravellerDatabase.getDatabase(application)
    private val repo = TripRepository(db.tripDao())
    private val tpDao = db.tripPlaceDao()
    private val userId get() = Firebase.auth.currentUser?.uid ?: ""

    val trips = repo.getAllTrips(userId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    private val _selectedTrip = MutableStateFlow<TripEntity?>(null)
    val selectedTrip: StateFlow<TripEntity?> = _selectedTrip
    
    private val _tripPlaces = MutableStateFlow<List<TripPlaceEntity>>(emptyList())
    val tripPlaces: StateFlow<List<TripPlaceEntity>> = _tripPlaces
    
    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState

    // Temporary list of places for a trip being created/edited
    private val _pendingPlaces = MutableStateFlow<List<TripPlaceEntity>>(emptyList())
    val pendingPlaces: StateFlow<List<TripPlaceEntity>> = _pendingPlaces

    fun loadTrip(id: Int) {
        viewModelScope.launch {
            val trip = repo.getTripById(id)
            _selectedTrip.value = trip
            tpDao.getPlacesForTrip(id).collect { 
                _tripPlaces.value = it
                _pendingPlaces.value = it 
            }
        }
    }

    fun saveTrip(id: Int = 0, title: String, destination: String, startDate: Long, endDate: Long, notes: String) {
        if (title.isBlank() || destination.isBlank()) { 
            _operationState.value = OperationState.Error("Title and destination are required")
            return 
        }
        
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            try {
                if (id == 0) {
                    val trip = TripEntity(userId=userId, title=title, destination=destination, startDate=startDate, endDate=endDate, notes=notes)
                    val newTripId = db.tripDao().insertTrip(trip).toInt()
                    
                    _pendingPlaces.value.forEach { 
                        tpDao.insertTripPlace(it.copy(tripId = newTripId))
                    }
                    repo.insertTrip(trip.copy(id = newTripId))
                } else {
                    val updatedTrip = _selectedTrip.value?.copy(title=title, destination=destination, startDate=startDate, endDate=endDate, notes=notes)
                    updatedTrip?.let { repo.updateTrip(it) }
                    
                    _pendingPlaces.value.forEach { 
                        if (it.tripId == 0) tpDao.insertTripPlace(it.copy(tripId = id))
                        else tpDao.insertTripPlace(it)
                    }
                }
                _operationState.value = OperationState.Success
            } catch (e: Exception) {
                _operationState.value = OperationState.Error(e.message ?: "Failed to save trip")
            }
        }
    }

    fun addPendingPlace(name: String, day: Int, time: String, notes: String, cost: Double) {
        val newPlace = TripPlaceEntity(
            tripId = _selectedTrip.value?.id ?: 0,
            placeId = 0, // Manual entry
            placeName = name,
            dayNumber = day,
            visitTime = time,
            notes = notes,
            estimatedCost = cost
        )
        _pendingPlaces.value = _pendingPlaces.value + newPlace
    }

    fun removePendingPlace(place: TripPlaceEntity) {
        _pendingPlaces.value = _pendingPlaces.value - place
        if (place.id != 0) {
            viewModelScope.launch { tpDao.deleteTripPlace(place) }
        }
    }

    fun deleteTrip(trip: TripEntity) { 
        viewModelScope.launch { repo.deleteTrip(trip) } 
    }

    fun resetOperationState() { 
        _operationState.value = OperationState.Idle
        _pendingPlaces.value = emptyList()
        _selectedTrip.value = null
    }

    fun syncFromFirestore() {
        viewModelScope.launch { repo.syncFromFirestore(userId) }
    }

    init {
        syncFromFirestore()
    }
}