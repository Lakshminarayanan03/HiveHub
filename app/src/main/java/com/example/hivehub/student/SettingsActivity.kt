package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private var pushNotificationsEnabled = true
    private var darkModeEnabled = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // App Preferences
        binding.llPushNotifications.setOnClickListener {
            togglePushNotifications()
        }
        
        binding.llDarkMode.setOnClickListener {
            toggleDarkMode()
        }
        
        // Privacy & Security
        binding.llPrivacyPolicy.setOnClickListener {
            Toast.makeText(this, "Opening Privacy Policy", Toast.LENGTH_SHORT).show()
        }
        
        binding.llSecuritySettings.setOnClickListener {
            Toast.makeText(this, "Opening Security Settings", Toast.LENGTH_SHORT).show()
        }
        
        // Account Settings
        binding.llChangePassword.setOnClickListener {
            Toast.makeText(this, "Opening Change Password", Toast.LENGTH_SHORT).show()
        }
        
        binding.llLinkedAccounts.setOnClickListener {
            Toast.makeText(this, "Opening Linked Accounts", Toast.LENGTH_SHORT).show()
        }
        
        // About App
        binding.llHelpSupport.setOnClickListener {
            val intent = Intent(this, HelpSupportActivity::class.java)
            startActivity(intent)
        }
        
        binding.llTermsOfService.setOnClickListener {
            Toast.makeText(this, "Opening Terms of Service", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun togglePushNotifications() {
        pushNotificationsEnabled = !pushNotificationsEnabled
        val status = if (pushNotificationsEnabled) "enabled" else "disabled"
        Toast.makeText(this, "Push notifications $status", Toast.LENGTH_SHORT).show()
    }
    
    private fun toggleDarkMode() {
        darkModeEnabled = !darkModeEnabled
        val status = if (darkModeEnabled) "enabled" else "disabled"
        Toast.makeText(this, "Dark mode $status", Toast.LENGTH_SHORT).show()
    }
}