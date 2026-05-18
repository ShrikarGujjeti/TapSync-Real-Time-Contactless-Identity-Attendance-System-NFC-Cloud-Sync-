package com.college.nfcattendance.ui.master

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.college.nfcattendance.R
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.repository.UserRepository
import com.college.nfcattendance.ui.auth.LoginActivity

class MasterDashboardActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()
    private val userRepo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_master_dashboard)

        val welcomeTv = findViewById<TextView>(R.id.welcomeText)
        val statsTv = findViewById<TextView>(R.id.statsText)
        val manageUsersBtn = findViewById<Button>(R.id.manageUsersBtn)
        val addUserBtn = findViewById<Button>(R.id.addUserBtn)
        val manageCoursesBtn = findViewById<Button>(R.id.manageCoursesBtn)
        val auditLogBtn = findViewById<Button>(R.id.auditLogBtn)
        val analyticsBtn = findViewById<Button>(R.id.analyticsBtn)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)

        authRepo.fetchUserProfile(
            uid = authRepo.currentUid,
            onSuccess = { user -> welcomeTv.text = "Welcome, ${user.name}" },
            onError = { welcomeTv.text = "Master Admin Dashboard" }
        )

        userRepo.getSystemStats(
            onResult = { students, admins ->
                statsTv.text = "Students: $students   |   Admins (Professors): $admins"
            },
            onError = { statsTv.text = "Stats unavailable" }
        )

        manageUsersBtn.setOnClickListener {
            startActivity(Intent(this, UserManagementActivity::class.java))
        }

        addUserBtn.setOnClickListener {
            startActivity(Intent(this, AddUserActivity::class.java))
        }

        manageCoursesBtn.setOnClickListener {
            startActivity(Intent(this, CourseManagementActivity::class.java))
        }

        auditLogBtn.setOnClickListener {
            startActivity(Intent(this, AuditLogActivity::class.java))
        }

        analyticsBtn.setOnClickListener {
            startActivity(Intent(this, GlobalAnalyticsActivity::class.java))
        }

        logoutBtn.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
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