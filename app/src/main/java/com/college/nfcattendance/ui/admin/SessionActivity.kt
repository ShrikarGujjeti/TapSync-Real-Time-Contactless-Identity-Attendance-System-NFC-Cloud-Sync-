package com.college.nfcattendance.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.SessionAdapter
import com.college.nfcattendance.model.Session
import com.college.nfcattendance.repository.AttendanceRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionActivity : AppCompatActivity() {

    private lateinit var adapter: SessionAdapter
    private val repository = AttendanceRepository()

    // FIX: store listener reference for cleanup → prevents memory leak
    private var sessionListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_session)

        val recyclerView = findViewById<RecyclerView>(R.id.sessionRecyclerView)
        val createBtn = findViewById<Button>(R.id.createSessionBtn)
        val registerBtn = findViewById<Button>(R.id.registerStudentBtn)
        val dashboardBtn = findViewById<Button>(R.id.dashboardBtn)
        val demoDashboardBtn = findViewById<Button>(R.id.demoDashboardBtn)

        adapter = SessionAdapter(
            onClick = { session ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("sessionId", session.id)
                    putExtra("sessionName", session.name)
                }
                startActivity(intent)
            },
            onClose = { session ->
                repository.closeSession(session.id)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        createBtn.setOnClickListener { showCreateSessionDialog() }

        registerBtn.setOnClickListener {
            startActivity(Intent(this, RegisterStudentActivity::class.java))
        }

        dashboardBtn.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        demoDashboardBtn.setOnClickListener {
            startActivity(Intent(this, DemoDashboardActivity::class.java))
        }

        listenForActiveSessions()
    }

    private fun listenForActiveSessions() {
        val timeFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

        sessionListener = FirebaseFirestore.getInstance()
            .collection("sessions")
            .whereEqualTo("isActive", true)
            .addSnapshotListener { result, error ->
                if (error != null) {
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val sessions = result?.documents?.mapNotNull { doc ->
                    Session(
                        id = doc.id,
                        name = doc.getString("name") ?: return@mapNotNull null,
                        startTime = doc.getLong("startTime") ?: 0L,
                        isActive = doc.getBoolean("isActive") ?: true
                    )
                }?.sortedByDescending { it.startTime } ?: emptyList()

                adapter.updateData(sessions)
            }
    }

    private fun showCreateSessionDialog() {
        val input = EditText(this).apply { hint = "Enter session name" }

        AlertDialog.Builder(this)
            .setTitle("New Session")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Enter session name", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                repository.createSession(
                    name = name,
                    onSuccess = { sessionId ->
                        Toast.makeText(this, "Session Created", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity::class.java).apply {
                            putExtra("sessionId", sessionId)
                            putExtra("sessionName", name)
                        }
                        startActivity(intent)
                    },
                    onError = {
                        Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // FIX: remove Firestore listener on destroy → prevents memory leak
    override fun onDestroy() {
        super.onDestroy()
        sessionListener?.remove()
    }
}