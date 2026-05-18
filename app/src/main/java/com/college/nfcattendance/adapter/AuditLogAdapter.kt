package com.college.nfcattendance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.AuditLog
import com.college.nfcattendance.utils.toFormattedDateTime

class AuditLogAdapter(
    private val list: MutableList<AuditLog> = mutableListOf()
) : RecyclerView.Adapter<AuditLogAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val action: TextView = itemView.findViewById(R.id.logAction)
        val performer: TextView = itemView.findViewById(R.id.logPerformer)
        val details: TextView = itemView.findViewById(R.id.logDetails)
        val timestamp: TextView = itemView.findViewById(R.id.logTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_audit_log, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val log = list[position]
        holder.action.text = log.action
        holder.performer.text = "By: ${log.performedByName} (${log.performedBy})"
        holder.details.text = log.details
        holder.timestamp.text = log.timestamp.toFormattedDateTime()
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<AuditLog>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}