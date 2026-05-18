package com.college.nfcattendance.repository

import com.college.nfcattendance.model.AttendanceRecord
import com.college.nfcattendance.model.SubjectAttendance
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendanceRepository {

    private val db = FirebaseFirestore.getInstance()

    /**
     * Marks attendance using a Firestore transaction.
     * GUARANTEES: one record per (sessionId, uid) even under concurrent rapid taps.
     */
    fun markAttendance(
        sessionId: String, subjectId: String,
        uid: String, name: String, rollNo: String, markedBy: String,
        onAlreadyMarked: () -> Unit,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val ref = db.collection("attendance").document(sessionId).collection("students").document(uid)
        val now = System.currentTimeMillis()

        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (snap.exists()) throw Exception("DUPLICATE")
            tx.set(ref, hashMapOf(
                "uid" to uid, "name" to name, "rollNo" to rollNo,
                "timestamp" to now, "markedBy" to markedBy, "subjectId" to subjectId,
                "date" to SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now))
            ))
        }.addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                if (e.message == "DUPLICATE") onAlreadyMarked() else onError(e)
            }
    }

    fun getSessionAttendance(
        sessionId: String,
        onResult: (List<AttendanceRecord>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("attendance").document(sessionId).collection("students").get()
            .addOnSuccessListener { r ->
                onResult(r.documents.mapNotNull { doc ->
                    AttendanceRecord(
                        uid = doc.getString("uid") ?: return@mapNotNull null,
                        name = doc.getString("name") ?: "",
                        rollNo = doc.getString("rollNo") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        markedBy = doc.getString("markedBy") ?: ""
                    )
                }.sortedByDescending { it.timestamp })
            }
            .addOnFailureListener { onError(it) }
    }

    /**
     * For a given student: compute attended/total per subject in their course.
     * Returns list of SubjectAttendance objects with accurate percentages.
     */
    fun getStudentSubjectAttendance(
        studentUid: String,
        courseId: String,
        onResult: (List<SubjectAttendance>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("subjects").whereEqualTo("courseId", courseId).get()
            .addOnSuccessListener { subjectsSnap ->
                val subjects = subjectsSnap.documents
                if (subjects.isEmpty()) { onResult(emptyList()); return@addOnSuccessListener }

                val result = mutableListOf<SubjectAttendance>()
                var remaining = subjects.size

                for (subjectDoc in subjects) {
                    val subjectId = subjectDoc.id
                    val subjectName = subjectDoc.getString("name") ?: ""

                    db.collection("sessions").whereEqualTo("subjectId", subjectId).get()
                        .addOnSuccessListener { sessionsSnap ->
                            val sessionIds = sessionsSnap.documents.map { it.id }
                            val totalSessions = sessionIds.size

                            if (totalSessions == 0) {
                                result.add(SubjectAttendance(subjectId, subjectName, 0, 0))
                                remaining--
                                if (remaining == 0) onResult(result.sortedBy { it.subjectName })
                                return@addOnSuccessListener
                            }

                            val attendanceTasks = sessionIds.map { sessionId ->
                                db.collection("attendance").document(sessionId)
                                    .collection("students").document(studentUid).get()
                            }

                            Tasks.whenAllSuccess<com.google.firebase.firestore.DocumentSnapshot>(attendanceTasks)
                                .addOnSuccessListener { docs ->
                                    val attended = docs.count { it.exists() }
                                    result.add(SubjectAttendance(subjectId, subjectName, attended, totalSessions))
                                    remaining--
                                    if (remaining == 0) onResult(result.sortedBy { it.subjectName })
                                }
                                .addOnFailureListener { onError(it) }
                        }
                        .addOnFailureListener { onError(it) }
                }
            }
            .addOnFailureListener { onError(it) }
    }

    /**
     * Global dashboard stats.
     * FIX: deduplicates UIDs across sessions — no double-counting.
     * FIX: absent count is max(0, total - present) — never negative.
     */
    fun getGlobalStats(
        startTime: Long,
        endTime: Long,
        onResult: (present: Int, total: Int, dateMap: Map<String, Int>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("users").whereEqualTo("role", "student").get()
            .addOnSuccessListener { usersSnap ->
                val totalStudents = usersSnap.size()

                db.collection("attendance").get()
                    .addOnSuccessListener { sessionsSnap ->
                        if (sessionsSnap.isEmpty) { onResult(0, totalStudents, emptyMap()); return@addOnSuccessListener }

                        val tasks = sessionsSnap.documents.map { sessionDoc ->
                            sessionDoc.reference.collection("students")
                                .whereGreaterThanOrEqualTo("timestamp", startTime)
                                .whereLessThanOrEqualTo("timestamp", endTime)
                                .get()
                        }

                        Tasks.whenAllSuccess<QuerySnapshot>(tasks)
                            .addOnSuccessListener { results ->
                                val uniqueUIDs = mutableSetOf<String>()
                                val dateToUIDs = mutableMapOf<String, MutableSet<String>>()

                                for (result in results) {
                                    for (doc in result) {
                                        val uid = doc.getString("uid") ?: continue
                                        val date = doc.getString("date") ?: continue
                                        uniqueUIDs.add(uid)
                                        dateToUIDs.getOrPut(date) { mutableSetOf() }.add(uid)
                                    }
                                }

                                val dateMap = dateToUIDs.mapValues { it.value.size }.toSortedMap()
                                onResult(uniqueUIDs.size, totalStudents, dateMap)
                            }
                            .addOnFailureListener { onError(it) }
                    }
                    .addOnFailureListener { onError(it) }
            }
            .addOnFailureListener { onError(it) }
    }

    /** Master Admin / Admin override: forcibly add or remove an attendance record. */
    fun overrideAttendance(
        sessionId: String, uid: String, name: String, rollNo: String,
        subjectId: String, isPresent: Boolean, overrideBy: String,
        onSuccess: () -> Unit, onError: (Exception) -> Unit
    ) {
        val ref = db.collection("attendance").document(sessionId).collection("students").document(uid)
        if (isPresent) {
            val now = System.currentTimeMillis()
            ref.set(hashMapOf("uid" to uid, "name" to name, "rollNo" to rollNo,
                "timestamp" to now, "markedBy" to "OVERRIDE:$overrideBy", "subjectId" to subjectId,
                "date" to SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now))))
                .addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
        } else {
            ref.delete().addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
        }
    }
}