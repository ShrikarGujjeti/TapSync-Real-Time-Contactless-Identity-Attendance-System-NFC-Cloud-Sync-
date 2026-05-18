package com.college.nfcattendance.ui.admin

import android.app.PendingIntent
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.AttendanceAdapter
import com.college.nfcattendance.model.StudentAttendance
import com.college.nfcattendance.repository.AttendanceRepository
import com.college.nfcattendance.repository.AuditRepository
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.repository.EnrollmentRepository
import com.college.nfcattendance.repository.UserRepository
import com.college.nfcattendance.utils.toast
import java.text.SimpleDateFormat
import java.util.*

class NfcAttendanceActivity : AppCompatActivity() {

    private val attendanceRepo = AttendanceRepository()
    private val userRepo = UserRepository()
    private val enrollRepo = EnrollmentRepository()
    private val auditRepo = AuditRepository()
    private val authRepo = AuthRepository()

    private lateinit var adapter: AttendanceAdapter
    private var nfcAdapter: NfcAdapter? = null
    private var pendingIntent: PendingIntent? = null

    private lateinit var sessionId: String
    private lateinit var sessionName: String
    private lateinit var subjectId: String
    private lateinit var courseId: String

    private var adminName = "Admin"
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nfc_attendance)

        sessionId = intent.getStringExtra("sessionId") ?: run { finish(); return }
        sessionName = intent.getStringExtra("sessionName") ?: ""
        subjectId = intent.getStringExtra("subjectId") ?: ""
        courseId = intent.getStringExtra("courseId") ?: ""

        val sessionNameTv = findViewById<TextView>(R.id.sessionNameText)
        val nfcStatusTv = findViewById<TextView>(R.id.nfcStatusText)
        val countTv = findViewById<TextView>(R.id.studentCountText)
        val recyclerView = findViewById<RecyclerView>(R.id.attendanceRecyclerView)
        val endSessionBtn = findViewById<Button>(R.id.endSessionBtn)

        sessionNameTv.text = sessionName

        adapter = AttendanceAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Load admin name
        authRepo.fetchUserProfile(authRepo.currentUid,
            onSuccess = { user -> adminName = user.name },
            onError = {}
        )

        // Load existing attendance for this session (in case of screen resume)
        attendanceRepo.getSessionAttendance(sessionId,
            onResult = { records ->
                val students = records.map {
                    StudentAttendance(uid = it.uid, name = it.name, roll = it.rollNo,
                        time = timeFormat.format(Date(it.timestamp)), timestamp = it.timestamp)
                }
                adapter.setStudents(students)
                countTv.text = "Present: ${students.size}"
            },
            onError = {}
        )

        // NFC setup
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            nfcStatusTv.text = "⚠ NFC not available on this device"
            nfcStatusTv.setTextColor(getColor(android.R.color.holo_red_dark))
        } else if (!nfcAdapter!!.isEnabled) {
            nfcStatusTv.text = "⚠ NFC is disabled. Enable in Settings."
            nfcStatusTv.setTextColor(getColor(android.R.color.holo_orange_dark))
        } else {
            nfcStatusTv.text = "✓ Ready — Tap NFC card to mark attendance"
        }

        val intent = Intent(this, NfcAttendanceActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        pendingIntent = PendingIntent.getActivity(this, 0, intent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        endSessionBtn.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("End Session")
                .setMessage("End \"$sessionName\"? Absent students will be automatically marked.")
                .setPositiveButton("End Session") { _, _ -> finish() }
                .setNegativeButton("Continue", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, null, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG) ?: return
        val nfcUid = tag.id.joinToString("") { "%02X".format(it) }
        processNfcTag(nfcUid)
    }

    private fun processNfcTag(nfcUid: String) {
        val countTv = findViewById<TextView>(R.id.studentCountText)
        val nfcStatusTv = findViewById<TextView>(R.id.nfcStatusText)

        nfcStatusTv.text = "⏳ Looking up card..."

        // Find user by NFC UID
        userRepo.getUserByNfcUid(nfcUid,
            onResult = { user ->
                if (user == null) {
                    nfcStatusTv.text = "❌ Card not registered. Ask student to register NFC."
                    toast("Unknown NFC card: $nfcUid")
                    return@getUserByNfcUid
                }

                if (user.role != "student") {
                    nfcStatusTv.text = "❌ This card belongs to ${user.name} (${user.role}) — not a student."
                    return@getUserByNfcUid
                }

                // Check student is enrolled in this subject
                enrollRepo.isStudentEnrolled(subjectId, user.uid,
                    onResult = { enrolled ->
                        if (!enrolled) {
                            nfcStatusTv.text = "❌ ${user.name} is not enrolled in this subject."
                            toast("${user.name} is not enrolled")
                            return@isStudentEnrolled
                        }

                        // Mark attendance
                        attendanceRepo.markAttendance(
                            sessionId = sessionId, subjectId = subjectId,
                            uid = user.uid, name = user.name, rollNo = user.rollNo,
                            markedBy = adminName,
                            onAlreadyMarked = {
                                nfcStatusTv.text = "⚠ ${user.name} already marked present!"
                                toast("Already marked: ${user.name}")
                            },
                            onSuccess = {
                                val now = System.currentTimeMillis()
                                val student = StudentAttendance(
                                    uid = user.uid, name = user.name, roll = user.rollNo,
                                    time = timeFormat.format(Date(now)), timestamp = now
                                )
                                adapter.addStudent(student)
                                val count = adapter.itemCount
                                countTv.text = "Present: $count"
                                nfcStatusTv.text = "✅ ${user.name} marked present!"
                                toast("✅ ${user.name} marked present")
                            },
                            onError = {
                                nfcStatusTv.text = "❌ Error: ${it.message}"
                                toast("Error: ${it.message}")
                            }
                        )
                    },
                    onError = {
                        nfcStatusTv.text = "❌ Enrollment check failed."
                    }
                )
            },
            onError = {
                nfcStatusTv.text = "❌ Lookup failed: ${it.message}"
                toast("Error: ${it.message}")
            }
        )
    }
}