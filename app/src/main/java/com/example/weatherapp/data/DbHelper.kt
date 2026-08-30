package com.example.weatherapp.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.weatherapp.model.WeatherRecord

/**
 * SQLiteOpenHelper responsible for persisting saved weather records locally.
 * Records are scoped per Firebase user id so different logged-in users
 * only see their own saved records on the same device.
 */
class DbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "weather_app.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "weather_records"
        const val COL_ID = "id"
        const val COL_USER_ID = "user_id"
        const val COL_LOCATION = "location_name"
        const val COL_TEMP = "temperature"
        const val COL_CONDITION = "condition"
        const val COL_HUMIDITY = "humidity"
        const val COL_WIND = "wind_speed"
        const val COL_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID TEXT NOT NULL,
                $COL_LOCATION TEXT NOT NULL,
                $COL_TEMP REAL NOT NULL,
                $COL_CONDITION TEXT NOT NULL,
                $COL_HUMIDITY INTEGER NOT NULL,
                $COL_WIND REAL NOT NULL,
                $COL_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertRecord(userId: String, record: WeatherRecord): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_ID, userId)
            put(COL_LOCATION, record.locationName)
            put(COL_TEMP, record.temperature)
            put(COL_CONDITION, record.condition)
            put(COL_HUMIDITY, record.humidity)
            put(COL_WIND, record.windSpeed)
            put(COL_TIMESTAMP, record.timestamp)
        }
        val id = db.insert(TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun getAllRecords(userId: String): List<WeatherRecord> {
        val list = mutableListOf<WeatherRecord>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME, null, "$COL_USER_ID = ?", arrayOf(userId),
            null, null, "$COL_TIMESTAMP DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToRecord(it))
            }
        }
        db.close()
        return list
    }

    fun getRecordById(id: Long): WeatherRecord? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME, null, "$COL_ID = ?", arrayOf(id.toString()),
            null, null, null
        )
        var record: WeatherRecord? = null
        cursor.use {
            if (it.moveToFirst()) record = cursorToRecord(it)
        }
        db.close()
        return record
    }

    fun updateRecord(record: WeatherRecord): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_LOCATION, record.locationName)
            put(COL_TEMP, record.temperature)
            put(COL_CONDITION, record.condition)
            put(COL_HUMIDITY, record.humidity)
            put(COL_WIND, record.windSpeed)
        }
        val rows = db.update(TABLE_NAME, values, "$COL_ID = ?", arrayOf(record.id.toString()))
        db.close()
        return rows
    }

    fun deleteRecord(id: Long): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    private fun cursorToRecord(cursor: Cursor): WeatherRecord {
        return WeatherRecord(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
            locationName = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
            temperature = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TEMP)),
            condition = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONDITION)),
            humidity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HUMIDITY)),
            windSpeed = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_WIND)),
            timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TIMESTAMP))
        )
    }
}
