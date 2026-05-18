package com.college.nfcattendance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.StudentAttendance

class AttendanceAdapter(
    private val list: MutableList<StudentAttendance> = mutableListOf()
) : RecyclerView.Adapter<AttendanceAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val serialName: TextView = itemView.findViewById(R.id.serialName)
        val roll: TextView = itemView.findViewById(R.id.roll)
        val time: TextView = itemView.findViewById(R.id.time)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val student = list[position]
        holder.serialName.text = "${position + 1}. ${student.name}"
        holder.roll.text = "Roll: ${student.roll}"
        holder.time.text = student.time
    }

    override fun getItemCount(): Int = list.size

    /** Add new student at TOP of list. Prevents duplicate by roll number. */
    fun addStudent(student: StudentAttendance) {
        if (list.any { it.roll == student.roll }) return
        list.add(0, student)
        notifyItemInserted(0)
        notifyItemRangeChanged(0, list.size)
    }

    /** Bulk load existing attendance (e.g. on session resume). */
    fun setStudents(students: List<StudentAttendance>) {
        list.clear()
        list.addAll(students)
        notifyDataSetChanged()
    }
}