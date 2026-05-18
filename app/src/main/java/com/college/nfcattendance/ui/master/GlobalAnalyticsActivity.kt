package com.college.nfcattendance.ui.master

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.college.nfcattendance.R
import com.college.nfcattendance.repository.AttendanceRepository
import com.college.nfcattendance.repository.SessionRepository
import com.college.nfcattendance.utils.toast
import java.util.Calendar

class GlobalAnalyticsActivity : AppCompatActivity() {

    private val attendanceRepo = AttendanceRepository()
    private val sessionRepo = SessionRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_global_analytics)

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val presentTv = findViewById<TextView>(R.id.presentCountText)
        val totalTv = findViewById<TextView>(R.id.totalStudentsText)
        val percentTv = findViewById<TextView>(R.id.overallPercentText)
        val sessionsTv = findViewById<TextView>(R.id.totalSessionsText)
        val dateBreakdownTv = findViewById<TextView>(R.id.dateBreakdownText)

        progressBar.visibility = View.VISIBLE

        // Last 30 days window
        val endTime = System.currentTimeMillis()
        val startTime = endTime - (30L * 24 * 60 * 60 * 1000)

        sessionRepo.getTotalSessionCount(
            onResult = { count -> sessionsTv.text = "Total Sessions: $count" },
            onError = { sessionsTv.text = "Sessions: N/A" }
        )

        attendanceRepo.getGlobalStats(
            startTime = startTime,
            endTime = endTime,
            onResult = { present, total, dateMap ->
                progressBar.visibility = View.GONE

                presentTv.text = "Unique Students Present (30 days): $present"
                totalTv.text = "Total Students: $total"

                val pct = if (total > 0) (present * 100 / total) else 0
                percentTv.text = "Overall Engagement: $pct%"

                if (dateMap.isNotEmpty()) {
                    val sb = StringBuilder("Daily Breakdown (last 30 days):\n\n")
                    dateMap.entries.sortedByDescending { it.key }.take(15).forEach { (date, count) ->
                        sb.append("$date  →  $count students present\n")
                    }
                    dateBreakdownTv.text = sb.toString()
                } else {
                    dateBreakdownTv.text = "No attendance data for this period."
                }
            },
            onError = {
                progressBar.visibility = View.GONE
                toast("Error loading analytics: ${it.message}")
            }
        )
    }
}