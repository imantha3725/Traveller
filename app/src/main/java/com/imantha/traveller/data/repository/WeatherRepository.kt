package com.imantha.traveller.data.repository

import com.imantha.traveller.data.remote.RetrofitClient
import com.imantha.traveller.data.remote.model.WeatherResponse

class WeatherRepository {
    suspend fun getWeather(city: String, apiKey: String): Result<WeatherResponse> =
        try { Result.success(RetrofitClient.weatherApi.getWeather(city, apiKey)) }
        catch (e: Exception) { Result.failure(e) }
}