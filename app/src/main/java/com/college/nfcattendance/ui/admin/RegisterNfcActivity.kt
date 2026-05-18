package com.college.nfcattendance.ui.admin

import android.app.PendingIntent
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.college.nfcattendance.R
import com.college.nfcattendance.model.User
import com.college.nfcattendance.repository.AuditRepository
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.repository.UserRepository
import com.college.nfcattendance.utils.toast

class RegisterNfcActivity : AppCompatActivity() {

    private val userRepo = UserRepository()
    private val auditRepo = AuditRepository()
    private val authRepo = AuthRepository()

    private var nfcAdapter: NfcAdapter? = null
    private var pendingIntent: PendingIntent? = null

    private var students = listOf<User>()
    private var selectedStudent: User? = null
    private var scannedNfcUid: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_nfc)

        val studentSpinner = findViewById<Spinner>(R.id.studentSpinner)
        val nfcStatusTv = findViewById<TextView>(R.id.nfcStatusText)
        val scannedUidTv = findViewById<TextView>(R.id.scannedUidText)
        val linkBtn = findViewById<Button>(R.id.linkNfcBtn)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null || !nfcAdapter!!.isEnabled) {
            nfcStatusTv.text = "⚠ NFC unavailable or disabled"
        } else {
            nfcStatusTv.text = "✓ Tap NFC card to scan"
        }

        val intent = Intent(this, RegisterNfcActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        pendingIntent = PendingIntent.getActivity(this, 0, intent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        // Load students
        progressBar.visibility = View.VISIBLE
        userRepo.getUsersByRole("student",
            onResult = { users ->
                progressBar.visibility = View.GONE
                students = users
                val names = users.map { "${it.name} (${it.rollNo})" }
                studentSpinner.adapter = ArrayAdapter(this,
                    android.R.layout.simple_spinner_dropdown_item, names)
                studentSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        selectedStudent = students.getOrNull(pos)
                        // Show current NFC if already linked
                        val currentNfc = selectedStudent?.nfcUid ?: ""
                        scannedUidTv.text = if (currentNfc.isNotEmpty())
                            "Current NFC: $currentNfc\nScan new card to replace" else "No card linked"
                    }
                    override fun onNothingSelected(p: AdapterView<*>?) {}
                }
                if (users.isNotEmpty()) selectedStudent = users[0]
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Error loading students: ${it.message}")
            }
        )

        linkBtn.setOnClickListener {
            val uid = selectedStudent?.uid ?: run { toast("Select a student"); return@setOnClickListener }
            val nfc = scannedNfcUid ?: run { toast("Scan NFC card first"); return@setOnClickListener }

            userRepo.linkNfcToUser(uid, nfc,
                onSuccess = {
                    auditRepo.logAction("LINK_NFC", authRepo.currentUid, "Admin",
                        "Linked NFC $nfc to ${selectedStudent?.name}")
                    toast("NFC linked to ${selectedStudent?.name}!")
                    scannedNfcUid = null
                    scannedUidTv.text = "✅ Linked: $nfc"
                    nfcStatusTv.text = "✓ Tap NFC card to scan"
                },
                onError = { toast("Error: ${it.message}") }
            )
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
        scannedNfcUid = nfcUid

        val nfcStatusTv = findViewById<TextView>(R.id.nfcStatusText)
        val scannedUidTv = findViewById<TextView>(R.id.scannedUidText)
        nfcStatusTv.text = "✅ Card scanned!"
        scannedUidTv.text = "Scanned UID: $nfcUid\nTap 'Link NFC' to confirm."
        toast("Card scanned: $nfcUid")
    }
}