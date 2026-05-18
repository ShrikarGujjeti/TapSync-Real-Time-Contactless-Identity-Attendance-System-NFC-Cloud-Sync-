package com.college.nfcattendance.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.college.nfcattendance.R
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.ui.auth.LoginActivity
import com.college.nfcattendance.utils.toast

class AdminDashboardActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        val welcomeTv = findViewById<TextView>(R.id.welcomeText)
        val mySubjectsBtn = findViewById<Button>(R.id.mySubjectsBtn)
        val registerNfcBtn = findViewById<Button>(R.id.registerNfcBtn)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)

        authRepo.fetchUserProfile(
            uid = authRepo.currentUid,
            onSuccess = { user ->
                welcomeTv.text = "Welcome, Prof. ${user.name}"
            },
            onError = { welcomeTv.text = "Admin Dashboard" }
        )

        mySubjectsBtn.setOnClickListener {
            startActivity(Intent(this, CourseSelectionActivity::class.java))
        }

        registerNfcBtn.setOnClickListener {
            startActivity(Intent(this, RegisterNfcActivity::class.java))
        }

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