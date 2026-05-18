package com.college.nfcattendance.repository

import com.college.nfcattendance.model.Session
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class SessionRepository {

    private val db = FirebaseFirestore.getInstance()

    private fun docToSession(doc: com.google.firebase.firestore.DocumentSnapshot): Session =
        Session(
            id = doc.id,
            courseId = doc.getString("courseId") ?: "",
            subjectId = doc.getString("subjectId") ?: "",
            subjectName = doc.getString("subjectName") ?: "",
            name = doc.getString("name") ?: "",
            startTime = doc.getLong("startTime") ?: 0L,
            endTime = doc.getLong("endTime") ?: 0L,
            isActive = doc.getBoolean("isActive") ?: false,
            createdBy = doc.getString("createdBy") ?: ""
        )

    fun createSession(
        subjectId: String, subjectName: String, courseId: String,
        name: String, createdBy: String,
        onSuccess: (String) -> Unit, onError: (Exception) -> Unit
    ) {
        val now = System.currentTimeMillis()
        val data = hashMapOf("subjectId" to subjectId, "subjectName" to subjectName,
            "courseId" to courseId, "name" to name, "startTime" to now, "endTime" to 0L,
            "isActive" to true, "createdBy" to createdBy, "createdAt" to now)
        db.collection("sessions").add(data)
            .addOnSuccessListener { onSuccess(it.id) }
            .addOnFailureListener { onError(it) }
    }

    fun closeSession(sessionId: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        db.collection("sessions").document(sessionId)
            .update(mapOf("isActive" to false, "endTime" to System.currentTimeMillis()))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun listenForActiveSessions(
        subjectId: String,
        onUpdate: (List<Session>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return db.collection("sessions")
            .whereEqualTo("subjectId", subjectId)
            .whereEqualTo("isActive", true)
            .addSnapshotListener { result, error ->
                if (error != null) { onError(error); return@addSnapshotListener }
                onUpdate(result?.documents?.map { docToSession(it) }
                    ?.sortedByDescending { it.startTime } ?: emptyList())
            }
    }

    fun getSessionsBySubject(subjectId: String, onResult: (List<Session>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("sessions").whereEqualTo("subjectId", subjectId).get()
            .addOnSuccessListener { r -> onResult(r.documents.map { docToSession(it) }.sortedByDescending { it.startTime }) }
            .addOnFailureListener { onError(it) }
    }

    fun getTotalSessionCount(onResult: (Int) -> Unit, onError: (Exception) -> Unit) {
        db.collection("sessions").get()
            .addOnSuccessListener { onResult(it.size()) }
            .addOnFailureListener { onError(it) }
    }
}