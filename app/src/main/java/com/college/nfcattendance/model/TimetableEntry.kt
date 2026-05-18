package com.college.nfcattendance.model

data class TimetableEntry(
    val id: String = "",
    val courseId: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val dayOfWeek: String = "",     // "MONDAY", "TUESDAY", etc.
    val startTime: String = "",     // "09:00"
    val endTime: String = "",       // "10:00"
    val room: String = ""
)