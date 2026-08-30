package com.example.weatherapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.weatherapp.data.DbHelper
import com.example.weatherapp.model.WeatherRecord
import com.google.android.material.textfield.TextInputEditText

class UpdateRecordActivity : AppCompatActivity() {

    private lateinit var dbHelper: DbHelper
    private var recordId: Long = -1

    private lateinit var etLocation: TextInputEditText
    private lateinit var etTemperature: TextInputEditText
    private lateinit var etCondition: TextInputEditText
    private lateinit var etHumidity: TextInputEditText
    private lateinit var etWind: TextInputEditText
    private lateinit var btnUpdate: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_record)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        dbHelper = DbHelper(this)
        recordId = intent.getLongExtra("record_id", -1)

        etLocation = findViewById(R.id.etLocationName)
        etTemperature = findViewById(R.id.etTemperature)
        etCondition = findViewById(R.id.etCondition)
        etHumidity = findViewById(R.id.etHumidity)
        etWind = findViewById(R.id.etWindSpeed)
        btnUpdate = findViewById(R.id.btnUpdate)

        loadRecord()
        btnUpdate.setOnClickListener { updateRecord() }
    }

    private fun loadRecord() {
        if (recordId == -1L) {
            Toast.makeText(this, "Invalid record.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val record = dbHelper.getRecordById(recordId)
        if (record == null) {
            Toast.makeText(this, "Record not found.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        etLocation.setText(record.locationName)
        etTemperature.setText(record.temperature.toString())
        etCondition.setText(record.condition)
        etHumidity.setText(record.humidity.toString())
        etWind.setText(record.windSpeed.toString())
    }

    private fun updateRecord() {
        val location = etLocation.text.toString().trim()
        val tempStr = etTemperature.text.toString().trim()
        val condition = etCondition.text.toString().trim()
        val humidityStr = etHumidity.text.toString().trim()
        val windStr = etWind.text.toString().trim()

        if (location.isEmpty()) {
            etLocation.error = "Location is required"; return
        }
        if (tempStr.isEmpty()) {
            etTemperature.error = "Temperature is required"; return
        }
        if (condition.isEmpty()) {
            etCondition.error = "Condition is required"; return
        }
        if (humidityStr.isEmpty()) {
            etHumidity.error = "Humidity is required"; return
        }
        if (windStr.isEmpty()) {
            etWind.error = "Wind speed is required"; return
        }

        val temp = tempStr.toDoubleOrNull()
        val humidity = humidityStr.toIntOrNull()
        val wind = windStr.toDoubleOrNull()

        if (temp == null) {
            etTemperature.error = "Enter a valid number"; return
        }
        if (humidity == null || humidity !in 0..100) {
            etHumidity.error = "Enter a value between 0 and 100"; return
        }
        if (wind == null) {
            etWind.error = "Enter a valid number"; return
        }

        val updated = WeatherRecord(
            id = recordId,
            locationName = location,
            temperature = temp,
            condition = condition,
            humidity = humidity,
            windSpeed = wind
        )

        val rows = dbHelper.updateRecord(updated)
        if (rows > 0) {
            Toast.makeText(this, "Record updated.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Update failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
}
