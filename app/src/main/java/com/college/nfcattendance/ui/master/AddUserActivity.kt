package com.college.nfcattendance.ui.master

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.college.nfcattendance.R
import com.college.nfcattendance.model.Course
import com.college.nfcattendance.repository.AuditRepository
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.repository.CourseRepository
import com.college.nfcattendance.repository.EnrollmentRepository
import com.college.nfcattendance.utils.toast

class AddUserActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()
    private val courseRepo = CourseRepository()
    private val enrollRepo = EnrollmentRepository()
    private val auditRepo = AuditRepository()

    private var courses = listOf<Course>()
    private var selectedCourse: Course? = null
    private var selectedRole = "student"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_user)

        val nameEt = findViewById<EditText>(R.id.nameEditText)
        val emailEt = findViewById<EditText>(R.id.emailEditText)
        val passwordEt = findViewById<EditText>(R.id.passwordEditText)
        val rollEt = findViewById<EditText>(R.id.rollEditText)
        val roleSpinner = findViewById<Spinner>(R.id.roleSpinner)
        val courseSpinner = findViewById<Spinner>(R.id.courseSpinner)
        val courseLayout = findViewById<View>(R.id.courseLayout)
        val rollLayout = findViewById<View>(R.id.rollLayout)
        val createBtn = findViewById<Button>(R.id.createUserBtn)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        // Role spinner
        val roles = listOf("Student", "Admin (Professor)")
        roleSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        roleSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedRole = if (position == 0) "student" else "admin"
                courseLayout.visibility = if (selectedRole == "student") View.VISIBLE else View.GONE
                rollLayout.visibility = if (selectedRole == "student") View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Load courses for student enrollment
        courseRepo.getAllCourses(
            onResult = { courseList ->
                courses = courseList
                val names = courseList.map { it.name }
                courseSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
                courseSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        selectedCourse = courses.getOrNull(position)
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
                if (courseList.isNotEmpty()) selectedCourse = courseList[0]
            },
            onError = { toast("Failed to load courses") }
        )

        createBtn.setOnClickListener {
            val name = nameEt.text.toString().trim()
            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()
            val rollNo = rollEt.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                toast("Name, email, and password are required")
                return@setOnClickListener
            }
            if (selectedRole == "student" && selectedCourse == null) {
                toast("Please select a course")
                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE
            createBtn.isEnabled = false

            val courseId = selectedCourse?.id ?: ""
            val courseName = selectedCourse?.name ?: ""

            authRepo.createUserAccount(
                email = email, password = password, role = selectedRole,
                name = name, courseId = courseId, courseName = courseName, rollNo = rollNo,
                onSuccess = { newUid ->
                    auditRepo.logAction(
                        action = "CREATE_USER",
                        performedBy = authRepo.currentUid,
                        performedByName = "Master Admin",
                        details = "Created $selectedRole: $name ($email)"
                    )

                    // Auto-enroll student in all subjects of their course
                    if (selectedRole == "student" && courseId.isNotEmpty()) {
                        enrollRepo.enrollStudentInCourse(
                            courseId = courseId, uid = newUid,
                            studentName = name, rollNo = rollNo,
                            enrolledBy = authRepo.currentUid,
                            onSuccess = {
                                progressBar.visibility = View.GONE
                                toast("Student created and enrolled in all course subjects!")
                                finish()
                            },
                            onError = {
                                progressBar.visibility = View.GONE
                                toast("User created but enrollment failed: ${it.message}")
                                finish()
                            }
                        )
                    } else {
                        progressBar.visibility = View.GONE
                        toast("User created successfully!")
                        // Master admin must re-login since Firebase creates a new auth session
                        authRepo.logout()
                        val intent = android.content.Intent(this, com.college.nfcattendance.ui.auth.LoginActivity::class.java)
                        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                },
                onError = { msg ->
                    progressBar.visibility = View.GONE
                    createBtn.isEnabled = true
                    toast("Error: $msg")
                }
            )
        }
    }
}