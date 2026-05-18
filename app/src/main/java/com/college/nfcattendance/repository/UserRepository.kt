package com.college.nfcattendance.repository

import com.college.nfcattendance.model.User
import com.google.firebase.firestore.FirebaseFirestore

class UserRepository {

    private val db = FirebaseFirestore.getInstance()

    private fun docToUser(doc: com.google.firebase.firestore.DocumentSnapshot): User? {
        return User(
            uid = doc.id,
            role = doc.getString("role") ?: return null,
            name = doc.getString("name") ?: "",
            email = doc.getString("email") ?: "",
            courseId = doc.getString("courseId") ?: "",
            courseName = doc.getString("courseName") ?: "",
            rollNo = doc.getString("rollNo") ?: "",
            photoUrl = doc.getString("photoUrl") ?: "",
            nfcUid = doc.getString("nfcUid") ?: "",
            createdAt = doc.getLong("createdAt") ?: 0L
        )
    }

    fun getAllUsers(onResult: (List<User>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("users").get()
            .addOnSuccessListener { r -> onResult(r.documents.mapNotNull { docToUser(it) }) }
            .addOnFailureListener { onError(it) }
    }

    fun getUsersByRole(role: String, onResult: (List<User>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("users").whereEqualTo("role", role).get()
            .addOnSuccessListener { r -> onResult(r.documents.mapNotNull { docToUser(it) }) }
            .addOnFailureListener { onError(it) }
    }

    fun getUserById(uid: String, onResult: (User?) -> Unit, onError: (Exception) -> Unit) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc -> onResult(if (doc.exists()) docToUser(doc) else null) }
            .addOnFailureListener { onError(it) }
    }

    fun getUserByNfcUid(nfcUid: String, onResult: (User?) -> Unit, onError: (Exception) -> Unit) {
        db.collection("users").whereEqualTo("nfcUid", nfcUid).limit(1).get()
            .addOnSuccessListener { r -> onResult(r.documents.firstOrNull()?.let { docToUser(it) }) }
            .addOnFailureListener { onError(it) }
    }

    fun linkNfcToUser(uid: String, nfcUid: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("users").document(uid).update("nfcUid", nfcUid)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun deleteUser(uid: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("users").document(uid).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun getSystemStats(onResult: (students: Int, admins: Int) -> Unit, onError: (Exception) -> Unit) {
        db.collection("users").get()
            .addOnSuccessListener { r ->
                var students = 0; var admins = 0
                r.documents.forEach { doc ->
                    when (doc.getString("role")) {
                        "student" -> students++
                        "admin" -> admins++
                    }
                }
                onResult(students, admins)
            }
            .addOnFailureListener { onError(it) }
    }
}