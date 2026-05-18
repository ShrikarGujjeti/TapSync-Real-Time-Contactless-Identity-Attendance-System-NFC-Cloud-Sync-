package com.college.nfcattendance.model

data class Enrollment(
    val uid: String = "",
    val studentName: String = "",
    val rollNo: String = "",
    val enrolledAt: Long = 0L,
    val enrolledBy: String = ""
)