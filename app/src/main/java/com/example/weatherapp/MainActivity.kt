package com.example.weatherapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.weatherapp.data.DbHelper
import com.example.weatherapp.model.WeatherRecord
import com.example.weatherapp.model.WeatherResponse
import com.example.weatherapp.network.ApiConstants
import com.example.weatherapp.network.RetrofitClient
import com.example.weatherapp.util.NetworkUtils
import com.example.weatherapp.util.PreferenceManager
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbHelper: DbHelper
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var toolbar: Toolbar
    private lateinit var tvLocation: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvCondition: TextView
    private lateinit var tvHumidity: TextView
    private lateinit var tvWindSpeed: TextView
    private lateinit var tvError: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnRefresh: Button
    private lateinit var btnSave: Button
    private lateinit var btnShare: Button
    private lateinit var btnViewSaved: Button
    private lateinit var switchUnit: SwitchCompat

    private var currentWeather: WeatherResponse? = null
    private var currentLat: Double = 0.0
    private var currentLon: Double = 0.0
    private var hasLocation: Boolean = false

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchLocationAndWeather()
        } else {
            showError("Location permission denied. Enable it in settings to see local weather.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        dbHelper = DbHelper(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        tvLocation = findViewById(R.id.tvLocation)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvCondition = findViewById(R.id.tvCondition)
        tvHumidity = findViewById(R.id.tvHumidity)
        tvWindSpeed = findViewById(R.id.tvWindSpeed)
        tvError = findViewById(R.id.tvError)
        progressBar = findViewById(R.id.progressBar)
        btnRefresh = findViewById(R.id.btnRefresh)
        btnSave = findViewById(R.id.btnSave)
        btnShare = findViewById(R.id.btnShare)
        btnViewSaved = findViewById(R.id.btnViewSaved)
        switchUnit = findViewById(R.id.switchUnit)

        val storedUnit = PreferenceManager.getUnit(this)
        switchUnit.isChecked = storedUnit == "imperial"
        switchUnit.text = if (switchUnit.isChecked) "\u00b0F" else "\u00b0C"

        switchUnit.setOnCheckedChangeListener { _, isChecked ->
            val unit = if (isChecked) "imperial" else "metric"
            PreferenceManager.setUnit(this, unit)
            switchUnit.text = if (isChecked) "\u00b0F" else "\u00b0C"
            if (hasLocation) fetchWeather(currentLat, currentLon)
        }

        btnRefresh.setOnClickListener { checkPermissionAndFetch() }
        btnSave.setOnClickListener { saveCurrentRecord() }
        btnShare.setOnClickListener { shareWeather() }
        btnViewSaved.setOnClickListener {
            startActivity(Intent(this, SavedRecordsActivity::class.java))
        }

        checkPermissionAndFetch()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun checkPermissionAndFetch() {
        when {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> fetchLocationAndWeather()

            else -> locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocationAndWeather() {
        if (!NetworkUtils.isInternetAvailable(this)) {
            showError("No internet connection. Please check your network and try again.")
            return
        }

        setLoading(true)
        hideError()

        val cancellationTokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.token)
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    currentLat = location.latitude
                    currentLon = location.longitude
                    hasLocation = true
                    fetchWeather(location.latitude, location.longitude)
                } else {
                    setLoading(false)
                    showError("Unable to retrieve your location. Make sure GPS/location is turned on.")
                }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                showError("Failed to get location: ${e.localizedMessage}")
            }
    }

    private fun fetchWeather(lat: Double, lon: Double) {
        if (!NetworkUtils.isInternetAvailable(this)) {
            setLoading(false)
            showError("No internet connection. Please check your network and try again.")
            return
        }

        setLoading(true)
        hideError()
        val unit = PreferenceManager.getUnit(this)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getCurrentWeather(
                    lat, lon, ApiConstants.API_KEY, unit
                )
                setLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val weather = response.body()!!
                    currentWeather = weather
                    displayWeather(weather, unit)
                } else if (response.code() == 401) {
                    showError("Invalid API key. Please set a valid OpenWeatherMap API key in ApiConstants.kt")
                } else {
                    showError("Failed to fetch weather data (error ${response.code()}).")
                }
            } catch (e: Exception) {
                setLoading(false)
                showError("Error fetching weather: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    private fun displayWeather(weather: WeatherResponse, unit: String) {
        val unitSymbol = if (unit == "imperial") "\u00b0F" else "\u00b0C"
        val windUnit = if (unit == "imperial") "mph" else "m/s"

        tvLocation.text = weather.name
        tvTemperature.text = "${weather.main.temp}$unitSymbol"
        tvCondition.text = weather.weather.firstOrNull()?.description
            ?.replaceFirstChar { it.uppercase() } ?: "N/A"
        tvHumidity.text = "Humidity: ${weather.main.humidity}%"
        tvWindSpeed.text = "Wind: ${weather.wind.speed} $windUnit"
    }

    private fun saveCurrentRecord() {
        val weather = currentWeather
        val userId = auth.currentUser?.uid

        if (weather == null) {
            Toast.makeText(this, "No weather data available to save yet.", Toast.LENGTH_SHORT).show()
            return
        }
        if (userId == null) {
            Toast.makeText(this, "You must be logged in to save records.", Toast.LENGTH_SHORT).show()
            return
        }

        val record = WeatherRecord(
            locationName = weather.name,
            temperature = weather.main.temp,
            condition = weather.weather.firstOrNull()?.description ?: "N/A",
            humidity = weather.main.humidity,
            windSpeed = weather.wind.speed
        )

        val id = dbHelper.insertRecord(userId, record)
        if (id != -1L) {
            Toast.makeText(this, "Weather record saved.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to save record. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareWeather() {
        val weather = currentWeather
        if (weather == null) {
            Toast.makeText(this, "No weather data available to share yet.", Toast.LENGTH_SHORT).show()
            return
        }

        val unit = PreferenceManager.getUnit(this)
        val unitSymbol = if (unit == "imperial") "\u00b0F" else "\u00b0C"
        val windUnit = if (unit == "imperial") "mph" else "m/s"

        val shareText = "Current weather in ${weather.name}: ${weather.main.temp}$unitSymbol, " +
                "${weather.weather.firstOrNull()?.description ?: ""}. " +
                "Humidity ${weather.main.humidity}%, Wind ${weather.wind.speed} $windUnit."

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Weather Update")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share weather via"))
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        btnRefresh.isEnabled = !loading
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }

    private fun hideError() {
        tvError.visibility = View.GONE
    }
}
