package com.college.nfcattendance.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.SubjectAdapter
import com.college.nfcattendance.repository.CourseRepository
import com.college.nfcattendance.utils.toast

class SubjectSelectionActivity : AppCompatActivity() {

    private val courseRepo = CourseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subject_selection)

        val courseId = intent.getStringExtra("courseId") ?: run { finish(); return }
        val courseName = intent.getStringExtra("courseName") ?: ""

        val titleTv = findViewById<TextView>(R.id.titleText)
        val recyclerView = findViewById<RecyclerView>(R.id.subjectRecyclerView)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val emptyTv = findViewById<TextView>(R.id.emptyText)

        titleTv.text = "Subjects — $courseName"

        val adapter = SubjectAdapter(
            onClick = { subject ->
                val intent = Intent(this, SubjectSessionsActivity::class.java).apply {
                    putExtra("subjectId", subject.id)
                    putExtra("subjectName", subject.name)
                    putExtra("courseId", courseId)
                    putExtra("courseName", courseName)
                }
                startActivity(intent)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        progressBar.visibility = View.VISIBLE
        courseRepo.getSubjectsByCourse(courseId,
            onResult = { subjects ->
                progressBar.visibility = View.GONE
                emptyTv.visibility = if (subjects.isEmpty()) View.VISIBLE else View.GONE
                adapter.updateData(subjects)
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Error loading subjects: ${it.message}")
            }
        )
    }
}