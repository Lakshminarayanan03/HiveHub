package com.example.hivehub.admin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityAdminSettingsBinding
import com.example.hivehub.auth.LoginActivity

class AdminSettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminSettingsBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var eventNotificationsEnabled = true
    private var userAnalyticsEnabled = false
    private var darkModeEnabled = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Feature Toggles
        binding.llEventNotifications.setOnClickListener {
            eventNotificationsEnabled = !eventNotificationsEnabled
            Toast.makeText(this, "Notifications ${if(eventNotificationsEnabled) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        // Security & Data
        binding.llChangePassword.setOnClickListener {
            Toast.makeText(this, "Change Password - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        // Log Out
        binding.btnLogOut.setOnClickListener {
            showLogoutDialog()
        }
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Log Out") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun performLogout() {
        com.example.hivehub.utils.SecurityUtils.clearToken(this)
        sharedPreferences.edit().clear().apply()
        
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}