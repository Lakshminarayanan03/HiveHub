package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityProfileBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity
import com.example.hivehub.auth.LoginActivity

class ProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProfileBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Settings button
        findViewById<TextView>(R.id.btnSettings).setOnClickListener {
            try {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Unable to open settings", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Edit Profile
        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(this, "Edit Profile clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Privacy Settings
        binding.llAccountDiscoverable.setOnClickListener {
            Toast.makeText(this, "Account Discoverable settings", Toast.LENGTH_SHORT).show()
        }
        
        binding.llShowActivityStatus.setOnClickListener {
            Toast.makeText(this, "Activity Status settings", Toast.LENGTH_SHORT).show()
        }
        
        // Security
        binding.llChangePassword.setOnClickListener {
            Toast.makeText(this, "Change Password clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.llTwoFactor.setOnClickListener {
            Toast.makeText(this, "Two-Factor Authentication clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Account Actions
        binding.llFeedbackSupport.setOnClickListener {
            Toast.makeText(this, "Feedback & Support clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.llLogout.setOnClickListener {
            performLogout()
        }
        
        // Bottom navigation
        binding.navHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navDiscover.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
        }
        
        binding.navMyEvents.setOnClickListener {
            val intent = Intent(this, MyEventsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navNetwork.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
        }
        
        binding.navProfile.setOnClickListener {
            Toast.makeText(this, "Already on Profile", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun performLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
        
        // Navigate back to LoginActivity and clear the activity stack
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}