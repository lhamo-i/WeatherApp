package com.example.weatherapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapp.adapter.SavedRecordAdapter
import com.example.weatherapp.data.DbHelper
import com.example.weatherapp.model.WeatherRecord
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SavedRecordsActivity : AppCompatActivity(), SavedRecordAdapter.OnRecordActionListener {

    private lateinit var dbHelper: DbHelper
    private lateinit var auth: FirebaseAuth
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: SavedRecordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_records)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        dbHelper = DbHelper(this)
        auth = FirebaseAuth.getInstance()

        recyclerView = findViewById(R.id.recyclerViewRecords)
        tvEmpty = findViewById(R.id.tvEmpty)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = SavedRecordAdapter(mutableListOf(), this)
        recyclerView.adapter = adapter

        loadRecords()
    }

    override fun onResume() {
        super.onResume()
        loadRecords()
    }

    private fun loadRecords() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            tvEmpty.visibility = View.VISIBLE
            return
        }
        val records = dbHelper.getAllRecords(userId)
        adapter.updateData(records)
        tvEmpty.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onView(record: WeatherRecord) {
        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        AlertDialog.Builder(this)
            .setTitle(record.locationName)
            .setMessage(
                "Temperature: ${record.temperature}\u00b0\n" +
                        "Condition: ${record.condition}\n" +
                        "Humidity: ${record.humidity}%\n" +
                        "Wind Speed: ${record.windSpeed} m/s\n" +
                        "Saved on: ${dateFormat.format(Date(record.timestamp))}"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onEdit(record: WeatherRecord) {
        val intent = Intent(this, UpdateRecordActivity::class.java)
        intent.putExtra("record_id", record.id)
        startActivity(intent)
    }

    override fun onDelete(record: WeatherRecord) {
        AlertDialog.Builder(this)
            .setTitle("Delete Record")
            .setMessage("Are you sure you want to delete the weather record for ${record.locationName}?")
            .setPositiveButton("Delete") { _, _ ->
                dbHelper.deleteRecord(record.id)
                loadRecords()
                Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onShare(record: WeatherRecord) {
        val shareText = "Weather in ${record.locationName}: ${record.temperature}\u00b0, " +
                "${record.condition}. Humidity ${record.humidity}%, Wind ${record.windSpeed} m/s."

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Saved Weather Record")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share weather via"))
    }
}
