package com.college.nfcattendance.model

data class AttendanceRecord(
    val uid: String = "",
    val name: String = "",
    val rollNo: String = "",
    val timestamp: Long = 0L,
    val markedBy: String = ""
)