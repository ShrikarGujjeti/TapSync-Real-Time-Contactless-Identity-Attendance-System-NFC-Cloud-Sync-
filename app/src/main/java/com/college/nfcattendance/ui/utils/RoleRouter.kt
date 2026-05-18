package com.college.nfcattendance.utils

import android.content.Context
import android.content.Intent
import com.college.nfcattendance.model.User
import com.college.nfcattendance.ui.admin.AdminDashboardActivity
import com.college.nfcattendance.ui.master.MasterDashboardActivity
import com.college.nfcattendance.ui.student.StudentDashboardActivity

object RoleRouter {
    fun navigateByRole(context: Context, user: User) {
        val intent = when (user.role) {
            "master_admin" -> Intent(context, MasterDashboardActivity::class.java)
            "admin" -> Intent(context, AdminDashboardActivity::class.java)
            "student" -> Intent(context, StudentDashboardActivity::class.java)
            else -> throw IllegalStateException("Unknown role: '${user.role}'. Check Firestore.")
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)
    }
}