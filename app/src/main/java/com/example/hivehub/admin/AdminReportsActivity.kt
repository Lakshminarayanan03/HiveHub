package com.example.hivehub.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityAdminReportsBinding

class AdminReportsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminReportsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivBack.setOnClickListener {
            finish()
        }
        
        binding.ivFilter.setOnClickListener {
            Toast.makeText(this, "Filter options - Coming soon", Toast.LENGTH_SHORT).show()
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
            Toast.makeText(this, "Navigating to Events", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
        }
        
        binding.navReports.setOnClickListener {
            Toast.makeText(this, "Already on Reports", Toast.LENGTH_SHORT).show()
        }
    }
}