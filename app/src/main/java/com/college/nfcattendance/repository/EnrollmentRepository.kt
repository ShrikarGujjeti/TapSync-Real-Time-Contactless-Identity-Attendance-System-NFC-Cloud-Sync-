package com.college.nfcattendance.repository

import com.college.nfcattendance.model.Enrollment
import com.google.firebase.firestore.FirebaseFirestore

class EnrollmentRepository {

    private val db = FirebaseFirestore.getInstance()

    fun enrollStudent(
        subjectId: String, uid: String, studentName: String, rollNo: String, enrolledBy: String,
        onSuccess: () -> Unit, onError: (Exception) -> Unit
    ) {
        db.collection("enrollments").document(subjectId).collection("students").document(uid)
            .set(hashMapOf("uid" to uid, "studentName" to studentName, "rollNo" to rollNo,
                "enrolledAt" to System.currentTimeMillis(), "enrolledBy" to enrolledBy))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun unenrollStudent(subjectId: String, uid: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("enrollments").document(subjectId).collection("students").document(uid).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun getEnrolledStudents(subjectId: String, onResult: (List<Enrollment>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("enrollments").document(subjectId).collection("students").get()
            .addOnSuccessListener { r ->
                onResult(r.documents.mapNotNull { doc ->
                    Enrollment(
                        uid = doc.id,
                        studentName = doc.getString("studentName") ?: "",
                        rollNo = doc.getString("rollNo") ?: "",
                        enrolledAt = doc.getLong("enrolledAt") ?: 0L,
                        enrolledBy = doc.getString("enrolledBy") ?: ""
                    )
                })
            }
            .addOnFailureListener { onError(it) }
    }

    fun isStudentEnrolled(subjectId: String, uid: String, onResult: (Boolean) -> Unit, onError: (Exception) -> Unit) {
        db.collection("enrollments").document(subjectId).collection("students").document(uid).get()
            .addOnSuccessListener { doc -> onResult(doc.exists()) }
            .addOnFailureListener { onError(it) }
    }

    /** Auto-enroll student in ALL subjects that belong to a given course. */
    fun enrollStudentInCourse(
        courseId: String, uid: String, studentName: String, rollNo: String, enrolledBy: String,
        onSuccess: () -> Unit, onError: (Exception) -> Unit
    ) {
        db.collection("subjects").whereEqualTo("courseId", courseId).get()
            .addOnSuccessListener { subjects ->
                if (subjects.isEmpty) { onSuccess(); return@addOnSuccessListener }
                val total = subjects.size()
                var completed = 0
                val data = hashMapOf("uid" to uid, "studentName" to studentName, "rollNo" to rollNo,
                    "enrolledAt" to System.currentTimeMillis(), "enrolledBy" to enrolledBy)
                for (subjectDoc in subjects) {
                    db.collection("enrollments").document(subjectDoc.id)
                        .collection("students").document(uid).set(data)
                        .addOnSuccessListener { completed++; if (completed == total) onSuccess() }
                        .addOnFailureListener { onError(it) }
                }
            }
            .addOnFailureListener { onError(it) }
    }
}