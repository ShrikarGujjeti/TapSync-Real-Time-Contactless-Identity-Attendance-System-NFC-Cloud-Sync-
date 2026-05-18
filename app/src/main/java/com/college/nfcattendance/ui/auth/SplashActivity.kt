package com.college.nfcattendance.ui.auth

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.college.nfcattendance.R
import com.college.nfcattendance.repository.AuthRepository
import com.college.nfcattendance.utils.RoleRouter

class SplashActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            if (authRepo.isLoggedIn) {
                authRepo.fetchUserProfile(
                    uid = authRepo.currentUid,
                    onSuccess = { user -> RoleRouter.navigateByRole(this, user) },
                    onError = {
                        // Profile fetch failed — go to login
                        authRepo.logout()
                        startLoginActivity()
                    }
                )
            } else {
                startLoginActivity()
            }
        }, 1500)
    }

    private fun startLoginActivity() {
        val intent = android.content.Intent(this, LoginActivity::class.java)
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}