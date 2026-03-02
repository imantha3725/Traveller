package com.imantha.traveller.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.BuildConfig
import com.imantha.traveller.data.local.TravellerDatabase
import com.imantha.traveller.data.local.entity.*
import com.imantha.traveller.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TravellerDatabase.getDatabase(application)
    private val tripRepo = TripRepository(db.tripDao())
    private val journalRepo = JournalRepository(db.journalDao())
    private val weatherRepo = WeatherRepository()
    private val userId get() = Firebase.auth.currentUser?.uid ?: ""
    val displayName get() = Firebase.auth.currentUser?.displayName ?: "Traveller"
    val recentTrips = tripRepo.getAllTrips(userId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val recentJournals = journalRepo.getAllEntries(userId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    private val _weather = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weather: StateFlow<WeatherUiState> = _weather

    fun fetchWeather(city: String) {
        viewModelScope.launch {
            _weather.value = WeatherUiState.Loading
            _weather.value = weatherRepo.getWeather(city, BuildConfig.WEATHER_API_KEY)
                .fold({ WeatherUiState.Success(it) }, { WeatherUiState.Error("") })
        }
    }
}