package com.college.nfcattendance.model

data class TestModel(
    val id: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val title: String = "",
    val totalMarks: Int = 0,
    val createdBy: String = "",
    val createdAt: Long = 0L,
    val isPublished: Boolean = false
)