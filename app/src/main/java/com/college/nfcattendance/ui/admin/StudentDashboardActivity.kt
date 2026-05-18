package com.college.nfcattendance.ui.student

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.SubjectAttendanceAdapter
import com.college.nfcattendance.repository.AttendanceRepository
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.ui.auth.LoginActivity
import com.college.nfcattendance.utils.toast

class StudentDashboardActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()
    private val attendanceRepo = AttendanceRepository()
    private lateinit var adapter: SubjectAttendanceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        val welcomeTv = findViewById<TextView>(R.id.welcomeText)
        val courseTv = findViewById<TextView>(R.id.courseText)
        val overallPctTv = findViewById<TextView>(R.id.overallPercentText)
        val overallBar = findViewById<ProgressBar>(R.id.overallProgressBar)
        val recyclerView = findViewById<RecyclerView>(R.id.subjectAttendanceRecyclerView)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val emptyTv = findViewById<TextView>(R.id.emptyText)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)

        adapter = SubjectAttendanceAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        progressBar.visibility = View.VISIBLE

        authRepo.fetchUserProfile(
            uid = authRepo.currentUid,
            onSuccess = { user ->
                welcomeTv.text = "Hi, ${user.name} 👋"
                courseTv.text = "${user.courseName}  |  Roll: ${user.rollNo}"

                attendanceRepo.getStudentSubjectAttendance(
                    studentUid = user.uid,
                    courseId = user.courseId,
                    onResult = { subjects ->
                        progressBar.visibility = View.GONE

                        if (subjects.isEmpty()) {
                            emptyTv.visibility = View.VISIBLE
                            overallPctTv.text = "No subjects found"
                            return@getStudentSubjectAttendance
                        }

                        adapter.updateData(subjects)

                        // Calculate overall attendance
                        val totalAttended = subjects.sumOf { it.attended }
                        val totalClasses = subjects.sumOf { it.total }
                        val overallPct = if (totalClasses > 0)
                            (totalAttended * 100 / totalClasses) else 0

                        overallBar.progress = overallPct
                        overallPctTv.text = "Overall Attendance: $overallPct%"

                        val color = when {
                            overallPct >= 75 -> Color.parseColor("#4CAF50")
                            overallPct >= 35 -> Color.parseColor("#FFC107")
                            else -> Color.parseColor("#F44336")
                        }
                        overallPctTv.setTextColor(color)
                    },
                    onError = {
                        progressBar.visibility = View.GONE
                        toast("Error loading attendance: ${it.message}")
                    }
                )
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Error loading profile")
            }
        )

        logoutBtn.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure?")
                .setPositiveButton("Logout") { _, _ ->
                    authRepo.logout()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}