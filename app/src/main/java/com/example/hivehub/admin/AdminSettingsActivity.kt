package com.example.hivehub.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityAdminSettingsBinding
import com.example.hivehub.auth.LoginActivity

class AdminSettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminSettingsBinding
    private var eventNotificationsEnabled = true
    private var userAnalyticsEnabled = false
    private var darkModeEnabled = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Feature Toggles
        binding.llEventNotifications.setOnClickListener {
            toggleEventNotifications()
        }
        
        binding.llUserAnalytics.setOnClickListener {
            toggleUserAnalytics()
        }
        
        binding.llDarkMode.setOnClickListener {
            toggleDarkMode()
        }
        
        // Admin Account Management
        binding.llManageAdminRoles.setOnClickListener {
            Toast.makeText(this, "Manage Admin Roles - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.llSystemDefaults.setOnClickListener {
            Toast.makeText(this, "System Defaults - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        // Security & Data
        binding.llChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }
        
        // Log Out
        binding.btnLogOut.setOnClickListener {
            showLogoutDialog()
        }
    }
    
    private fun toggleEventNotifications() {
        eventNotificationsEnabled = !eventNotificationsEnabled
        val status = if (eventNotificationsEnabled) "enabled" else "disabled"
        Toast.makeText(this, "Event Notifications $status", Toast.LENGTH_SHORT).show()
    }
    
    private fun toggleUserAnalytics() {
        userAnalyticsEnabled = !userAnalyticsEnabled
        val status = if (userAnalyticsEnabled) "enabled" else "disabled"
        Toast.makeText(this, "User Analytics $status", Toast.LENGTH_SHORT).show()
    }
    
    private fun toggleDarkMode() {
        darkModeEnabled = !darkModeEnabled
        val status = if (darkModeEnabled) "enabled" else "disabled"
        Toast.makeText(this, "Dark Mode $status", Toast.LENGTH_SHORT).show()
    }
    
    private fun showChangePasswordDialog() {
        AlertDialog.Builder(this)
            .setTitle("Change Password")
            .setMessage("Are you sure you want to change your admin password? You will need to enter your current password and create a new one.")
            .setPositiveButton("Change") { _, _ ->
                Toast.makeText(this, "Password change initiated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out of your admin account?")
            .setPositiveButton("Log Out") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun performLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
        
        // Clear any stored session data here
        
        // Navigate to login screen
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}