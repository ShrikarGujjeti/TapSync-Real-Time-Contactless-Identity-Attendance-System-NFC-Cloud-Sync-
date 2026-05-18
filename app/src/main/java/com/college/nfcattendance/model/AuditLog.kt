package com.college.nfcattendance.model

data class AuditLog(
    val id: String = "",
    val action: String = "",
    val performedBy: String = "",
    val performedByName: String = "",
    val timestamp: Long = 0L,
    val details: String = ""
)