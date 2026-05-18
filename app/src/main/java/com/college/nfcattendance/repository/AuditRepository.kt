package com.college.nfcattendance.repository

import com.college.nfcattendance.model.AuditLog
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AuditRepository {

    private val db = FirebaseFirestore.getInstance()

    /** Fire-and-forget: never blocks the UI thread. */
    fun logAction(
        action: String,
        performedBy: String,
        performedByName: String,
        details: String
    ) {
        db.collection("logs").add(hashMapOf(
            "action" to action,
            "performedBy" to performedBy,
            "performedByName" to performedByName,
            "timestamp" to System.currentTimeMillis(),
            "details" to details
        ))
    }

    fun getAllLogs(
        limit: Long = 200,
        onResult: (List<AuditLog>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("logs")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .addOnSuccessListener { r ->
                onResult(r.documents.mapNotNull { doc ->
                    AuditLog(
                        id = doc.id,
                        action = doc.getString("action") ?: "",
                        performedBy = doc.getString("performedBy") ?: "",
                        performedByName = doc.getString("performedByName") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        details = doc.getString("details") ?: ""
                    )
                })
            }
            .addOnFailureListener { onError(it) }
    }
}