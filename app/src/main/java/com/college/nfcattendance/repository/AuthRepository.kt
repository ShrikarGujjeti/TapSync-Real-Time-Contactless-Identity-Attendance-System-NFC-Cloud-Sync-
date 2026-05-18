package com.college.nfcattendance.repository

import com.college.nfcattendance.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    val currentFirebaseUser: FirebaseUser? get() = auth.currentUser
    val currentUid: String get() = auth.currentUser?.uid ?: ""
    val isLoggedIn: Boolean get() = auth.currentUser != null

    fun login(
        email: String,
        password: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                    ?: run { onError("Login failed: no UID returned"); return@addOnSuccessListener }
                fetchUserProfile(uid, onSuccess, onError)
            }
            .addOnFailureListener { onError(it.message ?: "Login failed") }
    }

    fun fetchUserProfile(
        uid: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    onError("User profile not found. Contact admin.")
                    return@addOnSuccessListener
                }
                onSuccess(
                    User(
                        uid = uid,
                        role = doc.getString("role") ?: "",
                        name = doc.getString("name") ?: "",
                        email = doc.getString("email") ?: "",
                        courseId = doc.getString("courseId") ?: "",
                        courseName = doc.getString("courseName") ?: "",
                        rollNo = doc.getString("rollNo") ?: "",
                        photoUrl = doc.getString("photoUrl") ?: "",
                        nfcUid = doc.getString("nfcUid") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                )
            }
            .addOnFailureListener { onError(it.message ?: "Profile fetch failed") }
    }

    fun logout() = auth.signOut()

    /**
     * Creates a new Firebase Auth account + Firestore profile.
     *
     * IMPORTANT: Firebase Auth's createUser() logs in the new user on the same client.
     * For a production app, this should be done via Firebase Admin SDK in a Cloud Function
     * so the master admin session is never interrupted.
     * For this final year project, the master admin should re-login after creating a user.
     */
    fun createUserAccount(
        email: String,
        password: String,
        role: String,
        name: String,
        courseId: String,
        courseName: String,
        rollNo: String,
        onSuccess: (newUid: String) -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val newUid = result.user?.uid
                    ?: run { onError("Account created but UID missing"); return@addOnSuccessListener }

                val now = System.currentTimeMillis()
                val profileData = hashMapOf(
                    "role" to role,
                    "name" to name,
                    "email" to email,
                    "courseId" to courseId,
                    "courseName" to courseName,
                    "rollNo" to rollNo,
                    "nfcUid" to "",
                    "photoUrl" to "",
                    "createdAt" to now
                )

                db.collection("users").document(newUid).set(profileData)
                    .addOnSuccessListener { onSuccess(newUid) }
                    .addOnFailureListener { onError("Profile save failed: ${it.message}") }
            }
            .addOnFailureListener { onError(it.message ?: "Account creation failed") }
    }
}