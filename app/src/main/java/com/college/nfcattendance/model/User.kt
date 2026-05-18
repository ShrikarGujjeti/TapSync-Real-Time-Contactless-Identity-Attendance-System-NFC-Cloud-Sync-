package com.college.nfcattendance.model

data class User(
    val uid: String = "",
    val role: String = "",          // "master_admin" | "admin" | "student"
    val name: String = "",
    val email: String = "",
    val courseId: String = "",
    val courseName: String = "",
    val rollNo: String = "",
    val photoUrl: String = "",
    val nfcUid: String = "",        // NFC card UID linked to this user
    val createdAt: Long = 0L
)