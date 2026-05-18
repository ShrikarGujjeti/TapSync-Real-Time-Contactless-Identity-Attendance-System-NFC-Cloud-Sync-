package com.college.nfcattendance.model

data class Subject(
    val id: String = "",
    val courseId: String = "",
    val courseName: String = "",
    val name: String = "",
    val professorId: String = "",
    val professorName: String = "",
    val createdBy: String = "",
    val createdAt: Long = 0L
)