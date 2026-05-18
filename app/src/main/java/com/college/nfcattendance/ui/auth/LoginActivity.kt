package com.college.nfcattendance.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.college.nfcattendance.R
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.utils.RoleRouter
import com.college.nfcattendance.utils.toast

class LoginActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()

    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var loginBtn: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var errorTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        emailEt = findViewById(R.id.emailEditText)
        passwordEt = findViewById(R.id.passwordEditText)
        loginBtn = findViewById(R.id.loginButton)
        progressBar = findViewById(R.id.progressBar)
        errorTv = findViewById(R.id.errorTextView)

        loginBtn.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                errorTv.text = "Please enter email and password"
                errorTv.visibility = View.VISIBLE
                return@setOnClickListener
            }

            setLoading(true)
            errorTv.visibility = View.GONE

            authRepo.login(
                email = email,
                password = password,
                onSuccess = { user ->
                    setLoading(false)
                    RoleRouter.navigateByRole(this, user)
                },
                onError = { msg ->
                    setLoading(false)
                    errorTv.text = msg
                    errorTv.visibility = View.VISIBLE
                }
            )
        }
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        loginBtn.isEnabled = !loading
    }
}