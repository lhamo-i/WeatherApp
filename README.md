         # Weather App (Kotlin + XML)

A native Android weather application built with Kotlin and XML layouts.

## Features implemented

1. **Authentication** — Register, log in, and log out using Firebase Authentication (email/password).
2. **Location** — Retrieves the device's current location (FusedLocationProviderClient) after requesting the `ACCESS_FINE_LOCATION` runtime permission.
3. **Weather data** — Fetches current weather from the OpenWeatherMap "Current Weather Data" REST API via Retrofit + Gson, using coroutines.
4. **Display** — Shows location name, temperature, weather condition, humidity, and wind speed.
5. **Refresh** — A "Refresh Weather" button re-fetches location + weather.
6. **Local storage** — Saves selected weather records to a local SQLite database (`SQLiteOpenHelper`), scoped per logged-in user.
7. **RecyclerView** — Saved records are listed in a `RecyclerView` with a card layout.
8. **View / Update / Delete** — Tap a record to view full details, use the edit icon to update it, or the delete icon to remove it (with a confirmation dialog).
9. **SharedPreferences** — The temperature unit (Celsius/Fahrenheit) is persisted and toggled with a switch on the main screen.
10. **Sharing** — An implicit `ACTION_SEND` intent lets users share current or saved weather info via any installed app (Messages, WhatsApp, Email, etc.).
11. **Error / loading / validation handling** — Loading spinners, inline field validation, and user-facing messages for no internet, denied location permission, invalid API key, and failed API requests.

## Project structure

```
app/src/main/java/com/example/weatherapp/
├── LoginActivity.kt          # Firebase login
├── RegisterActivity.kt       # Firebase registration
├── MainActivity.kt           # Location + weather fetch/display/save/share, logout
├── SavedRecordsActivity.kt   # RecyclerView of saved records (view/edit/delete/share)
├── UpdateRecordActivity.kt   # Edit an existing saved record
├── model/
│   ├── WeatherRecord.kt      # Local DB record model
│   └── WeatherResponse.kt    # OpenWeatherMap API response models
├── network/
│   ├── ApiConstants.kt       # API key + base URL — EDIT THIS
│   ├── WeatherApiService.kt  # Retrofit interface
│   └── RetrofitClient.kt     # Retrofit singleton
├── data/
│   └── DbHelper.kt           # SQLiteOpenHelper (CRUD for saved records)
├── adapter/
│   └── SavedRecordAdapter.kt # RecyclerView adapter
└── util/
    ├── PreferenceManager.kt  # SharedPreferences wrapper (temp unit)
    └── NetworkUtils.kt       # Internet connectivity check
```

## Setup instructions

### 1. Open the project
Open the `WeatherApp` folder in Android Studio (Hedgehog or newer recommended) and let Gradle sync.

### 2. Add Firebase
This project uses Firebase Authentication, so you need your own Firebase config file:

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project (or use an existing one).
2. Add an Android app with package name **`com.example.weatherapp`**.
3. Download the generated **`google-services.json`** file.
4. Place it in `app/google-services.json` (same folder as `app/build.gradle`).
5. In the Firebase Console, go to **Authentication → Sign-in method** and enable **Email/Password**.

Without this file, the app will fail to build (the `com.google.gms.google-services` plugin requires it).

### 3. Add a weather API key
This project uses the free [OpenWeatherMap](https://openweathermap.org/api) "Current Weather Data" API.

1. Create a free account at https://openweathermap.org/api and generate an API key.
2. Open `app/src/main/java/com/example/weatherapp/network/ApiConstants.kt`.
3. Replace `"YOUR_OPENWEATHERMAP_API_KEY"` with your actual key.

New keys can take a few minutes to a couple of hours to activate.

### 4. Build & run
Run the app on an emulator or physical device with Google Play Services (needed for FusedLocationProviderClient) and a location set in the emulator's extended controls, or a real device with location/internet enabled.

## Notes on design choices

- **Architecture**: Simple Activity-based navigation (no Fragments/Navigation Component) to keep the flow easy to follow: Login → Register / Main → Saved Records → Update Record.
- **Local DB**: Plain `SQLiteOpenHelper` (as required) rather than Room, to directly demonstrate raw SQL CRUD operations.
- **Networking**: Retrofit + Gson + Kotlin coroutines (`lifecycleScope.launch`) for clean async API calls without callback nesting.
- **Per-user records**: Saved weather records are tagged with the Firebase `uid`, so if multiple users share a device, each only sees their own saved history.
- **Unit toggle**: Implemented as a `SwitchCompat` on the main screen; flips the API's `units` query param between `metric` and `imperial` and persists the choice via `SharedPreferences`.
