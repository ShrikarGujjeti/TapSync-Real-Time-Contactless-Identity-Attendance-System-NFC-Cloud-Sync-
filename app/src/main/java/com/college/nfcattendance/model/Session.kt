package com.college.nfcattendance.model

data class Session(
    val id: String = "",
    val courseId: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val name: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val isActive: Boolean = true,
    val createdBy: String = ""
)