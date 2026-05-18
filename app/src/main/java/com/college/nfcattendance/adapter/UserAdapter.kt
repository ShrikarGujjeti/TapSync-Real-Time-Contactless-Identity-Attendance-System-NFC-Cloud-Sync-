package com.college.nfcattendance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.model.User

class UserAdapter(
    private val list: MutableList<User> = mutableListOf(),
    private val onEdit: ((User) -> Unit)? = null,
    private val onDelete: ((User) -> Unit)? = null
) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.userName)
        val email: TextView = itemView.findViewById(R.id.userEmail)
        val role: TextView = itemView.findViewById(R.id.userRole)
        val course: TextView = itemView.findViewById(R.id.userCourse)
        val editBtn: View = itemView.findViewById(R.id.editBtn)
        val deleteBtn: View = itemView.findViewById(R.id.deleteBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = list[position]
        holder.name.text = user.name
        holder.email.text = user.email
        holder.role.text = user.role.replaceFirstChar { it.uppercase() }
        holder.course.text = if (user.courseName.isNotEmpty()) user.courseName else "—"

        holder.editBtn.visibility = if (onEdit != null) View.VISIBLE else View.GONE
        holder.deleteBtn.visibility = if (onDelete != null) View.VISIBLE else View.GONE

        holder.editBtn.setOnClickListener { onEdit?.invoke(user) }
        holder.deleteBtn.setOnClickListener { onDelete?.invoke(user) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<User>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeItem(user: User) {
        val idx = list.indexOf(user)
        if (idx >= 0) {
            list.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }
}