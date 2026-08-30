package com.example.weatherapp.model

/**
 * Data models matching the OpenWeatherMap "Current Weather Data" API response.
 * https://openweathermap.org/current
 */
data class WeatherResponse(
    val name: String,
    val main: Main,
    val weather: List<WeatherCondition>,
    val wind: Wind
)

data class Main(
    val temp: Double,
    val humidity: Int,
    val feels_like: Double
)

data class WeatherCondition(
    val main: String,
    val description: String,
    val icon: String
)

data class Wind(
    val speed: Double
)
