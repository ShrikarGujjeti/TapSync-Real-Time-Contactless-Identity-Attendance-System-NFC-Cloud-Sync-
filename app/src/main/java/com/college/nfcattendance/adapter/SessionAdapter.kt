package com.college.nfcattendance.adapter

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.Session
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionAdapter(
    private val list: MutableList<Session> = mutableListOf(),
    private val onClick: (Session) -> Unit,
    private val onClose: (Session) -> Unit
) : RecyclerView.Adapter<SessionAdapter.ViewHolder>() {

    private val timeFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.sessionName)
        val time: TextView = itemView.findViewById(R.id.sessionTime)
        val closeBtn: ImageView = itemView.findViewById(R.id.closeBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val session = list[position]

        holder.name.text = session.name
        // FIX: format timestamp properly (was showing raw epoch ms before)
        holder.time.text = "Started: ${timeFormat.format(Date(session.startTime))}"

        if (session.isActive) {
            holder.itemView.alpha = 1f
            holder.closeBtn.visibility = View.VISIBLE
            holder.itemView.isClickable = true

            holder.itemView.setOnClickListener { onClick(session) }

            holder.closeBtn.setOnClickListener {
                AlertDialog.Builder(holder.itemView.context)
                    .setTitle("Close Session")
                    .setMessage("End \"${session.name}\"?")
                    .setPositiveButton("End") { _, _ ->
                        FirebaseFirestore.getInstance()
                            .collection("sessions")
                            .document(session.id)
                            .update("isActive", false)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        } else {
            holder.itemView.alpha = 0.4f
            holder.closeBtn.visibility = View.GONE
            holder.itemView.isClickable = false
            holder.itemView.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Session>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}