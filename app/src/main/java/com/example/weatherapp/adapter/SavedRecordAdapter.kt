package com.example.weatherapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapp.R
import com.example.weatherapp.model.WeatherRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SavedRecordAdapter(
    private var records: MutableList<WeatherRecord>,
    private val listener: OnRecordActionListener
) : RecyclerView.Adapter<SavedRecordAdapter.RecordViewHolder>() {

    interface OnRecordActionListener {
        fun onView(record: WeatherRecord)
        fun onEdit(record: WeatherRecord)
        fun onDelete(record: WeatherRecord)
        fun onShare(record: WeatherRecord)
    }

    inner class RecordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLocation: TextView = view.findViewById(R.id.tvItemLocation)
        val tvTemp: TextView = view.findViewById(R.id.tvItemTemperature)
        val tvCondition: TextView = view.findViewById(R.id.tvItemCondition)
        val tvDate: TextView = view.findViewById(R.id.tvItemDate)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
        val btnShare: ImageButton = view.findViewById(R.id.btnShareItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weather_record, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val record = records[position]
        holder.tvLocation.text = record.locationName
        holder.tvTemp.text = "${record.temperature}\u00b0"
        holder.tvCondition.text = record.condition.replaceFirstChar { it.uppercase() }
        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        holder.tvDate.text = dateFormat.format(Date(record.timestamp))

        holder.itemView.setOnClickListener { listener.onView(record) }
        holder.btnEdit.setOnClickListener { listener.onEdit(record) }
        holder.btnDelete.setOnClickListener { listener.onDelete(record) }
        holder.btnShare.setOnClickListener { listener.onShare(record) }
    }

    override fun getItemCount(): Int = records.size

    fun updateData(newRecords: List<WeatherRecord>) {
        records = newRecords.toMutableList()
        notifyDataSetChanged()
    }
}
