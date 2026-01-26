package com.example.hivehub.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityCollegeManagementBinding
import com.example.hivehub.SettingsActivity

class CollegeManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCollegeManagementBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollegeManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivBack.setOnClickListener {
            finish()
        }
        
        binding.ivSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
        
        // Search functionality
        binding.etSearch.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                Toast.makeText(this, "Search colleges...", Toast.LENGTH_SHORT).show()
            }
        }
        
        // College 1 Actions (MIT)
        binding.btnEdit1.setOnClickListener {
            showEditDialog("MIT College of Engineering")
        }
        
        binding.btnBlock1.setOnClickListener {
            showBlockDialog("MIT College of Engineering")
        }
        
        // College 2 Actions (Stanford)
        binding.btnEdit2.setOnClickListener {
            showEditDialog("Stanford University")
        }
        
        binding.btnBlock2.setOnClickListener {
            showBlockDialog("Stanford University")
        }
        
        // College 3 Actions (Harvard - Blocked)
        binding.btnEdit3.setOnClickListener {
            showEditDialog("Harvard University")
        }
        
        binding.btnActivate3.setOnClickListener {
            showActivateDialog("Harvard University")
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            Toast.makeText(this, "Navigating to Dashboard", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navColleges.setOnClickListener {
            Toast.makeText(this, "Already on Colleges", Toast.LENGTH_SHORT).show()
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
    
    private fun showEditDialog(collegeName: String) {
        AlertDialog.Builder(this)
            .setTitle("Edit College")
            .setMessage("Edit details for $collegeName?")
            .setPositiveButton("Edit") { _, _ ->
                Toast.makeText(this, "Editing $collegeName", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showBlockDialog(collegeName: String) {
        AlertDialog.Builder(this)
            .setTitle("Block College")
            .setMessage("Are you sure you want to block $collegeName? This will prevent them from creating new events and accessing admin features.")
            .setPositiveButton("Block") { _, _ ->
                Toast.makeText(this, "$collegeName has been blocked", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showActivateDialog(collegeName: String) {
        AlertDialog.Builder(this)
            .setTitle("Activate College")
            .setMessage("Are you sure you want to activate $collegeName? This will restore their access to all features.")
            .setPositiveButton("Activate") { _, _ ->
                Toast.makeText(this, "$collegeName has been activated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}