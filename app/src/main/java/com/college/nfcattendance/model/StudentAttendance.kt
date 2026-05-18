package com.college.nfcattendance.model

data class StudentAttendance(
    val uid: String = "",
    val name: String = "",
    val roll: String = "",
    val time: String = "",
    val timestamp: Long = 0L,
    val date: String = ""
)