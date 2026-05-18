package com.college.nfcattendance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.Course

class CourseAdapter(
    private val list: MutableList<Course> = mutableListOf(),
    private val onClick: ((Course) -> Unit)? = null,
    private val onDelete: ((Course) -> Unit)? = null
) : RecyclerView.Adapter<CourseAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.courseName)
        val deleteBtn: View = itemView.findViewById(R.id.deleteBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val course = list[position]
        holder.name.text = course.name

        holder.deleteBtn.visibility = if (onDelete != null) View.VISIBLE else View.GONE
        holder.deleteBtn.setOnClickListener { onDelete?.invoke(course) }
        holder.itemView.setOnClickListener { onClick?.invoke(course) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Course>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeItem(course: Course) {
        val idx = list.indexOf(course)
        if (idx >= 0) { list.removeAt(idx); notifyItemRemoved(idx) }
    }
}