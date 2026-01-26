package com.example.hivehub.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityAdminEventOversightBinding

class AdminEventOversightActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminEventOversightBinding
    private var currentTab = "All Events"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminEventOversightBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivBack.setOnClickListener {
            finish()
        }
        
        // Filter Tabs
        binding.tabAllEvents.setOnClickListener {
            selectTab("All Events")
        }
        
        binding.tabPendingApproval.setOnClickListener {
            selectTab("Pending Approval")
        }
        
        binding.tabActive.setOnClickListener {
            selectTab("Active")
        }
        
        binding.tabCompleted.setOnClickListener {
            selectTab("Completed")
        }
        
        // Event 1 Actions (Annual Tech Conference - Pending)
        binding.btnViewDetails1.setOnClickListener {
            Toast.makeText(this, "Viewing details for Annual Tech Conference 2024", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnApprove1.setOnClickListener {
            showApprovalDialog("Annual Tech Conference 2024")
        }
        
        binding.btnDecline1.setOnClickListener {
            showDeclineDialog("Annual Tech Conference 2024")
        }
        
        // Event 2 Actions (Campus Cleanup - Active)
        binding.btnViewDetails2.setOnClickListener {
            Toast.makeText(this, "Viewing details for Campus Cleanup Drive", Toast.LENGTH_SHORT).show()
        }
        
        // Event 3 Actions (Innovation Challenge - Pending)
        binding.btnViewDetails3.setOnClickListener {
            Toast.makeText(this, "Viewing details for Student Innovation Challenge", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnApprove3.setOnClickListener {
            showApprovalDialog("Student Innovation Challenge")
        }
        
        binding.btnDecline3.setOnClickListener {
            showDeclineDialog("Student Innovation Challenge")
        }
        
        // Event 4 Actions (Guest Lecture - Completed)
        binding.btnViewDetails4.setOnClickListener {
            Toast.makeText(this, "Viewing details for Guest Lecture: Future of Work", Toast.LENGTH_SHORT).show()
        }
        
        // Event 5 Actions (Hackathon - Rejected)
        binding.btnViewDetails5.setOnClickListener {
            Toast.makeText(this, "Viewing details for Hackathon for Social Good", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnReview5.setOnClickListener {
            showReviewDialog("Hackathon for Social Good")
        }
        
        // Event 6 Actions (Alumni Networking - Active)
        binding.btnViewDetails6.setOnClickListener {
            Toast.makeText(this, "Viewing details for Alumni Networking Event", Toast.LENGTH_SHORT).show()
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            Toast.makeText(this, "Navigating to Dashboard", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navColleges.setOnClickListener {
            Toast.makeText(this, "Navigating to Colleges", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, CollegeManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navUsers.setOnClickListener {
            Toast.makeText(this, "Navigating to Users", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminUserManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navEvents.setOnClickListener {
            Toast.makeText(this, "Already on Events", Toast.LENGTH_SHORT).show()
        }
        
        binding.navReports.setOnClickListener {
            Toast.makeText(this, "Navigating to Reports", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun selectTab(tabName: String) {
        // Reset all tabs
        binding.tabAllEvents.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabAllEvents.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabPendingApproval.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabPendingApproval.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabActive.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabActive.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabCompleted.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabCompleted.setTextColor(getColor(R.color.medium_gray))
        
        // Highlight selected tab
        when (tabName) {
            "All Events" -> {
                binding.tabAllEvents.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabAllEvents.setTextColor(getColor(R.color.white))
            }
            "Pending Approval" -> {
                binding.tabPendingApproval.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabPendingApproval.setTextColor(getColor(R.color.white))
            }
            "Active" -> {
                binding.tabActive.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabActive.setTextColor(getColor(R.color.white))
            }
            "Completed" -> {
                binding.tabCompleted.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabCompleted.setTextColor(getColor(R.color.white))
            }
        }
        
        currentTab = tabName
        Toast.makeText(this, "$tabName selected", Toast.LENGTH_SHORT).show()
    }
    
    private fun showApprovalDialog(eventName: String) {
        AlertDialog.Builder(this)
            .setTitle("Approve Event")
            .setMessage("Are you sure you want to approve '$eventName'? This will make the event visible to students and allow registrations.")
            .setPositiveButton("Approve") { _, _ ->
                Toast.makeText(this, "$eventName has been approved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showDeclineDialog(eventName: String) {
        AlertDialog.Builder(this)
            .setTitle("Decline Event")
            .setMessage("Are you sure you want to decline '$eventName'? The organizer will be notified and the event will not be published.")
            .setPositiveButton("Decline") { _, _ ->
                Toast.makeText(this, "$eventName has been declined", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showReviewDialog(eventName: String) {
        AlertDialog.Builder(this)
            .setTitle("Review Event")
            .setMessage("Review '$eventName' again? You can reconsider the rejection and potentially approve it.")
            .setPositiveButton("Review") { _, _ ->
                Toast.makeText(this, "Reviewing $eventName", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}