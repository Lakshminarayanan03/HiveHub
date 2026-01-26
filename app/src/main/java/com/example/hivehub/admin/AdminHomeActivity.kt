package com.example.hivehub.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityAdminHomeBinding
import com.example.hivehub.SettingsActivity

class AdminHomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminHomeBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        Toast.makeText(this, "Welcome Admin!", Toast.LENGTH_SHORT).show()
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivNotifications.setOnClickListener {
            Toast.makeText(this, "Admin notifications", Toast.LENGTH_SHORT).show()
        }
        
        binding.ivSettings.setOnClickListener {
            Toast.makeText(this, "Opening Admin Settings", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminSettingsActivity::class.java)
            startActivity(intent)
        }
        
        // Quick Actions
        binding.cvManageColleges.setOnClickListener {
            Toast.makeText(this, "Navigating to College Management", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, CollegeManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvSystemReports.setOnClickListener {
            Toast.makeText(this, "Navigating to Reports", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvUserManagement.setOnClickListener {
            Toast.makeText(this, "Navigating to User Management", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminUserManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvEventOversight.setOnClickListener {
            Toast.makeText(this, "Navigating to Event Oversight", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            Toast.makeText(this, "Already on Dashboard", Toast.LENGTH_SHORT).show()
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
            Toast.makeText(this, "Navigating to Events", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
        }
        
        binding.navReports.setOnClickListener {
            Toast.makeText(this, "Navigating to Reports", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
        }
    }
}