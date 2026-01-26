package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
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
            android.util.Log.d("SettingsActivity", "Privacy Policy clicked")
        }
        
        binding.llSecuritySettings.setOnClickListener {
            android.util.Log.d("SettingsActivity", "Security Settings clicked")
        }
        
        // Account Settings
        binding.llChangePassword.setOnClickListener {
            android.util.Log.d("SettingsActivity", "Change Password clicked")
        }
        
        binding.llLinkedAccounts.setOnClickListener {
            android.util.Log.d("SettingsActivity", "Linked Accounts clicked")
        }
        
        // About App
        binding.llHelpSupport.setOnClickListener {
            val intent = Intent(this, HelpSupportActivity::class.java)
            startActivity(intent)
        }
        
        binding.llTermsOfService.setOnClickListener {
            android.util.Log.d("SettingsActivity", "Terms of Service clicked")
        }
    }
    
    private fun togglePushNotifications() {
        pushNotificationsEnabled = !pushNotificationsEnabled
        val status = if (pushNotificationsEnabled) "enabled" else "disabled"
        android.util.Log.d("SettingsActivity", "Push notifications $status")
    }
    
    private fun toggleDarkMode() {
        darkModeEnabled = !darkModeEnabled
        val status = if (darkModeEnabled) "enabled" else "disabled"
        android.util.Log.d("SettingsActivity", "Dark mode $status")
    }
}