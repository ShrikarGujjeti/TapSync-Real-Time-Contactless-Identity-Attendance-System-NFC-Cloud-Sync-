package com.college.nfcattendance.model

data class SubjectAttendance(
    val subjectId: String = "",
    val subjectName: String = "",
    val attended: Int = 0,
    val total: Int = 0
) {
    val percentage: Float
        get() = if (total == 0) 0f else (attended.toFloat() / total.toFloat()) * 100f

    val colorCategory: String
        get() = when {
            percentage >= 75f -> "GREEN"
            percentage >= 35f -> "YELLOW"
            else -> "RED"
        }
}