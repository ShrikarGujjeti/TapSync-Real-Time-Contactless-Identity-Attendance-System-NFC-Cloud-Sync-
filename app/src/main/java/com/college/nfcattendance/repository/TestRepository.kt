package com.college.nfcattendance.repository

import com.college.nfcattendance.model.TestModel
import com.college.nfcattendance.model.TestResult
import com.google.firebase.firestore.FirebaseFirestore

class TestRepository {

    private val db = FirebaseFirestore.getInstance()

    fun createTest(
        subjectId: String, subjectName: String, title: String,
        totalMarks: Int, createdBy: String,
        onSuccess: (String) -> Unit, onError: (Exception) -> Unit
    ) {
        val data = hashMapOf("subjectId" to subjectId, "subjectName" to subjectName, "title" to title,
            "totalMarks" to totalMarks, "createdBy" to createdBy,
            "createdAt" to System.currentTimeMillis(), "isPublished" to false)
        db.collection("tests").add(data)
            .addOnSuccessListener { onSuccess(it.id) }
            .addOnFailureListener { onError(it) }
    }

    fun publishTest(testId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("tests").document(testId).update("isPublished", true)
            .addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
    }

    fun getTestsBySubject(subjectId: String, onResult: (List<TestModel>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("tests").whereEqualTo("subjectId", subjectId).get()
            .addOnSuccessListener { r ->
                onResult(r.documents.mapNotNull { doc ->
                    TestModel(
                        id = doc.id,
                        subjectId = doc.getString("subjectId") ?: "",
                        subjectName = doc.getString("subjectName") ?: "",
                        title = doc.getString("title") ?: return@mapNotNull null,
                        totalMarks = (doc.getLong("totalMarks") ?: 0).toInt(),
                        createdBy = doc.getString("createdBy") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        isPublished = doc.getBoolean("isPublished") ?: false
                    )
                }.sortedByDescending { it.createdAt })
            }
            .addOnFailureListener { onError(it) }
    }

    fun submitResult(testId: String, uid: String, studentName: String, marksObtained: Int,
                     onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("results").document(testId).collection("students").document(uid)
            .set(hashMapOf("uid" to uid, "studentName" to studentName,
                "marksObtained" to marksObtained, "submittedAt" to System.currentTimeMillis()))
            .addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
    }

    fun getResultsForTest(testId: String, onResult: (List<TestResult>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("results").document(testId).collection("students").get()
            .addOnSuccessListener { r ->
                onResult(r.documents.mapNotNull { doc ->
                    TestResult(
                        uid = doc.id,
                        studentName = doc.getString("studentName") ?: "",
                        marksObtained = (doc.getLong("marksObtained") ?: 0).toInt(),
                        submittedAt = doc.getLong("submittedAt") ?: 0L
                    )
                }.sortedByDescending { it.marksObtained })
            }
            .addOnFailureListener { onError(it) }
    }
}