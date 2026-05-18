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
import com.college.nfcattendance.adapter.CourseAdapter
import com.college.nfcattendance.repository.CourseRepository
import com.college.nfcattendance.utils.toast

class CourseSelectionActivity : AppCompatActivity() {

    private val courseRepo = CourseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course_selection)

        val recyclerView = findViewById<RecyclerView>(R.id.courseRecyclerView)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val emptyTv = findViewById<TextView>(R.id.emptyText)

        val adapter = CourseAdapter(
            onClick = { course ->
                val intent = Intent(this, SubjectSelectionActivity::class.java).apply {
                    putExtra("courseId", course.id)
                    putExtra("courseName", course.name)
                }
                startActivity(intent)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        progressBar.visibility = View.VISIBLE
        courseRepo.getAllCourses(
            onResult = { courses ->
                progressBar.visibility = View.GONE
                emptyTv.visibility = if (courses.isEmpty()) View.VISIBLE else View.GONE
                adapter.updateData(courses)
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Error loading courses: ${it.message}")
            }
        )
    }
}