package com.college.nfcattendance.ui.master

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.college.nfcattendance.R
import com.college.nfcattendance.adapter.CourseAdapter
import com.college.nfcattendance.adapter.SubjectAdapter
import com.college.nfcattendance.model.Course
import com.college.nfcattendance.model.User
import com.college.nfcattendance.repository.AuditRepository
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.repository.CourseRepository
import com.college.nfcattendance.repository.UserRepository
import com.college.nfcattendance.utils.toast

class CourseManagementActivity : AppCompatActivity() {

    private val courseRepo = CourseRepository()
    private val userRepo = UserRepository()
    private val auditRepo = AuditRepository()
    private val authRepo = AuthRepository()

    private lateinit var courseAdapter: CourseAdapter
    private lateinit var subjectAdapter: SubjectAdapter

    private var selectedCourse: Course? = null
    private var professors = listOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course_management)

        val courseRecycler = findViewById<RecyclerView>(R.id.courseRecyclerView)
        val subjectRecycler = findViewById<RecyclerView>(R.id.subjectRecyclerView)
        val addCourseBtn = findViewById<Button>(R.id.addCourseBtn)
        val addSubjectBtn = findViewById<Button>(R.id.addSubjectBtn)
        val selectedCourseTv = findViewById<TextView>(R.id.selectedCourseText)
        val subjectSectionLayout = findViewById<View>(R.id.subjectSection)

        courseAdapter = CourseAdapter(
            onClick = { course ->
                selectedCourse = course
                selectedCourseTv.text = "Subjects for: ${course.name}"
                subjectSectionLayout.visibility = View.VISIBLE
                loadSubjects(course.id)
            },
            onDelete = { course -> confirmDeleteCourse(course) }
        )
        courseRecycler.layoutManager = LinearLayoutManager(this)
        courseRecycler.adapter = courseAdapter

        subjectAdapter = SubjectAdapter(
            onDelete = { subject ->
                AlertDialog.Builder(this)
                    .setTitle("Delete Subject")
                    .setMessage("Delete \"${subject.name}\"?")
                    .setPositiveButton("Delete") { _, _ ->
                        courseRepo.deleteSubject(subject.id,
                            onSuccess = {
                                subjectAdapter.removeItem(subject)
                                auditRepo.logAction("DELETE_SUBJECT", authRepo.currentUid, "Master Admin",
                                    "Deleted subject: ${subject.name}")
                                toast("Subject deleted")
                            },
                            onError = { toast("Error: ${it.message}") }
                        )
                    }
                    .setNegativeButton("Cancel", null).show()
            }
        )
        subjectRecycler.layoutManager = LinearLayoutManager(this)
        subjectRecycler.adapter = subjectAdapter

        // Load professors for subject creation
        userRepo.getUsersByRole("admin",
            onResult = { users -> professors = users },
            onError = {}
        )

        addCourseBtn.setOnClickListener { showAddCourseDialog() }
        addSubjectBtn.setOnClickListener {
            if (selectedCourse == null) { toast("Select a course first"); return@setOnClickListener }
            showAddSubjectDialog()
        }

        loadCourses()
    }

    private fun loadCourses() {
        courseRepo.getAllCourses(
            onResult = { courseAdapter.updateData(it) },
            onError = { toast("Error loading courses: ${it.message}") }
        )
    }

    private fun loadSubjects(courseId: String) {
        courseRepo.getSubjectsByCourse(courseId,
            onResult = { subjectAdapter.updateData(it) },
            onError = { toast("Error loading subjects") }
        )
    }

    private fun showAddCourseDialog() {
        val input = EditText(this).apply { hint = "Course name (e.g. B.Tech CSE)" }
        AlertDialog.Builder(this)
            .setTitle("Add Course")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isEmpty()) { toast("Enter course name"); return@setPositiveButton }
                courseRepo.createCourse(name, authRepo.currentUid,
                    onSuccess = { id ->
                        auditRepo.logAction("CREATE_COURSE", authRepo.currentUid, "Master Admin",
                            "Created course: $name")
                        loadCourses()
                        toast("Course added")
                    },
                    onError = { toast("Error: ${it.message}") }
                )
            }
            .setNegativeButton("Cancel", null).show()
    }

    private fun showAddSubjectDialog() {
        val course = selectedCourse ?: return
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_subject, null)
        val nameEt = dialogView.findViewById<EditText>(R.id.subjectNameEt)
        val professorSpinner = dialogView.findViewById<Spinner>(R.id.professorSpinner)

        val profNames = listOf("No Professor") + professors.map { it.name }
        professorSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, profNames)

        AlertDialog.Builder(this)
            .setTitle("Add Subject to ${course.name}")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEt.text.toString().trim()
                if (name.isEmpty()) { toast("Enter subject name"); return@setPositiveButton }
                val profIndex = professorSpinner.selectedItemPosition - 1
                val professor = professors.getOrNull(profIndex)

                courseRepo.createSubject(
                    courseId = course.id, courseName = course.name, name = name,
                    professorId = professor?.uid ?: "", professorName = professor?.name ?: "",
                    createdBy = authRepo.currentUid,
                    onSuccess = {
                        auditRepo.logAction("CREATE_SUBJECT", authRepo.currentUid, "Master Admin",
                            "Created subject: $name in ${course.name}")
                        loadSubjects(course.id)
                        toast("Subject added")
                    },
                    onError = { toast("Error: ${it.message}") }
                )
            }
            .setNegativeButton("Cancel", null).show()
    }

    private fun confirmDeleteCourse(course: Course) {
        AlertDialog.Builder(this)
            .setTitle("Delete Course")
            .setMessage("Delete \"${course.name}\"? All subjects will also be deleted.")
            .setPositiveButton("Delete") { _, _ ->
                courseRepo.deleteCourse(course.id,
                    onSuccess = {
                        courseAdapter.removeItem(course)
                        if (selectedCourse?.id == course.id) {
                            selectedCourse = null
                            findViewById<View>(R.id.subjectSection).visibility = View.GONE
                        }
                        auditRepo.logAction("DELETE_COURSE", authRepo.currentUid, "Master Admin",
                            "Deleted course: ${course.name}")
                        toast("Course deleted")
                    },
                    onError = { toast("Error: ${it.message}") }
                )
            }
            .setNegativeButton("Cancel", null).show()
    }
}