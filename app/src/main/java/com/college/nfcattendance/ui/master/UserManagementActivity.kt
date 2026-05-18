package com.college.nfcattendance.ui.master

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.UserAdapter
import com.college.nfcattendance.model.User
import com.college.nfcattendance.repository.AuditRepository
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.repository.UserRepository
import com.college.nfcattendance.utils.toast

class UserManagementActivity : AppCompatActivity() {

    private val userRepo = UserRepository()
    private val auditRepo = AuditRepository()
    private val authRepo = AuthRepository()
    private lateinit var adapter: UserAdapter
    private var allUsers = listOf<User>()
    private var currentFilter = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        val recyclerView = findViewById<RecyclerView>(R.id.usersRecyclerView)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val emptyTv = findViewById<TextView>(R.id.emptyText)
        val searchEt = findViewById<EditText>(R.id.searchEditText)
        val roleSpinner = findViewById<Spinner>(R.id.roleSpinner)

        adapter = UserAdapter(
            onDelete = { user -> confirmDelete(user) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val roles = listOf("All", "Students", "Admins")
        roleSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        roleSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentFilter = when (position) {
                    1 -> "student"
                    2 -> "admin"
                    else -> "all"
                }
                applyFilter(searchEt.text.toString())
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        searchEt.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { applyFilter(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        progressBar.visibility = View.VISIBLE
        userRepo.getAllUsers(
            onResult = { users ->
                progressBar.visibility = View.GONE
                allUsers = users
                applyFilter("")
                emptyTv.visibility = if (users.isEmpty()) View.VISIBLE else View.GONE
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Failed to load users: ${it.message}")
            }
        )
    }

    private fun applyFilter(query: String) {
        val filtered = allUsers.filter { user ->
            val matchesRole = when (currentFilter) {
                "student" -> user.role == "student"
                "admin" -> user.role == "admin"
                else -> true
            }
            val matchesQuery = query.isEmpty() ||
                    user.name.contains(query, ignoreCase = true) ||
                    user.email.contains(query, ignoreCase = true) ||
                    user.rollNo.contains(query, ignoreCase = true)
            matchesRole && matchesQuery
        }
        adapter.updateData(filtered)
    }

    private fun confirmDelete(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Delete User")
            .setMessage("Delete ${user.name}? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                userRepo.deleteUser(user.uid,
                    onSuccess = {
                        adapter.removeItem(user)
                        allUsers = allUsers.filter { it.uid != user.uid }
                        auditRepo.logAction(
                            action = "DELETE_USER",
                            performedBy = authRepo.currentUid,
                            performedByName = "Master Admin",
                            details = "Deleted user: ${user.name} (${user.email})"
                        )
                        toast("User deleted")
                    },
                    onError = { toast("Delete failed: ${it.message}") }
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}