package com.example.weatherapp.model

/**
 * Represents a weather record saved locally by the user in the SQLite database.
 */
data class WeatherRecord(
    val id: Long = 0,
    val locationName: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double,
    val timestamp: Long = System.currentTimeMillis()
)
