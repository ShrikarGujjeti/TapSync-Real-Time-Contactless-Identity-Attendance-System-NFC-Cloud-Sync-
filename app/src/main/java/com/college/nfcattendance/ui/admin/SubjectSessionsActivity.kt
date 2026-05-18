package com.college.nfcattendance.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.SessionAdapter
import com.college.nfcattendance.repository.AttendanceRepository
import com.college.nfcattendance.repository.AuditRepository
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.repository.EnrollmentRepository
import com.college.nfcattendance.repository.SessionRepository
import com.college.nfcattendance.utils.toast
import com.google.firebase.firestore.ListenerRegistration

class SubjectSessionsActivity : AppCompatActivity() {

    private val sessionRepo = SessionRepository()
    private val attendanceRepo = AttendanceRepository()
    private val enrollRepo = EnrollmentRepository()
    private val auditRepo = AuditRepository()
    private val authRepo = AuthRepository()

    private lateinit var adapter: SessionAdapter
    private var sessionListener: ListenerRegistration? = null

    private lateinit var subjectId: String
    private lateinit var subjectName: String
    private lateinit var courseId: String
    private lateinit var courseName: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subject_sessions)

        subjectId = intent.getStringExtra("subjectId") ?: run { finish(); return }
        subjectName = intent.getStringExtra("subjectName") ?: ""
        courseId = intent.getStringExtra("courseId") ?: ""
        courseName = intent.getStringExtra("courseName") ?: ""

        val titleTv = findViewById<TextView>(R.id.titleText)
        val recyclerView = findViewById<RecyclerView>(R.id.sessionsRecyclerView)
        val createBtn = findViewById<Button>(R.id.createSessionBtn)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        titleTv.text = "Sessions — $subjectName"

        adapter = SessionAdapter(
            onClick = { session ->
                // Open NFC attendance screen for this active session
                val intent = Intent(this, NfcAttendanceActivity::class.java).apply {
                    putExtra("sessionId", session.id)
                    putExtra("sessionName", session.name)
                    putExtra("subjectId", subjectId)
                    putExtra("courseId", courseId)
                }
                startActivity(intent)
            },
            onClose = { session ->
                closeSessionAndMarkAbsent(session.id)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        createBtn.setOnClickListener { showCreateSessionDialog() }

        // Live listener for sessions of this subject
        progressBar.visibility = View.VISIBLE
        sessionListener = sessionRepo.listenForActiveSessions(
            subjectId = subjectId,
            onUpdate = { sessions ->
                progressBar.visibility = View.GONE
                adapter.updateData(sessions)
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Error: ${it.message}")
            }
        )
    }

    private fun showCreateSessionDialog() {
        val input = EditText(this).apply { hint = "Session name (e.g. Lecture 1)" }
        AlertDialog.Builder(this)
            .setTitle("New Session")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isEmpty()) { toast("Enter session name"); return@setPositiveButton }

                sessionRepo.createSession(
                    subjectId = subjectId, subjectName = subjectName,
                    courseId = courseId, name = name,
                    createdBy = authRepo.currentUid,
                    onSuccess = { sessionId ->
                        auditRepo.logAction("CREATE_SESSION", authRepo.currentUid, "Admin",
                            "Created session: $name for $subjectName")
                        val intent = Intent(this, NfcAttendanceActivity::class.java).apply {
                            putExtra("sessionId", sessionId)
                            putExtra("sessionName", name)
                            putExtra("subjectId", subjectId)
                            putExtra("courseId", courseId)
                        }
                        startActivity(intent)
                    },
                    onError = { toast("Error: ${it.message}") }
                )
            }
            .setNegativeButton("Cancel", null).show()
    }

    /**
     * Close session → mark all enrolled-but-absent students as absent in Firestore.
     */
    private fun closeSessionAndMarkAbsent(sessionId: String) {
        enrollRepo.getEnrolledStudents(subjectId,
            onResult = { enrolled ->
                attendanceRepo.getSessionAttendance(sessionId,
                    onResult = { presentRecords ->
                        val presentUids = presentRecords.map { it.uid }.toSet()
                        val absentStudents = enrolled.filter { it.uid !in presentUids }

                        // Write absent records
                        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        val now = System.currentTimeMillis()
                        val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(now))

                        for (student in absentStudents) {
                            db.collection("attendance").document(sessionId)
                                .collection("students").document(student.uid)
                                .set(hashMapOf(
                                    "uid" to student.uid,
                                    "name" to student.studentName,
                                    "rollNo" to student.rollNo,
                                    "timestamp" to now,
                                    "markedBy" to "SYSTEM_ABSENT",
                                    "subjectId" to subjectId,
                                    "date" to date,
                                    "status" to "absent"
                                ))
                        }

                        sessionRepo.closeSession(sessionId,
                            onSuccess = {
                                auditRepo.logAction("CLOSE_SESSION", authRepo.currentUid, "Admin",
                                    "Closed session $sessionId. Absent: ${absentStudents.size}")
                                toast("Session closed. ${absentStudents.size} absent.")
                            },
                            onError = { toast("Error closing session: ${it.message}") }
                        )
                    },
                    onError = {
                        // Close anyway even if we can't get attendance
                        sessionRepo.closeSession(sessionId)
                        toast("Session closed")
                    }
                )
            },
            onError = {
                sessionRepo.closeSession(sessionId)
                toast("Session closed")
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        sessionListener?.remove()
    }
}