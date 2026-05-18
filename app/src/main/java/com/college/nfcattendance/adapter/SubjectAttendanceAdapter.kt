package com.college.nfcattendance.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.SubjectAttendance

class SubjectAttendanceAdapter(
    private val list: MutableList<SubjectAttendance> = mutableListOf()
) : RecyclerView.Adapter<SubjectAttendanceAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val subjectName: TextView = itemView.findViewById(R.id.subjectName)
        val attendanceText: TextView = itemView.findViewById(R.id.attendanceText)
        val percentageText: TextView = itemView.findViewById(R.id.percentageText)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)
        val statusIndicator: View = itemView.findViewById(R.id.statusIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject_attendance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.subjectName.text = item.subjectName
        holder.attendanceText.text = "${item.attended} / ${item.total} classes"

        val pct = item.percentage.toInt()
        holder.percentageText.text = "$pct%"
        holder.progressBar.progress = pct

        val color = when (item.colorCategory) {
            "GREEN" -> Color.parseColor("#4CAF50")
            "YELLOW" -> Color.parseColor("#FFC107")
            else -> Color.parseColor("#F44336")
        }
        holder.statusIndicator.setBackgroundColor(color)
        holder.percentageText.setTextColor(color)
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<SubjectAttendance>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}