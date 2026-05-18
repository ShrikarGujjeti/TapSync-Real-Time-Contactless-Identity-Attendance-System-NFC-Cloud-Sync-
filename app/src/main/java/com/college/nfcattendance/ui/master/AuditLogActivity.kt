package com.college.nfcattendance.ui.master

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.AuditLogAdapter
import com.college.nfcattendance.repository.AuditRepository
import com.college.nfcattendance.utils.toast

class AuditLogActivity : AppCompatActivity() {

    private val auditRepo = AuditRepository()
    private lateinit var adapter: AuditLogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_audit_log)

        val recyclerView = findViewById<RecyclerView>(R.id.auditRecyclerView)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val emptyTv = findViewById<TextView>(R.id.emptyText)

        adapter = AuditLogAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        progressBar.visibility = View.VISIBLE
        auditRepo.getAllLogs(
            limit = 200,
            onResult = { logs ->
                progressBar.visibility = View.GONE
                if (logs.isEmpty()) {
                    emptyTv.visibility = View.VISIBLE
                } else {
                    emptyTv.visibility = View.GONE
                    adapter.updateData(logs)
                }
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Error loading logs: ${it.message}")
            }
        )
    }
}