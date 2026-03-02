package com.imantha.traveller.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.BuildConfig
import com.imantha.traveller.data.local.TravellerDatabase
import com.imantha.traveller.data.local.entity.*
import com.imantha.traveller.data.repository.*
import com.imantha.traveller.util.savePhotoLocally
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlacesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TravellerDatabase.getDatabase(application)
    private val placeRepo = PlaceRepository(db.placeDao())
    private val reviewRepo = ReviewRepository(db.reviewDao())
    private val weatherRepo = WeatherRepository()
    private val userId get() = Firebase.auth.currentUser?.uid ?: ""
    private val userName get() = Firebase.auth.currentUser?.displayName ?: "Traveller"

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    val places = _searchQuery.debounce(300).flatMapLatest { q ->
        if (q.isBlank()) placeRepo.getAllPlaces() else placeRepo.searchPlaces(q)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    private val _selectedPlace = MutableStateFlow<PlaceEntity?>(null)
    val selectedPlace: StateFlow<PlaceEntity?> = _selectedPlace
    private val _reviews = MutableStateFlow<List<ReviewEntity>>(emptyList())
    val reviews: StateFlow<List<ReviewEntity>> = _reviews
    private val _weather = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weather: StateFlow<WeatherUiState> = _weather
    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState

    fun updateQuery(q: String) { _searchQuery.value = q }
    fun loadPlace(id: Int) {
        viewModelScope.launch {
            _selectedPlace.value = placeRepo.getPlaceById(id)
            reviewRepo.getReviewsForPlace(id).collect { _reviews.value = it }
        }
    }
    fun fetchWeather(city: String) {
        if (city.isBlank()) return
        viewModelScope.launch {
            _weather.value = WeatherUiState.Loading
            _weather.value = weatherRepo.getWeather(city, BuildConfig.WEATHER_API_KEY)
                .fold({ WeatherUiState.Success(it) }, { WeatherUiState.Error(it.message ?: "") })
        }
    }
    fun addPlace(name: String, description: String, lat: Double, lng: Double, photoUri: Uri?, openTime: String, closeTime: String, dressCode: String, safetyTips: String, localPhrases: String, category: String) {
        if (name.isBlank()) { _operationState.value = OperationState.Error("Place name is required"); return }
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            try {
                val path = if (photoUri != null) savePhotoLocally(getApplication(), photoUri) else ""
                placeRepo.insertPlace(PlaceEntity(name=name, description=description, latitude=lat, longitude=lng, photoUrl=path, openTime=openTime, closeTime=closeTime, dressCode=dressCode, safetyTips=safetyTips, localPhrases=localPhrases, category=category, createdByUserId=userId))
                _operationState.value = OperationState.Success
            } catch (e: Exception) { _operationState.value = OperationState.Error(e.message ?: "Failed") }
        }
    }
    fun submitReview(placeId: Int, rating: Float, comment: String) {
        viewModelScope.launch {
            if (reviewRepo.getUserReviewForPlace(userId, placeId) != null) { _operationState.value = OperationState.Error("Already reviewed"); return@launch }
            reviewRepo.insertReview(ReviewEntity(userId=userId, userName=userName, placeId=placeId, rating=rating, comment=comment))
        }
    }
    fun upvoteReview(review: ReviewEntity) { viewModelScope.launch { reviewRepo.upvoteReview(review) } }
    fun syncPlaces() {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            placeRepo.syncFromFirestore()
            _operationState.value = OperationState.Idle
        }
    }
    fun resetOperationState() { _operationState.value = OperationState.Idle }

    init {
        syncPlaces()
    }
}