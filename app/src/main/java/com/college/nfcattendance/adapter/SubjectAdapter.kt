package com.college.nfcattendance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.Subject

class SubjectAdapter(
    private val list: MutableList<Subject> = mutableListOf(),
    private val onClick: ((Subject) -> Unit)? = null,
    private val onDelete: ((Subject) -> Unit)? = null
) : RecyclerView.Adapter<SubjectAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.subjectName)
        val professor: TextView = itemView.findViewById(R.id.professorName)
        val deleteBtn: View = itemView.findViewById(R.id.deleteBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = list[position]
        holder.name.text = subject.name
        holder.professor.text = if (subject.professorName.isNotEmpty()) "Prof: ${subject.professorName}" else "No Professor Assigned"

        holder.deleteBtn.visibility = if (onDelete != null) View.VISIBLE else View.GONE
        holder.deleteBtn.setOnClickListener { onDelete?.invoke(subject) }
        holder.itemView.setOnClickListener { onClick?.invoke(subject) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Subject>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeItem(subject: Subject) {
        val idx = list.indexOf(subject)
        if (idx >= 0) { list.removeAt(idx); notifyItemRemoved(idx) }
    }
}