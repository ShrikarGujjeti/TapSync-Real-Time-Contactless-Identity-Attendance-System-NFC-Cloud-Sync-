package com.college.nfcattendance.repository

import com.college.nfcattendance.model.Course
import com.college.nfcattendance.model.Subject
import com.google.firebase.firestore.FirebaseFirestore

class CourseRepository {

    private val db = FirebaseFirestore.getInstance()

    // ── COURSES ──────────────────────────────────

    fun getAllCourses(onResult: (List<Course>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("courses").get()
            .addOnSuccessListener { r ->
                onResult(r.documents.mapNotNull { doc ->
                    Course(
                        id = doc.id,
                        name = doc.getString("name") ?: return@mapNotNull null,
                        createdBy = doc.getString("createdBy") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }.sortedBy { it.name })
            }
            .addOnFailureListener { onError(it) }
    }

    fun createCourse(name: String, createdBy: String, onSuccess: (String) -> Unit, onError: (Exception) -> Unit) {
        db.collection("courses").add(hashMapOf("name" to name, "createdBy" to createdBy, "createdAt" to System.currentTimeMillis()))
            .addOnSuccessListener { onSuccess(it.id) }
            .addOnFailureListener { onError(it) }
    }

    fun deleteCourse(courseId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("courses").document(courseId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    // ── SUBJECTS ─────────────────────────────────

    private fun docToSubject(doc: com.google.firebase.firestore.DocumentSnapshot): Subject? =
        Subject(
            id = doc.id,
            courseId = doc.getString("courseId") ?: "",
            courseName = doc.getString("courseName") ?: "",
            name = doc.getString("name") ?: return null,
            professorId = doc.getString("professorId") ?: "",
            professorName = doc.getString("professorName") ?: "",
            createdBy = doc.getString("createdBy") ?: "",
            createdAt = doc.getLong("createdAt") ?: 0L
        )

    fun getAllSubjects(onResult: (List<Subject>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("subjects").get()
            .addOnSuccessListener { r -> onResult(r.documents.mapNotNull { docToSubject(it) }.sortedBy { it.name }) }
            .addOnFailureListener { onError(it) }
    }

    fun getSubjectsByCourse(courseId: String, onResult: (List<Subject>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("subjects").whereEqualTo("courseId", courseId).get()
            .addOnSuccessListener { r -> onResult(r.documents.mapNotNull { docToSubject(it) }.sortedBy { it.name }) }
            .addOnFailureListener { onError(it) }
    }

    fun getSubjectsByProfessor(professorId: String, onResult: (List<Subject>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("subjects").whereEqualTo("professorId", professorId).get()
            .addOnSuccessListener { r -> onResult(r.documents.mapNotNull { docToSubject(it) }.sortedBy { it.name }) }
            .addOnFailureListener { onError(it) }
    }

    fun getSubjectById(subjectId: String, onResult: (Subject?) -> Unit, onError: (Exception) -> Unit) {
        db.collection("subjects").document(subjectId).get()
            .addOnSuccessListener { doc -> onResult(if (doc.exists()) docToSubject(doc) else null) }
            .addOnFailureListener { onError(it) }
    }

    fun createSubject(
        courseId: String, courseName: String, name: String,
        professorId: String, professorName: String, createdBy: String,
        onSuccess: (String) -> Unit, onError: (Exception) -> Unit
    ) {
        val data = hashMapOf(
            "courseId" to courseId, "courseName" to courseName, "name" to name,
            "professorId" to professorId, "professorName" to professorName,
            "createdBy" to createdBy, "createdAt" to System.currentTimeMillis()
        )
        db.collection("subjects").add(data)
            .addOnSuccessListener { onSuccess(it.id) }
            .addOnFailureListener { onError(it) }
    }

    fun deleteSubject(subjectId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("subjects").document(subjectId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }
}