package com.imantha.traveller.data.remote.model

data class WeatherResponse(val name: String="", val main: Main=Main(), val weather: List<WeatherDesc> = emptyList(), val sys: Sys=Sys())
data class Main(val temp: Double=0.0, val feels_like: Double=0.0, val humidity: Int=0, val temp_min: Double=0.0, val temp_max: Double=0.0)
data class WeatherDesc(val description: String="", val icon: String="")
data class Sys(val country: String="")