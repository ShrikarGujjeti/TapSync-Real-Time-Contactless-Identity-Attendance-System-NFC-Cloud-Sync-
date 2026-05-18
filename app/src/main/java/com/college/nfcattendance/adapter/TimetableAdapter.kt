package com.college.nfcattendance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.TimetableEntry

class TimetableAdapter(
    private val list: MutableList<TimetableEntry> = mutableListOf()
) : RecyclerView.Adapter<TimetableAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val day: TextView = itemView.findViewById(R.id.dayText)
        val time: TextView = itemView.findViewById(R.id.timeText)
        val subject: TextView = itemView.findViewById(R.id.subjectText)
        val room: TextView = itemView.findViewById(R.id.roomText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_timetable, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entry = list[position]
        holder.day.text = entry.dayOfWeek
        holder.time.text = "${entry.startTime} – ${entry.endTime}"
        holder.subject.text = entry.subjectName
        holder.room.text = if (entry.room.isNotEmpty()) "Room: ${entry.room}" else ""
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<TimetableEntry>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}