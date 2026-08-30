package com.example.weatherapp.util

import android.content.Context

/**
 * Wraps SharedPreferences to persist the user's preferred temperature unit
 * ("metric" = Celsius, "imperial" = Fahrenheit) across app sessions.
 */
object PreferenceManager {
    private const val PREFS_NAME = "weather_app_prefs"
    private const val KEY_UNIT = "temp_unit"

    fun getUnit(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_UNIT, "metric") ?: "metric"
    }

    fun setUnit(context: Context, unit: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_UNIT, unit).apply()
    }
}
